package com.seeya.visualcompanion.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.seeya.visualcompanion.model.UserProfile
import com.seeya.visualcompanion.ui.components.SeeyaAvatar
import com.seeya.visualcompanion.ui.theme.SeeyaColors

private fun isValidEmail(value: String): Boolean =
    value.isBlank() || (value.contains("@") && value.trim().length > 3 && !value.trim().endsWith("@"))

private fun isValidPhone(value: String): Boolean =
    value.isBlank() || value.trim().filterNot { it.isWhitespace() }
        .let { it.all { c -> c.isDigit() || c in "+()-" } && it.count { it.isDigit() } >= 7 }

/**
 * Full-screen Edit Profile form (name, username, email, phone, bio) with Save / Cancel.
 * Saves through the existing local persistence layer via [onSave].
 */
@Composable
fun EditProfileScreen(
    profile: UserProfile,
    photoSaving: Boolean,
    onSave: (UserProfile) -> Unit,
    onCancel: () -> Unit,
) {
    var name by remember { mutableStateOf(profile.name) }
    var username by remember { mutableStateOf(profile.username) }
    var email by remember { mutableStateOf(profile.email) }
    var phone by remember { mutableStateOf(profile.phone) }
    var bio by remember { mutableStateOf(profile.bio) }
    var error by remember { mutableStateOf<String?>(null) }

    val colors = MaterialTheme.colorScheme
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = colors.onSurface,
        unfocusedTextColor = colors.onSurface,
        focusedBorderColor = SeeyaColors.LuminousLime,
        unfocusedBorderColor = colors.outline,
        focusedLabelColor = SeeyaColors.LuminousLime,
        unfocusedLabelColor = colors.onSurfaceVariant,
        cursorColor = SeeyaColors.LuminousLime,
        errorBorderColor = SeeyaColors.Danger,
        errorTextColor = colors.onSurface,
        errorLabelColor = SeeyaColors.Danger,
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            IconButton(onClick = onCancel, modifier = Modifier.size(44.dp)) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Cancel editing",
                    tint = colors.onBackground,
                )
            }
            Text(
                text = "Edit Profile",
                style = MaterialTheme.typography.titleLarge,
                color = colors.onBackground,
                fontWeight = FontWeight.ExtraBold,
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Current photo preview
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                SeeyaAvatar(
                    name = profile.name,
                    photoPath = profile.photoPath,
                    size = 64.dp,
                )
                Column {
                    Text(
                        text = if (photoSaving) "Saving photo…" else "Profile photo",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onSurface,
                    )
                    Text(
                        text = "Tap the camera badge on the Profile screen to change or remove it.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                    )
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it; error = null },
                label = { Text("Full name") },
                placeholder = { Text("e.g. Lyza Santos") },
                singleLine = true,
                isError = name.isBlank(),
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                colors = fieldColors,
            )

            OutlinedTextField(
                value = username,
                onValueChange = { username = it; error = null },
                label = { Text("Username") },
                placeholder = { Text("e.g. lyza.santos") },
                singleLine = true,
                leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null, tint = colors.onSurfaceVariant) },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.None),
                colors = fieldColors,
            )

            OutlinedTextField(
                value = email,
                onValueChange = { email = it; error = null },
                label = { Text("Email address") },
                placeholder = { Text("you@example.com") },
                singleLine = true,
                isError = email.isNotBlank() && !isValidEmail(email),
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                colors = fieldColors,
            )

            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it; error = null },
                label = { Text("Phone number") },
                placeholder = { Text("+63 917 123 4567") },
                singleLine = true,
                isError = phone.isNotBlank() && !isValidPhone(phone),
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                colors = fieldColors,
            )

            OutlinedTextField(
                value = bio,
                onValueChange = { bio = it; error = null },
                label = { Text("Bio") },
                placeholder = { Text("A short line about you, e.g. \"Coffee lover, weekend hiker.\"" ) },
                minLines = 3,
                maxLines = 5,
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                colors = fieldColors,
            )

            if (error != null) {
                Text(
                    text = error ?: "",
                    color = SeeyaColors.Danger,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
        }

        // Save / Cancel actions
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier.weight(1f).height(52.dp),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, colors.outline),
            ) {
                Text("Cancel", fontWeight = FontWeight.Bold, color = colors.onSurface)
            }
            Button(
                onClick = {
                    val cleanName = name.trim()
                    val cleanUsername = username.trim().removePrefix("@")
                    val cleanEmail = email.trim()
                    val cleanPhone = phone.trim()
                    val cleanBio = bio.trim()

                    when {
                        cleanName.isEmpty() -> {
                            error = "Please enter your full name."
                        }
                        cleanUsername.any { it.isWhitespace() } -> {
                            error = "Username cannot contain spaces."
                        }
                        !isValidEmail(cleanEmail) -> {
                            error = "Please enter a valid email address, or leave it blank."
                        }
                        !isValidPhone(cleanPhone) -> {
                            error = "Please enter a valid phone number, or leave it blank."
                        }
                        cleanBio.length > 300 -> {
                            error = "Bio must be 300 characters or fewer."
                        }
                        else -> {
                            onSave(
                                profile.copy(
                                    name = cleanName,
                                    username = cleanUsername,
                                    email = cleanEmail,
                                    phone = cleanPhone,
                                    bio = cleanBio,
                                    // Saving an account profile marks it as a local account.
                                    isGuest = false,
                                )
                            )
                            return@Button
                        }
                    }
                },
                modifier = Modifier.weight(1f).height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SeeyaColors.LuminousLime,
                    contentColor = SeeyaColors.JetBlack,
                ),
            ) {
                Text("Save Changes", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
            }
        }
    }
}
