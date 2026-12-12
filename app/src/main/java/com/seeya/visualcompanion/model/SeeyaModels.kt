package com.seeya.visualcompanion.model

import androidx.compose.ui.graphics.Color
import com.seeya.visualcompanion.ui.theme.SeeyaColors
import java.util.Locale

enum class AssistMode(
    val id: String,
    val label: String,
    val shortLabel: String,
    val description: String,
    val accent: Color,
) {
    DESCRIBE(
        id = "describe",
        label = "Describe Scene",
        shortLabel = "Describe",
        description = "Understand what is in front of you in clear, plain language",
        accent = SeeyaColors.LuminousLime,
    ),
    READ(
        id = "read",
        label = "Read Text",
        shortLabel = "Read",
        description = "Read signs, labels, menus, and small print aloud",
        accent = SeeyaColors.SkyBlue,
    ),
    IDENTIFY(
        id = "identify",
        label = "Identify Object",
        shortLabel = "Identify",
        description = "Explain what an unfamiliar object is and how it is used",
        accent = SeeyaColors.Violet,
    ),
    FIND(
        id = "find",
        label = "Find Item",
        shortLabel = "Find",
        description = "Locate an item in view with directional guidance",
        accent = SeeyaColors.WarmOrange,
    ),
    COLORS(
        id = "colors",
        label = "Colors & Visuals",
        shortLabel = "Colors",
        description = "Identify colors, hex codes, patterns, and differences",
        accent = SeeyaColors.Rose,
    ),
    STEPS(
        id = "steps",
        label = "Simplify Steps",
        shortLabel = "Steps",
        description = "Turn instructions or packaging into simple numbered steps",
        accent = SeeyaColors.Emerald,
    );

    companion object {
        fun fromId(id: String): AssistMode = entries.firstOrNull { it.id == id } ?: DESCRIBE
    }
}

enum class TargetLanguage(val displayName: String, val locale: Locale) {
    ENGLISH("English", Locale.US),
    SPANISH("Spanish", Locale("es", "ES")),
    FRENCH("French", Locale.FRANCE),
    JAPANESE("Japanese", Locale.JAPAN),
    KOREAN("Korean", Locale.KOREA),
    TAGALOG("Tagalog", Locale("fil", "PH"));

    companion object {
        fun fromName(name: String): TargetLanguage =
            entries.firstOrNull { it.displayName.equals(name, ignoreCase = true) } ?: ENGLISH
    }
}

/** Tri-state appearance preference: explicit light, explicit dark, or follow the system. */
enum class ThemeMode(val displayName: String) {
    LIGHT("Light"),
    DARK("Dark"),
    SYSTEM("System");

    companion object {
        fun fromId(id: String): ThemeMode =
            entries.firstOrNull { it.name.equals(id, ignoreCase = true) } ?: SYSTEM
    }
}

/** SEEYA Achievements: badges derived from real app activity and persisted once unlocked. */
enum class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val accent: Color,
) {
    FIRST_SCAN(
        id = "first_scan",
        title = "First Discovery",
        description = "Analyzed your very first photo with SEEYA.",
        accent = SeeyaColors.LuminousLime,
    ),
    FIRST_FOLLOWUP(
        id = "first_followup",
        title = "Curious Mind",
        description = "Asked SEEYA a follow-up question about one of your photos.",
        accent = SeeyaColors.SkyBlue,
    ),
    FIRST_SAVED(
        id = "first_saved",
        title = "Treasure Keeper",
        description = "Starred a discovery to keep it in your collection.",
        accent = SeeyaColors.WarmOrange,
    ),
    SCANS_5(
        id = "scans_5",
        title = "Seasoned Explorer",
        description = "Completed 5 photo discoveries with SEEYA.",
        accent = SeeyaColors.Violet,
    ),
    SAVED_5(
        id = "saved_5",
        title = "Curator",
        description = "Kept 5 starred discoveries in your collection.",
        accent = SeeyaColors.Rose,
    ),
    FIRST_INSPECT(
        id = "first_inspect",
        title = "Sharp Eye",
        description = "Used tap-to-inspect to examine an exact spot in a photo.",
        accent = SeeyaColors.Emerald,
    );

    companion object {
        fun fromId(id: String): Achievement? = entries.firstOrNull { it.id == id }
    }
}

enum class AppTab {
    HOME,
    HISTORY,
    CAMERA,
    SAVED,
    PROFILE,
}

data class TapPoint(
    val x: Int, // 0..1000 normalized from left
    val y: Int, // 0..1000 normalized from top
)

data class DetectedItem(
    val label: String,
    val location: String,
    val purpose: String,
    val box2d: List<Int> = emptyList(), // [ymin, xmin, ymax, xmax] 0..1000
)

data class ColorSwatch(
    val name: String,
    val hex: String,
    val where: String,
)

data class AnalysisResult(
    val title: String,
    val summary: String,
    val spokenScript: String,
    val details: List<String> = emptyList(),
    val extractedText: String = "",
    val items: List<DetectedItem> = emptyList(),
    val colors: List<ColorSwatch> = emptyList(),
    val steps: List<String> = emptyList(),
    val suggestedQuestions: List<String> = emptyList(),
    val safetyNote: String = "SEEYA is an AI visual helper and can make mistakes. Always verify critical text or hazards independently.",
)

data class FollowUpMessage(
    val id: String,
    val role: String, // "user" or "assistant"
    val text: String,
    val timestamp: Long,
)

data class ScanHistoryEntry(
    val id: String,
    val createdAt: Long,
    val mode: AssistMode,
    val language: TargetLanguage,
    val imagePath: String,
    val query: String = "",
    val tapPoint: TapPoint? = null,
    val result: AnalysisResult,
    val followUps: List<FollowUpMessage> = emptyList(),
    val bookmarked: Boolean = false,
)

data class UserProfile(
    val name: String = "Explorer",
    val username: String = "",
    val email: String = "",
    val phone: String = "",
    val bio: String = "",
    /** Absolute path of the locally stored profile photo ("" when none). */
    val photoPath: String = "",
    /** Salted local password hash ("v1:salt:hash"), empty when no password is set. */
    val passwordHash: String = "",
    val isGuest: Boolean = true,
    val hasOnboarded: Boolean = false,
) {
    /** A local account exists when the user finished signup or protected it with a password. */
    val hasLocalAccount: Boolean
        get() = !isGuest || passwordHash.isNotBlank()
}

data class UserPreferences(
    val preferredLanguage: TargetLanguage = TargetLanguage.ENGLISH,
    val speechRate: Float = 1.0f,
    val autoSpeak: Boolean = true,
    val simplifiedResponses: Boolean = true,
    /** Tri-state theme: Light / Dark / System default (replaces the legacy `darkMode` toggle). */
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val highContrast: Boolean = false,
    val largeText: Boolean = false,
    val saveHistory: Boolean = true,
)
