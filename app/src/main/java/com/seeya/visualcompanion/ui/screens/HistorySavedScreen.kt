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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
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
import com.seeya.visualcompanion.model.AssistMode
import com.seeya.visualcompanion.model.ScanHistoryEntry
import com.seeya.visualcompanion.ui.components.LocalFileImage
import com.seeya.visualcompanion.ui.theme.SeeyaColors
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private fun dateBucket(ts: Long): String {
    val target = Calendar.getInstance().apply { timeInMillis = ts }
    val today = Calendar.getInstance()
    val yesterday = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }

    fun sameDay(a: Calendar, b: Calendar) =
        a.get(Calendar.YEAR) == b.get(Calendar.YEAR) &&
            a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)

    return when {
        sameDay(target, today) -> "Today"
        sameDay(target, yesterday) -> "Yesterday"
        else -> SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(Date(ts))
    }
}

@Composable
fun HistorySavedScreen(
    savedOnly: Boolean,
    entries: List<ScanHistoryEntry>,
    onOpenEntry: (ScanHistoryEntry) -> Unit,
    onToggleBookmark: (String) -> Unit,
    onDeleteEntry: (String) -> Unit,
    onLaunchCamera: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    var search by remember { mutableStateOf("") }
    var selectedMode by remember { mutableStateOf<AssistMode?>(null) }
    var pendingDelete by remember { mutableStateOf<ScanHistoryEntry?>(null) }
    val timeFmt = remember { SimpleDateFormat("h:mm a", Locale.getDefault()) }

    val filtered = remember(entries, savedOnly, selectedMode, search) {
        val q = search.trim().lowercase()
        entries.filter { e ->
            if (savedOnly && !e.bookmarked) return@filter false
            if (selectedMode != null && e.mode != selectedMode) return@filter false
            if (q.isEmpty()) return@filter true
            e.result.title.lowercase().contains(q) ||
                e.result.summary.lowercase().contains(q) ||
                e.result.extractedText.lowercase().contains(q)
        }
    }

    val grouped = remember(filtered) {
        filtered.groupBy { dateBucket(it.createdAt) }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = if (savedOnly) "Saved Discoveries" else "Visual History",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.onBackground,
                )
                Text(
                    text = if (savedOnly) {
                        "Your bookmarked signs, objects, and guides stored on this device."
                    } else {
                        "Revisit past captures, text readings, and Ask SEEYA conversations."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                )
            }
        }

        // Search input
        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text(if (savedOnly) "Search saved items..." else "Search history...") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                trailingIcon = {
                    if (search.isNotEmpty()) {
                        IconButton(onClick = { search = "" }) {
                            Icon(Icons.Outlined.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = colors.surface,
                    unfocusedContainerColor = colors.surface,
                    focusedBorderColor = colors.primary,
                    unfocusedBorderColor = colors.outline,
                ),
            )
        }

        // Mode Filter Row
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChipBox("All", selectedMode == null) { selectedMode = null }
                }
                items(AssistMode.entries) { m ->
                    FilterChipBox(m.shortLabel, selectedMode == m) { selectedMode = m }
                }
            }
        }

        if (grouped.isEmpty()) {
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
                            imageVector = if (savedOnly) Icons.Outlined.BookmarkBorder else Icons.Outlined.History,
                            contentDescription = null,
                            tint = SeeyaColors.LuminousLime,
                            modifier = Modifier.size(32.dp),
                        )
                    }
                    Text(
                        text = if (savedOnly) "No saved items yet" else "No visual sessions yet",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onSurface,
                    )
                    Text(
                        text = if (savedOnly) {
                            "Tap the bookmark icon on any visual result to save it here for quick offline access."
                        } else {
                            "Point SEEYA Camera at a label, sign, or object and your discovery will appear here."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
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
        } else {
            grouped.forEach { (heading, list) ->
                item(key = "hdr_$heading") {
                    Text(
                        text = heading.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }

                items(list, key = { it.id }) { entry ->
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
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                Row(
                                    modifier = Modifier
                                        .clickable { onToggleBookmark(entry.id) }
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = if (entry.bookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                        contentDescription = null,
                                        tint = if (entry.bookmarked) colors.primary else colors.onSurfaceVariant,
                                        modifier = Modifier.size(17.dp),
                                    )
                                    Text(
                                        text = if (entry.bookmarked) "Saved" else "Save",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.onSurfaceVariant,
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
            text = { Text("Remove \"${item.result.title}\" from your device history?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteEntry(item.id)
                        pendingDelete = null
                    }
                ) {
                    Text("Delete", color = SeeyaColors.Danger, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun FilterChipBox(label: String, selected: Boolean, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .height(40.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) SeeyaColors.Obsidian else colors.surface)
            .border(1.dp, if (selected) SeeyaColors.LuminousLime else colors.outline, RoundedCornerShape(12.dp))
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
