package com.tkofficial.faabox

import android.content.Context
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tkofficial.faabox.core.localization.LocaleHelper
import com.tkofficial.faabox.core.theme.FaaBoxTheme
import com.tkofficial.faabox.feature.profile.AppStateViewModel
import com.tkofficial.faabox.feature.security.PinLockOverlay
import com.tkofficial.faabox.navigation.FaaBoxNavGraph
import com.tkofficial.faabox.navigation.Routes
import com.tkofficial.faabox.navigation.simpleFactory

class MainActivity : FragmentActivity() {

    private var appliedLanguage: String = LocaleHelper.LANG_EN

    override fun attachBaseContext(newBase: Context) {
        val savedLang = LocaleHelper.readSavedLanguage(newBase)
        appliedLanguage = savedLang
        super.attachBaseContext(LocaleHelper.wrapContext(newBase, savedLang))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        runCatching { enableEdgeToEdge() }
        val app = application as FaaBoxApplication
        val container = app.container

        setContent {
            val appVm: AppStateViewModel = viewModel(
                factory = simpleFactory {
                    AppStateViewModel(container.preferences, container.repository)
                }
            )
            val prefs by appVm.preferences.collectAsStateWithLifecycle()
            val isUnlocked by appVm.isUnlocked.collectAsStateWithLifecycle()
            val isBangla = appliedLanguage == LocaleHelper.LANG_BN

            val skipSplash = remember {
                val shouldSkip = app.skipSplashOnce
                app.skipSplashOnce = false
                shouldSkip
            }
            val resumeRoute = remember {
                val r = app.resumeRouteAfterRecreate
                app.resumeRouteAfterRecreate = null
                r
            }

            // Apply language changes cleanly by recreating Activity once DataStore reflects the user's change.
            // LocalContext.current stays the genuine FragmentActivity so ModalBottomSheet, AlertDialog,
            // ActivityResult launchers, BiometricPrompt, PiP, and share intents never crash.
            LaunchedEffect(prefs.languageCode) {
                val savedSync = LocaleHelper.readSavedLanguage(this@MainActivity)
                if (prefs.languageCode == savedSync && savedSync != appliedLanguage) {
                    app.skipSplashOnce = true
                    app.resumeRouteAfterRecreate = if (prefs.onboardingCompleted) Routes.SETTINGS else Routes.ONBOARDING
                    recreate()
                }
            }

            FaaBoxTheme(
                preset = prefs.themePreset,
                customAccent = if (prefs.useCustomAccent) prefs.customAccentColor else null,
                isBangla = isBangla,
                animationConfig = prefs.animationConfig
            ) {
                if (prefs.pinEnabled && !isUnlocked && prefs.pinHash.isNotBlank()) {
                    PinLockOverlay(
                        pinHash = prefs.pinHash,
                        pinSalt = prefs.pinSalt,
                        onUnlocked = appVm::markUnlocked
                    )
                } else {
                    FaaBoxNavGraph(
                        container = container,
                        appVm = appVm,
                        skipSplash = skipSplash,
                        resumeRoute = resumeRoute,
                        onLanguageChanged = { newCode ->
                            val normalized = LocaleHelper.normalizeLanguage(newCode)
                            if (normalized != appliedLanguage) {
                                LocaleHelper.saveLanguageSync(this@MainActivity, normalized)
                                app.skipSplashOnce = true
                                app.resumeRouteAfterRecreate =
                                    if (prefs.onboardingCompleted) Routes.SETTINGS else Routes.ONBOARDING
                                appVm.setLanguage(normalized)
                                window.decorView.post {
                                    if (!isFinishing && !isDestroyed) recreate()
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}
