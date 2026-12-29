package com.tkofficial.faabox.feature.home

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.example.R
import com.tkofficial.faabox.core.components.ErrorStateView
import com.tkofficial.faabox.core.components.FaaBoxWordmark
import com.tkofficial.faabox.core.components.OfflineBanner
import com.tkofficial.faabox.core.components.PosterCard
import com.tkofficial.faabox.core.components.SectionHeader
import com.tkofficial.faabox.core.components.ShimmerBox
import com.tkofficial.faabox.core.config.FaaBoxConfig
import com.tkofficial.faabox.core.theme.FaaBoxThemeTokens
import com.tkofficial.faabox.domain.model.MediaItem
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: HomeUiState,
    displayName: String,
    avatarUri: String?,
    onRetry: () -> Unit,
    onRefresh: () -> Unit,
    onSelectGenre: (String?) -> Unit,
    onOpenSearch: (String?) -> Unit,
    onOpenDetails: (String) -> Unit,
    onOpenDiscover: (String?) -> Unit,
    onOpenProfile: () -> Unit
) {
    val palette = FaaBoxThemeTokens.palette
    val animConfig = FaaBoxThemeTokens.animations

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
            .statusBarsPadding()
    ) {
        // Top header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                FaaBoxWordmark(markSize = 28.dp, fontSizeSp = 21f)
                Text(
                    text = stringResource(R.string.home_greeting_default, displayName),
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                    modifier = Modifier.padding(start = 36.dp)
                )
            }

            Surface(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onOpenProfile)
                    .testTag("home_profile_avatar"),
                shape = CircleShape,
                color = palette.elevatedCard,
                border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.5f))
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
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = stringResource(R.string.cd_avatar),
                            tint = palette.accent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }

        when (state) {
            is HomeUiState.Loading -> HomeSkeleton()
            is HomeUiState.Error -> ErrorStateView(message = state.message, onRetry = onRetry, modifier = Modifier.weight(1f))
            is HomeUiState.Success -> {
                val feed = state.feed
                val heroItems = feed.heroItems
                var heroIndex by remember(heroItems) { mutableIntStateOf(0) }

                LaunchedEffect(heroItems, animConfig.effectiveBanner) {
                    if (heroItems.size > 1 && animConfig.effectiveBanner) {
                        while (true) {
                            delay(FaaBoxConfig.HERO_AUTO_ROTATE_MS)
                            heroIndex = (heroIndex + 1) % heroItems.size
                        }
                    }
                }

                PullToRefreshBox(
                    isRefreshing = state.isRefreshing,
                    onRefresh = onRefresh,
                    modifier = Modifier.weight(1f)
                ) {
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 110.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        // Search bar trigger
                        item(key = "search_bar") {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                                    .height(50.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onOpenSearch(null) }
                                    .testTag("home_search_trigger"),
                                shape = RoundedCornerShape(16.dp),
                                color = palette.glassFill,
                                border = BorderStroke(1.dp, palette.glassBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Search,
                                        contentDescription = stringResource(R.string.cd_search_icon),
                                        tint = palette.accent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.home_search_hint),
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = palette.textSecondary
                                    )
                                }
                            }
                        }

                        if (feed.isFromCache) {
                            item(key = "offline_banner") { OfflineBanner() }
                        }

                        // Genre chips derived from real API feed
                        if (feed.availableGenres.isNotEmpty()) {
                            item(key = "genre_chips") {
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    item {
                                        FilterChip(
                                            selected = state.selectedGenre == null,
                                            onClick = { onSelectGenre(null) },
                                            label = { Text(stringResource(R.string.home_all_chip)) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = palette.accent,
                                                selectedLabelColor = palette.onAccent
                                            )
                                        )
                                    }
                                    items(feed.availableGenres) { genre ->
                                        FilterChip(
                                            selected = state.selectedGenre == genre,
                                            onClick = { onSelectGenre(genre) },
                                            label = { Text(genre) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = palette.accent,
                                                selectedLabelColor = palette.onAccent
                                            )
                                        )
                                    }
                                }
                            }
                        }

                        // Featured Hero Banner
                        if (heroItems.isNotEmpty()) {
                            item(key = "hero_banner") {
                                val currentHero = heroItems[heroIndex % heroItems.size]
                                Crossfade(
                                    targetState = currentHero,
                                    animationSpec = tween(if (animConfig.effectiveBanner) 450 else 0),
                                    label = "hero_crossfade"
                                ) { item ->
                                    HeroBannerCard(
                                        item = item,
                                        totalCount = heroItems.size,
                                        currentIndex = heroIndex % heroItems.size,
                                        onOpenDetails = { onOpenDetails(item.id) }
                                    )
                                }
                            }
                        }

                        // Hot searches pills
                        if (feed.hotSearches.isNotEmpty()) {
                            item(key = "hot_searches") {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    SectionHeader(title = stringResource(R.string.home_hot_searches))
                                    LazyRow(
                                        contentPadding = PaddingValues(horizontal = 16.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        items(feed.hotSearches) { term ->
                                            Surface(
                                                shape = RoundedCornerShape(999.dp),
                                                color = palette.elevatedCard,
                                                border = BorderStroke(1.dp, palette.glassBorder),
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(999.dp))
                                                    .clickable { onOpenSearch(term) }
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.TrendingUp,
                                                        contentDescription = null,
                                                        tint = palette.accent,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                    Text(
                                                        text = term,
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = palette.textPrimary
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Content rails (filtered by selected genre chip if active)
                        val rails = feed.rails.distinctBy { it.id }.mapNotNull { rail ->
                            val filtered = if (state.selectedGenre == null) rail.items
                            else rail.items.filter { m -> m.genres.any { it.equals(state.selectedGenre, ignoreCase = true) } }
                            filtered.distinctBy { it.id }.takeIf { it.isNotEmpty() }?.let { rail.copy(items = it) }
                        }

                        items(rails, key = { it.id }) { rail ->
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                SectionHeader(
                                    title = railTitleForKey(rail.titleKey),
                                    actionLabel = stringResource(R.string.action_see_all),
                                    onActionClick = { onOpenDiscover(state.selectedGenre) }
                                )
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    items(rail.items, key = { "${rail.id}_${it.id}" }) { media ->
                                        PosterCard(
                                            item = media,
                                            onClick = { onOpenDetails(media.id) }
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
}

@Composable
private fun HeroBannerCard(
    item: MediaItem,
    totalCount: Int,
    currentIndex: Int,
    onOpenDetails: () -> Unit
) {
    val palette = FaaBoxThemeTokens.palette
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .aspectRatio(1.22f)
            .clip(RoundedCornerShape(24.dp))
            .background(palette.elevatedCard)
            .clickable(onClick = onOpenDetails)
            .testTag("home_hero_banner")
    ) {
        if (!item.posterUrl.isNullOrBlank()) {
            SubcomposeAsyncImage(
                model = item.posterUrl,
                contentDescription = stringResource(R.string.cd_poster, item.title),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
                loading = { ShimmerBox(Modifier.fillMaxSize()) }
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.45f to Color.Black.copy(alpha = 0.25f),
                        1f to Color.Black.copy(alpha = 0.88f)
                    )
                )
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = palette.accent
                ) {
                    Text(
                        text = item.type.replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = palette.onAccent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
                item.formattedRating?.let { rating ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Icon(Icons.Rounded.Star, contentDescription = null, tint = palette.warning, modifier = Modifier.size(14.dp))
                        Text(rating, style = MaterialTheme.typography.labelMedium, color = Color.White)
                    }
                }
                item.year?.let {
                    Text(it, style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.85f))
                }
            }

            Text(
                text = item.title,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onOpenDetails,
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accent,
                            contentColor = palette.onAccent
                        ),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(stringResource(R.string.action_details))
                    }
                    OutlinedButton(
                        onClick = onOpenDetails,
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Rounded.Info, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                }

                // Dot indicator
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    repeat(totalCount) { idx ->
                        Box(
                            modifier = Modifier
                                .height(5.dp)
                                .width(if (idx == currentIndex) 16.dp else 5.dp)
                                .clip(CircleShape)
                                .background(if (idx == currentIndex) palette.accent else Color.White.copy(alpha = 0.4f))
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun railTitleForKey(key: String): String = when (key) {
    "trending_now" -> stringResource(R.string.home_trending_now)
    "featured_picks" -> stringResource(R.string.home_featured_picks)
    "hot_movies" -> stringResource(R.string.home_hot_movies)
    "top_series" -> stringResource(R.string.home_top_series)
    "fresh_releases" -> stringResource(R.string.home_fresh_releases)
    else -> stringResource(R.string.home_more_to_explore)
}

@Composable
private fun HomeSkeleton() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ShimmerBox(Modifier.fillMaxWidth().height(50.dp).clip(RoundedCornerShape(16.dp)))
        ShimmerBox(Modifier.fillMaxWidth().aspectRatio(1.22f).clip(RoundedCornerShape(24.dp)))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            repeat(3) {
                ShimmerBox(Modifier.width(126.dp).height(190.dp).clip(RoundedCornerShape(16.dp)))
            }
        }
    }
}
