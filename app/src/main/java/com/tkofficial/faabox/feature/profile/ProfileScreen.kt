package com.tkofficial.faabox.feature.profile

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.DownloadForOffline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.example.R
import com.tkofficial.faabox.core.components.GlassPanel
import com.tkofficial.faabox.core.theme.FaaBoxThemeTokens

@Composable
fun ProfileScreen(
    displayName: String,
    avatarUri: String?,
    savedCount: Int,
    historyCount: Int,
    downloadsCount: Int,
    onUpdateName: (String) -> Unit,
    onUpdateAvatar: (android.net.Uri) -> Unit,
    onOpenHistory: () -> Unit,
    onOpenMyList: () -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenSecurity: () -> Unit,
    onOpenHelp: () -> Unit,
    onOpenAbout: () -> Unit
) {
    val palette = FaaBoxThemeTokens.palette
    var showNameDialog by remember { mutableStateOf(false) }
    var draftName by remember(displayName) { mutableStateOf(displayName) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onUpdateAvatar(uri)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = stringResource(R.string.profile_title),
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = palette.textPrimary
            )
        }

        // Local Profile Card
        item {
            GlassPanel(contentPadding = PaddingValues(18.dp)) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(modifier = Modifier.size(84.dp)) {
                        Surface(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .clickable {
                                    runCatching {
                                        photoPicker.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    }
                                }
                                .testTag("profile_avatar_picker"),
                            shape = CircleShape,
                            color = palette.accent.copy(alpha = 0.18f),
                            border = BorderStroke(2.dp, palette.accent)
                        ) {
                            if (!avatarUri.isNullOrBlank()) {
                                SubcomposeAsyncImage(
                                    model = avatarUri,
                                    contentDescription = stringResource(R.string.cd_avatar),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = displayName.take(1).uppercase(),
                                        style = MaterialTheme.typography.displaySmall,
                                        color = palette.accent
                                    )
                                }
                            }
                        }
                        Surface(
                            modifier = Modifier.align(Alignment.BottomEnd).size(28.dp),
                            shape = CircleShape,
                            color = palette.accent
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Rounded.CameraAlt,
                                    contentDescription = stringResource(R.string.profile_change_photo),
                                    tint = palette.onAccent,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                draftName = displayName
                                showNameDialog = true
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .testTag("profile_edit_name")
                    ) {
                        Text(
                            text = displayName,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = palette.textPrimary
                        )
                        Icon(Icons.Rounded.Edit, contentDescription = stringResource(R.string.profile_edit_name), tint = palette.accent, modifier = Modifier.size(16.dp))
                    }

                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = palette.accent.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = stringResource(R.string.profile_local_badge),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = palette.accent,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        StatChip(savedCount.toString(), stringResource(R.string.profile_stat_saved))
                        StatChip(historyCount.toString(), stringResource(R.string.profile_stat_history))
                        StatChip(downloadsCount.toString(), stringResource(R.string.profile_stat_downloads))
                    }
                }
            }
        }

        // My Activity
        item {
            Text(
                text = stringResource(R.string.profile_section_activity),
                style = MaterialTheme.typography.labelLarge,
                color = palette.textSecondary,
                modifier = Modifier.padding(start = 4.dp, top = 4.dp)
            )
        }
        item {
            GlassPanel(contentPadding = PaddingValues(vertical = 4.dp)) {
                Column {
                    ProfileMenuRow(Icons.Rounded.History, stringResource(R.string.profile_watch_history), onOpenHistory)
                    ProfileMenuRow(Icons.Rounded.PlayCircleOutline, stringResource(R.string.profile_continue_watching), onOpenHistory)
                    ProfileMenuRow(Icons.Rounded.Bookmark, stringResource(R.string.profile_my_list), onOpenMyList)
                    ProfileMenuRow(Icons.Rounded.DownloadForOffline, stringResource(R.string.profile_my_downloads), onOpenDownloads)
                }
            }
        }

        // App & Support
        item {
            Text(
                text = stringResource(R.string.profile_section_app),
                style = MaterialTheme.typography.labelLarge,
                color = palette.textSecondary,
                modifier = Modifier.padding(start = 4.dp, top = 4.dp)
            )
        }
        item {
            GlassPanel(contentPadding = PaddingValues(vertical = 4.dp)) {
                Column {
                    ProfileMenuRow(Icons.Rounded.Settings, stringResource(R.string.profile_settings), onOpenSettings, testTag = "profile_settings_row")
                    ProfileMenuRow(Icons.Rounded.Lock, stringResource(R.string.profile_security), onOpenSecurity, testTag = "profile_security_row")
                    ProfileMenuRow(Icons.Rounded.MenuBook, stringResource(R.string.profile_how_to_use), onOpenHelp)
                    ProfileMenuRow(Icons.AutoMirrored.Rounded.HelpOutline, stringResource(R.string.profile_help), onOpenHelp)
                    ProfileMenuRow(Icons.Rounded.Info, stringResource(R.string.profile_about), onOpenAbout)
                }
            }
        }
    }

    if (showNameDialog) {
        AlertDialog(
            onDismissRequest = { showNameDialog = false },
            title = { Text(stringResource(R.string.profile_edit_name)) },
            text = {
                OutlinedTextField(
                    value = draftName,
                    onValueChange = { if (it.length <= 28) draftName = it },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("profile_name_input")
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onUpdateName(draftName)
                        showNameDialog = false
                    },
                    modifier = Modifier.testTag("profile_name_save")
                ) { Text(stringResource(R.string.action_save)) }
            },
            dismissButton = {
                TextButton(onClick = { showNameDialog = false }) { Text(stringResource(R.string.action_cancel)) }
            }
        )
    }
}

@Composable
private fun StatChip(value: String, label: String) {
    val palette = FaaBoxThemeTokens.palette
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
        Text(label, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
    }
}

@Composable
private fun ProfileMenuRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    testTag: String? = null
) {
    val palette = FaaBoxThemeTokens.palette
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = palette.accent.copy(alpha = 0.14f),
            modifier = Modifier.size(36.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = palette.accent, modifier = Modifier.size(19.dp))
            }
        }
        Spacer(Modifier.width(14.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = palette.textPrimary,
            modifier = Modifier.weight(1f)
        )
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = palette.textSecondary)
    }
}
