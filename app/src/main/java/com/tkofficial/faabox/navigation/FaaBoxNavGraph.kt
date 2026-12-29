package com.tkofficial.faabox.navigation

import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.tkofficial.faabox.core.components.LiquidGlassBottomBar
import com.tkofficial.faabox.core.components.TopLevelDestination
import com.tkofficial.faabox.core.network.DiagnosticLog
import com.tkofficial.faabox.core.theme.FaaBoxThemeTokens
import com.tkofficial.faabox.di.AppContainer
import com.tkofficial.faabox.feature.about.AboutScreen
import com.tkofficial.faabox.feature.details.DetailsScreen
import com.tkofficial.faabox.feature.details.DetailsViewModel
import com.tkofficial.faabox.feature.discover.DiscoverScreen
import com.tkofficial.faabox.feature.discover.DiscoverViewModel
import com.tkofficial.faabox.feature.downloads.DownloadsScreen
import com.tkofficial.faabox.feature.help.HelpScreen
import com.tkofficial.faabox.feature.history.HistoryScreen
import com.tkofficial.faabox.feature.home.HomeScreen
import com.tkofficial.faabox.feature.home.HomeViewModel
import com.tkofficial.faabox.feature.mylist.MyListScreen
import com.tkofficial.faabox.feature.onboarding.OnboardingScreen
import com.tkofficial.faabox.feature.profile.AppStateViewModel
import com.tkofficial.faabox.feature.profile.ProfileScreen
import com.tkofficial.faabox.feature.search.SearchScreen
import com.tkofficial.faabox.feature.search.SearchViewModel
import com.tkofficial.faabox.feature.security.SecurityScreen
import com.tkofficial.faabox.feature.settings.SettingsScreen
import com.tkofficial.faabox.feature.splash.SplashScreen
import kotlinx.coroutines.launch
import java.io.File

object Routes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val DISCOVER = "discover"
    const val MY_LIST = "my_list"
    const val DOWNLOADS = "downloads"
    const val PROFILE = "profile"
    const val SEARCH = "search?q={q}"
    const val DETAILS = "details/{id}"
    const val HISTORY = "history"
    const val SETTINGS = "settings"
    const val SECURITY = "security"
    const val HELP = "help"
    const val ABOUT = "about"
    const val PLAYER = "player?id={id}&title={title}&url={url}&type={type}&poster={poster}&season={season}&episode={episode}"

    fun search(query: String? = null) = "search?q=${encodeArg(query.orEmpty())}"
    fun details(id: String) = "details/${encodeArg(id)}"
    fun player(
        id: String,
        title: String,
        url: String,
        type: String,
        poster: String?,
        season: Int,
        episode: Int
    ): String =
        "player?id=${encodeArg(id)}" +
            "&title=${encodeArg(title)}" +
            "&url=${encodeArg(url)}" +
            "&type=${encodeArg(type)}" +
            "&poster=${encodeArg(poster.orEmpty())}" +
            "&season=$season&episode=$episode"

    private fun encodeArg(value: String): String =
        runCatching { Uri.encode(value) }.getOrDefault("")
}

private fun NavController.safeNavigate(route: String, singleTop: Boolean = true) {
    if (route.isBlank()) return
    runCatching {
        navigate(route) {
            launchSingleTop = singleTop
        }
    }.onFailure {
        DiagnosticLog.record("NAV_ERR", "Failed navigate to $route: ${it.message}")
    }
}

