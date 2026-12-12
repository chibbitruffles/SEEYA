package com.seeya.visualcompanion.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.seeya.visualcompanion.data.LocalCredentials
import com.seeya.visualcompanion.model.UserProfile
import com.seeya.visualcompanion.ui.components.SeeyaLogoMark
import com.seeya.visualcompanion.ui.theme.SeeyaColors

private data class SlideInfo(
    val eyebrow: String,
    val title: String,
    val body: String,
    val icon: ImageVector,
    val accent: Color,
)

private val SLIDES = listOf(
    SlideInfo(
        eyebrow = "POINT & UNDERSTAND",
        title = "See the world in plain language",
        body = "Point your camera at signs, medicine labels, unfamiliar objects, or surroundings. SEEYA explains what is in front of you clearly.",
        icon = Icons.Outlined.CameraAlt,
        accent = SeeyaColors.LuminousLime,
    ),
    SlideInfo(
        eyebrow = "HANDS-FREE SPEECH",
        title = "Listen in 6 languages, anytime",
        body = "Hear natural spoken explanations at your speed, tap directly on any part of a photo to inspect it, and ask follow-up questions.",
        icon = Icons.Outlined.VolumeUp,
        accent = SeeyaColors.SkyBlue,
    ),
    SlideInfo(
        eyebrow = "PRIVATE & HONEST",
        title = "Built for clarity & everyday confidence",
        body = "Your history and bookmarks save locally on your phone. SEEYA is an AI visual helper—not a certified mobility aid—so always double-check hazards.",
        icon = Icons.Outlined.Shield,
        accent = SeeyaColors.Emerald,
    ),
)

