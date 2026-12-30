package com.mindnote.app.data

import android.content.Context
import androidx.core.content.edit

enum class ThemeMode { SYSTEM, LIGHT, DARK }
enum class LanguageMode(val tag: String?) {
    SYSTEM(null),
    ENGLISH("en"),
    ARABIC("ar")
}

class AppPreferences(context: Context) {
    private val preferences = context.getSharedPreferences("mindnote_preferences", Context.MODE_PRIVATE)

    var themeMode: ThemeMode
        get() = runCatching {
            ThemeMode.valueOf(preferences.getString(KEY_THEME, ThemeMode.SYSTEM.name)!!)
        }.getOrDefault(ThemeMode.SYSTEM)
        set(value) = preferences.edit { putString(KEY_THEME, value.name) }

    var languageMode: LanguageMode
        get() = runCatching {
            LanguageMode.valueOf(preferences.getString(KEY_LANGUAGE, LanguageMode.SYSTEM.name)!!)
        }.getOrDefault(LanguageMode.SYSTEM)
        set(value) = preferences.edit { putString(KEY_LANGUAGE, value.name) }

    private companion object {
        const val KEY_THEME = "theme"
        const val KEY_LANGUAGE = "language"
    }
}
