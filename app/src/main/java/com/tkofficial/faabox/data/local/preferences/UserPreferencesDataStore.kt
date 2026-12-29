package com.tkofficial.faabox.data.local.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.tkofficial.faabox.core.config.FaaBoxConfig
import com.tkofficial.faabox.core.localization.LocaleHelper
import com.tkofficial.faabox.core.security.PinSecurity
import com.tkofficial.faabox.core.theme.AnimationConfig
import com.tkofficial.faabox.core.theme.ThemePreset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.faaBoxDataStore: DataStore<Preferences> by preferencesDataStore(name = "faabox_prefs")

data class UserPreferences(
    val onboardingCompleted: Boolean = false,
    val displayName: String = FaaBoxConfig.DEFAULT_DISPLAY_NAME,
    val avatarUri: String? = null,
    val languageCode: String = LocaleHelper.LANG_EN,
    val themePreset: ThemePreset = ThemePreset.EMERALD_SOFT,
    val useCustomAccent: Boolean = false,
    val customAccentColor: Long = 0xFF20D6A0L,
    val animationConfig: AnimationConfig = AnimationConfig(),
    val preferredQuality: String = "Auto",
    val autoplayNext: Boolean = true,
    val subtitlesEnabled: Boolean = true,
    val wifiOnlyDownloads: Boolean = true,
    val maxConcurrentDownloads: Int = 2,
    val pinEnabled: Boolean = false,
    val pinHash: String = "",
    val pinSalt: String = ""
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val DISPLAY_NAME = stringPreferencesKey("display_name")
        val AVATAR_URI = stringPreferencesKey("avatar_uri")
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
        val THEME_PRESET = stringPreferencesKey("theme_preset")
        val USE_CUSTOM_ACCENT = booleanPreferencesKey("use_custom_accent")
        val CUSTOM_ACCENT_COLOR = longPreferencesKey("custom_accent_color")
        val ANIM_MASTER = booleanPreferencesKey("anim_master")
        val ANIM_TRANSITIONS = booleanPreferencesKey("anim_transitions")
        val ANIM_CARDS = booleanPreferencesKey("anim_cards")
        val ANIM_POPUPS = booleanPreferencesKey("anim_popups")
        val ANIM_BANNER = booleanPreferencesKey("anim_banner")
        val ANIM_SHIMMER = booleanPreferencesKey("anim_shimmer")
        val ANIM_PARALLAX = booleanPreferencesKey("anim_parallax")
        val REDUCED_EFFECTS = booleanPreferencesKey("reduced_effects")
        val PREFERRED_QUALITY = stringPreferencesKey("preferred_quality")
        val AUTOPLAY_NEXT = booleanPreferencesKey("autoplay_next")
        val SUBTITLES_ENABLED = booleanPreferencesKey("subtitles_enabled")
        val WIFI_ONLY = booleanPreferencesKey("wifi_only_downloads")
        val MAX_CONCURRENT = intPreferencesKey("max_concurrent_downloads")
        val PIN_ENABLED = booleanPreferencesKey("pin_enabled")
        val PIN_HASH = stringPreferencesKey("pin_hash")
        val PIN_SALT = stringPreferencesKey("pin_salt")
    }

    val preferencesFlow: Flow<UserPreferences> = context.faaBoxDataStore.data.map { prefs ->
        UserPreferences(
            onboardingCompleted = prefs[Keys.ONBOARDING_DONE] ?: false,
            displayName = prefs[Keys.DISPLAY_NAME]?.takeIf { it.isNotBlank() } ?: FaaBoxConfig.DEFAULT_DISPLAY_NAME,
            avatarUri = prefs[Keys.AVATAR_URI]?.takeIf { it.isNotBlank() },
            languageCode = prefs[Keys.LANGUAGE_CODE] ?: LocaleHelper.LANG_EN,
            themePreset = ThemePreset.fromId(prefs[Keys.THEME_PRESET]),
            useCustomAccent = prefs[Keys.USE_CUSTOM_ACCENT] ?: false,
            customAccentColor = prefs[Keys.CUSTOM_ACCENT_COLOR] ?: 0xFF20D6A0L,
            animationConfig = AnimationConfig(
                masterEnabled = prefs[Keys.ANIM_MASTER] ?: true,
                screenTransitions = prefs[Keys.ANIM_TRANSITIONS] ?: true,
                cardButtonEffects = prefs[Keys.ANIM_CARDS] ?: true,
                popupAnimations = prefs[Keys.ANIM_POPUPS] ?: true,
                bannerMotion = prefs[Keys.ANIM_BANNER] ?: true,
                loadingShimmer = prefs[Keys.ANIM_SHIMMER] ?: true,
                backgroundParallax = prefs[Keys.ANIM_PARALLAX] ?: true,
                reducedEffects = prefs[Keys.REDUCED_EFFECTS] ?: false
            ),
            preferredQuality = prefs[Keys.PREFERRED_QUALITY] ?: "Auto",
            autoplayNext = prefs[Keys.AUTOPLAY_NEXT] ?: true,
            subtitlesEnabled = prefs[Keys.SUBTITLES_ENABLED] ?: true,
            wifiOnlyDownloads = prefs[Keys.WIFI_ONLY] ?: true,
            maxConcurrentDownloads = (prefs[Keys.MAX_CONCURRENT] ?: 2).coerceIn(1, 4),
            pinEnabled = prefs[Keys.PIN_ENABLED] ?: false,
            pinHash = prefs[Keys.PIN_HASH].orEmpty(),
            pinSalt = prefs[Keys.PIN_SALT].orEmpty()
        )
    }

    suspend fun setOnboardingCompleted(done: Boolean) = context.faaBoxDataStore.edit {
        it[Keys.ONBOARDING_DONE] = done
    }

    suspend fun setDisplayName(name: String) = context.faaBoxDataStore.edit {
        it[Keys.DISPLAY_NAME] = name.trim().ifEmpty { FaaBoxConfig.DEFAULT_DISPLAY_NAME }
    }

    suspend fun setAvatarUri(uri: String?) = context.faaBoxDataStore.edit {
        if (uri.isNullOrBlank()) it.remove(Keys.AVATAR_URI) else it[Keys.AVATAR_URI] = uri
    }

    suspend fun setLanguage(code: String) {
        val normalized = LocaleHelper.normalizeLanguage(code)
        LocaleHelper.saveLanguageSync(context, normalized)
        context.faaBoxDataStore.edit {
            it[Keys.LANGUAGE_CODE] = normalized
        }
    }

    suspend fun setThemePreset(preset: ThemePreset) = context.faaBoxDataStore.edit {
        it[Keys.THEME_PRESET] = preset.id
    }

    suspend fun setUseCustomAccent(enabled: Boolean) = context.faaBoxDataStore.edit {
        it[Keys.USE_CUSTOM_ACCENT] = enabled
    }

    suspend fun setCustomAccentColor(argb: Long) = context.faaBoxDataStore.edit {
        it[Keys.CUSTOM_ACCENT_COLOR] = argb
        it[Keys.USE_CUSTOM_ACCENT] = true
    }

    suspend fun setReducedEffects(reduced: Boolean) = context.faaBoxDataStore.edit {
        it[Keys.REDUCED_EFFECTS] = reduced
    }

    suspend fun setAnimFlag(key: String, value: Boolean) = context.faaBoxDataStore.edit {
        when (key) {
            "master" -> it[Keys.ANIM_MASTER] = value
            "transitions" -> it[Keys.ANIM_TRANSITIONS] = value
            "cards" -> it[Keys.ANIM_CARDS] = value
            "popups" -> it[Keys.ANIM_POPUPS] = value
            "banner" -> it[Keys.ANIM_BANNER] = value
            "shimmer" -> it[Keys.ANIM_SHIMMER] = value
            "parallax" -> it[Keys.ANIM_PARALLAX] = value
        }
    }

    suspend fun setPreferredQuality(quality: String) = context.faaBoxDataStore.edit {
        it[Keys.PREFERRED_QUALITY] = quality
    }

    suspend fun setAutoplayNext(enabled: Boolean) = context.faaBoxDataStore.edit {
        it[Keys.AUTOPLAY_NEXT] = enabled
    }

    suspend fun setSubtitlesEnabled(enabled: Boolean) = context.faaBoxDataStore.edit {
        it[Keys.SUBTITLES_ENABLED] = enabled
    }

    suspend fun setWifiOnlyDownloads(enabled: Boolean) = context.faaBoxDataStore.edit {
        it[Keys.WIFI_ONLY] = enabled
    }

    suspend fun setMaxConcurrentDownloads(count: Int) = context.faaBoxDataStore.edit {
        it[Keys.MAX_CONCURRENT] = count.coerceIn(1, 4)
    }

    suspend fun setPin(pin: String) {
        val salt = PinSecurity.generateSalt()
        val hash = PinSecurity.hashPin(pin, salt)
        context.faaBoxDataStore.edit {
            it[Keys.PIN_SALT] = salt
            it[Keys.PIN_HASH] = hash
            it[Keys.PIN_ENABLED] = true
        }
    }

    suspend fun clearPin() = context.faaBoxDataStore.edit {
        it[Keys.PIN_ENABLED] = false
        it.remove(Keys.PIN_HASH)
        it.remove(Keys.PIN_SALT)
    }
}