private fun NavController.safeNavigateTopLevel(route: String) {
    if (currentDestination?.route == route) return
    runCatching {
        val startId = graph.findStartDestination().id
        navigate(route) {
            popUpTo(startId) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }.onFailure {
        DiagnosticLog.record("NAV_ERR", "Failed top-level navigate to $route: ${it.message}")
    }
}

private fun NavController.safePopBackStack() {
    runCatching {
        if (previousBackStackEntry != null) {
            popBackStack()
        }
    }.onFailure {
        DiagnosticLog.record("NAV_ERR", "Failed popBackStack: ${it.message}")
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun FaaBoxNavGraph(
    container: AppContainer,
    appVm: AppStateViewModel,
    skipSplash: Boolean = false,
    resumeRoute: String? = null,
    onLanguageChanged: (String) -> Unit = appVm::setLanguage
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val animConfig = FaaBoxThemeTokens.animations

    val prefs by appVm.preferences.collectAsStateWithLifecycle()
    val favorites by appVm.favorites.collectAsStateWithLifecycle()
    val favoriteCount by appVm.favoriteCount.collectAsStateWithLifecycle()
    val history by appVm.watchHistory.collectAsStateWithLifecycle()
    val historyCount by appVm.historyCount.collectAsStateWithLifecycle()
    val downloads by appVm.downloads.collectAsStateWithLifecycle()
    val completedDownloadsCount by appVm.completedDownloadsCount.collectAsStateWithLifecycle()
    val apiHealth by appVm.apiHealth.collectAsStateWithLifecycle()
    val isCheckingHealth by appVm.isCheckingHealth.collectAsStateWithLifecycle()
    val cacheBytes by appVm.cacheSizeBytes.collectAsStateWithLifecycle()

    val showBottomBar = TopLevelDestination.entries.any { it.route == currentRoute }

    val homeVm: HomeViewModel = viewModel(factory = simpleFactory { HomeViewModel(container.repository) })
    val discoverVm: DiscoverViewModel = viewModel(factory = simpleFactory { DiscoverViewModel(container.repository) })
    val searchVm: SearchViewModel = viewModel(factory = simpleFactory { SearchViewModel(container.repository) })

    val enter: EnterTransition = if (animConfig.effectiveTransitions) fadeIn(tween(220)) else EnterTransition.None
    val exit: ExitTransition = if (animConfig.effectiveTransitions) fadeOut(tween(180)) else ExitTransition.None

    val initialStart = when {
        !skipSplash -> Routes.SPLASH
        resumeRoute == Routes.ONBOARDING -> Routes.ONBOARDING
        else -> Routes.HOME
    }

    LaunchedEffect(skipSplash, resumeRoute) {
        if (skipSplash && resumeRoute == Routes.SETTINGS) {
            navController.safeNavigate(Routes.SETTINGS)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = initialStart,
            enterTransition = { enter },
            exitTransition = { exit },
            popEnterTransition = { enter },
            popExitTransition = { exit }
        ) {
            composable(Routes.SPLASH) {
                SplashScreen(
                    onFinished = {
                        if (navController.currentDestination?.route == Routes.SPLASH) {
                            val target = if (prefs.onboardingCompleted) Routes.HOME else Routes.ONBOARDING
                            runCatching {
                                navController.navigate(target) {
                                    popUpTo(Routes.SPLASH) { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                        }
                    }
                )
            }

            composable(Routes.ONBOARDING) {
                OnboardingScreen(
                    languageCode = prefs.languageCode,
                    selectedTheme = prefs.themePreset,
                    onSelectLanguage = onLanguageChanged,
                    onSelectTheme = appVm::setThemePreset,
                    onFinish = {
                        appVm.completeOnboarding()
                        runCatching {
                            navController.navigate(Routes.HOME) {
                                popUpTo(Routes.ONBOARDING) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    }
                )
            }

            composable(Routes.HOME) {
                val state by homeVm.uiState.collectAsStateWithLifecycle()
                HomeScreen(
                    state = state,
                    displayName = prefs.displayName,
                    avatarUri = prefs.avatarUri,
                    onRetry = { homeVm.load(true) },
                    onRefresh = { homeVm.load(true) },
                    onSelectGenre = homeVm::selectGenre,
                    onOpenSearch = { q -> navController.safeNavigate(Routes.search(q)) },
                    onOpenDetails = { id -> if (id.isNotBlank()) navController.safeNavigate(Routes.details(id), singleTop = false) },
                    onOpenDiscover = { genre ->
                        genre?.let { discoverVm.setGenre(it) }
                        navController.safeNavigateTopLevel(Routes.DISCOVER)
                    },
                    onOpenProfile = { navController.safeNavigateTopLevel(Routes.PROFILE) }
                )
            }

            composable(Routes.DISCOVER) {
                val state by discoverVm.uiState.collectAsStateWithLifecycle()
                DiscoverScreen(
                    state = state,
                    onSetGenre = discoverVm::setGenre,
                    onSetCountry = discoverVm::setCountry,
                    onSetYear = discoverVm::setYear,
                    onSetSort = discoverVm::setSort,
                    onResetFilters = discoverVm::resetFilters,
                    onLoadNextPage = discoverVm::loadNextPage,
                    onRetry = discoverVm::retry,
                    onOpenSearch = { navController.safeNavigate(Routes.search()) },
                    onOpenDetails = { id -> if (id.isNotBlank()) navController.safeNavigate(Routes.details(id), singleTop = false) }
                )
            }

            composable(Routes.MY_LIST) {
                MyListScreen(
                    favorites = favorites,
                    onRemove = appVm::removeFavorite,
                    onOpenDetails = { id -> if (id.isNotBlank()) navController.safeNavigate(Routes.details(id), singleTop = false) },
                    onExploreDiscover = { navController.safeNavigateTopLevel(Routes.DISCOVER) }
                )
            }

            composable(Routes.DOWNLOADS) {
                val scope = rememberCoroutineScope()
                val ctx = LocalContext.current
                val errorGenericMsg = stringResource(R.string.state_error_generic)
                DownloadsScreen(
                    downloads = downloads,
                    onPause = { container.downloadController.pause(it) },
                    onResume = { entity -> scope.launch { container.downloadController.resume(entity) } },
                    onCancel = { container.downloadController.cancel(it) },
                    onDelete = { entity -> scope.launch { container.downloadController.delete(entity) } },
                    onPlayLocal = { entity ->
                        val localPath = entity.localFilePath ?: return@DownloadsScreen
                        val file = File(localPath)
                        if (!runCatching { file.exists() }.getOrDefault(false)) {
                            runCatching {
                                Toast.makeText(ctx, errorGenericMsg, Toast.LENGTH_SHORT).show()
                            }
                            return@DownloadsScreen
                        }
                        val uri = Uri.fromFile(file).toString()
                        navController.safeNavigate(
                            Routes.player(entity.mediaId, entity.title, uri, "movie", entity.posterUrl, 0, 0)
                        )
                    }
                )
            }

            composable(Routes.PROFILE) {
                ProfileScreen(
                    displayName = prefs.displayName,
                    avatarUri = prefs.avatarUri,
                    savedCount = favoriteCount,
                    historyCount = historyCount,
                    downloadsCount = completedDownloadsCount,
                    onUpdateName = appVm::setDisplayName,
                    onUpdateAvatar = appVm::saveAvatarFromPicker,
                    onOpenHistory = { navController.safeNavigate(Routes.HISTORY) },
                    onOpenMyList = { navController.safeNavigateTopLevel(Routes.MY_LIST) },
                    onOpenDownloads = { navController.safeNavigateTopLevel(Routes.DOWNLOADS) },
                    onOpenSettings = { navController.safeNavigate(Routes.SETTINGS) },
                    onOpenSecurity = { navController.safeNavigate(Routes.SECURITY) },
                    onOpenHelp = { navController.safeNavigate(Routes.HELP) },
                    onOpenAbout = { navController.safeNavigate(Routes.ABOUT) }
                )
            }

            composable(
                route = Routes.SEARCH,
                arguments = listOf(navArgument("q") { type = NavType.StringType; defaultValue = "" })
            ) { entry ->
                val initialQuery = entry.arguments?.getString("q").orEmpty()
                LaunchedEffect(initialQuery) {
                    if (initialQuery.isNotBlank()) searchVm.submitQuery(initialQuery)
                }
                val state by searchVm.uiState.collectAsStateWithLifecycle()
                val recent by searchVm.recentSearches.collectAsStateWithLifecycle()
                SearchScreen(
                    state = state,
                    recentSearches = recent,
                    onQueryChange = searchVm::onQueryChange,
                    onSubmit = searchVm::submitQuery,
                    onClearQuery = searchVm::clearQuery,
                    onRemoveRecent = searchVm::removeRecent,
                    onClearHistory = searchVm::clearHistory,
                    onBack = { navController.safePopBackStack() },
                    onOpenDetails = { id -> if (id.isNotBlank()) navController.safeNavigate(Routes.details(id), singleTop = false) }
                )
            }

            composable(
                route = Routes.DETAILS,
                arguments = listOf(navArgument("id") { type = NavType.StringType; defaultValue = "" })
            ) { entry ->
                val titleId = entry.arguments?.getString("id").orEmpty()
                val detailsVm: DetailsViewModel = viewModel(
                    key = "details_$titleId",
                    factory = simpleFactory { DetailsViewModel(titleId, container.repository) }
                )
                val state by detailsVm.uiState.collectAsStateWithLifecycle()
                val isFav by detailsVm.isFavorite.collectAsStateWithLifecycle()
                val scope = rememberCoroutineScope()
                val ctx = LocalContext.current
                val startedMsg = stringResource(R.string.download_started)
                val dupMsg = stringResource(R.string.download_duplicate)
                val failMsg = stringResource(R.string.state_error_generic)
                DetailsScreen(
                    state = state,
                    isFavorite = isFav,
                    onBack = { navController.safePopBackStack() },
                    onRetry = detailsVm::load,
                    onToggleFavorite = detailsVm::toggleFavorite,
                    onPlay = { title, url, type, poster, season, episode ->
                        navController.safeNavigate(Routes.player(titleId, title, url, type, poster, season, episode))
                    },
                    onDownload = { mediaId, title, poster, season, episode ->
                        scope.launch {
                            val result = runCatching {
                                container.downloadController.enqueue(mediaId, title, poster, season, episode)
                            }
                            val msg = when {
                                result.isFailure -> failMsg
                                result.getOrNull() == true -> startedMsg
                                else -> dupMsg
                            }
                            runCatching {
                                Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    onSelectSeason = detailsVm::selectSeason,
                    onSelectEpisode = detailsVm::selectEpisode,
                    onOpenStaff = detailsVm::openStaff,
                    onDismissStaff = detailsVm::closeStaffSheet,
                    onOpenRelated = { id -> if (id.isNotBlank()) navController.safeNavigate(Routes.details(id), singleTop = false) }
                )
            }

            composable(
                route = Routes.PLAYER,
                arguments = listOf(
                    navArgument("id") { type = NavType.StringType; defaultValue = "" },
                    navArgument("title") { type = NavType.StringType; defaultValue = "" },
                    navArgument("url") { type = NavType.StringType; defaultValue = "" },
                    navArgument("type") { type = NavType.StringType; defaultValue = "movie" },
                    navArgument("poster") { type = NavType.StringType; defaultValue = "" },
                    navArgument("season") { type = NavType.IntType; defaultValue = 0 },
                    navArgument("episode") { type = NavType.IntType; defaultValue = 0 }
                )
            ) { entry ->
                val args = entry.arguments
                com.tkofficial.faabox.player.FaaBoxPlayerScreen(
                    mediaId = args?.getString("id").orEmpty(),
                    title = args?.getString("title").orEmpty(),
                    sourceUrl = args?.getString("url").orEmpty(),
                    mediaType = args?.getString("type").orEmpty().ifBlank { "movie" },
                    posterUrl = args?.getString("poster")?.takeIf { it.isNotBlank() },
                    season = args?.getInt("season") ?: 0,
                    episode = args?.getInt("episode") ?: 0,
                    repository = container.repository,
                    onBack = { navController.safePopBackStack() }
                )
            }

            composable(Routes.HISTORY) {
                HistoryScreen(
                    items = history,
                    onBack = { navController.safePopBackStack() },
                    onRemove = appVm::removeHistoryItem,
                    onClearAll = appVm::clearWatchHistory,
                    onOpenDetails = { id -> if (id.isNotBlank()) navController.safeNavigate(Routes.details(id), singleTop = false) }
                )
            }

            composable(Routes.SETTINGS) {
                LaunchedEffect(Unit) { appVm.refreshCacheSize() }
                SettingsScreen(
                    prefs = prefs,
                    cacheBytes = cacheBytes,
                    onBack = { navController.safePopBackStack() },
                    onSelectTheme = appVm::setThemePreset,
                    onToggleCustomAccent = appVm::setUseCustomAccent,
                    onSelectCustomAccent = appVm::setCustomAccentColor,
                    onSetReducedEffects = appVm::setReducedEffects,
                    onSetAnimFlag = appVm::setAnimFlag,
                    onSelectLanguage = onLanguageChanged,
                    onSelectQuality = appVm::setPreferredQuality,
                    onSetAutoplay = appVm::setAutoplayNext,
                    onSetSubtitles = appVm::setSubtitlesEnabled,
                    onSetWifiOnly = appVm::setWifiOnlyDownloads,
                    onSetMaxConcurrent = appVm::setMaxConcurrentDownloads,
                    onClearCache = appVm::clearCache,
                    onClearSearchHistory = appVm::clearSearchHistory,
                    onClearWatchHistory = appVm::clearWatchHistory,
                    onOpenSecurity = { navController.safeNavigate(Routes.SECURITY) },
                    onOpenAbout = { navController.safeNavigate(Routes.ABOUT) }
                )
            }

            composable(Routes.SECURITY) {
                SecurityScreen(
                    pinEnabled = prefs.pinEnabled,
                    onBack = { navController.safePopBackStack() },
                    onSetPin = appVm::setPin,
                    onRemovePin = appVm::removePin
                )
            }

            composable(Routes.HELP) {
                HelpScreen(
                    health = apiHealth,
                    isChecking = isCheckingHealth,
                    onCheckHealth = appVm::refreshHealth,
                    onBack = { navController.safePopBackStack() }
                )
            }

            composable(Routes.ABOUT) {
                AboutScreen(onBack = { navController.safePopBackStack() })
            }
        }

        if (showBottomBar) {
            LiquidGlassBottomBar(
                currentRoute = currentRoute,
                onSelect = { dest -> navController.safeNavigateTopLevel(dest.route) },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

@Suppress("UNCHECKED_CAST")
fun <T : ViewModel> simpleFactory(create: () -> T): ViewModelProvider.Factory =
    object : ViewModelProvider.Factory {
        override fun <VM : ViewModel> create(modelClass: Class<VM>): VM = create() as VM
    }
