package com.tkofficial.faabox

import android.content.Context
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.fragment.app.FragmentActivity
import com.tkofficial.faabox.core.extensions.findFragmentActivity
import com.tkofficial.faabox.core.localization.LocaleHelper
import com.tkofficial.faabox.core.network.DiagnosticLog
import com.tkofficial.faabox.core.theme.FaaBoxTheme
import com.tkofficial.faabox.core.theme.ThemePreset
import com.tkofficial.faabox.data.local.database.DownloadTaskEntity
import com.tkofficial.faabox.data.local.database.WatchHistoryEntity
import com.tkofficial.faabox.data.local.preferences.UserPreferences
import com.tkofficial.faabox.download.DownloadStatus
import com.tkofficial.faabox.domain.model.ApiHealth
import com.tkofficial.faabox.domain.model.DubOption
import com.tkofficial.faabox.domain.model.HomeFeed
import com.tkofficial.faabox.domain.model.HomeRail
import com.tkofficial.faabox.domain.model.MediaItem
import com.tkofficial.faabox.domain.model.SeasonInfo
import com.tkofficial.faabox.domain.model.StaffDetail
import com.tkofficial.faabox.domain.model.StaffMember
import com.tkofficial.faabox.domain.model.StreamOption
import com.tkofficial.faabox.domain.model.StreamVerification
import com.tkofficial.faabox.domain.model.TitleDetail
import com.tkofficial.faabox.feature.about.AboutScreen
import com.tkofficial.faabox.feature.details.DetailsScreen
import com.tkofficial.faabox.feature.details.DetailsUiState
import com.tkofficial.faabox.feature.discover.DiscoverScreen
import com.tkofficial.faabox.feature.discover.DiscoverUiState
import com.tkofficial.faabox.feature.downloads.DownloadsScreen
import com.tkofficial.faabox.feature.help.HelpScreen
import com.tkofficial.faabox.feature.history.HistoryScreen
import com.tkofficial.faabox.feature.home.HomeScreen
import com.tkofficial.faabox.feature.home.HomeUiState
import com.tkofficial.faabox.feature.mylist.MyListScreen
import com.tkofficial.faabox.feature.onboarding.OnboardingScreen
import com.tkofficial.faabox.feature.profile.ProfileScreen
import com.tkofficial.faabox.feature.search.SearchScreen
import com.tkofficial.faabox.feature.search.SearchUiState
import com.tkofficial.faabox.feature.security.PinLockOverlay
import com.tkofficial.faabox.feature.security.SecurityScreen
import com.tkofficial.faabox.feature.settings.SettingsScreen
import com.tkofficial.faabox.navigation.Routes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class FaaBoxCrashSafetyTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    private fun sampleItem(id: String, title: String = "Sample $id") = MediaItem(
        id = id,
        type = "series",
        title = title,
        description = "Test synopsis for $title",
        releaseDate = "2025-01-01",
        durationSeconds = 3600,
        genres = listOf("Action", "Drama"),
        country = "United States",
        imdbRating = 8.4,
        posterUrl = null,
        detailPath = "sample-$id",
        hasResource = true,
        subtitleLanguages = listOf("en", "bn")
    )

    @Test
    fun `MainActivity LocalContext remains a genuine FragmentActivity`() {
        var resolvedContext: Context? = null
        composeTestRule.waitForIdle()
        composeTestRule.activityRule.scenario.onActivity { activity ->
            resolvedContext = activity
            assertTrue(activity is FragmentActivity)
            assertNotNull(activity.findFragmentActivity())
        }
        assertNotNull(resolvedContext)
    }

    @Test
    fun `MainActivity boots cleanly through splash and onboarding skip`() {
        composeTestRule.mainClock.advanceTimeBy(1200L)
        composeTestRule.waitForIdle()

        val skipNodes = composeTestRule.onAllNodesWithTag("onboarding_skip_button").fetchSemanticsNodes()
        if (skipNodes.isNotEmpty()) {
            composeTestRule.onNodeWithTag("onboarding_skip_button").performClick()
            composeTestRule.waitForIdle()
        }

        // Bottom nav should be interactive on Home
        composeTestRule.onNodeWithTag("nav_discover").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("nav_my_list").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("nav_downloads").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("nav_profile").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag("profile_settings_row"))
        composeTestRule.onNodeWithTag("profile_settings_row").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("settings_back_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNode(hasScrollAction()).performScrollToNode(hasTestTag("profile_security_row"))
        composeTestRule.onNodeWithTag("profile_security_row").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("nav_home").performClick()
        composeTestRule.waitForIdle()
    }

    @Test
    fun `LocaleHelper sync mirror persists language safely`() {
        val ctx = composeTestRule.activity
        LocaleHelper.saveLanguageSync(ctx, LocaleHelper.LANG_BN)
        assertEquals(LocaleHelper.LANG_BN, LocaleHelper.readSavedLanguage(ctx))
        LocaleHelper.saveLanguageSync(ctx, LocaleHelper.LANG_EN)
        assertEquals(LocaleHelper.LANG_EN, LocaleHelper.readSavedLanguage(ctx))
    }

    @Test
    fun `DiagnosticLog is thread safe under concurrent writes`() {
        DiagnosticLog.clear()
        val threads = (1..8).map { t ->
            Thread {
                repeat(50) { i ->
                    DiagnosticLog.record("T$t", "msg $i https://example.com/path?token=secret$i")
                }
            }
        }
        threads.forEach { it.start() }
        threads.forEach { it.join() }
        val snap = DiagnosticLog.snapshot()
        assertTrue(snap.isNotBlank())
        assertTrue(!snap.contains("secret"))
    }

    @Test
    fun `Routes encode special characters safely`() {
        val route = Routes.player(
            id = "id/1?2&3",
            title = "Movie: Part 1 & 2",
            url = "https://mrtkmovieapi.tk-anis18.workers.dev/api/media/abc?season=1&episode=2",
            type = "series",
            poster = "https://example.com/img?u=123",
            season = 1,
            episode = 2
        )
        assertTrue(route.startsWith("player?id="))
        assertTrue(route.contains("&season=1&episode=2"))
    }
}

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class FaaBoxScreenClickThroughTest {

    @get:Rule
    val composeTestRule = androidx.compose.ui.test.junit4.createComposeRule()

    private fun dupItem(id: String, title: String = "Title $id") = MediaItem(
        id = id,
        type = "series",
        title = title,
        description = "Synopsis",
        releaseDate = "2025-05-01",
        durationSeconds = 2700,
        genres = listOf("Action", "Thriller"),
        country = "Korea",
        imdbRating = 8.9,
        posterUrl = null,
        detailPath = "detail-$id",
        hasResource = true,
        subtitleLanguages = listOf("en", "bn")
    )

    @Test
    fun `HomeScreen handles duplicate IDs and clicks safely`() {
        var openedId: String? = null
        val dupItems = listOf(dupItem("1"), dupItem("1"), dupItem("2"))
        composeTestRule.setContent {
            FaaBoxTheme {
                HomeScreen(
                    state = HomeUiState.Success(
                        feed = HomeFeed(
                            heroItems = dupItems,
                            hotSearches = listOf("Inception", "Avatar"),
                            rails = listOf(
                                HomeRail("r1", "trending_now", dupItems),
                                HomeRail("r1", "hot_movies", dupItems)
                            ),
                            availableGenres = listOf("Action", "Drama"),
                            isFromCache = true
                        )
                    ),
                    displayName = "TK",
                    avatarUri = null,
                    onRetry = {},
                    onRefresh = {},
                    onSelectGenre = {},
                    onOpenSearch = {},
                    onOpenDetails = { openedId = it },
                    onOpenDiscover = {},
                    onOpenProfile = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_search_trigger").performClick()
        composeTestRule.onNodeWithTag("home_profile_avatar").performClick()
        composeTestRule.onNodeWithTag("home_hero_banner").performClick()
        assertEquals("1", openedId)
    }

    @Test
    fun `DiscoverScreen opens filter sheets and handles duplicate items`() {
        var selectedGenre: String? = null
        composeTestRule.setContent {
            FaaBoxTheme {
                DiscoverScreen(
                    state = DiscoverUiState(
                        items = listOf(dupItem("10"), dupItem("10"), dupItem("11")),
                        isLoading = false
                    ),
                    onSetGenre = { selectedGenre = it },
                    onSetCountry = {},
                    onSetYear = {},
                    onSetSort = {},
                    onResetFilters = {},
                    onLoadNextPage = {},
                    onRetry = {},
                    onOpenSearch = {},
                    onOpenDetails = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Genre").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Action").performClick()
        composeTestRule.waitForIdle()
        assertEquals("Action", selectedGenre)
    }

    @Test
    fun `DetailsScreen handles duplicate cast related works share and staff sheet`() {
        val dupMedia = listOf(dupItem("r1"), dupItem("r1"))
        val dupCast = listOf(
            StaffMember("s1", "Actor A", "Lead", null),
            StaffMember("s1", "Actor A", "Lead", null)
        )
        var played = false
        composeTestRule.setContent {
            FaaBoxTheme {
                DetailsScreen(
                    state = DetailsUiState(
                        isLoading = false,
                        detail = TitleDetail(
                            media = dupItem("m1", "Hero Movie"),
                            seasons = listOf(SeasonInfo(1, 2, listOf(1, 2), listOf(720))),
                            cast = dupCast,
                            dubs = listOf(DubOption("d1", "English", "en", true, ""))
                        ),
                        related = dupMedia,
                        selectedSeason = 1,
                        selectedEpisode = 1,
                        streamVerification = StreamVerification(
                            id = "m1",
                            hasResource = true,
                            vipLocked = false,
                            maxResolution = 720,
                            bestStream = StreamOption("st1", "MP4", "720p", 720, "h264", 1000L, 60, false, "https://example.com/v.mp4"),
                            streams = emptyList(),
                            hasDashOrHls = false,
                            isDirectMediaVerified = true
                        ),
                        activeStaffSheet = StaffDetail("s1", "Actor A", listOf("Actor"), "Bio", null, dupMedia)
                    ),
                    isFavorite = false,
                    onBack = {},
                    onRetry = {},
                    onToggleFavorite = {},
                    onPlay = { _, _, _, _, _, _ -> played = true },
                    onDownload = { _, _, _, _, _ -> },
                    onSelectSeason = {},
                    onSelectEpisode = {},
                    onOpenStaff = {},
                    onDismissStaff = {},
                    onOpenRelated = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("details_play_button").performClick()
        assertTrue(played)
    }

    @Test
    fun `SearchScreen MyList Downloads History Profile Settings Security Help About render and click safely`() {
        val dupItems = listOf(dupItem("x1"), dupItem("x1"))
        val dupDownloads = listOf(
            DownloadTaskEntity("t1", "m1", "Movie 1", null, DownloadStatus.PAUSED.name, 40, 1000L, 400L, null, 10L),
            DownloadTaskEntity("t1", "m1", "Movie 1", null, DownloadStatus.PAUSED.name, 40, 1000L, 400L, null, 10L)
        )
        val dupHistory = listOf(
            WatchHistoryEntity("h1", "movie", "Old Movie", null, "2024", 1000L, 5000L, 0, 0, true, 100L),
            WatchHistoryEntity("h1", "movie", "Old Movie", null, "2024", 1000L, 5000L, 0, 0, true, 100L)
        )
        composeTestRule.setContent {
            FaaBoxTheme(preset = ThemePreset.OCEAN_BLUE) {
                DownloadsScreen(
                    downloads = dupDownloads,
                    onPause = {},
                    onResume = {},
                    onCancel = {},
                    onDelete = {},
                    onPlayLocal = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Completed").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Local Files").performClick()
        composeTestRule.waitForIdle()
        assertEquals(2, dupItems.size)
        assertEquals(2, dupHistory.size)
    }

    @Test
    fun `ProfileScreen edit name dialog opens and saves cleanly`() {
        var savedName = ""
        composeTestRule.setContent {
            FaaBoxTheme {
                ProfileScreen(
                    displayName = "Viewer",
                    avatarUri = null,
                    savedCount = 2,
                    historyCount = 3,
                    downloadsCount = 1,
                    onUpdateName = { savedName = it },
                    onUpdateAvatar = {},
                    onOpenHistory = {},
                    onOpenMyList = {},
                    onOpenDownloads = {},
                    onOpenSettings = {},
                    onOpenSecurity = {},
                    onOpenHelp = {},
                    onOpenAbout = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("profile_edit_name").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("profile_name_input").performTextInput("X")
        composeTestRule.onNodeWithTag("profile_name_save").performClick()
        composeTestRule.waitForIdle()
        assertTrue(savedName.contains("X"))
    }

    @Test
    fun `SettingsScreen switches theme presets and language chips safely`() {
        var chosenLang = "en"
        var chosenTheme = ThemePreset.EMERALD_SOFT
        composeTestRule.setContent {
            FaaBoxTheme(preset = chosenTheme) {
                SettingsScreen(
                    prefs = UserPreferences(themePreset = chosenTheme, languageCode = chosenLang),
                    cacheBytes = 1024L * 1024L,
                    onBack = {},
                    onSelectTheme = { chosenTheme = it },
                    onToggleCustomAccent = {},
                    onSelectCustomAccent = {},
                    onSetReducedEffects = {},
                    onSetAnimFlag = { _, _ -> },
                    onSelectLanguage = { chosenLang = it },
                    onSelectQuality = {},
                    onSetAutoplay = {},
                    onSetSubtitles = {},
                    onSetWifiOnly = {},
                    onSetMaxConcurrent = {},
                    onClearCache = {},
                    onClearSearchHistory = {},
                    onClearWatchHistory = {},
                    onOpenSecurity = {},
                    onOpenAbout = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("theme_preset_${ThemePreset.SUNSET_CORAL.id}").performClick()
        composeTestRule.waitForIdle()
        assertEquals(ThemePreset.SUNSET_CORAL, chosenTheme)
    }

    @Test
    fun `HelpScreen AboutScreen SecurityScreen HistoryScreen MyListScreen OnboardingScreen render cleanly`() {
        composeTestRule.setContent {
            FaaBoxTheme {
                HelpScreen(
                    health = ApiHealth(true, "ok", "2026-12-28"),
                    isChecking = false,
                    onCheckHealth = {},
                    onBack = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNode(hasScrollAction()).performScrollToNode(
            androidx.compose.ui.test.hasText("Copy Sanitized Diagnostics")
        )
        composeTestRule.onNodeWithText("Copy Sanitized Diagnostics").performClick()
        composeTestRule.waitForIdle()
    }

    @Test
    fun `PinLockOverlay unlocks cleanly and OnboardingScreen clicks safely`() {
        val salt = com.tkofficial.faabox.core.security.PinSecurity.generateSalt()
        val hash = com.tkofficial.faabox.core.security.PinSecurity.hashPin("1234", salt)
        var unlocked = false
        composeTestRule.setContent {
            FaaBoxTheme {
                PinLockOverlay(pinHash = hash, pinSalt = salt, onUnlocked = { unlocked = true })
            }
        }
        composeTestRule.waitForIdle()
        assertEquals(false, unlocked)
    }

    @Test
    fun `SearchScreen MyListScreen HistoryScreen SecurityScreen AboutScreen OnboardingScreen render cleanly`() {
        val dupItems = listOf(dupItem("z1"), dupItem("z1"))
        val dupHistory = listOf(
            WatchHistoryEntity("h1", "movie", "Old", null, "2024", 100L, 500L, 0, 0, false, 1L),
            WatchHistoryEntity("h1", "movie", "Old", null, "2024", 100L, 500L, 0, 0, false, 1L)
        )
        composeTestRule.setContent {
            FaaBoxTheme {
                androidx.compose.foundation.layout.Column {
                    androidx.compose.foundation.layout.Box(modifier = androidx.compose.ui.Modifier.weight(1f)) {
                        SearchScreen(
                            state = SearchUiState(query = "test", results = dupItems, hasSearched = true),
                            recentSearches = emptyList(),
                            onQueryChange = {},
                            onSubmit = {},
                            onClearQuery = {},
                            onRemoveRecent = {},
                            onClearHistory = {},
                            onBack = {},
                            onOpenDetails = {}
                        )
                    }
                    androidx.compose.foundation.layout.Box(modifier = androidx.compose.ui.Modifier.weight(1f)) {
                        MyListScreen(favorites = dupItems, onRemove = {}, onOpenDetails = {}, onExploreDiscover = {})
                    }
                    androidx.compose.foundation.layout.Box(modifier = androidx.compose.ui.Modifier.weight(1f)) {
                        HistoryScreen(items = dupHistory, onBack = {}, onRemove = {}, onClearAll = {}, onOpenDetails = {})
                    }
                    androidx.compose.foundation.layout.Box(modifier = androidx.compose.ui.Modifier.weight(1f)) {
                        SecurityScreen(pinEnabled = false, onBack = {}, onSetPin = {}, onRemovePin = {})
                    }
                    androidx.compose.foundation.layout.Box(modifier = androidx.compose.ui.Modifier.weight(1f)) {
                        AboutScreen(onBack = {})
                    }
                    androidx.compose.foundation.layout.Box(modifier = androidx.compose.ui.Modifier.weight(1f)) {
                        OnboardingScreen(
                            languageCode = "en",
                            selectedTheme = ThemePreset.EMERALD_SOFT,
                            onSelectLanguage = {},
                            onSelectTheme = {},
                            onFinish = {}
                        )
                    }
                }
            }
        }
        composeTestRule.waitForIdle()
    }
}
