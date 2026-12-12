package com.seeya.visualcompanion.data

import android.content.Context
import com.seeya.visualcompanion.model.AnalysisResult
import com.seeya.visualcompanion.model.AssistMode
import com.seeya.visualcompanion.model.ColorSwatch
import com.seeya.visualcompanion.model.DetectedItem
import com.seeya.visualcompanion.model.FollowUpMessage
import com.seeya.visualcompanion.model.ScanHistoryEntry
import com.seeya.visualcompanion.model.TapPoint
import com.seeya.visualcompanion.model.TargetLanguage
import com.seeya.visualcompanion.model.ThemeMode
import com.seeya.visualcompanion.model.UserPreferences
import com.seeya.visualcompanion.model.UserProfile
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Local persistence layer backed by SharedPreferences + JSON so user profile,
 * accessibility preferences, visual history, and bookmarks survive app restarts.
 */
class SeeyaStorage(private val context: Context) {
    private val prefs = context.getSharedPreferences("seeya_local_store_v1", Context.MODE_PRIVATE)

    fun loadProfile(): UserProfile {
        val raw = prefs.getString(KEY_PROFILE, null) ?: return UserProfile()
        return runCatching {
            val obj = JSONObject(raw)
            UserProfile(
                name = obj.optString("name", "Explorer"),
                username = obj.optString("username", ""),
                email = obj.optString("email", ""),
                phone = obj.optString("phone", ""),
                bio = obj.optString("bio", ""),
                photoPath = obj.optString("photoPath", ""),
                passwordHash = obj.optString("passwordHash", ""),
                isGuest = obj.optBoolean("isGuest", true),
                hasOnboarded = obj.optBoolean("hasOnboarded", false),
            )
        }.getOrDefault(UserProfile())
    }

    fun saveProfile(profile: UserProfile) {
        val obj = JSONObject().apply {
            put("name", profile.name)
            put("username", profile.username)
            put("email", profile.email)
            put("phone", profile.phone)
            put("bio", profile.bio)
            put("photoPath", profile.photoPath)
            put("passwordHash", profile.passwordHash)
            put("isGuest", profile.isGuest)
            put("hasOnboarded", profile.hasOnboarded)
        }
        prefs.edit().putString(KEY_PROFILE, obj.toString()).apply()
    }

    /**
     * Ends the signed-in session: the app returns to the login/onboarding screen while the
     * local account (identity, photo, password) and device-local scan history are preserved,
     * so the user can sign back in on this device.
     */
    fun endSession(): UserProfile {
        val next = loadProfile().copy(hasOnboarded = false)
        saveProfile(next)
        return next
    }

    /** Permanently deletes the stored profile photo file, if any. */
    fun deleteProfilePhoto(path: String) {
        if (path.isBlank()) return
        runCatching { File(path).delete() }
    }

    fun loadPreferences(): UserPreferences {
        val raw = prefs.getString(KEY_PREFS, null) ?: return UserPreferences()
        return runCatching {
            val obj = JSONObject(raw)
            // Tri-state theme, migrated from the legacy `darkMode` boolean so existing
            // users keep the exact look they had before the upgrade (no visual jump).
            val themeMode = if (obj.has("themeMode")) {
                ThemeMode.fromId(obj.optString("themeMode", ThemeMode.SYSTEM.name))
            } else if (obj.optBoolean("darkMode", false)) {
                ThemeMode.DARK
            } else {
                ThemeMode.LIGHT
            }
            UserPreferences(
                preferredLanguage = TargetLanguage.fromName(obj.optString("preferredLanguage", "English")),
                speechRate = obj.optDouble("speechRate", 1.0).toFloat(),
                autoSpeak = obj.optBoolean("autoSpeak", true),
                simplifiedResponses = obj.optBoolean("simplifiedResponses", true),
                themeMode = themeMode,
                highContrast = obj.optBoolean("highContrast", false),
                largeText = obj.optBoolean("largeText", false),
                saveHistory = obj.optBoolean("saveHistory", true),
            )
        }.getOrDefault(UserPreferences())
    }

    fun savePreferences(preferences: UserPreferences) {
        val obj = JSONObject().apply {
            put("preferredLanguage", preferences.preferredLanguage.displayName)
            put("speechRate", preferences.speechRate.toDouble())
            put("autoSpeak", preferences.autoSpeak)
            put("simplifiedResponses", preferences.simplifiedResponses)
            put("themeMode", preferences.themeMode.name)
            // Kept in sync for backward compatibility with older stored payloads.
            put("darkMode", preferences.themeMode == ThemeMode.DARK)
            put("highContrast", preferences.highContrast)
            put("largeText", preferences.largeText)
            put("saveHistory", preferences.saveHistory)
        }
        prefs.edit().putString(KEY_PREFS, obj.toString()).apply()
    }

    /** Unlocked achievement ids mapped to the epoch millis they were unlocked. */
    fun loadAchievements(): Map<String, Long> {
        val raw = prefs.getString(KEY_ACHIEVEMENTS, null) ?: return emptyMap()
        return runCatching {
            val obj = JSONObject(raw)
            buildMap {
                for (key in obj.keys()) {
                    put(key, obj.optLong(key))
                }
            }
        }.getOrDefault(emptyMap())
    }

    fun saveAchievements(unlocked: Map<String, Long>) {
        val obj = JSONObject()
        unlocked.forEach { (id, timestamp) -> obj.put(id, timestamp) }
        prefs.edit().putString(KEY_ACHIEVEMENTS, obj.toString()).apply()
    }

