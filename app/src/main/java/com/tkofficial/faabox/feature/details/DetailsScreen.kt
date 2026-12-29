package com.tkofficial.faabox.feature.details

import android.content.Intent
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.DownloadForOffline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.example.R
import com.tkofficial.faabox.core.components.ErrorStateView
import com.tkofficial.faabox.core.components.GlassPanel
import com.tkofficial.faabox.core.components.PosterCard
import com.tkofficial.faabox.core.components.PosterFallback
import com.tkofficial.faabox.core.components.SectionHeader
import com.tkofficial.faabox.core.components.ShimmerBox
import com.tkofficial.faabox.core.extensions.findActivity
import com.tkofficial.faabox.core.theme.FaaBoxThemeTokens

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun DetailsScreen(
    state: DetailsUiState,
    isFavorite: Boolean,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onToggleFavorite: () -> Unit,
    onPlay: (title: String, sourceUrl: String, type: String, posterUrl: String?, season: Int, episode: Int) -> Unit,
    onDownload: (mediaId: String, title: String, posterUrl: String?, season: Int, episode: Int) -> Unit,
    onSelectSeason: (Int) -> Unit,
    onSelectEpisode: (Int) -> Unit,
    onOpenStaff: (String) -> Unit,
    onDismissStaff: () -> Unit,
    onOpenRelated: (String) -> Unit
) {
    val palette = FaaBoxThemeTokens.palette
    val context = LocalContext.current
    val activity = context.findActivity()
    val showNotifDialog = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    val pendingDownload = androidx.compose.runtime.remember {
        androidx.compose.runtime.mutableStateOf<(() -> Unit)?>(null)
    }
    val notifLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { _ ->
        pendingDownload.value?.invoke()
        pendingDownload.value = null
    }

    Box(modifier = Modifier.fillMaxSize().background(palette.background)) {
        when {
            state.isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = palette.accent)
                }
            }
            state.error != null || state.detail == null -> {
                Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
                    IconButton(onClick = onBack, modifier = Modifier.padding(8.dp)) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.action_back), tint = palette.textPrimary)
                    }
                    ErrorStateView(
                        message = state.error ?: stringResource(R.string.state_error_generic),
                        onRetry = onRetry,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            else -> {
                val detail = state.detail
                val media = detail.media
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 48.dp),
                    modifier = Modifier.fillMaxSize().navigationBarsPadding()
                ) {
                    // Backdrop hero header
                    item(key = "header") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(0.95f)
                        ) {
                            if (!media.posterUrl.isNullOrBlank()) {
                                SubcomposeAsyncImage(
                                    model = media.posterUrl,
                                    contentDescription = stringResource(R.string.cd_poster, media.title),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                    loading = { ShimmerBox(Modifier.fillMaxSize()) },
                                    error = { PosterFallback(media.title) }
                                )
                            } else {
                                PosterFallback(media.title)
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            0f to Color.Black.copy(alpha = 0.55f),
                                            0.4f to Color.Transparent,
                                            0.72f to palette.background.copy(alpha = 0.72f),
                                            1f to palette.background
                                        )
                                    )
                            )

                            // Back & Share bar
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .statusBarsPadding()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color.Black.copy(alpha = 0.55f),
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    IconButton(onClick = onBack, modifier = Modifier.testTag("details_back_button")) {
                                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.action_back), tint = Color.White)
                                    }
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = Color.Black.copy(alpha = 0.55f),
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    IconButton(
                                        onClick = {
                                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_SUBJECT, media.title)
                                                putExtra(
                                                    Intent.EXTRA_TEXT,
                                                    buildString {
                                                        append(media.title)
                                                        media.year?.let { append(" ($it)") }
                                                        media.formattedRating?.let { append(" · ★ $it") }
                                                        append("\nShared from FaaBox")
                                                    }
                                                )
                                            }
                                            val chooser = Intent.createChooser(shareIntent, media.title).apply {
                                                if (activity == null) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                            }
                                            runCatching { (activity ?: context).startActivity(chooser) }
                                        },
                                        modifier = Modifier.testTag("details_share_button")
                                    ) {
                                        Icon(Icons.Rounded.Share, contentDescription = stringResource(R.string.action_share), tint = Color.White)
                                    }
                                }
                            }

                            // Title + metadata overlay
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = media.title,
                                    style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                                    color = palette.textPrimary
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (media.type.isNotBlank()) {
                                        MetaPill(media.type.replaceFirstChar { it.uppercase() }, highlight = true)
                                    }
                                    media.formattedRating?.let { rating ->
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = palette.warning.copy(alpha = 0.2f)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                                            ) {
                                                Icon(Icons.Rounded.Star, contentDescription = null, tint = palette.warning, modifier = Modifier.size(13.dp))
                                                Text(rating, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = palette.warning)
                                            }
                                        }
                                    }
                                    media.year?.let { MetaPill(it) }
                                    media.formattedDuration?.let { MetaPill(it) }
                                    media.country?.let { MetaPill(it) }
                                }
                            }
                        }
                    }

                    // Primary actions (Play & Download gated strictly by live stream verification)
                    item(key = "actions") {
                        val canPlay = state.streamVerification?.isDirectMediaVerified == true &&
                            state.streamVerification.bestStream != null &&
                            !state.streamVerification.vipLocked
                        val verifiedUrl = state.streamVerification?.bestStream?.url

                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = {
                                        if (canPlay && verifiedUrl != null) {
                                            onPlay(media.title, verifiedUrl, media.type, media.posterUrl, state.selectedSeason, state.selectedEpisode)
                                        }
                                    },
                                    enabled = canPlay,
                                    modifier = Modifier.weight(1f).height(50.dp).testTag("details_play_button"),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = palette.accent,
                                        contentColor = palette.onAccent,
                                        disabledContainerColor = palette.elevatedCard,
                                        disabledContentColor = palette.textSecondary
                                    )
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(stringResource(R.string.action_play))
                                }

                                OutlinedButton(
                                    onClick = onToggleFavorite,
                                    modifier = Modifier.weight(1f).height(50.dp).testTag("details_mylist_toggle"),
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(1.2.dp, if (isFavorite) palette.accent else palette.glassBorder),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (isFavorite) palette.accent.copy(alpha = 0.16f) else Color.Transparent,
                                        contentColor = if (isFavorite) palette.accent else palette.textPrimary
                                    )
                                ) {
                                    Icon(
                                        imageVector = if (isFavorite) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(stringResource(if (isFavorite) R.string.action_in_list else R.string.action_add_to_list))
                                }
                            }

                            OutlinedButton(
                                onClick = {
                                    if (!canPlay) return@OutlinedButton
                                    val needsNotif = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU &&
                                        androidx.core.content.ContextCompat.checkSelfPermission(
                                            context,
                                            android.Manifest.permission.POST_NOTIFICATIONS
                                        ) != android.content.pm.PackageManager.PERMISSION_GRANTED
                                    if (needsNotif) {
                                        pendingDownload.value = {
                                            onDownload(media.id, media.title, media.posterUrl, state.selectedSeason, state.selectedEpisode)
                                        }
                                        showNotifDialog.value = true
                                    } else {
                                        onDownload(media.id, media.title, media.posterUrl, state.selectedSeason, state.selectedEpisode)
                                    }
                                },
                                enabled = canPlay,
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("details_download_button"),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, if (canPlay) palette.accentSecondary.copy(alpha = 0.7f) else palette.glassBorder)
                            ) {
                                Icon(Icons.Rounded.DownloadForOffline, contentDescription = null, modifier = Modifier.size(18.dp), tint = if (canPlay) palette.accentSecondary else palette.textSecondary)
                                Spacer(Modifier.width(8.dp))
                                Text(stringResource(R.string.action_download), color = if (canPlay) palette.textPrimary else palette.textSecondary)
                            }

                            if (showNotifDialog.value) {
                                androidx.compose.material3.AlertDialog(
                                    onDismissRequest = { showNotifDialog.value = false },
                                    title = { Text(stringResource(R.string.perm_notif_title)) },
                                    text = { Text(stringResource(R.string.perm_notif_body)) },
                                    confirmButton = {
                                        androidx.compose.material3.TextButton(onClick = {
                                            showNotifDialog.value = false
                                            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                                                runCatching {
                                                    notifLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                                                }.onFailure {
                                                    pendingDownload.value?.invoke()
                                                    pendingDownload.value = null
                                                }
                                            } else {
                                                pendingDownload.value?.invoke()
                                                pendingDownload.value = null
                                            }
                                        }) { Text(stringResource(R.string.perm_allow)) }
                                    },
                                    dismissButton = {
                                        androidx.compose.material3.TextButton(onClick = {
                                            showNotifDialog.value = false
                                            pendingDownload.value?.invoke()
                                            pendingDownload.value = null
                                        }) { Text(stringResource(R.string.perm_not_now)) }
                                    }
                                )
                            }

                            // Live stream verification card
                            GlassPanel(contentPadding = PaddingValues(14.dp)) {
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Rounded.Info, contentDescription = null, tint = palette.accentSecondary, modifier = Modifier.size(20.dp))
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = stringResource(R.string.details_stream_check),
                                            style = MaterialTheme.typography.titleSmall,
                                            color = palette.textPrimary
                                        )
                                        val verificationText = when {
                                            state.isCheckingStream -> stringResource(R.string.state_loading)
                                            state.streamVerification == null || !state.streamVerification.hasResource ->
                                                stringResource(R.string.details_no_resource)
                                            state.streamVerification.vipLocked ->
                                                stringResource(R.string.details_vip_locked)
                                            state.streamVerification.isDirectMediaVerified ->
                                                stringResource(R.string.player_preview_notice)
                                            else -> stringResource(R.string.details_part2_playback)
                                        }
                                        Text(
                                            text = verificationText,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = palette.textSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Genres
                    if (media.genres.isNotEmpty()) {
                        item(key = "genres") {
                            FlowRow(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                media.genres.forEach { genre ->
                                    MetaPill(genre)
                                }
                            }
                        }
                    }

                    // Synopsis
                    if (!media.description.isNullOrBlank()) {
                        item(key = "synopsis") {
                            Column(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.details_synopsis),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = palette.textPrimary
                                )
                                Text(
                                    text = media.description,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = palette.textSecondary
                                )
                            }
                        }
                    }

                    // Seasons & Episodes (only if API returned them)
                    if (detail.seasons.isNotEmpty()) {
                        item(key = "seasons") {
                            val activeSeason = detail.seasons.firstOrNull { it.seasonNumber == state.selectedSeason }
                                ?: detail.seasons.first()
                            Column(
                                modifier = Modifier.padding(vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                SectionHeader(title = stringResource(R.string.details_seasons))
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(detail.seasons) { season ->
                                        FilterChip(
                                            selected = season.seasonNumber == activeSeason.seasonNumber,
                                            onClick = { onSelectSeason(season.seasonNumber) },
                                            label = { Text(stringResource(R.string.details_season_label, season.seasonNumber)) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = palette.accent,
                                                selectedLabelColor = palette.onAccent
                                            )
                                        )
                                    }
                                }
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(activeSeason.episodes) { ep ->
                                        val isSelected = ep == state.selectedEpisode
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (isSelected) palette.accent else palette.elevatedCard,
                                            border = BorderStroke(1.dp, if (isSelected) palette.accent else palette.glassBorder),
                                            modifier = Modifier
                                                .size(width = 58.dp, height = 48.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable { onSelectEpisode(ep) }
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = stringResource(R.string.details_episode_label, ep),
                                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                                    color = if (isSelected) palette.onAccent else palette.textPrimary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Audio / Dubs
                    if (detail.dubs.isNotEmpty()) {
                        item(key = "dubs") {
                            Column(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.details_audio_dubs),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = palette.textPrimary
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    detail.dubs.take(10).forEach { dub ->
                                        MetaPill(dub.languageName)
                                    }
                                }
                            }
                        }
                    }

                    // Subtitle languages
                    if (media.subtitleLanguages.isNotEmpty()) {
                        item(key = "subtitles") {
                            Column(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.details_subtitles),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = palette.textPrimary
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    media.subtitleLanguages.take(12).forEach { lang ->
                                        MetaPill(lang)
                                    }
                                }
                            }
                        }
                    }

                    // Cast & Crew
                    if (detail.cast.isNotEmpty()) {
                        item(key = "cast") {
                            Column(
                                modifier = Modifier.padding(vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                SectionHeader(title = stringResource(R.string.details_cast_crew))
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    items(detail.cast.distinctBy { it.id }, key = { it.id }) { member ->
                                        Column(
                                            modifier = Modifier
                                                .width(76.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable { onOpenStaff(member.id) },
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Surface(
                                                modifier = Modifier.size(64.dp),
                                                shape = CircleShape,
                                                color = palette.elevatedCard,
                                                border = BorderStroke(1.dp, palette.glassBorder)
                                            ) {
                                                if (!member.photoUrl.isNullOrBlank()) {
                                                    SubcomposeAsyncImage(
                                                        model = member.photoUrl,
                                                        contentDescription = member.name,
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                } else {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Icon(Icons.Rounded.Person, contentDescription = null, tint = palette.textSecondary)
                                                    }
                                                }
                                            }
                                            Spacer(Modifier.height(6.dp))
                                            Text(
                                                text = member.name,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = palette.textPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            member.character?.let { role ->
                                                Text(
                                                    text = role,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = palette.textSecondary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Related titles
                    if (state.related.isNotEmpty()) {
                        item(key = "related") {
                            Column(
                                modifier = Modifier.padding(vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                SectionHeader(title = stringResource(R.string.details_related))
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    items(state.related.distinctBy { it.id }, key = { it.id }) { item ->
                                        PosterCard(item = item, onClick = { onOpenRelated(item.id) })
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Staff bio modal sheet
    if (state.isLoadingStaff || state.activeStaffSheet != null) {
        ModalBottomSheet(
            onDismissRequest = onDismissStaff,
            containerColor = palette.surface
        ) {
            if (state.isLoadingStaff) {
                Box(modifier = Modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = palette.accent)
                }
            } else {
                state.activeStaffSheet?.let { staff ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .padding(bottom = 32.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Surface(
                                modifier = Modifier.size(64.dp),
                                shape = CircleShape,
                                color = palette.elevatedCard
                            ) {
                                if (!staff.photoUrl.isNullOrBlank()) {
                                    SubcomposeAsyncImage(
                                        model = staff.photoUrl,
                                        contentDescription = staff.name,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Rounded.Person, contentDescription = null, tint = palette.textSecondary)
                                    }
                                }
                            }
                            Column {
                                Text(staff.name, style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
                                if (staff.roles.isNotEmpty()) {
                                    Text(staff.roles.joinToString(" · "), style = MaterialTheme.typography.bodySmall, color = palette.accent)
                                }
                            }
                        }
                        staff.bio?.let { bio ->
                            Text(stringResource(R.string.details_staff_bio), style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                            Text(bio, style = MaterialTheme.typography.bodyMedium, color = palette.textSecondary, maxLines = 6, overflow = TextOverflow.Ellipsis)
                        }
                        if (staff.works.isNotEmpty()) {
                            Text(stringResource(R.string.details_staff_works), style = MaterialTheme.typography.titleSmall, color = palette.textPrimary)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(staff.works.distinctBy { it.id }.take(10), key = { it.id }) { work ->
                                    PosterCard(
                                        item = work,
                                        width = 104.dp,
                                        onClick = {
                                            onDismissStaff()
                                            onOpenRelated(work.id)
                                        }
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

@Composable
private fun MetaPill(text: String, highlight: Boolean = false) {
    val palette = FaaBoxThemeTokens.palette
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (highlight) palette.accent.copy(alpha = 0.2f) else palette.elevatedCard,
        border = BorderStroke(0.5.dp, if (highlight) palette.accent.copy(alpha = 0.5f) else palette.glassBorder)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = if (highlight) FontWeight.Bold else FontWeight.Medium),
            color = if (highlight) palette.accent else palette.textPrimary,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
