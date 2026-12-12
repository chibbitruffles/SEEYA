package com.seeya.visualcompanion

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.seeya.visualcompanion.data.GeminiVisionClient
import com.seeya.visualcompanion.data.ImageProcessor
import com.seeya.visualcompanion.data.PreparedPhoto
import com.seeya.visualcompanion.data.SeeyaStorage
import com.seeya.visualcompanion.model.AppTab
import com.seeya.visualcompanion.model.Achievement
import com.seeya.visualcompanion.model.AssistMode
import com.seeya.visualcompanion.model.FollowUpMessage
import com.seeya.visualcompanion.model.ScanHistoryEntry
import com.seeya.visualcompanion.model.TapPoint
import com.seeya.visualcompanion.model.TargetLanguage
import com.seeya.visualcompanion.model.ThemeMode
import com.seeya.visualcompanion.model.UserPreferences
import com.seeya.visualcompanion.model.UserProfile
import com.seeya.visualcompanion.speech.SeeyaSpeaker
import com.seeya.visualcompanion.ui.screens.CameraScreen
import com.seeya.visualcompanion.ui.screens.ChangePasswordScreen
import com.seeya.visualcompanion.ui.screens.DetailScreen
import com.seeya.visualcompanion.ui.screens.EditProfileScreen
import com.seeya.visualcompanion.ui.screens.HistorySavedScreen
import com.seeya.visualcompanion.ui.screens.HomeScreen
import com.seeya.visualcompanion.ui.screens.MyDiscoveriesScreen
import com.seeya.visualcompanion.ui.screens.OnboardingScreen
import com.seeya.visualcompanion.ui.screens.ProfileSettingsScreen
import com.seeya.visualcompanion.ui.theme.SeeyaColors
import com.seeya.visualcompanion.ui.theme.SeeyaTheme
import kotlinx.coroutines.launch
import java.io.File

/** Nested screens reachable from the Profile tab (also opened directly from Home). */
private enum class ProfileSubScreen { NONE, EDIT, PASSWORD, DISCOVERIES }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SeeyaApp()
        }
    }
}