    fun loadHistory(): List<ScanHistoryEntry> {
        val raw = prefs.getString(KEY_HISTORY, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    parseEntry(arr.getJSONObject(i))?.let { add(it) }
                }
            }
        }.getOrDefault(emptyList())
    }

    fun saveHistory(entries: List<ScanHistoryEntry>) {
        val trimmed = entries.take(30)
        val arr = JSONArray()
        trimmed.forEach { arr.put(serializeEntry(it)) }
        prefs.edit().putString(KEY_HISTORY, arr.toString()).apply()
    }

    fun clearHistory() {
        prefs.edit().remove(KEY_HISTORY).apply()
        File(context.filesDir, "seeya_scans").deleteRecursively()
    }

    private fun serializeEntry(entry: ScanHistoryEntry): JSONObject {
        val resObj = JSONObject().apply {
            put("title", entry.result.title)
            put("summary", entry.result.summary)
            put("spokenScript", entry.result.spokenScript)
            put("extractedText", entry.result.extractedText)
            put("safetyNote", entry.result.safetyNote)
            put("details", JSONArray(entry.result.details))
            put("steps", JSONArray(entry.result.steps))
            put("suggestedQuestions", JSONArray(entry.result.suggestedQuestions))
            put(
                "items",
                JSONArray().apply {
                    entry.result.items.forEach { item ->
                        put(
                            JSONObject().apply {
                                put("label", item.label)
                                put("location", item.location)
                                put("purpose", item.purpose)
                                put("box2d", JSONArray(item.box2d))
                            }
                        )
                    }
                }
            )
            put(
                "colors",
                JSONArray().apply {
                    entry.result.colors.forEach { c ->
                        put(
                            JSONObject().apply {
                                put("name", c.name)
                                put("hex", c.hex)
                                put("where", c.where)
                            }
                        )
                    }
                }
            )
        }

        val followArr = JSONArray().apply {
            entry.followUps.forEach { m ->
                put(
                    JSONObject().apply {
                        put("id", m.id)
                        put("role", m.role)
                        put("text", m.text)
                        put("timestamp", m.timestamp)
                    }
                )
            }
        }

        return JSONObject().apply {
            put("id", entry.id)
            put("createdAt", entry.createdAt)
            put("mode", entry.mode.id)
            put("language", entry.language.displayName)
            put("imagePath", entry.imagePath)
            put("query", entry.query)
            put("bookmarked", entry.bookmarked)
            entry.tapPoint?.let { tp ->
                put("tapX", tp.x)
                put("tapY", tp.y)
            }
            put("result", resObj)
            put("followUps", followArr)
        }
    }

    private fun parseEntry(obj: JSONObject): ScanHistoryEntry? {
        val resObj = obj.optJSONObject("result") ?: return null
        val itemsArr = resObj.optJSONArray("items") ?: JSONArray()
        val items = buildList {
            for (i in 0 until itemsArr.length()) {
                val itObj = itemsArr.getJSONObject(i)
                val boxArr = itObj.optJSONArray("box2d")
                val box = buildList {
                    if (boxArr != null) {
                        for (j in 0 until boxArr.length()) add(boxArr.optInt(j))
                    }
                }
                add(
                    DetectedItem(
                        label = itObj.optString("label"),
                        location = itObj.optString("location"),
                        purpose = itObj.optString("purpose"),
                        box2d = box,
                    )
                )
            }
        }

        val colorsArr = resObj.optJSONArray("colors") ?: JSONArray()
        val colors = buildList {
            for (i in 0 until colorsArr.length()) {
                val cObj = colorsArr.getJSONObject(i)
                add(
                    ColorSwatch(
                        name = cObj.optString("name"),
                        hex = cObj.optString("hex", "#C8F26B"),
                        where = cObj.optString("where"),
                    )
                )
            }
        }

        val followArr = obj.optJSONArray("followUps") ?: JSONArray()
        val followUps = buildList {
            for (i in 0 until followArr.length()) {
                val fObj = followArr.getJSONObject(i)
                add(
                    FollowUpMessage(
                        id = fObj.optString("id"),
                        role = fObj.optString("role"),
                        text = fObj.optString("text"),
                        timestamp = fObj.optLong("timestamp"),
                    )
                )
            }
        }

        val tapPoint = if (obj.has("tapX") && obj.has("tapY")) {
            TapPoint(obj.optInt("tapX"), obj.optInt("tapY"))
        } else {
            null
        }

        return ScanHistoryEntry(
            id = obj.optString("id"),
            createdAt = obj.optLong("createdAt"),
            mode = AssistMode.fromId(obj.optString("mode", "describe")),
            language = TargetLanguage.fromName(obj.optString("language", "English")),
            imagePath = obj.optString("imagePath"),
            query = obj.optString("query"),
            tapPoint = tapPoint,
            result = AnalysisResult(
                title = resObj.optString("title", "Visual Insight"),
                summary = resObj.optString("summary"),
                spokenScript = resObj.optString("spokenScript"),
                details = jsonArrayToStrings(resObj.optJSONArray("details")),
                extractedText = resObj.optString("extractedText"),
                items = items,
                colors = colors,
                steps = jsonArrayToStrings(resObj.optJSONArray("steps")),
                suggestedQuestions = jsonArrayToStrings(resObj.optJSONArray("suggestedQuestions")),
                safetyNote = resObj.optString("safetyNote"),
            ),
            followUps = followUps,
            bookmarked = obj.optBoolean("bookmarked", false),
        )
    }

    private fun jsonArrayToStrings(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val s = arr.optString(i).trim()
                if (s.isNotEmpty()) add(s)
            }
        }
    }

    companion object {
        private const val KEY_PROFILE = "profile_json"
        private const val KEY_PREFS = "prefs_json"
        private const val KEY_HISTORY = "history_json"
        private const val KEY_ACHIEVEMENTS = "achievements_json"
    }
}
