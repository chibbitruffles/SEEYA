package com.seeya.visualcompanion.data

import com.seeya.visualcompanion.BuildConfig
import com.seeya.visualcompanion.model.AnalysisResult
import com.seeya.visualcompanion.model.AssistMode
import com.seeya.visualcompanion.model.ColorSwatch
import com.seeya.visualcompanion.model.DetectedItem
import com.seeya.visualcompanion.model.FollowUpMessage
import com.seeya.visualcompanion.model.TapPoint
import com.seeya.visualcompanion.model.TargetLanguage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL
import java.net.UnknownHostException

/**
 * Gemini Multimodal Vision client using the v1beta REST endpoint with strict
 * responseMimeType = "application/json" schema output, automatic retry on 503/429,
 * and automatic fallback to gemini-3.1-flash-lite.
 */
object GeminiVisionClient {
    private const val PRIMARY_MODEL = "gemini-4-hydrogen"
    private const val FALLBACK_MODEL = "gemini-3.1-flash-lite"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models"

    private class HttpStatusException(val code: Int, message: String) : IOException(message)

    suspend fun analyzeImage(
        imageBase64: String,
        mode: AssistMode,
        language: TargetLanguage,
        simplifiedResponses: Boolean,
        query: String = "",
        tapPoint: TapPoint? = null,
    ): AnalysisResult = withContext(Dispatchers.IO) {
        val apiKey = requireApiKey()

        val systemInstruction = buildSystemInstruction(mode, language, simplifiedResponses)
        val userPrompt = buildUserPrompt(mode, query, tapPoint)

        val payload = JSONObject().apply {
            put(
                "systemInstruction",
                JSONObject().put("parts", JSONArray().put(JSONObject().put("text", systemInstruction)))
            )
            put(
                "contents",
                JSONArray().put(
                    JSONObject().apply {
                        put("role", "user")
                        put(
                            "parts",
                            JSONArray().apply {
                                put(
                                    JSONObject().put(
                                        "inlineData",
                                        JSONObject().apply {
                                            put("mimeType", "image/jpeg")
                                            put("data", imageBase64)
                                        }
                                    )
                                )
                                put(JSONObject().put("text", userPrompt))
                            }
                        )
                    }
                )
            )
            put(
                "generationConfig",
                JSONObject().apply {
                    put("responseMimeType", "application/json")
                    put("responseSchema", buildAnalysisSchema())
                }
            )
        }

        val rawJson = callWithRetryAndFallback(apiKey, payload)
        parseAnalysisJson(rawJson)
    }

    suspend fun askFollowUp(
        imageBase64: String,
        previousSummary: String,
        history: List<FollowUpMessage>,
        question: String,
        language: TargetLanguage,
    ): Pair<String, String> = withContext(Dispatchers.IO) {
        val apiKey = requireApiKey()

        val transcript = history.takeLast(6).joinToString("\n") { m ->
            val who = if (m.role == "user") "User" else "SEEYA"
            "$who: ${m.text}"
        }

        val prompt = buildString {
            append("Initial visual summary: $previousSummary\n\n")
            if (transcript.isNotBlank()) {
                append("Recent conversation:\n$transcript\n\n")
            }
            append("New user question: $question")
        }

        val payload = JSONObject().apply {
            put(
                "systemInstruction",
                JSONObject().put(
                    "parts",
                    JSONArray().put(
                        JSONObject().put(
                            "text",
                            "You are SEEYA, a friendly visual companion answering follow-up questions about the attached photo. " +
                                "Respond strictly in ${language.displayName}. Be concise, warm, and honest if something is not clearly visible."
                        )
                    )
                )
            )
            put(
                "contents",
                JSONArray().put(
                    JSONObject().apply {
                        put("role", "user")
                        put(
                            "parts",
                            JSONArray().apply {
                                put(
                                    JSONObject().put(
                                        "inlineData",
                                        JSONObject().apply {
                                            put("mimeType", "image/jpeg")
                                            put("data", imageBase64)
                                        }
                                    )
                                )
                                put(JSONObject().put("text", prompt))
                            }
                        )
                    }
                )
            )
            put(
                "generationConfig",
                JSONObject().apply {
                    put("responseMimeType", "application/json")
                    put(
                        "responseSchema",
                        JSONObject().apply {
                            put("type", "OBJECT")
                            put(
                                "properties",
                                JSONObject().apply {
                                    put("answer", JSONObject().put("type", "STRING"))
                                    put("spokenScript", JSONObject().put("type", "STRING"))
                                }
                            )
                            put("required", JSONArray(listOf("answer", "spokenScript")))
                        }
                    )
                }
            )
        }

        val rawJson = callWithRetryAndFallback(apiKey, payload)
        val obj = JSONObject(rawJson)
        val answer = obj.optString("answer", "I took another look—could you try asking that another way?")
        val spoken = obj.optString("spokenScript", answer)
        answer to spoken
    }

