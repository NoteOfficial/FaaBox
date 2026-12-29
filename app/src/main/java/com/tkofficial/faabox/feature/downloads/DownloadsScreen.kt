package com.tkofficial.faabox.feature.downloads

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DownloadForOffline
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.example.R
import com.tkofficial.faabox.core.components.EmptyStateView
import com.tkofficial.faabox.core.components.GlassPanel
import com.tkofficial.faabox.core.theme.FaaBoxThemeTokens
import com.tkofficial.faabox.data.local.database.DownloadTaskEntity
import com.tkofficial.faabox.download.DownloadStatus
import com.tkofficial.faabox.download.MediaFileValidator
import java.io.File

@Composable
fun DownloadsScreen(
    downloads: List<DownloadTaskEntity>,
    onPause: (String) -> Unit,
    onResume: (DownloadTaskEntity) -> Unit,
    onCancel: (String) -> Unit,
    onDelete: (DownloadTaskEntity) -> Unit,
    onPlayLocal: (DownloadTaskEntity) -> Unit
) {
    val palette = FaaBoxThemeTokens.palette
    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var sortMode by remember { mutableIntStateOf(0) } // 0=date, 1=name, 2=size
    val tabs = listOf(
        R.string.downloads_tab_active,
        R.string.downloads_tab_completed,
        R.string.downloads_tab_local
    )

    val activeItems = remember(downloads) {
        downloads.filter { it.status != DownloadStatus.COMPLETED.name && it.status != DownloadStatus.CANCELLED.name }
    }
    val completedItems = remember(downloads, searchQuery, sortMode) {
        val base = downloads.filter { it.status == DownloadStatus.COMPLETED.name }
            .filter { searchQuery.isBlank() || it.title.contains(searchQuery, ignoreCase = true) }
        when (sortMode) {
            1 -> base.sortedBy { it.title.lowercase() }
            2 -> base.sortedByDescending { it.totalBytes }
            else -> base.sortedByDescending { it.updatedAtMillis }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding()
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = stringResource(R.string.downloads_title),
            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
            color = palette.textPrimary,
            modifier = Modifier.padding(vertical = 12.dp)
        )

        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            tabs.forEachIndexed { index, labelRes ->
                SegmentedButton(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = tabs.size),
                    colors = SegmentedButtonDefaults.colors(
                        activeContainerColor = palette.accent.copy(alpha = 0.2f),
                        activeContentColor = palette.accent
                    )
                ) {
                    Text(stringResource(labelRes), maxLines = 1)
                }
            }
        }

        GlassPanel(
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 8.dp),
            contentPadding = PaddingValues(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Info, contentDescription = null, tint = palette.accentSecondary, modifier = Modifier.size(18.dp))
                Text(
                    text = stringResource(R.string.download_api_note),
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary
                )
            }
        }

        when (selectedTab) {
            0 -> {
                if (activeItems.isEmpty()) {
                    EmptyStateView(
                        icon = Icons.Rounded.DownloadForOffline,
                        message = stringResource(R.string.downloads_empty_active),
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(top = 8.dp, bottom = 112.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(activeItems.distinctBy { it.id }, key = { it.id }) { task ->
                            ActiveDownloadCard(
                                task = task,
                                onPause = { onPause(task.id) },
                                onResume = { onResume(task) },
                                onCancel = { onCancel(task.id) }
                            )
                        }
                    }
                }
            }
            1, 2 -> {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(stringResource(R.string.download_search_local)) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = palette.accent) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 8.dp)) {
                    listOf(
                        0 to R.string.download_sort_date,
                        1 to R.string.download_sort_name,
                        2 to R.string.download_sort_size
                    ).forEach { (mode, res) ->
                        FilterChip(
                            selected = sortMode == mode,
                            onClick = { sortMode = mode },
                            label = { Text(stringResource(res)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.accent,
                                selectedLabelColor = palette.onAccent
                            )
                        )
                    }
                }

                val existingFiles = completedItems.filter { task ->
                    if (selectedTab == 2) task.localFilePath?.let { runCatching { File(it).exists() }.getOrDefault(false) } == true else true
                }.distinctBy { it.id }

                if (existingFiles.isEmpty()) {
                    EmptyStateView(
                        icon = if (selectedTab == 2) Icons.Rounded.FolderOpen else Icons.Rounded.DownloadForOffline,
                        message = stringResource(if (selectedTab == 2) R.string.downloads_empty_local else R.string.downloads_empty_completed),
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(top = 4.dp, bottom = 112.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(existingFiles, key = { it.id }) { task ->
                            CompletedDownloadCard(
                                task = task,
                                onPlay = { onPlayLocal(task) },
                                onDelete = { onDelete(task) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveDownloadCard(
    task: DownloadTaskEntity,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onCancel: () -> Unit
) {
    val palette = FaaBoxThemeTokens.palette
    val status = DownloadStatus.fromString(task.status)
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.glassBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(task.title, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    val meta = buildString {
                        append(status.name.lowercase().replaceFirstChar(Char::uppercase))
                        if (task.totalBytes > 0) {
                            append(" · ${MediaFileValidator.formatBytes(task.downloadedBytes)} / ${MediaFileValidator.formatBytes(task.totalBytes)}")
                        }
                    }
                    Text(meta, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                }
                when (status) {
                    DownloadStatus.DOWNLOADING, DownloadStatus.PREPARING, DownloadStatus.QUEUED -> {
                        IconButton(onClick = onPause) {
                            Icon(Icons.Rounded.Pause, contentDescription = stringResource(R.string.download_action_pause), tint = palette.accent)
                        }
                    }
                    DownloadStatus.PAUSED -> {
                        IconButton(onClick = onResume) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = stringResource(R.string.download_action_resume), tint = palette.accent)
                        }
                    }
                    DownloadStatus.FAILED -> {
                        IconButton(onClick = onResume) {
                            Icon(Icons.Rounded.Refresh, contentDescription = stringResource(R.string.action_retry), tint = palette.warning)
                        }
                    }
                    else -> Unit
                }
                IconButton(onClick = onCancel) {
                    Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.action_cancel), tint = palette.danger)
                }
            }
            LinearProgressIndicator(
                progress = { (task.progressPercent / 100f).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(999.dp)),
                color = if (status == DownloadStatus.FAILED) palette.danger else palette.accent,
                trackColor = palette.elevatedCard
            )
        }
    }
}

@Composable
private fun CompletedDownloadCard(
    task: DownloadTaskEntity,
    onPlay: () -> Unit,
    onDelete: () -> Unit
) {
    val palette = FaaBoxThemeTokens.palette
    val exists = task.localFilePath?.let { runCatching { File(it).exists() }.getOrDefault(false) } == true
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = palette.surface,
        border = BorderStroke(1.dp, palette.glassBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(enabled = exists, onClick = onPlay)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SubcomposeAsyncImage(
                model = task.posterUrl,
                contentDescription = task.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(width = 52.dp, height = 74.dp).clip(RoundedCornerShape(10.dp))
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(task.title, style = MaterialTheme.typography.titleSmall, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    text = "${MediaFileValidator.formatBytes(task.totalBytes)} · MP4",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary
                )
                if (!exists) {
                    Text("File missing", style = MaterialTheme.typography.labelSmall, color = palette.danger)
                }
            }
            if (exists) {
                IconButton(onClick = onPlay) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = stringResource(R.string.action_play), tint = palette.accent)
                }
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Rounded.DeleteOutline, contentDescription = stringResource(R.string.download_action_delete), tint = palette.danger)
            }
        }
    }
}
