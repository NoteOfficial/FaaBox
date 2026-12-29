package com.tkofficial.faabox.feature.help

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.tkofficial.faabox.core.components.GlassPanel
import com.tkofficial.faabox.core.config.FaaBoxConfig
import com.tkofficial.faabox.core.theme.FaaBoxThemeTokens
import com.tkofficial.faabox.domain.model.ApiHealth

@Composable
fun HelpScreen(
    health: ApiHealth?,
    isChecking: Boolean,
    onCheckHealth: () -> Unit,
    onBack: () -> Unit
) {
    val palette = FaaBoxThemeTokens.palette
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.action_back), tint = palette.textPrimary)
            }
            Text(
                text = stringResource(R.string.help_title),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = palette.textPrimary
            )
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                GlassPanel(contentPadding = PaddingValues(16.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(stringResource(R.string.help_server_status), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            val dotColor = when {
                                isChecking -> palette.warning
                                health?.isOnline == true -> palette.success
                                else -> palette.danger
                            }
                            Surface(modifier = Modifier.size(12.dp), shape = CircleShape, color = dotColor) {}
                            val label = when {
                                isChecking -> stringResource(R.string.help_server_checking)
                                health?.isOnline == true -> stringResource(R.string.help_server_online)
                                else -> stringResource(R.string.help_server_offline)
                            }
                            Text(label, style = MaterialTheme.typography.bodyLarge, color = palette.textPrimary)
                        }
                        Text(
                            text = FaaBoxConfig.BASE_URL,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textSecondary
                        )
                        health?.timestamp?.let {
                            Text(it, style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                        }
                        Button(
                            onClick = onCheckHealth,
                            enabled = !isChecking,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = palette.onAccent)
                        ) {
                            if (isChecking) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = palette.onAccent)
                            } else {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                            Spacer(Modifier.size(8.dp))
                            Text(stringResource(R.string.help_check_now))
                        }
                    }
                }
            }

            item {
                GlassPanel(contentPadding = PaddingValues(16.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(stringResource(R.string.help_howto_title), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
                        listOf(R.string.help_howto_1, R.string.help_howto_2, R.string.help_howto_3, R.string.help_howto_4).forEachIndexed { idx, res ->
                            Text("${idx + 1}. ${stringResource(res)}", style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                        }
                    }
                }
            }

            item {
                val context = androidx.compose.ui.platform.LocalContext.current
                val copiedMsg = stringResource(R.string.help_diagnostics_copied)
                GlassPanel(contentPadding = PaddingValues(16.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(stringResource(R.string.help_troubleshoot_title), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = palette.textPrimary)
                        Text(stringResource(R.string.help_troubleshoot_body), style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary)
                        Spacer(Modifier.height(4.dp))
                        Button(
                            onClick = {
                                runCatching {
                                    val cm = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
                                        ?: return@runCatching
                                    val text = "FaaBox Diagnostics\nEndpoint: ${FaaBoxConfig.BASE_URL}\n" +
                                        "Online: ${health?.isOnline}\n\n" +
                                        com.tkofficial.faabox.core.network.DiagnosticLog.snapshot()
                                    cm.setPrimaryClip(android.content.ClipData.newPlainText("FaaBox Diagnostics", text))
                                    android.widget.Toast.makeText(context, copiedMsg, android.widget.Toast.LENGTH_SHORT).show()
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = palette.elevatedCard, contentColor = palette.textPrimary)
                        ) {
                            Text(stringResource(R.string.help_copy_diagnostics))
                        }
                    }
                }
            }
        }
    }
}
