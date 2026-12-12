package com.seeya.visualcompanion.ui.screens

import android.content.Intent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FormatListNumbered
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.StopCircle
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.seeya.visualcompanion.model.ScanHistoryEntry
import com.seeya.visualcompanion.model.TapPoint
import com.seeya.visualcompanion.model.TargetLanguage
import com.seeya.visualcompanion.model.UserPreferences
import com.seeya.visualcompanion.speech.SeeyaSpeaker
import com.seeya.visualcompanion.ui.components.LocalFileImage
import com.seeya.visualcompanion.ui.components.parseHexColor
import com.seeya.visualcompanion.ui.theme.SeeyaColors

@Composable
fun DetailScreen(
    entry: ScanHistoryEntry,
    prefs: UserPreferences,
    speaker: SeeyaSpeaker,
    reanalyzing: Boolean,
    followUpLoading: Boolean,
    onClose: () -> Unit,
    onCaptureAnother: () -> Unit,
    onToggleBookmark: (String) -> Unit,
    onTapInspect: (ScanHistoryEntry, TapPoint) -> Unit,
    onRetranslate: (ScanHistoryEntry, TargetLanguage) -> Unit,
    onAskFollowUp: (ScanHistoryEntry, String) -> Unit,
    onRetryFollowUp: (ScanHistoryEntry) -> Unit,
    onDismissFollowUpError: () -> Unit,
    followUpError: String?,
    onNotify: (String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    var speaking by remember { mutableStateOf(false) }
    var speakingText by remember { mutableStateOf("") }
    var question by remember { mutableStateOf("") }
    var questionError by remember { mutableStateOf<String?>(null) }
    var completedSteps by remember(entry.id) { mutableStateOf(setOf<Int>()) }
    var imageSize by remember { mutableStateOf(IntSize.Zero) }

    DisposableEffect(Unit) {
        onDispose { speaker.stop() }
    }

    fun speak(text: String) {
        if (speaking) {
            speaker.stop()
            speaking = false
            speakingText = ""
            return
        }
        speaker.speak(
            text = text,
            language = entry.language,
            rate = prefs.speechRate,
            onStart = {
                speaking = true
                speakingText = text
            },
            onDone = {
                speaking = false
                speakingText = ""
            },
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
    ) {
        // Top Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            IconButton(
                onClick = {
                    speaker.stop()
                    onClose()
                },
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(colors.surface)
                    .border(1.dp, colors.outline, CircleShape),
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = colors.onSurface)
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.mode.label.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.primary,
                )
                Text(
                    text = entry.language.displayName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(
                    onClick = { onToggleBookmark(entry.id) },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(colors.surface)
                        .border(1.dp, colors.outline, CircleShape),
                ) {
                    Icon(
                        imageVector = if (entry.bookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = if (entry.bookmarked) "Remove bookmark" else "Save discovery",
                        tint = if (entry.bookmarked) SeeyaColors.LuminousLime else colors.onSurface,
                    )
                }

                IconButton(
                    onClick = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(
                                Intent.EXTRA_TEXT,
                                "SEEYA — ${entry.result.title}\n\n${entry.result.summary}"
                            )
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share SEEYA insight"))
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(colors.surface)
                        .border(1.dp, colors.outline, CircleShape),
                ) {
                    Icon(Icons.Outlined.Share, contentDescription = "Share", tint = colors.onSurface)
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 6.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Interactive Tap-to-Inspect Image Stage
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(SeeyaColors.Obsidian),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(276.dp)
                            .onSizeChanged { imageSize = it }
                            .pointerInput(entry.id, reanalyzing, imageSize) {
                                detectTapGestures { offset ->
                                    if (!reanalyzing && imageSize.width > 0 && imageSize.height > 0) {
                                        val normX = ((offset.x / imageSize.width) * 1000f).toInt().coerceIn(0, 1000)
                                        val normY = ((offset.y / imageSize.height) * 1000f).toInt().coerceIn(0, 1000)
                                        onTapInspect(entry, TapPoint(normX, normY))
                                    }
                                }
                            },
                    ) {
                        LocalFileImage(
                            path = entry.imagePath,
                            contentDescription = entry.result.title,
                            modifier = Modifier.fillMaxSize(),
                        )

                        // Bounding boxes + Tap reticle overlay
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            entry.result.items.forEach { item ->
                                if (item.box2d.size == 4) {
                                    val ymin = (item.box2d[0] / 1000f) * size.height
                                    val xmin = (item.box2d[1] / 1000f) * size.width
                                    val ymax = (item.box2d[2] / 1000f) * size.height
                                    val xmax = (item.box2d[3] / 1000f) * size.width
                                    drawRoundRect(
                                        color = SeeyaColors.LuminousLime,
                                        topLeft = Offset(xmin, ymin),
                                        size = Size((xmax - xmin).coerceAtLeast(16f), (ymax - ymin).coerceAtLeast(16f)),
                                        cornerRadius = CornerRadius(12.dp.toPx()),
                                        style = Stroke(width = 2.5.dp.toPx()),
                                    )
                                }
                            }
                            entry.tapPoint?.let { tp ->
                                val cx = (tp.x / 1000f) * size.width
                                val cy = (tp.y / 1000f) * size.height
                                drawCircle(
                                    color = SeeyaColors.LuminousLime.copy(alpha = 0.28f),
                                    radius = 18.dp.toPx(),
                                    center = Offset(cx, cy),
                                )
                                drawCircle(
                                    color = SeeyaColors.LuminousLime,
                                    radius = 16.dp.toPx(),
                                    center = Offset(cx, cy),
                                    style = Stroke(width = 3.dp.toPx()),
                                )
                            }
                        }

                        if (reanalyzing) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color(0xA60D110C)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    CircularProgressIndicator(color = SeeyaColors.LuminousLime)
                                    Text(
                                        text = "Inspecting...",
                                        color = SeeyaColors.LuminousLime,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.TouchApp,
                            contentDescription = null,
                            tint = SeeyaColors.LuminousLime,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Tap anywhere on the photo to inspect that exact spot",
                            color = Color(0xFFD0DACB),
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }

            // Obsidian Audio Summary Card
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(SeeyaColors.Obsidian)
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = entry.result.title,
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = entry.result.summary,
                        color = Color(0xFFD5DFD1),
                        style = MaterialTheme.typography.bodyLarge,
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { speak(entry.result.spokenScript.ifBlank { entry.result.summary }) },
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp),
                            shape = RoundedCornerShape(15.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SeeyaColors.LuminousLime,
                                contentColor = SeeyaColors.JetBlack,
                            ),
                        ) {
                            Icon(
                                imageVector = if (speaking) Icons.Outlined.StopCircle else Icons.Outlined.VolumeUp,
                                contentDescription = null,
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (speaking) "Stop Audio" else "Listen Aloud",
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }

                        IconButton(
                            onClick = {
                                val text = buildString {
                                    append(entry.result.title)
                                    append("\n\n")
                                    append(entry.result.summary)
                                    if (entry.result.extractedText.isNotBlank()) {
                                        append("\n\nText: ")
                                        append(entry.result.extractedText)
                                    }
                                }
                                clipboard.setText(AnnotatedString(text))
                                onNotify("Copied visual summary")
                            },
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(15.dp))
                                .background(Color(0xFF212B1E)),
                        ) {
                            Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy text", tint = Color.White)
                        }
                    }
                }
            }

            // 6-Language Switcher Row
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(TargetLanguage.entries) { lang ->
                        val active = lang == entry.language
                        Box(
                            modifier = Modifier
                                .height(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (active) SeeyaColors.Obsidian else colors.surface)
                                .border(
                                    1.dp,
                                    if (active) SeeyaColors.LuminousLime else colors.outline,
                                    RoundedCornerShape(12.dp),
                                )
                                .clickable(enabled = !reanalyzing && !active) {
                                    onRetranslate(entry, lang)
                                }
                                .padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = lang.displayName,
                                color = if (active) SeeyaColors.LuminousLime else colors.onSurface,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                            )
                        }
                    }
                }
            }

            // Detected Text
            if (entry.result.extractedText.isNotBlank()) {
                item {
                    SectionCard(title = "Detected Text", icon = Icons.Outlined.Description, tint = SeeyaColors.SkyBlue) {
                        Text(
                            text = entry.result.extractedText,
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.onSurface,
                        )
                    }
                }
            }

            // Key Details
            if (entry.result.details.isNotEmpty()) {
                item {
                    SectionCard(title = "Key Details", icon = Icons.Outlined.AutoAwesome, tint = SeeyaColors.LuminousLime) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            entry.result.details.forEach { detail ->
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .padding(top = 8.dp)
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(SeeyaColors.LuminousLime)
                                    )
                                    Text(
                                        text = detail,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.onSurface,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Detected Items
            if (entry.result.items.isNotEmpty()) {
                item {
                    SectionCard(
                        title = "Objects & Locations (${entry.result.items.size})",
                        icon = Icons.Outlined.Inventory2,
                        tint = SeeyaColors.Violet,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            entry.result.items.forEach { item ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(colors.surfaceVariant)
                                        .border(1.dp, colors.outline, RoundedCornerShape(14.dp))
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Text(item.label, style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
                                    Text(
                                        "Location: ${item.location}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.onSurfaceVariant,
                                    )
                                    if (item.purpose.isNotBlank()) {
                                        Text(item.purpose, style = MaterialTheme.typography.bodyMedium, color = colors.onSurface)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Color Swatches
            if (entry.result.colors.isNotEmpty()) {
                item {
                    SectionCard(title = "Colors Detected", icon = Icons.Outlined.Palette, tint = SeeyaColors.Rose) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            entry.result.colors.forEach { swatch ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(colors.surfaceVariant)
                                        .border(1.dp, colors.outline, RoundedCornerShape(14.dp))
                                        .clickable {
                                            clipboard.setText(AnnotatedString(swatch.hex))
                                            speak("${swatch.name}, found on ${swatch.where}")
                                            onNotify("Copied ${swatch.hex}")
                                        }
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(parseHexColor(swatch.hex))
                                            .border(1.dp, colors.outline, RoundedCornerShape(10.dp)),
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(swatch.name, style = MaterialTheme.typography.labelLarge, color = colors.onSurface)
                                        Text(
                                            "${swatch.hex} · ${swatch.where}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = colors.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Interactive Steps Checklist
            if (entry.result.steps.isNotEmpty()) {
                item {
                    SectionCard(
                        title = "Simple Steps (${completedSteps.size}/${entry.result.steps.size})",
                        icon = Icons.Outlined.FormatListNumbered,
                        tint = SeeyaColors.Emerald,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            entry.result.steps.forEachIndexed { idx, stepText ->
                                val done = idx in completedSteps
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(colors.surfaceVariant)
                                        .border(1.dp, colors.outline, RoundedCornerShape(14.dp))
                                        .clickable {
                                            completedSteps = if (done) completedSteps - idx else completedSteps + idx
                                        }
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Icon(
                                        imageVector = if (done) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                                        contentDescription = null,
                                        tint = if (done) SeeyaColors.Emerald else colors.onSurfaceVariant,
                                    )
                                    Text(
                                        text = "${idx + 1}. $stepText",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (done) colors.onSurfaceVariant else colors.onSurface,
                                        textDecoration = if (done) TextDecoration.LineThrough else TextDecoration.None,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Ask SEEYA Follow-up Card
            item {
                SectionCard(
                    title = "Ask SEEYA About This Photo",
                    icon = Icons.Outlined.ChatBubbleOutline,
                    tint = SeeyaColors.LuminousLime,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(entry.result.suggestedQuestions) { q ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(colors.surfaceVariant)
                                        .border(1.dp, colors.outline, RoundedCornerShape(12.dp))
                                        .clickable(enabled = !followUpLoading) { onAskFollowUp(entry, q) }
                                        .padding(horizontal = 12.dp, vertical = 9.dp),
                                ) {
                                    Text(q, style = MaterialTheme.typography.bodyMedium, color = colors.onSurface)
                                }
                            }
                        }

                        entry.followUps.forEach { msg ->
                            val isUser = msg.role == "user"
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = if (isUser) Alignment.End else Alignment.Start,
                            ) {
                                Column(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(if (isUser) SeeyaColors.LuminousLime else colors.surfaceVariant)
                                        .border(
                                            width = if (isUser) 0.dp else 1.dp,
                                            color = if (isUser) Color.Transparent else colors.outline,
                                            shape = RoundedCornerShape(16.dp),
                                        )
                                        .padding(12.dp),
                                ) {
                                    Text(
                                        text = msg.text,
                                        color = if (isUser) SeeyaColors.JetBlack else colors.onSurface,
                                        style = MaterialTheme.typography.bodyMedium,
                                    )
                                }

                                // Read this answer aloud through the existing speech service
                                if (!isUser) {
                                    val isReadingThis = speakingText == msg.text
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { speak(msg.text) }
                                            .padding(horizontal = 6.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Icon(
                                            imageVector = if (isReadingThis) {
                                                Icons.Outlined.StopCircle
                                            } else {
                                                Icons.Outlined.VolumeUp
                                            },
                                            contentDescription = if (isReadingThis) {
                                                "Stop reading answer"
                                            } else {
                                                "Read answer aloud"
                                            },
                                            tint = if (isReadingThis) SeeyaColors.LuminousLime else colors.onSurfaceVariant,
                                            modifier = Modifier.size(14.dp),
                                        )
                                        Text(
                                            text = if (isReadingThis) "Stop" else "Listen",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isReadingThis) SeeyaColors.LuminousLime else colors.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }

                        // In-chat loading state while Gemini answers
                        if (followUpLoading) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(colors.surfaceVariant)
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(14.dp),
                                    strokeWidth = 2.dp,
                                    color = SeeyaColors.LuminousLime,
                                )
                                Text(
                                    text = "SEEYA is thinking…",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.onSurfaceVariant,
                                )
                            }
                        }

                        // API error state with retry / dismiss
                        if (followUpError != null && !followUpLoading) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(SeeyaColors.Danger.copy(alpha = 0.12f))
                                    .border(
                                        1.dp,
                                        SeeyaColors.Danger.copy(alpha = 0.55f),
                                        RoundedCornerShape(16.dp),
                                    )
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = followUpError,
                                    color = SeeyaColors.Danger,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    TextButton(onClick = { onRetryFollowUp(entry) }) {
                                        Icon(
                                            Icons.Outlined.Refresh,
                                            contentDescription = null,
                                            tint = SeeyaColors.Danger,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Retry", color = SeeyaColors.Danger, fontWeight = FontWeight.Bold)
                                    }
                                    TextButton(onClick = onDismissFollowUpError) {
                                        Text(
                                            "Dismiss",
                                            color = colors.onSurfaceVariant,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                }
                            }
                        }

                        // Question input + Send, with empty-input validation
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                OutlinedTextField(
                                    value = question,
                                    onValueChange = {
                                        question = it
                                        if (questionError != null) questionError = null
                                    },
                                    isError = questionError != null,
                                    supportingText = if (questionError != null) {
                                        { Text(questionError ?: "", color = SeeyaColors.Danger) }
                                    } else {
                                        null
                                    },
                                    placeholder = { Text("Ask a follow-up question...") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(15.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = colors.primary,
                                        unfocusedBorderColor = if (questionError != null) {
                                            SeeyaColors.Danger
                                        } else {
                                            colors.outline
                                        },
                                        errorBorderColor = SeeyaColors.Danger,
                                    ),
                                )
                                IconButton(
                                    enabled = !followUpLoading,
                                    onClick = {
                                        val clean = question.trim()
                                        if (clean.isEmpty()) {
                                            questionError = "Type a question first."
                                        } else {
                                            questionError = null
                                            question = ""
                                            onAskFollowUp(entry, clean)
                                        }
                                    },
                                    modifier = Modifier
                                        .size(50.dp)
                                        .clip(RoundedCornerShape(15.dp))
                                        .background(SeeyaColors.LuminousLime),
                                ) {
                                    if (followUpLoading) {
                                        CircularProgressIndicator(
                                            color = SeeyaColors.JetBlack,
                                            strokeWidth = 2.5.dp,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    } else {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Send,
                                            contentDescription = "Send question",
                                            tint = SeeyaColors.JetBlack,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Safety Disclaimer + Capture Another
            item {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        text = entry.result.safetyNote,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                    )
                    Button(
                        onClick = {
                            speaker.stop()
                            onCaptureAnother()
                        },
                        modifier = Modifier.fillMaxWidth().height(54.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SeeyaColors.LuminousLime,
                            contentColor = SeeyaColors.JetBlack,
                        ),
                    ) {
                        Icon(Icons.Outlined.CameraAlt, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Capture Another Photo", fontWeight = FontWeight.ExtraBold, fontSize = 15.5.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    content: @Composable () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(colors.surface)
            .border(1.dp, colors.outline, RoundedCornerShape(22.dp))
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
        }
        content()
    }
}
