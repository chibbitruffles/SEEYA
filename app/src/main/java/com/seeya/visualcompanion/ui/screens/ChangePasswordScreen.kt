package com.seeya.visualcompanion.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.seeya.visualcompanion.data.LocalCredentials
import com.seeya.visualcompanion.model.UserProfile
import com.seeya.visualcompanion.ui.theme.SeeyaColors

/**
 * Change (or set) the local account password.
 * Validates: current password (when one exists), minimum length, and matching confirmation.
 * The salted hash is persisted through the existing local storage layer.
 */
@Composable
fun ChangePasswordScreen(
    profile: UserProfile,
    onSave: (String) -> Unit,
    onCancel: () -> Unit,
) {
    val hasExistingPassword = profile.passwordHash.isNotBlank()

    var current by remember { mutableStateOf("") }
    var newPass by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var showCurrent by remember { mutableStateOf(false) }
    var showNew by remember { mutableStateOf(false) }
    var showConfirm by remember { mutableStateOf(false) }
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
                    contentDescription = "Cancel",
                    tint = colors.onBackground,
                )
            }
            Text(
                text = if (hasExistingPassword) "Change Password" else "Set Password",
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
            // Info card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SeeyaColors.Obsidian, RoundedCornerShape(20.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        Icons.Outlined.Lock,
                        contentDescription = null,
                        tint = SeeyaColors.LuminousLime,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = if (hasExistingPassword) "Protect your local SEEYA account" else "Add a password to your account",
                        color = SeeyaColors.LuminousLime,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Text(
                    text = "Your password is salted and stored only on this Android device. " +
                        "There is no server copy, so it cannot be recovered remotely.",
                    color = SeeyaColors.MutedDark,
                    style = MaterialTheme.typography.bodyMedium,
                )
            }

            if (hasExistingPassword) {
                OutlinedTextField(
                    value = current,
                    onValueChange = { current = it; error = null },
                    label = { Text("Current password") },
                    singleLine = true,
                    isError = error?.contains("current", ignoreCase = true) == true,
                    modifier = Modifier.fillMaxWidth(),
                    visualTransformation = if (showCurrent) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        IconButton(onClick = { showCurrent = !showCurrent }) {
                            Icon(
                                if (showCurrent) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                contentDescription = if (showCurrent) "Hide password" else "Show password",
                                tint = colors.onSurfaceVariant,
                            )
                        }
                    },
                    colors = fieldColors,
                )
            }

            OutlinedTextField(
                value = newPass,
                onValueChange = { newPass = it; error = null },
                label = { Text("New password") },
                supportingText = {
                    Text("At least ${LocalCredentials.minLength} characters")
                },
                singleLine = true,
                isError = error?.contains("least", ignoreCase = true) == true,
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = if (showNew) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                trailingIcon = {
                    IconButton(onClick = { showNew = !showNew }) {
                        Icon(
                            if (showNew) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                            contentDescription = if (showNew) "Hide password" else "Show password",
                            tint = colors.onSurfaceVariant,
                        )
                    }
                },
                colors = fieldColors,
            )

            OutlinedTextField(
                value = confirm,
                onValueChange = { confirm = it; error = null },
                label = { Text("Confirm new password") },
                singleLine = true,
                isError = error?.contains("match", ignoreCase = true) == true,
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = if (showConfirm) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                trailingIcon = {
                    IconButton(onClick = { showConfirm = !showConfirm }) {
                        Icon(
                            if (showConfirm) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                            contentDescription = if (showConfirm) "Hide password" else "Show password",
                            tint = colors.onSurfaceVariant,
                        )
                    }
                },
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
                    when {
                        hasExistingPassword && current.isEmpty() -> {
                            error = "Enter your current password."
                        }
                        hasExistingPassword && !LocalCredentials.verify(current, profile.passwordHash) -> {
                            error = "Your current password is incorrect."
                        }
                        newPass.isEmpty() -> {
                            error = "Enter a new password."
                        }
                        !LocalCredentials.isStrongEnough(newPass) -> {
                            error = "New password must be at least ${LocalCredentials.minLength} characters."
                        }
                        newPass == current && hasExistingPassword -> {
                            error = "Choose a password different from your current one."
                        }
                        newPass != confirm -> {
                            error = "New passwords do not match."
                        }
                        else -> {
                            onSave(LocalCredentials.hashPassword(newPass))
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
                Text(
                    text = if (hasExistingPassword) "Update Password" else "Set Password",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                )
            }
        }
    }
}
