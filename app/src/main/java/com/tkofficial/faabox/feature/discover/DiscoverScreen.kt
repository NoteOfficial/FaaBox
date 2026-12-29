package com.tkofficial.faabox.feature.discover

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.tkofficial.faabox.core.components.EmptyStateView
import com.tkofficial.faabox.core.components.ErrorStateView
import com.tkofficial.faabox.core.components.PosterCard
import com.tkofficial.faabox.core.components.ShimmerBox
import com.tkofficial.faabox.core.config.FaaBoxConfig
import com.tkofficial.faabox.core.theme.FaaBoxThemeTokens

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscoverScreen(
    state: DiscoverUiState,
    onSetGenre: (String?) -> Unit,
    onSetCountry: (String?) -> Unit,
    onSetYear: (String?) -> Unit,
    onSetSort: (String) -> Unit,
    onResetFilters: () -> Unit,
    onLoadNextPage: () -> Unit,
    onRetry: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenDetails: (String) -> Unit
) {
    val palette = FaaBoxThemeTokens.palette
    var activeFilterSheet by remember { mutableStateOf<String?>(null) }
    val gridState = rememberLazyGridState()

    val shouldLoadMore by remember {
        derivedStateOf {
            val total = gridState.layoutInfo.totalItemsCount
            val lastVisible = gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            total > 0 && lastVisible >= total - 6
        }
    }

    LaunchedEffect(shouldLoadMore) {
        if (shouldLoadMore) onLoadNextPage()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding()
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.discover_title),
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = palette.textPrimary
            )
            IconButton(
                onClick = onOpenSearch,
                modifier = Modifier.testTag("discover_search_button")
            ) {
                Icon(Icons.Rounded.Search, contentDescription = stringResource(R.string.cd_search_icon), tint = palette.accent)
            }
        }

        // Verified API filter chips row
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(bottom = 8.dp)
        ) {
            item {
                FilterChip(
                    selected = state.filters.genre != null,
                    onClick = { activeFilterSheet = "genre" },
                    label = { Text(state.filters.genre ?: stringResource(R.string.discover_genre)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = palette.accent,
                        selectedLabelColor = palette.onAccent
                    )
                )
            }
            item {
                FilterChip(
                    selected = state.filters.country != null,
                    onClick = { activeFilterSheet = "country" },
                    label = { Text(state.filters.country ?: stringResource(R.string.discover_country)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = palette.accent,
                        selectedLabelColor = palette.onAccent
                    )
                )
            }
            item {
                FilterChip(
                    selected = state.filters.year != null,
                    onClick = { activeFilterSheet = "year" },
                    label = { Text(state.filters.year ?: stringResource(R.string.discover_year)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = palette.accent,
                        selectedLabelColor = palette.onAccent
                    )
                )
            }
            item {
                val sortLabel = FaaBoxConfig.VERIFIED_SORTS.firstOrNull { it.first == state.filters.sort }?.second
                    ?: state.filters.sort
                FilterChip(
                    selected = state.filters.sort != "popular",
                    onClick = { activeFilterSheet = "sort" },
                    label = { Text("${stringResource(R.string.discover_sort)}: $sortLabel") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = palette.accentSecondary,
                        selectedLabelColor = palette.onAccent
                    )
                )
            }
            if (state.filters.activeCount > 0) {
                item {
                    TextButton(onClick = onResetFilters) {
                        Icon(Icons.Rounded.Clear, contentDescription = null, modifier = Modifier.size(16.dp), tint = palette.danger)
                        Spacer(Modifier.size(4.dp))
                        Text(stringResource(R.string.action_reset_filters), color = palette.danger)
                    }
                }
            }
        }

        // Main grid
        when {
            state.isLoading && state.items.isEmpty() -> {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(112.dp),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(12) {
                        ShimmerBox(Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(16.dp)))
                    }
                }
            }
            state.error != null && state.items.isEmpty() -> {
                ErrorStateView(message = state.error, onRetry = onRetry, modifier = Modifier.weight(1f))
            }
            state.items.isEmpty() -> {
                EmptyStateView(
                    icon = Icons.Rounded.FilterList,
                    message = stringResource(R.string.state_no_results),
                    actionLabel = stringResource(R.string.action_reset_filters),
                    onAction = onResetFilters,
                    modifier = Modifier.weight(1f)
                )
            }
            else -> {
                LazyVerticalGrid(
                    state = gridState,
                    columns = GridCells.Adaptive(112.dp),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 112.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(state.items.distinctBy { it.id }, key = { it.id }) { media ->
                        PosterCard(
                            item = media,
                            width = null,
                            onClick = { onOpenDetails(media.id) }
                        )
                    }
                    if (state.isLoadingMore) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = palette.accent, modifier = Modifier.size(28.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    if (activeFilterSheet != null) {
        ModalBottomSheet(
            onDismissRequest = { activeFilterSheet = null },
            containerColor = palette.surface
        ) {
            val sheetType = activeFilterSheet
            Column(modifier = Modifier.padding(horizontal = 20.dp).padding(bottom = 28.dp)) {
                val (title, options, selected) = when (sheetType) {
                    "genre" -> Triple(stringResource(R.string.discover_genre), FaaBoxConfig.VERIFIED_GENRES, state.filters.genre)
                    "country" -> Triple(stringResource(R.string.discover_country), FaaBoxConfig.VERIFIED_COUNTRIES, state.filters.country)
                    "year" -> Triple(stringResource(R.string.discover_year), FaaBoxConfig.VERIFIED_YEARS, state.filters.year)
                    else -> Triple(stringResource(R.string.discover_sort), FaaBoxConfig.VERIFIED_SORTS.map { it.first }, state.filters.sort)
                }
                Text(title, style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
                Spacer(Modifier.height(12.dp))

                if (sheetType != "sort") {
                    FilterOptionRow(
                        label = stringResource(R.string.discover_any),
                        selected = selected == null,
                        onClick = {
                            when (sheetType) {
                                "genre" -> onSetGenre(null)
                                "country" -> onSetCountry(null)
                                "year" -> onSetYear(null)
                            }
                            activeFilterSheet = null
                        }
                    )
                }
                options.forEach { option ->
                    val label = if (sheetType == "sort") {
                        FaaBoxConfig.VERIFIED_SORTS.firstOrNull { it.first == option }?.second ?: option
                    } else option
                    FilterOptionRow(
                        label = label,
                        selected = selected == option,
                        onClick = {
                            when (sheetType) {
                                "genre" -> onSetGenre(option)
                                "country" -> onSetCountry(option)
                                "year" -> onSetYear(option)
                                else -> onSetSort(option)
                            }
                            activeFilterSheet = null
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun FilterOptionRow(label: String, selected: Boolean, onClick: () -> Unit) {
    val palette = FaaBoxThemeTokens.palette
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) palette.accent.copy(alpha = 0.16f) else palette.elevatedCard.copy(alpha = 0.4f),
        border = if (selected) BorderStroke(1.dp, palette.accent.copy(alpha = 0.6f)) else null
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
            ),
            color = if (selected) palette.accent else palette.textPrimary,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
        )
    }
}
