package com.fridgemate.app.i18n

import android.content.Context
import android.content.res.Configuration
import androidx.compose.runtime.mutableStateOf
import java.util.Locale

object AppLocaleHelper {

    private const val PREFS = "app_locale_prefs"
    private const val KEY_LANGUAGE = "language_code"

    val languageCodeState = mutableStateOf("ru")

    fun init(context: Context) {
        languageCodeState.value = getSavedLanguageCode(context)
    }

    fun getSavedLanguageCode(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return prefs.getString(KEY_LANGUAGE, "ru") ?: "ru"
    }

    fun saveLanguageCode(context: Context, code: String) {
        val normalized = normalize(code)
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LANGUAGE, normalized)
            .apply()
        languageCodeState.value = normalized
    }

    fun wrapContext(base: Context): Context {
        val code = getSavedLanguageCode(base)
        languageCodeState.value = code
        return applyLocale(base, code)
    }

    fun applyLocale(context: Context, code: String): Context {
        val locale = localeForCode(normalize(code))
        Locale.setDefault(locale)
        val config = Configuration(context.resources.configuration)
        config.setLocale(locale)
        return context.createConfigurationContext(config)
    }

    fun normalize(code: String): String = when (code.lowercase()) {
        "kk", "kz" -> "kk"
        "en" -> "en"
        else -> "ru"
    }

    fun localeForCode(code: String): Locale = when (normalize(code)) {
        "kk" -> Locale("kk")
        "en" -> Locale.ENGLISH
        else -> Locale("ru")
    }
}