@Composable
fun OnboardingScreen(
    startOnAccountStep: Boolean = false,
    savedProfile: UserProfile = UserProfile(),
    onComplete: (UserProfile) -> Unit,
) {
    val hasSavedAccount = savedProfile.hasLocalAccount
    var slideIndex by remember { mutableIntStateOf(0) }
    var showAccountForm by remember { mutableStateOf(startOnAccountStep) }
    var isLoginTab by remember { mutableStateOf(startOnAccountStep && hasSavedAccount) }
    var name by remember { mutableStateOf(if (hasSavedAccount) savedProfile.name else "") }
    var email by remember { mutableStateOf(if (hasSavedAccount) savedProfile.email else "") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SeeyaColors.Obsidian)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        // Brand Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SeeyaLogoMark(34.dp)
                Text(
                    text = "SEEYA",
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp,
                    letterSpacing = 1.4.sp,
                )
            }

            if (!showAccountForm) {
                TextButton(
                    onClick = { showAccountForm = true },
                    modifier = Modifier.height(48.dp),
                ) {
                    Text("Skip", color = SeeyaColors.MutedDark, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        if (showAccountForm) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 20.dp),
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = if (isLoginTab) "Welcome back" else "Create your SEEYA profile",
                    color = Color.White,
                    style = MaterialTheme.typography.headlineMedium,
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Your profile, preferences, and discoveries stay saved locally on your Android device across restarts.",
                    color = SeeyaColors.MutedDark,
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(modifier = Modifier.height(22.dp))

                // Toggle Sign Up / Sign In
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(SeeyaColors.ObsidianElevated)
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Button(
                        onClick = { isLoginTab = false; errorMsg = ""; password = "" },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (!isLoginTab) SeeyaColors.LuminousLime else Color.Transparent,
                            contentColor = if (!isLoginTab) SeeyaColors.JetBlack else Color.White,
                        ),
                    ) {
                        Text("Create Account", fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { isLoginTab = true; errorMsg = ""; password = "" },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isLoginTab) SeeyaColors.LuminousLime else Color.Transparent,
                            contentColor = if (isLoginTab) SeeyaColors.JetBlack else Color.White,
                        ),
                    ) {
                        Text("Sign In", fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(SeeyaColors.ObsidianElevated)
                        .border(1.dp, SeeyaColors.BorderDark, RoundedCornerShape(24.dp))
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it; errorMsg = "" },
                        label = { Text(if (isLoginTab) "Your Name" else "First Name") },
                        placeholder = { Text("e.g. Lyza") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = SeeyaColors.LuminousLime,
                            unfocusedBorderColor = SeeyaColors.BorderDark,
                            focusedLabelColor = SeeyaColors.LuminousLime,
                            unfocusedLabelColor = SeeyaColors.MutedDark,
                        ),
                    )

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it; errorMsg = "" },
                        label = { Text("Email (optional)") },
                        placeholder = { Text("you@example.com") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = SeeyaColors.LuminousLime,
                            unfocusedBorderColor = SeeyaColors.BorderDark,
                            focusedLabelColor = SeeyaColors.LuminousLime,
                            unfocusedLabelColor = SeeyaColors.MutedDark,
                        ),
                    )

                    // Local password verification when this device has a saved password
                    if (isLoginTab && savedProfile.passwordHash.isNotBlank()) {
                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it; errorMsg = "" },
                            label = { Text("Password") },
                            placeholder = { Text("Your account password") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            visualTransformation = if (showPassword) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            trailingIcon = {
                                IconButton(onClick = { showPassword = !showPassword }) {
                                    Icon(
                                        imageVector = if (showPassword) {
                                            Icons.Outlined.VisibilityOff
                                        } else {
                                            Icons.Outlined.Visibility
                                        },
                                        contentDescription = if (showPassword) "Hide password" else "Show password",
                                        tint = SeeyaColors.MutedDark,
                                    )
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = SeeyaColors.LuminousLime,
                                unfocusedBorderColor = SeeyaColors.BorderDark,
                                focusedLabelColor = SeeyaColors.LuminousLime,
                                unfocusedLabelColor = SeeyaColors.MutedDark,
                                cursorColor = SeeyaColors.LuminousLime,
                            ),
                        )
                    }

                    if (errorMsg.isNotEmpty()) {
                        Text(
                            text = errorMsg,
                            color = Color(0xFFFCA5A5),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }

                    Button(
                        onClick = {
                            val cleanName = name.trim()
                            val cleanEmail = email.trim()
                            if (cleanName.isEmpty()) {
                                errorMsg = "Please enter your name, or tap Continue as Guest."
                                return@Button
                            }
                            if (cleanEmail.isNotEmpty() && !cleanEmail.contains("@")) {
                                errorMsg = "Please enter a valid email address or leave it blank."
                                return@Button
                            }
                            if (isLoginTab && hasSavedAccount) {
                                if (savedProfile.passwordHash.isNotBlank() &&
                                    !LocalCredentials.verify(password, savedProfile.passwordHash)
                                ) {
                                    errorMsg = "Incorrect password. Try again, or create a new account."
                                    return@Button
                                }
                                // Restore the saved local account (photo, details, password intact).
                                onComplete(
                                    savedProfile.copy(
                                        name = cleanName,
                                        email = cleanEmail,
                                        hasOnboarded = true,
                                    )
                                )
                                return@Button
                            }
                            onComplete(
                                UserProfile(
                                    name = cleanName,
                                    email = cleanEmail,
                                    isGuest = false,
                                    hasOnboarded = true,
                                )
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SeeyaColors.LuminousLime,
                            contentColor = SeeyaColors.JetBlack,
                        ),
                    ) {
                        Text(
                            text = if (isLoginTab) "Sign In to SEEYA" else "Start Using SEEYA",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                    }

                    TextButton(
                        onClick = {
                            onComplete(
                                UserProfile(
                                    name = "Explorer",
                                    email = "",
                                    isGuest = true,
                                    hasOnboarded = true,
                                )
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                    ) {
                        Text(
                            text = "Continue as Guest",
                            color = SeeyaColors.LuminousLime,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        } else {
            val current = SLIDES[slideIndex]
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(216.dp)
                        .clip(RoundedCornerShape(32.dp))
                        .background(SeeyaColors.ObsidianElevated)
                        .border(1.5.dp, current.accent.copy(alpha = 0.45f), RoundedCornerShape(32.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(92.dp)
                                .clip(RoundedCornerShape(26.dp))
                                .background(current.accent.copy(alpha = 0.16f))
                                .border(1.5.dp, current.accent, RoundedCornerShape(26.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = current.icon,
                                contentDescription = null,
                                tint = current.accent,
                                modifier = Modifier.size(46.dp),
                            )
                        }
                        Text(
                            text = current.eyebrow,
                            color = current.accent,
                            style = MaterialTheme.typography.labelSmall,
                            letterSpacing = 1.4.sp,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(30.dp))
                Text(
                    text = current.title,
                    color = Color.White,
                    style = MaterialTheme.typography.headlineMedium,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = current.body,
                    color = SeeyaColors.MutedDark,
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                )
            }

            // Footer indicator + Next CTA
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SLIDES.forEachIndexed { idx, _ ->
                        Box(
                            modifier = Modifier
                                .height(8.dp)
                                .width(if (idx == slideIndex) 28.dp else 8.dp)
                                .clip(CircleShape)
                                .background(
                                    if (idx == slideIndex) SeeyaColors.LuminousLime else Color(0xFF333F30)
                                )
                        )
                    }
                }

                Button(
                    onClick = {
                        if (slideIndex < SLIDES.lastIndex) {
                            slideIndex++
                        } else {
                            showAccountForm = true
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SeeyaColors.LuminousLime,
                        contentColor = SeeyaColors.JetBlack,
                    ),
                ) {
                    Text(
                        text = if (slideIndex == SLIDES.lastIndex) "Get Started" else "Next",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                }
            }
        }
    }
}
