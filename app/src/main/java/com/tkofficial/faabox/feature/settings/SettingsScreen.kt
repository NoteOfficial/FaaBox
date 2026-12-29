package com.tkofficial.faabox.feature.settings

import android.text.format.Formatter
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.tkofficial.faabox.core.components.GlassPanel
import com.tkofficial.faabox.core.config.FaaBoxConfig
import com.tkofficial.faabox.core.localization.LocaleHelper
import com.tkofficial.faabox.core.theme.FaaBoxThemeTokens
import com.tkofficial.faabox.core.theme.ThemePreset
import com.tkofficial.faabox.data.local.preferences.UserPreferences

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    prefs: UserPreferences,
    cacheBytes: Long,
    onBack: () -> Unit,
    onSelectTheme: (ThemePreset) -> Unit,
    onToggleCustomAccent: (Boolean) -> Unit,
    onSelectCustomAccent: (Long) -> Unit,
    onSetReducedEffects: (Boolean) -> Unit,
    onSetAnimFlag: (String, Boolean) -> Unit,
    onSelectLanguage: (String) -> Unit,
    onSelectQuality: (String) -> Unit,
    onSetAutoplay: (Boolean) -> Unit,
    onSetSubtitles: (Boolean) -> Unit,
    onSetWifiOnly: (Boolean) -> Unit,
    onSetMaxConcurrent: (Int) -> Unit,
    onClearCache: () -> Unit,
    onClearSearchHistory: () -> Unit,
    onClearWatchHistory: () -> Unit,
    onOpenSecurity: () -> Unit,
    onOpenAbout: () -> Unit
) {
    val palette = FaaBoxThemeTokens.palette
    val context = LocalContext.current
    val isBangla = prefs.languageCode == LocaleHelper.LANG_BN
    var cacheClearedMsg by remember { mutableStateOf(false) }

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
            IconButton(onClick = onBack, modifier = Modifier.testTag("settings_back_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.action_back), tint = palette.textPrimary)
            }
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = palette.textPrimary
            )
        }

        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Appearance
            item { SettingsSectionTitle(stringResource(R.string.settings_appearance)) }
            item {
                GlassPanel(contentPadding = PaddingValues(14.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(stringResource(R.string.settings_theme_preset), style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ThemePreset.entries.forEach { preset ->
                                val selected = prefs.themePreset == preset
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) preset.swatchColor.copy(alpha = 0.22f) else palette.elevatedCard,
                                    border = BorderStroke(
                                        width = if (selected) 1.5.dp else 1.dp,
                                        color = if (selected) preset.swatchColor else palette.glassBorder
                                    ),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onSelectTheme(preset) }
                                        .testTag("theme_preset_${preset.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier.size(12.dp).clip(CircleShape).background(preset.swatchColor)
                                        )
                                        Text(
                                            text = if (isBangla) preset.labelBn else preset.labelEn,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = palette.textPrimary
                                        )
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = palette.glassBorder)

                        SettingsSwitchRow(
                            title = stringResource(R.string.settings_use_custom_accent),
                            checked = prefs.useCustomAccent,
                            onCheckedChange = onToggleCustomAccent
                        )
                        if (prefs.useCustomAccent) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FaaBoxConfig.CUSTOM_ACCENT_SWATCHES.forEach { argb ->
                                    val selected = prefs.customAccentColor == argb
                                    Surface(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .clickable { onSelectCustomAccent(argb) },
                                        shape = CircleShape,
                                        color = Color(argb),
                                        border = BorderStroke(if (selected) 2.5.dp else 1.dp, if (selected) palette.textPrimary else Color.Transparent)
                                    ) {
                                        if (selected) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = palette.glassBorder)

                        SettingsSwitchRow(
                            title = stringResource(R.string.settings_reduced_effects),
                            subtitle = stringResource(R.string.settings_reduced_effects_desc),
                            checked = prefs.animationConfig.reducedEffects,
                            onCheckedChange = onSetReducedEffects
                        )
                    }
                }
            }

            // Language
            item { SettingsSectionTitle(stringResource(R.string.settings_language)) }
            item {
                GlassPanel(contentPadding = PaddingValues(14.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FilterChip(
                            selected = !isBangla,
                            onClick = { onSelectLanguage(LocaleHelper.LANG_EN) },
                            label = { Text(stringResource(R.string.settings_lang_en)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.accent,
                                selectedLabelColor = palette.onAccent
                            ),
                            modifier = Modifier.testTag("settings_lang_en")
                        )
                        FilterChip(
                            selected = isBangla,
                            onClick = { onSelectLanguage(LocaleHelper.LANG_BN) },
                            label = { Text(stringResource(R.string.settings_lang_bn)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.accent,
                                selectedLabelColor = palette.onAccent
                            ),
                            modifier = Modifier.testTag("settings_lang_bn")
                        )
                    }
                }
            }

            // Animations
            item { SettingsSectionTitle(stringResource(R.string.settings_animations)) }
            item {
                GlassPanel(contentPadding = PaddingValues(14.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        val anim = prefs.animationConfig
                        SettingsSwitchRow(
                            title = stringResource(R.string.settings_anim_master),
                            checked = anim.masterEnabled,
                            onCheckedChange = { onSetAnimFlag("master", it) },
                            testTag = "settings_anim_master"
                        )
                        if (anim.masterEnabled) {
                            HorizontalDivider(color = palette.glassBorder)
                            SettingsSwitchRow(stringResource(R.string.settings_anim_transitions), anim.screenTransitions, { onSetAnimFlag("transitions", it) })
                            SettingsSwitchRow(stringResource(R.string.settings_anim_cards), anim.cardButtonEffects, { onSetAnimFlag("cards", it) })
                            SettingsSwitchRow(stringResource(R.string.settings_anim_popups), anim.popupAnimations, { onSetAnimFlag("popups", it) })
                            SettingsSwitchRow(stringResource(R.string.settings_anim_banner), anim.bannerMotion, { onSetAnimFlag("banner", it) })
                            SettingsSwitchRow(stringResource(R.string.settings_anim_shimmer), anim.loadingShimmer, { onSetAnimFlag("shimmer", it) })
                            SettingsSwitchRow(stringResource(R.string.settings_anim_parallax), anim.backgroundParallax, { onSetAnimFlag("parallax", it) })
                        }
                    }
                }
            }

            // Playback prefs (persisted for Part 2)
            item { SettingsSectionTitle(stringResource(R.string.settings_playback)) }
            item {
                GlassPanel(contentPadding = PaddingValues(14.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(stringResource(R.string.settings_quality_pref), style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Auto", "1080p", "720p", "480p", "360p").forEach { q ->
                                FilterChip(
                                    selected = prefs.preferredQuality == q,
                                    onClick = { onSelectQuality(q) },
                                    label = { Text(q) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = palette.accent,
                                        selectedLabelColor = palette.onAccent
                                    )
                                )
                            }
                        }
                        SettingsSwitchRow(stringResource(R.string.settings_autoplay_next), prefs.autoplayNext, onSetAutoplay)
                        SettingsSwitchRow(stringResource(R.string.settings_subtitles_enabled), prefs.subtitlesEnabled, onSetSubtitles)
                    }
                }
            }

            // Downloads prefs (persisted for Part 2)
            item { SettingsSectionTitle(stringResource(R.string.settings_downloads_section)) }
            item {
                GlassPanel(contentPadding = PaddingValues(14.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        SettingsSwitchRow(stringResource(R.string.settings_wifi_only), prefs.wifiOnlyDownloads, onSetWifiOnly)
                        Text(stringResource(R.string.settings_max_concurrent), style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(1, 2, 3, 4).forEach { count ->
                                FilterChip(
                                    selected = prefs.maxConcurrentDownloads == count,
                                    onClick = { onSetMaxConcurrent(count) },
                                    label = { Text("$count") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = palette.accent,
                                        selectedLabelColor = palette.onAccent
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Storage & Privacy
            item { SettingsSectionTitle(stringResource(R.string.settings_storage)) }
            item {
                GlassPanel(contentPadding = PaddingValues(14.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(stringResource(R.string.settings_cache_usage), style = MaterialTheme.typography.bodyLarge, color = palette.textPrimary)
                                Text(
                                    text = if (cacheClearedMsg) stringResource(R.string.settings_cache_cleared)
                                    else runCatching { Formatter.formatFileSize(context, cacheBytes) }
                                        .getOrElse { com.tkofficial.faabox.download.MediaFileValidator.formatBytes(cacheBytes) },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textSecondary
                                )
                            }
                            TextButton(onClick = {
                                onClearCache()
                                cacheClearedMsg = true
                            }) {
                                Text(stringResource(R.string.settings_clear_cache), color = palette.accent)
                            }
                        }
                        HorizontalDivider(color = palette.glassBorder)
                        TextButton(onClick = onClearSearchHistory) {
                            Text(stringResource(R.string.settings_clear_search), color = palette.danger)
                        }
                        TextButton(onClick = onClearWatchHistory) {
                            Text(stringResource(R.string.settings_clear_watch), color = palette.danger)
                        }
                    }
                }
            }

            // Shortcuts
            item {
                GlassPanel(contentPadding = PaddingValues(6.dp)) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable(onClick = onOpenSecurity).padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(stringResource(R.string.settings_security_shortcut), color = palette.textPrimary)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable(onClick = onOpenAbout).padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(stringResource(R.string.settings_about_shortcut), color = palette.textPrimary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionTitle(text: String) {
    val palette = FaaBoxThemeTokens.palette
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
        color = palette.accent,
        modifier = Modifier.padding(start = 4.dp, top = 4.dp)
    )
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    subtitle: String? = null,
    testTag: String? = null
) {
    val palette = FaaBoxThemeTokens.palette
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = palette.textPrimary)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = palette.onAccent,
                checkedTrackColor = palette.accent
            ),
            modifier = if (testTag != null) Modifier.testTag(testTag) else Modifier
        )
    }
}
