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

    var showLineNumbers: Boolean
        get() = preferences.getBoolean(KEY_SHOW_LINE_NUMBERS, true)
        set(value) = preferences.edit { putBoolean(KEY_SHOW_LINE_NUMBERS, value) }

    var shareImagesWithLines: Boolean
        get() = preferences.getBoolean(KEY_SHARE_LINE_IMAGES, false)
        set(value) = preferences.edit { putBoolean(KEY_SHARE_LINE_IMAGES, value) }

    var backupFolderUri: String?
        get() = preferences.getString(KEY_BACKUP_FOLDER, null)
        set(value) = preferences.edit { putString(KEY_BACKUP_FOLDER, value) }

    var lastBackupTime: Long
        get() = preferences.getLong(KEY_LAST_BACKUP_TIME, 0)
        set(value) = preferences.edit { putLong(KEY_LAST_BACKUP_TIME, value) }

    var lastBackupResult: String
        get() = preferences.getString(KEY_LAST_BACKUP_RESULT, "").orEmpty()
        set(value) = preferences.edit { putString(KEY_LAST_BACKUP_RESULT, value) }

    private companion object {
        const val KEY_THEME = "theme"
        const val KEY_LANGUAGE = "language"
        const val KEY_SHOW_LINE_NUMBERS = "show_line_numbers"
        const val KEY_SHARE_LINE_IMAGES = "share_line_images"
        const val KEY_BACKUP_FOLDER = "backup_folder"
        const val KEY_LAST_BACKUP_TIME = "last_backup_time"
        const val KEY_LAST_BACKUP_RESULT = "last_backup_result"
    }
}