@Composable
private fun SeeyaApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val storage = remember { SeeyaStorage(context) }
    val speaker = remember { SeeyaSpeaker(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    DisposableEffect(Unit) {
        onDispose { speaker.shutdown() }
    }

    var profile by remember { mutableStateOf(storage.loadProfile()) }
    var prefs by remember { mutableStateOf(storage.loadPreferences()) }
    var history by remember { mutableStateOf(storage.loadHistory()) }
    var achievements by remember { mutableStateOf(storage.loadAchievements()) }
    var testingVoice by remember { mutableStateOf(false) }

    var activeTab by remember { mutableStateOf(AppTab.HOME) }
    var cameraMode by remember { mutableStateOf(AssistMode.DESCRIBE) }
    var activeEntryId by remember { mutableStateOf<String?>(null) }
    var startOnboardingOnAccount by remember { mutableStateOf(false) }
    var profileSubScreen by remember { mutableStateOf(ProfileSubScreen.NONE) }
    var photoSaving by remember { mutableStateOf(false) }

    var analyzing by remember { mutableStateOf(false) }
    var reanalyzing by remember { mutableStateOf(false) }
    var followUpLoading by remember { mutableStateOf(false) }
    var followUpError by remember { mutableStateOf<String?>(null) }
    var cameraError by remember { mutableStateOf<String?>(null) }

    fun notify(msg: String) {
        scope.launch { snackbarHostState.showSnackbar(msg) }
    }

    /**
     * Derives SEEYA Achievements from real activity (scans, follow-ups, favorites,
     * tap-to-inspects). Unlocked badges persist and are never re-locked.
     * Returns the badges unlocked by this call.
     */
    fun syncAchievements(announce: Boolean): List<Achievement> {
        val newlyUnlocked = Achievement.entries.filter { a ->
            !achievements.containsKey(a.id) && when (a) {
                Achievement.FIRST_SCAN -> history.isNotEmpty()
                Achievement.FIRST_FOLLOWUP -> history.any { h -> h.followUps.isNotEmpty() }
                Achievement.FIRST_SAVED -> history.any { it.bookmarked }
                Achievement.SCANS_5 -> history.size >= 5
                Achievement.SAVED_5 -> history.count { it.bookmarked } >= 5
                Achievement.FIRST_INSPECT -> history.any { it.tapPoint != null }
            }
        }
        if (newlyUnlocked.isNotEmpty()) {
            val now = System.currentTimeMillis()
            achievements = achievements + newlyUnlocked.associate { it.id to now }
            storage.saveAchievements(achievements)
            if (announce) {
                notify(
                    if (newlyUnlocked.size == 1) {
                        "Achievement unlocked: ${newlyUnlocked[0].title}"
                    } else {
                        "${newlyUnlocked.size} achievements unlocked"
                    }
                )
            }
        }
        return newlyUnlocked
    }

    fun updateProfile(next: UserProfile) {
        profile = next
        storage.saveProfile(next)
    }

    fun updatePrefs(next: UserPreferences) {
        prefs = next
        storage.savePreferences(next)
    }

    fun updateHistory(next: List<ScanHistoryEntry>) {
        history = next
        if (prefs.saveHistory) {
            storage.saveHistory(next)
        }
        // Badges are derived from actual activity after every history change.
        syncAchievements(announce = true)
    }

    fun handlePickProfilePhoto(uri: Uri) {
        scope.launch {
            photoSaving = true
            runCatching { ImageProcessor.saveProfileAvatar(context, uri) }
                .onSuccess { newPath ->
                    val oldPath = profile.photoPath
                    updateProfile(profile.copy(photoPath = newPath))
                    if (oldPath.isNotBlank() && oldPath != newPath) {
                        storage.deleteProfilePhoto(oldPath)
                    }
                    notify("Profile photo updated")
                }
                .onFailure { err ->
                    notify(err.message ?: "Could not save that photo. Please try another one.")
                }
            photoSaving = false
        }
    }

    fun handleRemoveProfilePhoto() {
        val oldPath = profile.photoPath
        updateProfile(profile.copy(photoPath = ""))
        if (oldPath.isNotBlank()) {
            storage.deleteProfilePhoto(oldPath)
        }
        notify("Profile photo removed")
    }

    /** Removes a discovery from My Discoveries (and its photo once nothing else references it). */
    fun handleDeleteDiscovery(id: String) {
        val target = history.firstOrNull { it.id == id }
        val remaining = history.filterNot { it.id == id }
        updateHistory(remaining)
        val path = target?.imagePath
        if (!path.isNullOrBlank() && remaining.none { it.imagePath == path }) {
            runCatching { File(path).delete() }
        }
        notify("Discovery deleted")
    }

    /** Speaks a short sample at the current speed/language; tapping again stops it. */
    fun handleTestVoice() {
        if (testingVoice) {
            speaker.stop()
            testingVoice = false
            return
        }
        speaker.speak(
            text = "Hi! I'm SEEYA. This is how I'll sound at your current speed and language settings.",
            language = prefs.preferredLanguage,
            rate = prefs.speechRate,
            onStart = { testingVoice = true },
            onDone = { testingVoice = false },
        )
    }

    /** Opens Android's text-to-speech settings so users can add or tune voices. */
    fun handleOpenTtsSettings() {
        val attempts = listOf(
            Intent("android.speech.tts.TTS_SETTINGS"),
            Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS),
        )
        for (intent in attempts) {
            if (runCatching { context.startActivity(intent) }.isSuccess) return
        }
        notify("Open Android Settings > Accessibility > Text-to-speech output to manage voices.")
    }

    /** Ends the local session and returns to the login/registration screen. */
    fun handleLogout() {
        speaker.stop()
        activeEntryId = null
        profile = storage.endSession()
        profileSubScreen = ProfileSubScreen.NONE
        cameraError = null
        activeTab = AppTab.HOME
        startOnboardingOnAccount = true
    }

    fun handlePhotoReady(photo: PreparedPhoto, mode: AssistMode, query: String) {
        scope.launch {
            analyzing = true
            cameraError = null
            runCatching {
                GeminiVisionClient.analyzeImage(
                    imageBase64 = photo.base64Jpeg,
                    mode = mode,
                    language = prefs.preferredLanguage,
                    simplifiedResponses = prefs.simplifiedResponses,
                    query = query,
                )
            }.onSuccess { result ->
                val entry = ScanHistoryEntry(
                    id = "scan_${System.currentTimeMillis()}",
                    createdAt = System.currentTimeMillis(),
                    mode = mode,
                    language = prefs.preferredLanguage,
                    imagePath = photo.savedPath,
                    query = query,
                    result = result,
                )
                updateHistory(listOf(entry) + history)
                activeEntryId = entry.id
                activeTab = AppTab.HOME

                if (prefs.autoSpeak && result.spokenScript.isNotBlank()) {
                    speaker.speak(result.spokenScript, prefs.preferredLanguage, prefs.speechRate)
                }
            }.onFailure { err ->
                cameraError = err.message ?: "Could not analyze this photo. Please try again."
            }
            analyzing = false
        }
    }

    fun handleTapInspect(entry: ScanHistoryEntry, tapPoint: TapPoint) {
        scope.launch {
            reanalyzing = true
            runCatching {
                val b64 = ImageProcessor.loadBase64FromSavedPath(entry.imagePath)
                GeminiVisionClient.analyzeImage(
                    imageBase64 = b64,
                    mode = AssistMode.IDENTIFY,
                    language = entry.language,
                    simplifiedResponses = prefs.simplifiedResponses,
                    tapPoint = tapPoint,
                )
            }.onSuccess { result ->
                val updated = history.map { h ->
                    if (h.id == entry.id) h.copy(result = result, tapPoint = tapPoint) else h
                }
                updateHistory(updated)
                if (prefs.autoSpeak && result.spokenScript.isNotBlank()) {
                    speaker.speak(result.spokenScript, entry.language, prefs.speechRate)
                }
            }.onFailure { err ->
                notify(err.message ?: "Tap-to-Inspect failed.")
            }
            reanalyzing = false
        }
    }

    fun handleRetranslate(entry: ScanHistoryEntry, target: TargetLanguage) {
        scope.launch {
            reanalyzing = true
            runCatching {
                val b64 = ImageProcessor.loadBase64FromSavedPath(entry.imagePath)
                GeminiVisionClient.analyzeImage(
                    imageBase64 = b64,
                    mode = entry.mode,
                    language = target,
                    simplifiedResponses = prefs.simplifiedResponses,
                    query = entry.query,
                    tapPoint = entry.tapPoint,
                )
            }.onSuccess { result ->
                val updated = history.map { h ->
                    if (h.id == entry.id) h.copy(language = target, result = result) else h
                }
                updateHistory(updated)
                notify("Translated to ${target.displayName}")
                if (prefs.autoSpeak && result.spokenScript.isNotBlank()) {
                    speaker.speak(result.spokenScript, target, prefs.speechRate)
                }
            }.onFailure { err ->
                notify(err.message ?: "Translation failed.")
            }
            reanalyzing = false
        }
    }

    fun requestFollowUpAnswer(entry: ScanHistoryEntry, question: String) {
        scope.launch {
            followUpLoading = true
            followUpError = null
            runCatching {
                val b64 = ImageProcessor.loadBase64FromSavedPath(entry.imagePath)
                GeminiVisionClient.askFollowUp(
                    imageBase64 = b64,
                    previousSummary = entry.result.summary,
                    history = entry.followUps,
                    question = question,
                    language = entry.language,
                )
            }.onSuccess { (answer, spoken) ->
                val aiMsg = FollowUpMessage(
                    id = "a_${System.currentTimeMillis()}",
                    role = "assistant",
                    text = answer,
                    timestamp = System.currentTimeMillis(),
                )
                val withReply = history.map { h ->
                    if (h.id == entry.id) h.copy(followUps = h.followUps + aiMsg) else h
                }
                updateHistory(withReply)
                followUpError = null
                if (prefs.autoSpeak && spoken.isNotBlank()) {
                    speaker.speak(spoken, entry.language, prefs.speechRate)
                }
            }.onFailure { err ->
                // Surfaced inline on the results screen (snackbar host is not attached there).
                followUpError = err.message
                    ?: "SEEYA couldn't answer that. Please check your connection and try again."
            }
            followUpLoading = false
        }
    }

    fun handleAskFollowUp(entry: ScanHistoryEntry, question: String) {
        val userMsg = FollowUpMessage(
            id = "u_${System.currentTimeMillis()}",
            role = "user",
            text = question,
            timestamp = System.currentTimeMillis(),
        )
        val withUser = history.map { h ->
            if (h.id == entry.id) h.copy(followUps = h.followUps + userMsg) else h
        }
        updateHistory(withUser)
        val updatedEntry = withUser.firstOrNull { it.id == entry.id } ?: entry
        requestFollowUpAnswer(updatedEntry, question)
    }

    /** Re-sends the last question after a failure without duplicating it in the transcript. */
    fun handleRetryFollowUp(entry: ScanHistoryEntry) {
        val lastQuestion = entry.followUps.lastOrNull { it.role == "user" }?.text ?: return
        requestFollowUpAnswer(entry, lastQuestion)
    }

    val activeEntry = history.firstOrNull { it.id == activeEntryId }

    // Retroactively unlock badges earned by activity saved before this feature existed.
    LaunchedEffect(Unit) { syncAchievements(announce = false) }

    // Proper Android Back Navigation
    BackHandler(
        enabled = profileSubScreen == ProfileSubScreen.NONE &&
            (activeEntry != null || activeTab != AppTab.HOME)
    ) {
        when {
            activeEntry != null -> {
                speaker.stop()
                activeEntryId = null
            }
            activeTab != AppTab.HOME -> {
                activeTab = AppTab.HOME
            }
        }
    }

    // Back navigation for full-screen sub-screens (Edit Profile / Change Password /
    // My Discoveries). Stacked: closing a discovery opened from the list returns to
    // the list first, then a second back press leaves the sub-screen.
    BackHandler(enabled = profileSubScreen != ProfileSubScreen.NONE) {
        if (activeEntry != null) {
            speaker.stop()
            activeEntryId = null
        } else {
            profileSubScreen = ProfileSubScreen.NONE
        }
    }

    val systemDark = isSystemInDarkTheme()
    SeeyaTheme(
        darkTheme = when (prefs.themeMode) {
            ThemeMode.LIGHT -> false
            ThemeMode.DARK -> true
            ThemeMode.SYSTEM -> systemDark
        },
        largeText = prefs.largeText,
        highContrast = prefs.highContrast,
    ) {
        when {
            !profile.hasOnboarded -> {
                OnboardingScreen(
                    startOnAccountStep = startOnboardingOnAccount,
                    savedProfile = profile,
                    onComplete = { completed ->
                        startOnboardingOnAccount = false
                        updateProfile(completed)
                    },
                )
            }

            activeEntry != null -> {
                DetailScreen(
                    entry = activeEntry,
                    prefs = prefs,
                    speaker = speaker,
                    reanalyzing = reanalyzing,
                    followUpLoading = followUpLoading,
                    onClose = { activeEntryId = null },
                    onCaptureAnother = {
                        activeEntryId = null
                        cameraError = null
                        profileSubScreen = ProfileSubScreen.NONE
                        activeTab = AppTab.CAMERA
                    },
                    onToggleBookmark = { id ->
                        updateHistory(history.map { if (it.id == id) it.copy(bookmarked = !it.bookmarked) else it })
                    },
                    onTapInspect = ::handleTapInspect,
                    onRetranslate = ::handleRetranslate,
                    onAskFollowUp = ::handleAskFollowUp,
                    onRetryFollowUp = ::handleRetryFollowUp,
                    onDismissFollowUpError = { followUpError = null },
                    followUpError = followUpError,
                    onNotify = ::notify,
                )
            }

            activeTab == AppTab.CAMERA -> {
                CameraScreen(
                    activeMode = cameraMode,
                    language = prefs.preferredLanguage,
                    analyzing = analyzing,
                    error = cameraError,
                    onChangeMode = { cameraMode = it },
                    onChangeLanguage = { updatePrefs(prefs.copy(preferredLanguage = it)) },
                    onClearError = { cameraError = null },
                    onPhotoReady = ::handlePhotoReady,
                    onClose = { activeTab = AppTab.HOME },
                )
            }

            // Profile sub-screens (Edit Profile / Change Password)
            profileSubScreen != ProfileSubScreen.NONE -> {
                when (profileSubScreen) {
                    ProfileSubScreen.EDIT -> EditProfileScreen(
                        profile = profile,
                        photoSaving = photoSaving,
                        onSave = { next ->
                            updateProfile(next)
                            profileSubScreen = ProfileSubScreen.NONE
                            notify("Profile saved")
                        },
                        onCancel = { profileSubScreen = ProfileSubScreen.NONE },
                    )

                    ProfileSubScreen.PASSWORD -> ChangePasswordScreen(
                        profile = profile,
                        onSave = { newHash ->
                            val isFirstSet = profile.passwordHash.isBlank()
                            updateProfile(profile.copy(passwordHash = newHash))
                            profileSubScreen = ProfileSubScreen.NONE
                            notify(if (isFirstSet) "Password set" else "Password updated")
                        },
                        onCancel = { profileSubScreen = ProfileSubScreen.NONE },
                    )

                    ProfileSubScreen.DISCOVERIES -> MyDiscoveriesScreen(
                        entries = history,
                        onBack = { profileSubScreen = ProfileSubScreen.NONE },
                        onOpenEntry = { activeEntryId = it.id },
                        onToggleFavorite = { id ->
                            updateHistory(history.map { if (it.id == id) it.copy(bookmarked = !it.bookmarked) else it })
                        },
                        onDelete = ::handleDeleteDiscovery,
                        onLaunchCamera = {
                            profileSubScreen = ProfileSubScreen.NONE
                            cameraError = null
                            activeTab = AppTab.CAMERA
                        },
                    )

                    ProfileSubScreen.NONE -> Unit
                }
            }

            else -> {
                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    bottomBar = {
                        SeeyaBottomBar(
                            activeTab = activeTab,
                            onSelectTab = { next ->
                                if (next == AppTab.CAMERA) cameraError = null
                                activeTab = next
                            },
                        )
                    },
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .padding(bottom = innerPadding.calculateBottomPadding()),
                    ) {
                        when (activeTab) {
                            AppTab.HOME -> HomeScreen(
                                profile = profile,
                                prefs = prefs,
                                history = history,
                                onLaunchCamera = { mode ->
                                    cameraMode = mode
                                    cameraError = null
                                    activeTab = AppTab.CAMERA
                                },
                                onOpenEntry = { activeEntryId = it.id },
                                onOpenTab = { activeTab = it },
                                onOpenDiscoveries = { profileSubScreen = ProfileSubScreen.DISCOVERIES },
                            )

                            AppTab.HISTORY -> HistorySavedScreen(
                                savedOnly = false,
                                entries = history,
                                onOpenEntry = { activeEntryId = it.id },
                                onToggleBookmark = { id ->
                                    updateHistory(history.map { if (it.id == id) it.copy(bookmarked = !it.bookmarked) else it })
                                },
                                onDeleteEntry = { id ->
                                    updateHistory(history.filterNot { it.id == id })
                                },
                                onLaunchCamera = { activeTab = AppTab.CAMERA },
                            )

                            AppTab.SAVED -> HistorySavedScreen(
                                savedOnly = true,
                                entries = history,
                                onOpenEntry = { activeEntryId = it.id },
                                onToggleBookmark = { id ->
                                    updateHistory(history.map { if (it.id == id) it.copy(bookmarked = !it.bookmarked) else it })
                                },
                                onDeleteEntry = { id ->
                                    updateHistory(history.filterNot { it.id == id })
                                },
                                onLaunchCamera = { activeTab = AppTab.CAMERA },
                            )

                            AppTab.PROFILE -> ProfileSettingsScreen(
                                profile = profile,
                                prefs = prefs,
                                totalSessions = history.size,
                                savedCount = history.count { it.bookmarked },
                                photoSaving = photoSaving,
                                achievements = achievements,
                                testingVoice = testingVoice,
                                onUpdatePrefs = ::updatePrefs,
                                onTestVoice = ::handleTestVoice,
                                onOpenTtsSettings = ::handleOpenTtsSettings,
                                onOpenDiscoveries = { profileSubScreen = ProfileSubScreen.DISCOVERIES },
                                onClearHistory = {
                                    history = emptyList()
                                    storage.clearHistory()
                                    notify("History cleared")
                                },
                                onOpenLoginRegistration = {
                                    startOnboardingOnAccount = true
                                    updateProfile(profile.copy(hasOnboarded = false))
                                },
                                onReplayOnboarding = {
                                    startOnboardingOnAccount = false
                                    updateProfile(profile.copy(hasOnboarded = false))
                                },
                                onEditProfile = { profileSubScreen = ProfileSubScreen.EDIT },
                                onChangePassword = { profileSubScreen = ProfileSubScreen.PASSWORD },
                                onLogout = ::handleLogout,
                                onPickPhoto = ::handlePickProfilePhoto,
                                onRemovePhoto = ::handleRemoveProfilePhoto,
                            )

                            AppTab.CAMERA -> Unit
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SeeyaBottomBar(
    activeTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.surface)
            .border(width = 1.dp, color = colors.outline, shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            .navigationBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround,
        ) {
            NavItem(
                label = "Home",
                icon = Icons.Outlined.Home,
                selectedIcon = Icons.Filled.Home,
                selected = activeTab == AppTab.HOME,
                modifier = Modifier.weight(1f),
                onClick = { onSelectTab(AppTab.HOME) },
            )
            NavItem(
                label = "History",
                icon = Icons.Outlined.History,
                selectedIcon = Icons.Filled.History,
                selected = activeTab == AppTab.HISTORY,
                modifier = Modifier.weight(1f),
                onClick = { onSelectTab(AppTab.HISTORY) },
            )

            // Raised Luminous-Lime Primary Camera Action
            Box(
                modifier = Modifier
                    .offset(y = (-14).dp)
                    .size(62.dp)
                    .shadow(8.dp, CircleShape)
                    .clip(CircleShape)
                    .background(SeeyaColors.LuminousLime)
                    .border(4.dp, SeeyaColors.Obsidian, CircleShape)
                    .clickable { onSelectTab(AppTab.CAMERA) },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.CameraAlt,
                    contentDescription = "Open AI Camera",
                    tint = SeeyaColors.JetBlack,
                    modifier = Modifier.size(28.dp),
                )
            }

            NavItem(
                label = "Saved",
                icon = Icons.Outlined.BookmarkBorder,
                selectedIcon = Icons.Filled.Bookmark,
                selected = activeTab == AppTab.SAVED,
                modifier = Modifier.weight(1f),
                onClick = { onSelectTab(AppTab.SAVED) },
            )
            NavItem(
                label = "Profile",
                icon = Icons.Outlined.Person,
                selectedIcon = Icons.Filled.Person,
                selected = activeTab == AppTab.PROFILE,
                modifier = Modifier.weight(1f),
                onClick = { onSelectTab(AppTab.PROFILE) },
            )
        }
    }
}

@Composable
private fun NavItem(
    label: String,
    icon: ImageVector,
    selectedIcon: ImageVector,
    selected: Boolean,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val tint = if (selected) colors.primary else colors.onSurfaceVariant
    Column(
        modifier = modifier
            .height(52.dp)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = if (selected) selectedIcon else icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(22.dp),
        )
        Text(
            text = label,
            color = tint,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
        )
    }
}
