package com.seeya.visualcompanion.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.SettingsBrightness
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.seeya.visualcompanion.model.Achievement
import com.seeya.visualcompanion.model.TargetLanguage
import com.seeya.visualcompanion.model.ThemeMode
import com.seeya.visualcompanion.model.UserPreferences
import com.seeya.visualcompanion.model.UserProfile
import com.seeya.visualcompanion.ui.components.SeeyaAvatar
import com.seeya.visualcompanion.ui.components.iconVector
import com.seeya.visualcompanion.ui.theme.SeeyaColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileSettingsScreen(
    profile: UserProfile,
    prefs: UserPreferences,
    totalSessions: Int,
    savedCount: Int,
    photoSaving: Boolean,
    achievements: Map<String, Long>,
    testingVoice: Boolean,
    onUpdatePrefs: (UserPreferences) -> Unit,
    onTestVoice: () -> Unit,
    onOpenTtsSettings: () -> Unit,
    onOpenDiscoveries: () -> Unit,
    onClearHistory: () -> Unit,
    onOpenLoginRegistration: () -> Unit,
    onReplayOnboarding: () -> Unit,
    onEditProfile: () -> Unit,
    onChangePassword: () -> Unit,
    onLogout: () -> Unit,
    onPickPhoto: (Uri) -> Unit,
    onRemovePhoto: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    var photoMenuOpen by remember { mutableStateOf(false) }
    var confirmLogoutOpen by remember { mutableStateOf(false) }
    var confirmClearOpen by remember { mutableStateOf(false) }
    var selectedAchievement by remember { mutableStateOf<Achievement?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onPickPhoto(uri)
    }

    val speechRateLabel = remember(prefs.speechRate) {
        val rounded = (prefs.speechRate * 100).roundToInt() / 100f
        if (rounded % 1f == 0f) "${rounded.toInt()}×" else "${rounded}×"
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            Text(
                text = "Profile & Settings",
                style = MaterialTheme.typography.headlineMedium,
                color = colors.onBackground,
            )
        }

        // Obsidian Profile Hero
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(SeeyaColors.Obsidian)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    // Profile photo with camera badge to change/remove it
                    Box {
                        SeeyaAvatar(
                            name = profile.name,
                            photoPath = profile.photoPath,
                            size = 56.dp,
                        )

                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(23.dp)
                                .clip(CircleShape)
                                .background(SeeyaColors.Obsidian)
                                .border(1.5.dp, SeeyaColors.LuminousLime, CircleShape)
                                .clickable { photoMenuOpen = true },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.PhotoCamera,
                                contentDescription = "Change profile photo",
                                tint = SeeyaColors.LuminousLime,
                                modifier = Modifier.size(12.dp),
                            )
                        }

                        if (photoSaving) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.55f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    color = SeeyaColors.LuminousLime,
                                    strokeWidth = 2.5.dp,
                                )
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile.name,
                            color = Color.White,
                            style = MaterialTheme.typography.titleLarge,
                        )
                        Text(
                            text = when {
                                profile.username.isNotBlank() -> "@${profile.username}"
                                profile.email.isNotBlank() -> profile.email
                                profile.isGuest -> "Guest Mode · Local Storage"
                                else -> "Local SEEYA Account"
                            },
                            color = SeeyaColors.MutedDark,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        if (profile.bio.isNotBlank()) {
                            Text(
                                text = profile.bio,
                                color = SeeyaColors.MutedDark,
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 2,
                            )
                        }
                    }

                    IconButton(
                        onClick = onEditProfile,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(SeeyaColors.LuminousLime),
                    ) {
                        Icon(Icons.Outlined.Edit, contentDescription = "Edit profile", tint = SeeyaColors.JetBlack)
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(SeeyaColors.ObsidianElevated)
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MetricCol(totalSessions.toString(), "Sessions", Modifier.weight(1f))
                    Box(Modifier.width(1.dp).height(26.dp).background(SeeyaColors.BorderDark))
                    MetricCol(savedCount.toString(), "Saved", Modifier.weight(1f))
                    Box(Modifier.width(1.dp).height(26.dp).background(SeeyaColors.BorderDark))
                    MetricCol(prefs.preferredLanguage.displayName.take(3).uppercase(), "Language", Modifier.weight(1f))
                }
            }
        }

        // SEEYA Achievements — badges unlocked from real activity
        item {
            SettingsGroupTitle("SEEYA ACHIEVEMENTS")
            SettingsSurface {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Badges", style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
                    Text(
                        text = "${Achievement.entries.count { achievements.containsKey(it.id) }} of " +
                            "${Achievement.entries.size} unlocked",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Achievement.entries.chunked(3).forEachIndexed { index, row ->
                    if (index > 0) Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        row.forEach { achievement ->
                            AchievementBadge(
                                achievement = achievement,
                                unlockedAt = achievements[achievement.id],
                                onClick = { selectedAchievement = achievement },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        repeat(3 - row.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Appearance — Light / Dark / System default
        item {
            SettingsGroupTitle("APPEARANCE")
            SettingsSurface {
                Text("App Theme", style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ThemeMode.entries.forEach { mode ->
                        val active = prefs.themeMode == mode
                        val icon = when (mode) {
                            ThemeMode.LIGHT -> Icons.Outlined.LightMode
                            ThemeMode.DARK -> Icons.Outlined.DarkMode
                            ThemeMode.SYSTEM -> Icons.Outlined.SettingsBrightness
                        }
                        val label = when (mode) {
                            ThemeMode.LIGHT -> "Light"
                            ThemeMode.DARK -> "Dark"
                            ThemeMode.SYSTEM -> "System"
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (active) SeeyaColors.Obsidian else colors.surfaceVariant)
                                .border(
                                    1.dp,
                                    if (active) SeeyaColors.LuminousLime else colors.outline,
                                    RoundedCornerShape(14.dp),
                                )
                                .clickable { onUpdatePrefs(prefs.copy(themeMode = mode)) }
                                .padding(vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (active) SeeyaColors.LuminousLime else colors.onSurfaceVariant,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = label,
                                color = if (active) SeeyaColors.LuminousLime else colors.onSurface,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = when (prefs.themeMode) {
                        ThemeMode.LIGHT -> "Bright light theme everywhere in SEEYA."
                        ThemeMode.DARK -> "Obsidian night theme with luminous lime accents."
                        ThemeMode.SYSTEM -> "Follows your phone's light or dark setting automatically."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
            }
        }

        // Voice & Language
        item {
            SettingsGroupTitle("VOICE & LANGUAGE")
            SettingsSurface {
                Text("Spoken & Output Language", style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    TargetLanguage.entries.forEach { lang ->
                        val active = prefs.preferredLanguage == lang
                        Box(
                            modifier = Modifier
                                .height(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (active) SeeyaColors.Obsidian else colors.surfaceVariant)
                                .border(
                                    1.dp,
                                    if (active) SeeyaColors.LuminousLime else colors.outline,
                                    RoundedCornerShape(12.dp),
                                )
                                .clickable { onUpdatePrefs(prefs.copy(preferredLanguage = lang)) }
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

                HorizontalDivider(modifier = Modifier.padding(vertical = 14.dp), color = colors.outline)

                Text("Speech Speed", style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "How fast SEEYA speaks answers aloud",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(colors.surfaceVariant)
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = speechRateLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.onSurface,
                        )
                    }
                }
                Slider(
                    value = prefs.speechRate,
                    onValueChange = { value ->
                        val rounded = (value * 100).roundToInt() / 100f
                        onUpdatePrefs(prefs.copy(speechRate = rounded))
                    },
                    valueRange = 0.6f..1.5f,
                    steps = 17,
                    colors = SliderDefaults.colors(
                        thumbColor = SeeyaColors.Obsidian,
                        activeTrackColor = SeeyaColors.LuminousLime,
                        inactiveTrackColor = colors.surfaceVariant,
                    ),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text("Slower", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                    Text("Faster", style = MaterialTheme.typography.labelSmall, color = colors.onSurfaceVariant)
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 14.dp), color = colors.outline)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    VoiceActionButton(
                        label = if (testingVoice) "Stop" else "Test Voice",
                        icon = if (testingVoice) Icons.Outlined.Stop else Icons.AutoMirrored.Outlined.VolumeUp,
                        active = testingVoice,
                        modifier = Modifier.weight(1f),
                        onClick = onTestVoice,
                    )
                    VoiceActionButton(
                        label = "Android Voices",
                        icon = Icons.Outlined.RecordVoiceOver,
                        active = false,
                        modifier = Modifier.weight(1f),
                        onClick = onOpenTtsSettings,
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Install or tune more speech languages in your phone's text-to-speech settings.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 14.dp), color = colors.outline)

                ToggleRow(
                    title = "Automatic Read-Aloud",
                    subtitle = "Speak AI summaries automatically after capture",
                    checked = prefs.autoSpeak,
                    onCheckedChange = { onUpdatePrefs(prefs.copy(autoSpeak = it)) },
                )
            }
        }

        // Accessibility
        item {
            SettingsGroupTitle("ACCESSIBILITY & DISPLAY")
            SettingsSurface {
                ToggleRow(
                    title = "Simplified Explanations",
                    subtitle = "Short, everyday wording without technical jargon",
                    checked = prefs.simplifiedResponses,
                    onCheckedChange = { onUpdatePrefs(prefs.copy(simplifiedResponses = it)) },
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = colors.outline)
                ToggleRow(
                    title = "Larger Text",
                    subtitle = "Increase reading size across screens and cards",
                    checked = prefs.largeText,
                    onCheckedChange = { onUpdatePrefs(prefs.copy(largeText = it)) },
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = colors.outline)
                ToggleRow(
                    title = "High Contrast Borders",
                    subtitle = "Stronger outlines and text contrast",
                    checked = prefs.highContrast,
                    onCheckedChange = { onUpdatePrefs(prefs.copy(highContrast = it)) },
                )
            }
        }

        // Account, Privacy & Data
        item {
            SettingsGroupTitle("ACCOUNT & PRIVACY")
            SettingsSurface {
                ToggleRow(
                    title = "Save Visual History Locally",
                    subtitle = "Keep scans stored privately on this Android device",
                    checked = prefs.saveHistory,
                    onCheckedChange = { onUpdatePrefs(prefs.copy(saveHistory = it)) },
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = colors.outline)

                ActionLine(
                    icon = Icons.Outlined.Edit,
                    label = "Edit Profile",
                    tint = colors.onSurface,
                    onClick = onEditProfile,
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = colors.outline)

                ActionLine(
                    icon = Icons.Outlined.Lock,
                    label = if (profile.passwordHash.isBlank()) "Set Password" else "Change Password",
                    tint = colors.onSurface,
                    onClick = onChangePassword,
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = colors.outline)

                ActionLine(
                    icon = Icons.Outlined.Explore,
                    label = "My Discoveries",
                    tint = colors.onSurface,
                    onClick = onOpenDiscoveries,
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = colors.outline)

                ActionLine(
                    icon = Icons.AutoMirrored.Outlined.Logout,
                    label = "Log Out",
                    tint = SeeyaColors.Danger,
                    onClick = { confirmLogoutOpen = true },
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = colors.outline)

                ActionLine(
                    icon = Icons.Outlined.Person,
                    label = if (profile.isGuest) "Sign In / Create Account" else "Switch Account",
                    tint = colors.onSurface,
                    onClick = onOpenLoginRegistration,
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = colors.outline)

                ActionLine(
                    icon = Icons.Outlined.Refresh,
                    label = "Replay Welcome & Onboarding",
                    tint = colors.onSurface,
                    onClick = onReplayOnboarding,
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = colors.outline)

                ActionLine(
                    icon = Icons.Outlined.DeleteOutline,
                    label = "Clear All Saved History",
                    tint = SeeyaColors.Danger,
                    onClick = { confirmClearOpen = true },
                )
            }
        }

        // About SEEYA
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(colors.surfaceVariant)
                    .border(1.dp, colors.outline, RoundedCornerShape(20.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text("About SEEYA · v1.0.0", style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
                Text(
                    text = "SEEYA is an AI visual companion designed to make signs, labels, objects, and everyday surroundings easier to understand. It is not a medical tool or certified mobility aid—always double-check critical instructions and hazards independently.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
            }
        }
    }

    if (photoMenuOpen) {
        AlertDialog(
            onDismissRequest = { photoMenuOpen = false },
            title = { Text("Profile photo") },
            text = {
                Column {
                    Text(
                        text = if (photoSaving) {
                            "Saving your photo…"
                        } else if (profile.photoPath.isNotBlank()) {
                            "Choose a new photo from your gallery, or remove the current one."
                        } else {
                            "Choose a photo from your gallery to use as your profile picture."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        photoMenuOpen = false
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    enabled = !photoSaving,
                ) {
                    Text(
                        text = if (profile.photoPath.isBlank()) "Choose from Gallery" else "Change Photo",
                        fontWeight = FontWeight.Bold,
                        color = SeeyaColors.LuminousLime,
                    )
                }
            },
            dismissButton = {
                Row {
                    if (profile.photoPath.isNotBlank()) {
                        TextButton(
                            onClick = {
                                photoMenuOpen = false
                                onRemovePhoto()
                            },
                            enabled = !photoSaving,
                        ) {
                            Text("Remove", color = SeeyaColors.Danger, fontWeight = FontWeight.Bold)
                        }
                    }
                    TextButton(onClick = { photoMenuOpen = false }) { Text("Cancel") }
                }
            },
        )
    }

    if (confirmLogoutOpen) {
        AlertDialog(
            onDismissRequest = { confirmLogoutOpen = false },
            title = { Text("Log out of SEEYA?") },
            text = {
                Text(
                    "You'll be returned to the sign-in screen. Your saved scans, preferences, " +
                        "and local profile stay safely on this device so you can sign back in."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmLogoutOpen = false
                        onLogout()
                    }
                ) {
                    Text("Log Out", color = SeeyaColors.Danger, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmLogoutOpen = false }) { Text("Cancel") }
            },
        )
    }

    if (confirmClearOpen) {
        AlertDialog(
            onDismissRequest = { confirmClearOpen = false },
            title = { Text("Clear all scan history?") },
            text = { Text("This deletes all saved photos, history, and bookmarks stored on your phone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onClearHistory()
                        confirmClearOpen = false
                    }
                ) {
                    Text("Clear History", color = SeeyaColors.Danger, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmClearOpen = false }) { Text("Cancel") }
            },
        )
    }

    // Achievement detail: how to earn it and when it was unlocked
    selectedAchievement?.let { achievement ->
        val unlockedAt = achievements[achievement.id]
        AlertDialog(
            onDismissRequest = { selectedAchievement = null },
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(
                                if (unlockedAt != null) {
                                    achievement.accent.copy(alpha = 0.20f)
                                } else {
                                    colors.surfaceVariant
                                }
                            )
                            .border(
                                1.dp,
                                if (unlockedAt != null) achievement.accent else colors.outline,
                                CircleShape,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = achievement.iconVector(),
                            contentDescription = null,
                            tint = if (unlockedAt != null) {
                                achievement.accent
                            } else {
                                colors.onSurfaceVariant
                            },
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Text(achievement.title)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = achievement.description,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Text(
                        text = if (unlockedAt != null) {
                            "Unlocked ${SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(unlockedAt))}"
                        } else {
                            "Locked — keep exploring with SEEYA to unlock this badge."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedAchievement = null }) {
                    Text("Close", fontWeight = FontWeight.Bold, color = colors.primary)
                }
            },
        )
    }
}

@Composable
private fun MetricCol(value: String, label: String, modifier: Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = SeeyaColors.LuminousLime, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
        Text(label, color = SeeyaColors.MutedDark, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun SettingsGroupTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 4.dp, bottom = 8.dp),
    )
}

@Composable
private fun SettingsSurface(content: @Composable () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(colors.surface)
            .border(1.dp, colors.outline, RoundedCornerShape(22.dp))
            .padding(16.dp),
    ) {
        content()
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = colors.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = SeeyaColors.Obsidian,
                checkedTrackColor = SeeyaColors.LuminousLime,
            ),
        )
    }
}

@Composable
private fun ActionLine(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(icon, contentDescription = null, tint = tint)
        Text(label, style = MaterialTheme.typography.titleMedium, color = tint)
    }
}

/** Circular SEEYA achievement badge with attractive locked / unlocked states. */
@Composable
private fun AchievementBadge(
    achievement: Achievement,
    unlockedAt: Long?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val unlocked = unlockedAt != null
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(
                    if (unlocked) achievement.accent.copy(alpha = 0.20f) else colors.surfaceVariant
                )
                .border(1.5.dp, if (unlocked) achievement.accent else colors.outline, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = achievement.iconVector(),
                contentDescription = if (unlocked) {
                    "${achievement.title} unlocked"
                } else {
                    "${achievement.title} locked"
                },
                tint = if (unlocked) {
                    achievement.accent
                } else {
                    colors.onSurfaceVariant.copy(alpha = 0.55f)
                },
                modifier = Modifier.size(24.dp),
            )
        }
        Text(
            text = achievement.title,
            style = MaterialTheme.typography.labelSmall,
            color = if (unlocked) colors.onSurface else colors.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Rounded action button used for Test Voice / Android Voices. */
@Composable
private fun VoiceActionButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    active: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .height(46.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (active) SeeyaColors.LuminousLime else colors.surfaceVariant)
            .border(
                1.dp,
                if (active) SeeyaColors.LuminousLime else colors.outline,
                RoundedCornerShape(14.dp),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (active) SeeyaColors.JetBlack else colors.onSurface,
            modifier = Modifier.size(17.dp),
        )
        Spacer(modifier = Modifier.width(7.dp))
        Text(
            text = label,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            color = if (active) SeeyaColors.JetBlack else colors.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
