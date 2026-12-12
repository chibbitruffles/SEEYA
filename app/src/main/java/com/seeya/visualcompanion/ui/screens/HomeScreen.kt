package com.seeya.visualcompanion.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.seeya.visualcompanion.model.AppTab
import com.seeya.visualcompanion.model.AssistMode
import com.seeya.visualcompanion.model.ScanHistoryEntry
import com.seeya.visualcompanion.model.UserPreferences
import com.seeya.visualcompanion.model.UserProfile
import com.seeya.visualcompanion.ui.components.LocalFileImage
import com.seeya.visualcompanion.ui.components.SeeyaAvatar
import com.seeya.visualcompanion.ui.components.SeeyaLogoMark
import com.seeya.visualcompanion.ui.components.iconVector
import com.seeya.visualcompanion.ui.theme.SeeyaColors
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private fun greetingForTime(): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when {
        hour < 12 -> "Good morning"
        hour < 18 -> "Good afternoon"
        else -> "Good evening"
    }
}

@Composable
fun HomeScreen(
    profile: UserProfile,
    prefs: UserPreferences,
    history: List<ScanHistoryEntry>,
    onLaunchCamera: (AssistMode) -> Unit,
    onOpenEntry: (ScanHistoryEntry) -> Unit,
    onOpenTab: (AppTab) -> Unit,
    onOpenDiscoveries: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val saved = history.filter { it.bookmarked }
    val recent = history.take(4)
    val timeFmt = SimpleDateFormat("h:mm a", Locale.getDefault())

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        // Personalized Greeting + Avatar
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${greetingForTime()}, ${profile.name}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "What would you like to see?",
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.onBackground,
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                SeeyaAvatar(
                    name = profile.name,
                    photoPath = profile.photoPath,
                    size = 48.dp,
                    fallbackBackground = SeeyaColors.Obsidian,
                    fallbackTextColor = SeeyaColors.LuminousLime,
                    borderColor = SeeyaColors.LuminousLime,
                    modifier = Modifier.clickable { onOpenTab(AppTab.PROFILE) },
                )
            }
        }

        // Signature Obsidian Camera CTA Hero Card
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(SeeyaColors.Obsidian)
                    .border(1.dp, SeeyaColors.BorderDark, RoundedCornerShape(28.dp))
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SeeyaLogoMark(24.dp)
                        Text(
                            text = "SEEYA VISION",
                            color = SeeyaColors.SoftLime,
                            style = MaterialTheme.typography.labelSmall,
                            letterSpacing = 1.4.sp,
                        )
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF1A2417))
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Language,
                            contentDescription = null,
                            tint = SeeyaColors.LuminousLime,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = prefs.preferredLanguage.displayName,
                            color = Color(0xFFE5EFE0),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }

                Text(
                    text = "Point your camera at anything around you.",
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge,
                    fontSize = 23.sp,
                )
                Text(
                    text = "Instant scene descriptions, small-print reading, object explanations, and spoken guidance.",
                    color = SeeyaColors.MutedDark,
                    style = MaterialTheme.typography.bodyMedium,
                )

                Button(
                    onClick = { onLaunchCamera(AssistMode.DESCRIBE) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SeeyaColors.LuminousLime,
                        contentColor = SeeyaColors.JetBlack,
                    ),
                ) {
                    Icon(Icons.Outlined.CameraAlt, contentDescription = null)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Open AI Camera", fontWeight = FontWeight.ExtraBold, fontSize = 15.5.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }
        }

        // My Discoveries entry point
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(colors.surface)
                    .border(1.dp, colors.outline, RoundedCornerShape(20.dp))
                    .clickable { onOpenDiscoveries() }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(SeeyaColors.LuminousLime.copy(alpha = 0.20f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Explore,
                        contentDescription = null,
                        tint = colors.onSurface,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "My Discoveries",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onSurface,
                    )
                    Text(
                        text = if (history.isEmpty()) {
                            "Save your first analysis to start a collection"
                        } else {
                            "${history.size} saved · ${history.count { it.bookmarked }} starred · open, favorite, delete"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Icon(
                    imageVector = Icons.Outlined.ChevronRight,
                    contentDescription = null,
                    tint = colors.onSurfaceVariant,
                )
            }
        }

        // Quick Actions (2x2 Grid + 2 Specialty Lenses)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Quick Actions",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.onBackground,
                    )
                    Text(
                        text = "Tap to launch camera",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuickModeCard(AssistMode.DESCRIBE, Modifier.weight(1f), onLaunchCamera)
                    QuickModeCard(AssistMode.READ, Modifier.weight(1f), onLaunchCamera)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    QuickModeCard(AssistMode.IDENTIFY, Modifier.weight(1f), onLaunchCamera)
                    QuickModeCard(AssistMode.FIND, Modifier.weight(1f), onLaunchCamera)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    CompactModeTile(AssistMode.COLORS, "Swatches & hex", Modifier.weight(1f), onLaunchCamera)
                    CompactModeTile(AssistMode.STEPS, "Easy instructions", Modifier.weight(1f), onLaunchCamera)
                }
            }
        }

        // Recent Discoveries Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Recent Discoveries",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.onBackground,
                )
                if (history.isNotEmpty()) {
                    TextButton(onClick = { onOpenTab(AppTab.HISTORY) }) {
                        Text("See all (${history.size})", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (recent.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(colors.surface)
                        .border(1.dp, colors.outline, RoundedCornerShape(22.dp))
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = colors.onSurfaceVariant,
                        modifier = Modifier.size(28.dp),
                    )
                    Text(
                        text = "No discoveries yet",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onSurface,
                    )
                    Text(
                        text = "Try pointing SEEYA at a product label, a menu, or an object on your desk to hear it explained.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                    )
                }
            }
        } else {
            items(recent, key = { it.id }) { entry ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(colors.surface)
                        .border(1.dp, colors.outline, RoundedCornerShape(20.dp))
                        .clickable { onOpenEntry(entry) }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    LocalFileImage(
                        path = entry.imagePath,
                        contentDescription = entry.result.title,
                        modifier = Modifier
                            .size(60.dp)
                            .clip(RoundedCornerShape(14.dp)),
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = entry.mode.shortLabel.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.primary,
                            )
                            Text(
                                text = timeFmt.format(Date(entry.createdAt)),
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.onSurfaceVariant,
                            )
                        }
                        Text(
                            text = entry.result.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = entry.result.summary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Icon(
                        imageVector = Icons.Outlined.ChevronRight,
                        contentDescription = null,
                        tint = colors.onSurfaceVariant,
                    )
                }
            }
        }

        // Saved Preview Row
        if (saved.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Saved Bookmarks",
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.onBackground,
                        )
                        TextButton(onClick = { onOpenTab(AppTab.SAVED) }) {
                            Text("View (${saved.size})", fontWeight = FontWeight.Bold)
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(saved.take(6), key = { it.id }) { item ->
                            Column(
                                modifier = Modifier
                                    .width(148.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(colors.surface)
                                    .border(1.dp, colors.outline, RoundedCornerShape(18.dp))
                                    .clickable { onOpenEntry(item) }
                                    .padding(bottom = 10.dp),
                            ) {
                                LocalFileImage(
                                    path = item.imagePath,
                                    contentDescription = item.result.title,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(92.dp),
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = item.result.title,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 10.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Contextual Tip
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(colors.surfaceVariant)
                    .border(1.dp, colors.outline, RoundedCornerShape(18.dp))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Lightbulb,
                    contentDescription = null,
                    tint = colors.primary,
                )
                Text(
                    text = "Tip: After taking a photo, tap directly on any item inside the picture to inspect that exact spot.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun QuickModeCard(
    mode: AssistMode,
    modifier: Modifier,
    onSelect: (AssistMode) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(colors.surface)
            .border(1.dp, colors.outline, RoundedCornerShape(22.dp))
            .clickable { onSelect(mode) }
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(mode.accent.copy(alpha = 0.22f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = mode.iconVector(),
                contentDescription = mode.label,
                tint = colors.onSurface,
                modifier = Modifier.size(23.dp),
            )
        }
        Text(
            text = mode.shortLabel,
            style = MaterialTheme.typography.titleMedium,
            color = colors.onSurface,
        )
        Text(
            text = mode.description,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun CompactModeTile(
    mode: AssistMode,
    subtitle: String,
    modifier: Modifier,
    onSelect: (AssistMode) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .height(60.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(colors.surface)
            .border(1.dp, colors.outline, RoundedCornerShape(18.dp))
            .clickable { onSelect(mode) }
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(mode.accent.copy(alpha = 0.22f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = mode.iconVector(),
                contentDescription = mode.label,
                tint = colors.onSurface,
                modifier = Modifier.size(18.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = mode.shortLabel,
                style = MaterialTheme.typography.labelLarge,
                color = colors.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
