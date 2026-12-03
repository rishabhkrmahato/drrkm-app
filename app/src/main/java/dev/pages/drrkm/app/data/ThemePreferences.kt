package dev.pages.drrkm.app.data

import android.content.Context

enum class ThemeMode {
    SYSTEM,
    DARK,
    LIGHT
}

data class ThemeState(
    val mode: ThemeMode = ThemeMode.SYSTEM,
    val useDynamicColor: Boolean = false,
    val useAmoledBlack: Boolean = true
)

object ThemePreferences {
    private const val PREFS_NAME = "drrkm_appearance_prefs"
    private const val KEY_MODE = "theme_mode"
    private const val KEY_DYNAMIC = "use_dynamic_color"
    private const val KEY_AMOLED = "use_amoled_black"

    fun load(context: Context): ThemeState {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val rawMode = prefs.getString(KEY_MODE, ThemeMode.SYSTEM.name)
        val mode = runCatching { ThemeMode.valueOf(rawMode ?: ThemeMode.SYSTEM.name) }
            .getOrDefault(ThemeMode.SYSTEM)
        return ThemeState(
            mode = mode,
            useDynamicColor = prefs.getBoolean(KEY_DYNAMIC, false),
            useAmoledBlack = prefs.getBoolean(KEY_AMOLED, true)
        )
    }

    fun save(context: Context, state: ThemeState) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_MODE, state.mode.name)
            .putBoolean(KEY_DYNAMIC, state.useDynamicColor)
            .putBoolean(KEY_AMOLED, state.useAmoledBlack)
            .apply()
    }
}