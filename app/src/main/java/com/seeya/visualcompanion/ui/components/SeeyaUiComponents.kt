package com.seeya.visualcompanion.ui.components

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FormatListNumbered
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.seeya.visualcompanion.model.Achievement
import com.seeya.visualcompanion.model.AssistMode
import com.seeya.visualcompanion.ui.theme.SeeyaColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

fun AssistMode.iconVector(): ImageVector = when (this) {
    AssistMode.DESCRIBE -> Icons.Outlined.Visibility
    AssistMode.READ -> Icons.Outlined.Description
    AssistMode.IDENTIFY -> Icons.Outlined.Inventory2
    AssistMode.FIND -> Icons.Outlined.MyLocation
    AssistMode.COLORS -> Icons.Outlined.Palette
    AssistMode.STEPS -> Icons.Outlined.FormatListNumbered
}

fun Achievement.iconVector(): ImageVector = when (this) {
    Achievement.FIRST_SCAN -> Icons.Outlined.CameraAlt
    Achievement.FIRST_FOLLOWUP -> Icons.Outlined.Quiz
    Achievement.FIRST_SAVED -> Icons.Filled.Star
    Achievement.SCANS_5 -> Icons.Outlined.AutoAwesome
    Achievement.SAVED_5 -> Icons.Filled.Bookmark
    Achievement.FIRST_INSPECT -> Icons.Outlined.MyLocation
}

@Composable
fun SeeyaLogoMark(size: Dp = 32.dp) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(SeeyaColors.Obsidian)
            .border(width = (size.value * 0.11f).dp, color = SeeyaColors.LuminousLime, shape = CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(size * 0.34f)
                .clip(CircleShape)
                .background(SeeyaColors.SoftLime),
        )
    }
}

@Composable
fun LocalFileImage(
    path: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val bitmapState = produceState<ImageBitmap?>(initialValue = null, key1 = path) {
        value = withContext(Dispatchers.IO) {
            val file = File(path)
            if (file.exists()) {
                BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap()
            } else {
                null
            }
        }
    }

    val img = bitmapState.value
    if (img != null) {
        Image(
            bitmap = img,
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale,
        )
    } else {
        Box(
            modifier = modifier.background(Color(0xFF1A2218)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.AutoAwesome,
                contentDescription = null,
                tint = SeeyaColors.LuminousLime.copy(alpha = 0.7f),
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

fun parseHexColor(hex: String, fallback: Color = SeeyaColors.LuminousLime): Color {
    return runCatching {
        val cleaned = hex.trim().removePrefix("#")
        val parsed = when (cleaned.length) {
            6 -> android.graphics.Color.parseColor("#$cleaned")
            8 -> android.graphics.Color.parseColor("#$cleaned")
            else -> return fallback
        }
        Color(parsed)
    }.getOrDefault(fallback)
}

/**
 * Circular profile avatar: shows the locally stored profile photo when available and
 * falls back to the first letter of the name (SEEYA's original style) otherwise.
 */
@Composable
fun SeeyaAvatar(
    name: String,
    photoPath: String,
    size: Dp,
    modifier: Modifier = Modifier,
    fallbackBackground: Color = SeeyaColors.LuminousLime,
    fallbackTextColor: Color = SeeyaColors.JetBlack,
    borderColor: Color? = null,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(fallbackBackground),
        contentAlignment = Alignment.Center,
    ) {
        if (photoPath.isNotBlank() && File(photoPath).exists()) {
            LocalFileImage(
                path = photoPath,
                contentDescription = "Profile photo",
                modifier = Modifier.size(size).clip(CircleShape),
                contentScale = ContentScale.Crop,
            )
        } else {
            Text(
                text = name.firstOrNull()?.uppercase() ?: "S",
                color = fallbackTextColor,
                fontWeight = FontWeight.ExtraBold,
                fontSize = (size.value * 0.40f).sp,
            )
        }

        if (borderColor != null) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .border((size.value * 0.045f).dp, borderColor, CircleShape),
            )
        }
    }
}
