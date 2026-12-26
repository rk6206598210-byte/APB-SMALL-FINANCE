package com.example.data

import android.content.Context

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark"),
}

class AppPreferences(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE,
    )

    fun getThemeMode(): ThemeMode {
        val name = prefs.getString(KEY_THEME_MODE, ThemeMode.SYSTEM.name)
        return ThemeMode.entries.firstOrNull { it.name == name } ?: ThemeMode.SYSTEM
    }

    fun setThemeMode(mode: ThemeMode) {
        prefs.edit().putString(KEY_THEME_MODE, mode.name).apply()
    }

    fun getDefaultCategory(): LoanCategory {
        val name = prefs.getString(KEY_DEFAULT_CATEGORY, LoanCategory.PERSONAL.name)
        return LoanCategory.entries.firstOrNull { it.name == name } ?: LoanCategory.PERSONAL
    }

    fun setDefaultCategory(category: LoanCategory) {
        prefs.edit().putString(KEY_DEFAULT_CATEGORY, category.name).apply()
    }

    private companion object {
        const val PREFS_NAME = "apb_small_finance_prefs"
        const val KEY_THEME_MODE = "theme_mode"
        const val KEY_DEFAULT_CATEGORY = "default_loan_category"
    }
}
