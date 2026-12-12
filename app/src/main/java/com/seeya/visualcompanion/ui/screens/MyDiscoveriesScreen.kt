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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.seeya.visualcompanion.model.ScanHistoryEntry
import com.seeya.visualcompanion.ui.components.LocalFileImage
import com.seeya.visualcompanion.ui.theme.SeeyaColors
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private fun isToday(ts: Long): Boolean {
    val target = Calendar.getInstance().apply { timeInMillis = ts }
    val today = Calendar.getInstance()
    return target.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
        target.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR)
}

private fun stampFor(ts: Long): String {
    val fmt = if (isToday(ts)) {
        SimpleDateFormat("h:mm a", Locale.getDefault())
    } else {
        SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
    }
    return fmt.format(Date(ts))
}

/**
 * My Discoveries: the collection of locally saved analysis results.
 * Supports opening, starring (favorite), and deleting entries — all persisted
 * through the existing history storage (no duplicate image files are created).
 */
@Composable
fun MyDiscoveriesScreen(
    entries: List<ScanHistoryEntry>,
    onBack: () -> Unit,
    onOpenEntry: (ScanHistoryEntry) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onDelete: (String) -> Unit,
    onLaunchCamera: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    var favoritesOnly by remember { mutableStateOf(false) }
    var pendingDelete by remember { mutableStateOf<ScanHistoryEntry?>(null) }

    val favorites = remember(entries) { entries.filter { it.bookmarked } }
    val shown = if (favoritesOnly) favorites else entries

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        // Header with back navigation
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(44.dp)) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = colors.onBackground,
                )
            }
            Column {
                Text(
                    text = "My Discoveries",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.onBackground,
                )
                Text(
                    text = "${entries.size} saved · ${favorites.size} starred",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
            }
        }

        // All / Starred filter
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            DiscoveriesChip("All (${entries.size})", selected = !favoritesOnly) { favoritesOnly = false }
            DiscoveriesChip("Starred (${favorites.size})", selected = favoritesOnly) { favoritesOnly = true }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 40.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (shown.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(colors.surface)
                            .border(1.dp, colors.outline, RoundedCornerShape(24.dp))
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(SeeyaColors.Obsidian),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (favoritesOnly) {
                                    Icons.Outlined.StarBorder
                                } else {
                                    Icons.Outlined.Explore
                                },
                                contentDescription = null,
                                tint = SeeyaColors.LuminousLime,
                                modifier = Modifier.size(32.dp),
                            )
                        }
                        Text(
                            text = if (favoritesOnly) {
                                "No starred discoveries yet"
                            } else {
                                "No discoveries yet"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.onSurface,
                        )
                        Text(
                            text = if (favoritesOnly) {
                                "Tap the star on any discovery to keep your favorites in one place."
                            } else {
                                "Point SEEYA's camera at a label, sign, or object — every analysis is saved here automatically."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        if (favoritesOnly && entries.isNotEmpty()) {
                            TextButton(onClick = { favoritesOnly = false }) {
                                Text(
                                    "Show all discoveries",
                                    fontWeight = FontWeight.Bold,
                                    color = colors.primary,
                                )
                            }
                        } else {
                            Button(
                                onClick = onLaunchCamera,
                                modifier = Modifier.height(48.dp),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SeeyaColors.LuminousLime,
                                    contentColor = SeeyaColors.JetBlack,
                                ),
                            ) {
                                Icon(Icons.Outlined.CameraAlt, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Open Camera", fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }
            } else {
                items(shown, key = { it.id }) { entry ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(colors.surface)
                            .border(1.dp, colors.outline, RoundedCornerShape(20.dp))
                            .clickable { onOpenEntry(entry) }
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        LocalFileImage(
                            path = entry.imagePath,
                            contentDescription = entry.result.title,
                            modifier = Modifier
                                .width(76.dp)
                                .height(94.dp)
                                .clip(RoundedCornerShape(14.dp)),
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = "${entry.mode.shortLabel.uppercase()} · ${entry.language.displayName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.primary,
                                )
                                Text(
                                    text = stampFor(entry.createdAt),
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
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                Row(
                                    modifier = Modifier
                                        .clickable { onToggleFavorite(entry.id) }
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = if (entry.bookmarked) {
                                            Icons.Filled.Star
                                        } else {
                                            Icons.Outlined.StarBorder
                                        },
                                        contentDescription = if (entry.bookmarked) {
                                            "Remove from favorites"
                                        } else {
                                            "Add to favorites"
                                        },
                                        tint = if (entry.bookmarked) {
                                            SeeyaColors.WarmOrange
                                        } else {
                                            colors.onSurfaceVariant
                                        },
                                        modifier = Modifier.size(17.dp),
                                    )
                                    Text(
                                        text = if (entry.bookmarked) "Starred" else "Star",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (entry.bookmarked) {
                                            SeeyaColors.WarmOrange
                                        } else {
                                            colors.onSurfaceVariant
                                        },
                                    )
                                }

                                Row(
                                    modifier = Modifier
                                        .clickable { pendingDelete = entry }
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.DeleteOutline,
                                        contentDescription = null,
                                        tint = SeeyaColors.Danger,
                                        modifier = Modifier.size(17.dp),
                                    )
                                    Text(
                                        text = "Delete",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SeeyaColors.Danger,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    pendingDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete discovery?") },
            text = { Text("Remove \"${item.result.title}\" and its photo from this device?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDelete(item.id)
                        pendingDelete = null
                    }
                ) {
                    Text("Delete", color = SeeyaColors.Danger, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun DiscoveriesChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .height(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) SeeyaColors.Obsidian else colors.surface)
            .border(
                1.dp,
                if (selected) SeeyaColors.LuminousLime else colors.outline,
                RoundedCornerShape(12.dp),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = if (selected) SeeyaColors.LuminousLime else colors.onSurface,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
        )
    }
}
