package com.tkofficial.faabox.core.localization

import android.content.Context
import android.content.res.Configuration
import androidx.core.content.edit
import java.util.Locale

object LocaleHelper {
    const val LANG_EN = "en"
    const val LANG_BN = "bn"
    private const val PREFS_NAME = "faabox_locale_sync"
    private const val KEY_LANG = "language_code"

    fun normalizeLanguage(code: String?): String =
        if (code == LANG_BN) LANG_BN else LANG_EN

    fun readSavedLanguage(context: Context): String = runCatching {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        normalizeLanguage(prefs.getString(KEY_LANG, LANG_EN))
    }.getOrDefault(LANG_EN)

    fun saveLanguageSync(context: Context, languageCode: String) {
        val normalized = normalizeLanguage(languageCode)
        runCatching {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit(commit = true) {
                    putString(KEY_LANG, normalized)
                }
        }
    }

    fun wrapContext(base: Context, languageCode: String): Context {
        val normalized = normalizeLanguage(languageCode)
        val locale = if (normalized == LANG_BN) Locale("bn", "BD") else Locale("en", "US")
        val config = Configuration(base.resources.configuration)
        config.setLocale(locale)
        config.setLayoutDirection(locale)
        return base.createConfigurationContext(config)
    }
}