    private fun requireApiKey(): String {
        val key = BuildConfig.GEMINI_API_KEY.trim()
        if (key.isEmpty() || key == "YOUR_GEMINI_API_KEY_HERE") {
            throw IllegalStateException(
                "Missing GEMINI_API_KEY in local.properties. Add GEMINI_API_KEY=your_key to seeya-android/local.properties and rebuild in Android Studio."
            )
        }
        return key
    }

    private suspend fun callWithRetryAndFallback(apiKey: String, payload: JSONObject): String {
        return try {
            executeGeminiCall(apiKey, PRIMARY_MODEL, payload)
        } catch (e: HttpStatusException) {
            if (e.code == 503 || e.code == 429) {
                delay(900)
                try {
                    executeGeminiCall(apiKey, PRIMARY_MODEL, payload)
                } catch (_: Exception) {
                    executeGeminiCall(apiKey, FALLBACK_MODEL, payload)
                }
            } else if (e.code == 404) {
                executeGeminiCall(apiKey, FALLBACK_MODEL, payload)
            } else {
                throw toFriendlyException(e)
            }
        } catch (e: Exception) {
            throw toFriendlyException(e)
        }
    }

    private fun executeGeminiCall(apiKey: String, model: String, payload: JSONObject): String {
        val endpoint = URL("$BASE_URL/$model:generateContent?key=$apiKey")
        val conn = (endpoint.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 20_000
            readTimeout = 35_000
            doOutput = true
            setRequestProperty("Content-Type", "application/json; charset=UTF-8")
        }

        return try {
            conn.outputStream.use { os ->
                os.write(payload.toString().toByteArray(Charsets.UTF_8))
            }
            val code = conn.responseCode
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val body = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()

            if (code !in 200..299) {
                throw HttpStatusException(code, "Gemini HTTP $code: ${body.take(220)}")
            }

            val root = JSONObject(body)
            val text = root.optJSONArray("candidates")
                ?.optJSONObject(0)
                ?.optJSONObject("content")
                ?.optJSONArray("parts")
                ?.optJSONObject(0)
                ?.optString("text")
                ?.trim()
                .orEmpty()

            if (text.isEmpty()) {
                throw IOException("SEEYA received an empty answer. Please try capturing again.")
            }
            text
        } finally {
            conn.disconnect()
        }
    }

    private fun toFriendlyException(e: Exception): Exception {
        return when (e) {
            is UnknownHostException -> IOException("No internet connection. Turn on Wi-Fi or mobile data and tap Retry.")
            is SocketTimeoutException -> IOException("The request timed out. Check your signal and tap Retry.")
            is HttpStatusException -> when (e.code) {
                400, 401, 403 -> IOException("Your GEMINI_API_KEY in local.properties appears invalid. Please check it and rebuild.")
                429 -> IOException("AI rate limit reached briefly. Wait a few seconds and tap Retry.")
                503 -> IOException("AI service is temporarily busy. Please tap Retry.")
                else -> IOException("AI request failed (HTTP ${e.code}). Please try again.")
            }
            else -> e
        }
    }

    private fun buildSystemInstruction(
        mode: AssistMode,
        language: TargetLanguage,
        simplified: Boolean,
    ): String {
        val tone = if (simplified) {
            "Use very simple, friendly everyday words and short sentences without technical jargon."
        } else {
            "Use warm, clear, descriptive everyday language that sounds great read aloud."
        }

        val focus = when (mode) {
            AssistMode.DESCRIBE -> "Describe the scene clearly from foreground to background, noting main objects and what is happening."
            AssistMode.READ -> "Read and transcribe all visible text accurately (labels, signs, menus, instructions). Put verbatim text in extractedText and explain what it means."
            AssistMode.IDENTIFY -> "Identify the primary object(s) and clearly explain what each is and how people use it."
            AssistMode.FIND -> "Locate the requested object. State clearly if it is visible, give spatial guidance (left/center/right, upper/lower), and provide tight box2d [ymin, xmin, ymax, xmax] coordinates on a 0..1000 scale."
            AssistMode.COLORS -> "Identify primary colors, shades, patterns, and visual contrasts with accurate hex values and where each color appears."
            AssistMode.STEPS -> "Break visible instructions, packaging directions, or a task into clear, numbered steps inside the steps array."
        }

        return listOf(
            "You are SEEYA, a warm accessibility-first AI visual companion.",
            tone,
            focus,
            "Write every human-readable field in ${language.displayName}.",
            "Keep spokenScript natural and concise (2 to 4 sentences).",
            "Never claim to be a medical diagnostic tool or certified mobility aid. Be honest when text or objects are blurry.",
            "For box2d coordinates always use integer [ymin, xmin, ymax, xmax] values between 0 and 1000."
        ).joinToString(" ")
    }

