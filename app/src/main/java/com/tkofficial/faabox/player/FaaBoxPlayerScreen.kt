package com.tkofficial.faabox.player

import android.app.Activity
import android.app.PictureInPictureParams
import android.content.Context
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.util.Rational
import java.util.UUID
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Subtitles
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
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.ui.CaptionStyleCompat
import androidx.media3.ui.PlayerView
import com.example.R
import com.tkofficial.faabox.core.extensions.findActivity
import com.tkofficial.faabox.core.network.DiagnosticLog
import com.tkofficial.faabox.core.theme.FaaBoxThemeTokens
import com.tkofficial.faabox.data.repository.FaaBoxRepository
import kotlinx.coroutines.delay
import java.util.Locale

@OptIn(UnstableApi::class)
@ExperimentalMaterial3Api
@kotlin.OptIn(ExperimentalLayoutApi::class)
@Composable
fun FaaBoxPlayerScreen(
    mediaId: String,
    title: String,
    sourceUrl: String,
    mediaType: String,
    posterUrl: String?,
    season: Int,
    episode: Int,
    repository: FaaBoxRepository,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val lifecycleOwner = LocalLifecycleOwner.current
    val palette = FaaBoxThemeTokens.palette
    val audioManager = remember(context) { context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager }
    val supportsPip = remember(activity) {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            activity?.packageManager?.hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE) == true
    }
    val brightnessLabel = stringResource(R.string.player_brightness)
    val volumeLabel = stringResource(R.string.player_volume)

    var isPlaying by remember { mutableStateOf(true) }
    var isBuffering by remember { mutableStateOf(true) }
    var positionMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(0L) }
    var controlsVisible by remember { mutableStateOf(true) }
    var isLocked by remember { mutableStateOf(false) }
    var isLandscape by remember { mutableStateOf(false) }
    var playbackSpeed by remember { mutableFloatStateOf(1.0f) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var subtitleSizeSp by remember { mutableFloatStateOf(18f) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var gestureHud by remember { mutableStateOf<String?>(null) }
    var externalSubUri by remember { mutableStateOf<Uri?>(null) }
    var resumeApplied by remember { mutableStateOf(false) }

    var isReleased by remember { mutableStateOf(false) }

    val exoPlayer = remember(sourceUrl) {
        runCatching {
            ExoPlayer.Builder(context).build().apply {
                if (sourceUrl.isNotBlank()) {
                    val mime = when {
                        sourceUrl.contains(".m3u8", true) -> MimeTypes.APPLICATION_M3U8
                        sourceUrl.contains(".mpd", true) -> MimeTypes.APPLICATION_MPD
                        else -> MimeTypes.VIDEO_MP4
                    }
                    val item = MediaItem.Builder()
                        .setUri(sourceUrl)
                        .setMimeType(mime)
                        .setMediaMetadata(
                            MediaMetadata.Builder()
                                .setTitle(title)
                                .build()
                        )
                        .build()
                    setMediaItem(item)
                    playWhenReady = true
                    prepare()
                }
            }
        }.onFailure { err ->
            DiagnosticLog.record("PLAYER_INIT_ERR", "${err.javaClass.simpleName}: ${err.message}")
            errorMsg = err.localizedMessage ?: "Unable to initialize player"
            isBuffering = false
        }.getOrNull()
    }

    LaunchedEffect(sourceUrl) {
        if (sourceUrl.isBlank()) {
            errorMsg = "Playback source unavailable"
            isBuffering = false
        }
    }

    val mediaSession = remember(exoPlayer) {
        exoPlayer?.let { player ->
            runCatching {
                MediaSession.Builder(context, player)
                    .setId("faabox_session_${mediaId}_${UUID.randomUUID().toString().take(8)}")
                    .build()
            }.onFailure { err ->
                DiagnosticLog.record("MEDIA_SESSION_ERR", "${err.javaClass.simpleName}: ${err.message}")
            }.getOrNull()
        }
    }

    // External subtitle SAF picker (.srt / .vtt)
    val subtitlePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        val player = exoPlayer ?: return@rememberLauncherForActivityResult
        if (uri != null && !isReleased) {
            runCatching {
                externalSubUri = uri
                val mime = if (uri.toString().lowercase(Locale.US).endsWith(".vtt")) {
                    MimeTypes.TEXT_VTT
                } else {
                    MimeTypes.APPLICATION_SUBRIP
                }
                val pos = player.currentPosition.coerceAtLeast(0L)
                val subConfig = MediaItem.SubtitleConfiguration.Builder(uri)
                    .setMimeType(mime)
                    .setLanguage("und")
                    .setSelectionFlags(C.SELECTION_FLAG_DEFAULT)
                    .build()
                val updated = MediaItem.Builder()
                    .setUri(sourceUrl)
                    .setSubtitleConfigurations(listOf(subConfig))
                    .build()
                player.setMediaItem(updated, pos)
                player.prepare()
                player.playWhenReady = true
            }.onFailure { err ->
                DiagnosticLog.record("SUB_ERR", "${err.javaClass.simpleName}: ${err.message}")
            }
        }
    }

    // Resume saved position from Room
    LaunchedEffect(mediaId, exoPlayer) {
        val player = exoPlayer ?: return@LaunchedEffect
        if (!resumeApplied && !isReleased) {
            val saved = runCatching { repository.getWatchProgress(mediaId) }.getOrNull()
            if (saved != null && saved.positionMs > 2000L && !saved.completed && !isReleased) {
                runCatching { player.seekTo(saved.positionMs) }
            }
            resumeApplied = true
        }
    }

    // Player listener
    DisposableEffect(exoPlayer) {
        val player = exoPlayer ?: return@DisposableEffect onDispose {}
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
                if (playbackState == Player.STATE_READY) {
                    durationMs = player.duration.coerceAtLeast(0L)
                    errorMsg = null
                }
            }
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }
            override fun onPlayerError(error: PlaybackException) {
                DiagnosticLog.record("PLAYER_ERR", "${error.errorCodeName}: ${error.message}")
                errorMsg = error.localizedMessage ?: error.errorCodeName
                isBuffering = false
            }
        }
        player.addListener(listener)
        onDispose {
            runCatching { player.removeListener(listener) }
        }
    }

    // Lifecycle pause/release
    DisposableEffect(lifecycleOwner, exoPlayer) {
        val obs = LifecycleEventObserver { _, event ->
            val inPip = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                activity?.isInPictureInPictureMode == true
            if (event == Lifecycle.Event.ON_STOP && !inPip && !isReleased) {
                runCatching { exoPlayer?.pause() }
            }
        }
        lifecycleOwner.lifecycle.addObserver(obs)
        onDispose {
            isReleased = true
            lifecycleOwner.lifecycle.removeObserver(obs)
            // Restore portrait orientation when leaving player
            runCatching { activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED }
            runCatching { mediaSession?.release() }
            runCatching { exoPlayer?.release() }
        }
    }

    // Progress polling & Room watch-progress save
    LaunchedEffect(exoPlayer) {
        val player = exoPlayer ?: return@LaunchedEffect
        var tick = 0
        while (!isReleased) {
            runCatching {
                positionMs = player.currentPosition.coerceAtLeast(0L)
                durationMs = player.duration.coerceAtLeast(0L)
            }
            if (durationMs > 0L && tick % 5 == 0 && positionMs > 1000L && !isReleased) {
                runCatching {
                    repository.saveWatchProgress(
                        id = mediaId,
                        type = mediaType,
                        title = title,
                        posterUrl = posterUrl,
                        positionMs = positionMs,
                        durationMs = durationMs,
                        season = season,
                        episode = episode
                    )
                }
            }
            tick++
            delay(1000L)
        }
    }

    // Auto-hide controls after inactivity
    LaunchedEffect(controlsVisible, isPlaying, showSettingsSheet) {
        if (controlsVisible && isPlaying && !showSettingsSheet && !isLocked) {
            delay(4000L)
            controlsVisible = false
        }
    }

    // Clear gesture HUD quickly
    LaunchedEffect(gestureHud) {
        if (gestureHud != null) {
            delay(900L)
            gestureHud = null
        }
    }

    BackHandler {
        if (isLandscape) {
            isLandscape = false
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        } else {
            onBack()
        }
    }

    val isRemoteApiSource = sourceUrl.contains("/api/media/")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(isLocked) {
                detectTapGestures(
                    onTap = { controlsVisible = !controlsVisible },
                    onDoubleTap = { offset ->
                        if (!isLocked && !isReleased) {
                            exoPlayer?.let { player ->
                                val delta = if (offset.x < size.width / 2f) -10_000L else 10_000L
                                runCatching {
                                    player.seekTo((player.currentPosition + delta).coerceIn(0L, durationMs.coerceAtLeast(0L)))
                                }
                                gestureHud = if (delta < 0) "-10s" else "+10s"
                            }
                        }
                    }
                )
            }
            .pointerInput(isLocked) {
                detectVerticalDragGestures { change, dragAmount ->
                    if (isLocked) return@detectVerticalDragGestures
                    change.consume()
                    val isLeft = change.position.x < size.width / 2f
                    if (isLeft && activity != null) {
                        runCatching {
                            val lp = activity.window.attributes
                            val curr = if (lp.screenBrightness < 0f) 0.5f else lp.screenBrightness
                            val next = (curr - dragAmount / 600f).coerceIn(0.05f, 1.0f)
                            lp.screenBrightness = next
                            activity.window.attributes = lp
                            gestureHud = "$brightnessLabel ${(next * 100).toInt()}%"
                        }
                    } else if (audioManager != null) {
                        runCatching {
                            val max = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                            val curr = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
                            val dir = if (dragAmount < 0) 1 else -1
                            val next = (curr + dir).coerceIn(0, max)
                            if (next != curr) audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, next, 0)
                            gestureHud = "$volumeLabel ${(next * 100 / max.coerceAtLeast(1))}%"
                        }
                    }
                }
            }
    ) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = exoPlayer
                    useController = false
                    layoutParams = FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    subtitleView?.setStyle(
                        CaptionStyleCompat(
                            android.graphics.Color.WHITE,
                            android.graphics.Color.argb(140, 0, 0, 0),
                            android.graphics.Color.TRANSPARENT,
                            CaptionStyleCompat.EDGE_TYPE_OUTLINE,
                            android.graphics.Color.BLACK,
                            null
                        )
                    )
                }
            },
            update = { view ->
                if (!isReleased) {
                    view.player = exoPlayer
                    view.subtitleView?.setFixedTextSize(android.util.TypedValue.COMPLEX_UNIT_SP, subtitleSizeSp)
                }
            },
            onRelease = { view ->
                view.player = null
            },
            modifier = Modifier.fillMaxSize().testTag("player_surface")
        )

        if (isBuffering && errorMsg == null) {
            CircularProgressIndicator(
                color = palette.accent,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        // Error overlay with Retry
        errorMsg?.let { err ->
            Box(
                modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.8f)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(24.dp)
                ) {
                    Text(stringResource(R.string.player_error_title), style = MaterialTheme.typography.titleLarge, color = Color.White)
                    Text(err, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.8f))
                    Button(
                        onClick = {
                            if (exoPlayer != null && !isReleased) {
                                errorMsg = null
                                runCatching {
                                    exoPlayer.prepare()
                                    exoPlayer.play()
                                }
                            } else {
                                onBack()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = palette.onAccent)
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null)
                        Spacer(Modifier.size(6.dp))
                        Text(stringResource(R.string.action_retry))
                    }
                }
            }
        }

        // Gesture HUD
        gestureHud?.let { hud ->
            Surface(
                modifier = Modifier.align(Alignment.Center),
                shape = RoundedCornerShape(14.dp),
                color = Color.Black.copy(alpha = 0.72f)
            ) {
                Text(
                    text = hud,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                )
            }
        }

        // Overlay controls
        AnimatedVisibility(
            visible = controlsVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            if (isLocked) {
                Box(
                    modifier = Modifier.fillMaxSize().statusBarsPadding().padding(16.dp),
                    contentAlignment = Alignment.TopEnd
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.65f),
                        modifier = Modifier.size(48.dp).clickable { isLocked = false }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.LockOpen, contentDescription = stringResource(R.string.player_locked), tint = palette.accent)
                        }
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0f to Color.Black.copy(alpha = 0.72f),
                                0.25f to Color.Transparent,
                                0.72f to Color.Transparent,
                                1f to Color.Black.copy(alpha = 0.85f)
                            )
                        )
                ) {
                    // Top Bar
                    Column(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(horizontal = 8.dp, vertical = 8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = onBack, modifier = Modifier.testTag("player_back_button")) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = stringResource(R.string.action_back), tint = Color.White)
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (season > 0 && episode > 0) {
                                    Text("S${season} · E${episode}", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.8f))
                                }
                            }
                            IconButton(onClick = { isLocked = true }) {
                                Icon(Icons.Rounded.Lock, contentDescription = stringResource(R.string.player_locked), tint = Color.White)
                            }
                            if (supportsPip && activity != null) {
                                IconButton(
                                    onClick = {
                                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                            runCatching {
                                                activity.enterPictureInPictureMode(
                                                    PictureInPictureParams.Builder()
                                                        .setAspectRatio(Rational(16, 9))
                                                        .build()
                                                )
                                            }
                                        }
                                    }
                                ) {
                                    Icon(Icons.Rounded.PictureInPictureAlt, contentDescription = stringResource(R.string.player_pip), tint = Color.White)
                                }
                            }
                        }
                        if (isRemoteApiSource) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color.Black.copy(alpha = 0.5f),
                                modifier = Modifier.padding(horizontal = 12.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.player_preview_notice),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.warning,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    // Center transport
                    Row(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalArrangement = Arrangement.spacedBy(28.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.55f),
                            modifier = Modifier.size(54.dp)
                        ) {
                            IconButton(onClick = {
                                if (!isReleased) runCatching {
                                    exoPlayer?.let { it.seekTo((it.currentPosition - 10_000L).coerceAtLeast(0L)) }
                                }
                            }) {
                                Icon(Icons.Rounded.Replay10, contentDescription = "-10s", tint = Color.White, modifier = Modifier.size(30.dp))
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = palette.accent,
                            modifier = Modifier.size(68.dp).testTag("player_play_pause")
                        ) {
                            IconButton(onClick = {
                                if (!isReleased) runCatching {
                                    exoPlayer?.let { if (it.isPlaying) it.pause() else it.play() }
                                }
                            }) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = stringResource(R.string.action_play),
                                    tint = palette.onAccent,
                                    modifier = Modifier.size(38.dp)
                                )
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.55f),
                            modifier = Modifier.size(54.dp)
                        ) {
                            IconButton(onClick = {
                                if (!isReleased) runCatching {
                                    exoPlayer?.let { it.seekTo((it.currentPosition + 10_000L).coerceAtMost(durationMs.coerceAtLeast(0L))) }
                                }
                            }) {
                                Icon(Icons.Rounded.Forward10, contentDescription = "+10s", tint = Color.White, modifier = Modifier.size(30.dp))
                            }
                        }
                    }

                    // Bottom bar
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Slider(
                            value = if (durationMs > 0L) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f,
                            onValueChange = { frac ->
                                if (durationMs > 0L && !isReleased) runCatching {
                                    exoPlayer?.seekTo((frac * durationMs).toLong())
                                }
                            },
                            colors = SliderDefaults.colors(
                                thumbColor = palette.accent,
                                activeTrackColor = palette.accent,
                                inactiveTrackColor = Color.White.copy(alpha = 0.35f)
                            )
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${formatTime(positionMs)} / ${formatTime(durationMs)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = { runCatching { subtitlePicker.launch(arrayOf("*/*")) } }) {
                                    Icon(Icons.Rounded.Subtitles, contentDescription = stringResource(R.string.player_import_subtitle), tint = if (externalSubUri != null) palette.accent else Color.White)
                                }
                                IconButton(onClick = { showSettingsSheet = true }) {
                                    Icon(Icons.Rounded.Settings, contentDescription = stringResource(R.string.player_settings), tint = Color.White)
                                }
                                IconButton(
                                    onClick = {
                                        isLandscape = !isLandscape
                                        runCatching {
                                            activity?.requestedOrientation = if (isLandscape) {
                                                ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                                            } else {
                                                ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                                            }
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (isLandscape) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                                        contentDescription = stringResource(R.string.player_fullscreen),
                                        tint = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSettingsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSettingsSheet = false },
            containerColor = palette.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(stringResource(R.string.player_settings), style = MaterialTheme.typography.titleLarge, color = palette.textPrimary)
                Text(stringResource(R.string.player_speed), style = MaterialTheme.typography.titleSmall, color = palette.textSecondary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f).forEach { speed ->
                        FilterChip(
                            selected = playbackSpeed == speed,
                            onClick = {
                                playbackSpeed = speed
                                if (!isReleased) runCatching { exoPlayer?.setPlaybackSpeed(speed) }
                            },
                            label = { Text("${speed}x") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.accent,
                                selectedLabelColor = palette.onAccent
                            )
                        )
                    }
                }
                Text(stringResource(R.string.player_subtitle_size), style = MaterialTheme.typography.titleSmall, color = palette.textSecondary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(14f to "S", 18f to "M", 22f to "L", 26f to "XL").forEach { (sp, label) ->
                        FilterChip(
                            selected = subtitleSizeSp == sp,
                            onClick = { subtitleSizeSp = sp },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = palette.accent,
                                selectedLabelColor = palette.onAccent
                            )
                        )
                    }
                }
                Button(
                    onClick = {
                        showSettingsSheet = false
                        runCatching { subtitlePicker.launch(arrayOf("*/*")) }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = palette.elevatedCard, contentColor = palette.textPrimary),
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Icon(Icons.Rounded.Subtitles, contentDescription = null, tint = palette.accent)
                    Spacer(Modifier.size(8.dp))
                    Text(stringResource(R.string.player_import_subtitle))
                }
            }
        }
    }
}

private fun formatTime(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val h = totalSec / 3600L
    val m = (totalSec % 3600L) / 60L
    val s = totalSec % 60L
    return if (h > 0) String.format(Locale.US, "%d:%02d:%02d", h, m, s)
    else String.format(Locale.US, "%02d:%02d", m, s)
}
