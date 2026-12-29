package com.tkofficial.faabox.feature.onboarding

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DownloadForOffline
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.tkofficial.faabox.core.components.GlassPanel
import com.tkofficial.faabox.core.localization.LocaleHelper
import com.tkofficial.faabox.core.theme.FaaBoxThemeTokens
import com.tkofficial.faabox.core.theme.ThemePreset
import kotlinx.coroutines.launch

private data class OnboardPageData(
    val icon: ImageVector,
    val titleRes: Int,
    val bodyRes: Int
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    languageCode: String,
    selectedTheme: ThemePreset,
    onSelectLanguage: (String) -> Unit,
    onSelectTheme: (ThemePreset) -> Unit,
    onFinish: () -> Unit
) {
    val palette = FaaBoxThemeTokens.palette
    val scope = rememberCoroutineScope()
    val pages = listOf(
        OnboardPageData(Icons.Rounded.AutoAwesome, R.string.onboard_title_1, R.string.onboard_body_1),
        OnboardPageData(Icons.Rounded.Explore, R.string.onboard_title_2, R.string.onboard_body_2),
        OnboardPageData(Icons.Rounded.DownloadForOffline, R.string.onboard_title_3, R.string.onboard_body_3),
        OnboardPageData(Icons.Rounded.Lock, R.string.onboard_title_4, R.string.onboard_body_4)
    )
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val isBangla = languageCode == LocaleHelper.LANG_BN

    Box(modifier = Modifier.fillMaxSize().background(palette.background)) {
        Image(
            painter = painterResource(R.drawable.faabox_onboard_hero_1798526878395),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to palette.background.copy(alpha = 0.55f),
                        0.45f to palette.background.copy(alpha = 0.72f),
                        1f to palette.background.copy(alpha = 0.96f)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "FaaBox",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = palette.textPrimary
                )
                TextButton(
                    onClick = onFinish,
                    modifier = Modifier.testTag("onboarding_skip_button")
                ) {
                    Text(stringResource(R.string.action_skip), color = palette.textSecondary)
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f).fillMaxWidth()
            ) { pageIndex ->
                val page = pages[pageIndex]
                Column(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Surface(
                        modifier = Modifier.size(84.dp),
                        shape = RoundedCornerShape(26.dp),
                        color = palette.accent.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.45f))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = page.icon,
                                contentDescription = null,
                                tint = palette.accent,
                                modifier = Modifier.size(40.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(28.dp))
                    Text(
                        text = stringResource(page.titleRes),
                        style = MaterialTheme.typography.headlineLarge,
                        color = palette.textPrimary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = stringResource(page.bodyRes),
                        style = MaterialTheme.typography.bodyLarge,
                        color = palette.textSecondary,
                        textAlign = TextAlign.Center
                    )

                    if (pageIndex == 0) {
                        Spacer(modifier = Modifier.height(26.dp))
                        GlassPanel(contentPadding = PaddingValues(14.dp)) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = stringResource(R.string.onboard_choose_language),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = palette.textPrimary
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    FilterChip(
                                        selected = languageCode == LocaleHelper.LANG_EN,
                                        onClick = { onSelectLanguage(LocaleHelper.LANG_EN) },
                                        label = { Text("English") },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = palette.accent,
                                            selectedLabelColor = palette.onAccent
                                        )
                                    )
                                    FilterChip(
                                        selected = languageCode == LocaleHelper.LANG_BN,
                                        onClick = { onSelectLanguage(LocaleHelper.LANG_BN) },
                                        label = { Text("বাংলা") },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = palette.accent,
                                            selectedLabelColor = palette.onAccent
                                        )
                                    )
                                }
                            }
                        }
                    }

                    if (pageIndex == 3) {
                        Spacer(modifier = Modifier.height(22.dp))
                        GlassPanel(contentPadding = PaddingValues(14.dp)) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = stringResource(R.string.onboard_choose_theme),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = palette.textPrimary
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(
                                        ThemePreset.EMERALD_SOFT,
                                        ThemePreset.OCEAN_BLUE,
                                        ThemePreset.ROYAL_PINK,
                                        ThemePreset.VIOLET_AURA,
                                        ThemePreset.SUNSET_CORAL,
                                        ThemePreset.PURE_WHITE
                                    ).forEach { preset ->
                                        val isSelected = selectedTheme == preset
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = if (isSelected) preset.swatchColor.copy(alpha = 0.25f) else palette.elevatedCard,
                                            border = BorderStroke(
                                                width = if (isSelected) 1.5.dp else 1.dp,
                                                color = if (isSelected) preset.swatchColor else palette.glassBorder
                                            ),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(999.dp))
                                                .clickable { onSelectTheme(preset) }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(10.dp)
                                                        .clip(CircleShape)
                                                        .background(preset.swatchColor)
                                                )
                                                Text(
                                                    text = if (isBangla) preset.labelBn else preset.labelEn,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = palette.textPrimary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(pages.size) { idx ->
                        val active = pagerState.currentPage == idx
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(if (active) 24.dp else 6.dp)
                                .clip(CircleShape)
                                .background(if (active) palette.accent else palette.textSecondary.copy(alpha = 0.4f))
                        )
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
                val isLast = pagerState.currentPage == pages.lastIndex
                Button(
                    onClick = {
                        if (isLast) onFinish()
                        else scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("onboarding_next_button"),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.accent,
                        contentColor = palette.onAccent
                    )
                ) {
                    Text(
                        text = stringResource(if (isLast) R.string.action_get_started else R.string.action_next),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}