    private fun buildUserPrompt(mode: AssistMode, query: String, tapPoint: TapPoint?): String {
        val parts = mutableListOf<String>()
        if (tapPoint != null) {
            parts.add(
                "The user tapped directly at normalized coordinates (x=${tapPoint.x}, y=${tapPoint.y}) on a 0..1000 grid (0,0 top-left). Focus primarily on the exact object, text, or color at that spot."
            )
        }
        if (query.isNotBlank()) {
            parts.add("User request: \"${query.trim()}\"")
        } else {
            parts.add("Perform ${mode.id} visual assistance on this image.")
        }
        return parts.joinToString(" ")
    }

    private fun buildAnalysisSchema(): JSONObject {
        val itemProps = JSONObject().apply {
            put("label", JSONObject().put("type", "STRING"))
            put("location", JSONObject().put("type", "STRING"))
            put("purpose", JSONObject().put("type", "STRING"))
            put(
                "box2d",
                JSONObject().apply {
                    put("type", "ARRAY")
                    put("items", JSONObject().put("type", "INTEGER"))
                }
            )
        }

        val colorProps = JSONObject().apply {
            put("name", JSONObject().put("type", "STRING"))
            put("hex", JSONObject().put("type", "STRING"))
            put("where", JSONObject().put("type", "STRING"))
        }

        return JSONObject().apply {
            put("type", "OBJECT")
            put(
                "properties",
                JSONObject().apply {
                    put("title", JSONObject().put("type", "STRING"))
                    put("summary", JSONObject().put("type", "STRING"))
                    put("spokenScript", JSONObject().put("type", "STRING"))
                    put("extractedText", JSONObject().put("type", "STRING"))
                    put("safetyNote", JSONObject().put("type", "STRING"))
                    put("details", JSONObject().put("type", "ARRAY").put("items", JSONObject().put("type", "STRING")))
                    put("steps", JSONObject().put("type", "ARRAY").put("items", JSONObject().put("type", "STRING")))
                    put(
                        "suggestedQuestions",
                        JSONObject().put("type", "ARRAY").put("items", JSONObject().put("type", "STRING"))
                    )
                    put(
                        "items",
                        JSONObject().put("type", "ARRAY").put(
                            "items",
                            JSONObject().apply {
                                put("type", "OBJECT")
                                put("properties", itemProps)
                                put("required", JSONArray(listOf("label", "location", "purpose")))
                            }
                        )
                    )
                    put(
                        "colors",
                        JSONObject().put("type", "ARRAY").put(
                            "items",
                            JSONObject().apply {
                                put("type", "OBJECT")
                                put("properties", colorProps)
                                put("required", JSONArray(listOf("name", "hex", "where")))
                            }
                        )
                    )
                }
            )
            put(
                "required",
                JSONArray(
                    listOf(
                        "title",
                        "summary",
                        "spokenScript",
                        "details",
                        "items",
                        "colors",
                        "steps",
                        "suggestedQuestions"
                    )
                )
            )
        }
    }

    private fun parseAnalysisJson(raw: String): AnalysisResult {
        val obj = JSONObject(raw)

        val details = toStringList(obj.optJSONArray("details"))
        val steps = toStringList(obj.optJSONArray("steps"))
        val suggested = toStringList(obj.optJSONArray("suggestedQuestions")).ifEmpty {
            listOf("What else is nearby?", "Can you explain this more simply?")
        }

        val itemsArr = obj.optJSONArray("items") ?: JSONArray()
        val items = buildList {
            for (i in 0 until itemsArr.length()) {
                val itObj = itemsArr.optJSONObject(i) ?: continue
                val boxArr = itObj.optJSONArray("box2d")
                val box = buildList {
                    if (boxArr != null && boxArr.length() == 4) {
                        for (j in 0..3) add(boxArr.optInt(j).coerceIn(0, 1000))
                    }
                }
                add(
                    DetectedItem(
                        label = itObj.optString("label", "Item"),
                        location = itObj.optString("location", "In view"),
                        purpose = itObj.optString("purpose", ""),
                        box2d = box,
                    )
                )
            }
        }

        val colorsArr = obj.optJSONArray("colors") ?: JSONArray()
        val colors = buildList {
            for (i in 0 until colorsArr.length()) {
                val cObj = colorsArr.optJSONObject(i) ?: continue
                add(
                    ColorSwatch(
                        name = cObj.optString("name", "Color"),
                        hex = cObj.optString("hex", "#C8F26B"),
                        where = cObj.optString("where", "In scene"),
                    )
                )
            }
        }

        val summary = obj.optString("summary", "Here is what SEEYA sees in this photo.")
        return AnalysisResult(
            title = obj.optString("title", "Visual Insight"),
            summary = summary,
            spokenScript = obj.optString("spokenScript", summary).ifBlank { summary },
            details = details,
            extractedText = obj.optString("extractedText", ""),
            items = items,
            colors = colors,
            steps = steps,
            suggestedQuestions = suggested,
            safetyNote = obj.optString(
                "safetyNote",
                "SEEYA is an AI visual helper and can make mistakes. Verify critical text or hazards independently."
            ),
        )
    }

    private fun toStringList(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val value = arr.optString(i).trim()
                if (value.isNotEmpty()) add(value)
            }
        }
    }
}
