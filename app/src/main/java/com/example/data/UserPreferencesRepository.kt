package com.example.data

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.ColorPaletteTheme
import com.example.ui.theme.PersianFontOption
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "fale_hafez_preferences",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() }
)

@Immutable
data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val colorPalette: ColorPaletteTheme = ColorPaletteTheme.SHIRAZ_TURQUOISE,
    val selectedFont: PersianFontOption = PersianFontOption.VAZIRMATN,
    val fontScale: Float = 1.0f,
    val isLiquidGlassEnabled: Boolean = true,
    val bookmarkedIds: Set<Int> = emptySet(),
    val recentFalIds: List<Int> = emptyList()
)

class UserPreferencesRepository(context: Context) {
    private val appContext = context.applicationContext
    private val bootPrefs = appContext.getSharedPreferences(BOOT_PREFS_NAME, Context.MODE_PRIVATE)

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val COLOR_PALETTE = stringPreferencesKey("color_palette")
        val SELECTED_FONT = stringPreferencesKey("selected_font")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val LIQUID_GLASS_ENABLED = booleanPreferencesKey("liquid_glass_enabled")
        val BOOKMARKED_IDS = stringSetPreferencesKey("bookmarked_ghazal_ids")
        val RECENT_FAL_IDS = stringPreferencesKey("recent_fal_ids_csv")
    }

    /**
     * Reads cached visual boot settings synchronously (<1ms) so frame 0 renders with the
     * user's saved theme, palette, font, and scale without stalling OnPreDrawListener.
     */
    fun readBootSettings(): UserSettings {
        val themeMode = ThemeMode.fromId(
            bootPrefs.getString(BOOT_KEY_THEME_MODE, ThemeMode.SYSTEM.id) ?: ThemeMode.SYSTEM.id
        )
        val colorPalette = ColorPaletteTheme.fromId(
            bootPrefs.getString(BOOT_KEY_COLOR_PALETTE, ColorPaletteTheme.SHIRAZ_TURQUOISE.id)
                ?: ColorPaletteTheme.SHIRAZ_TURQUOISE.id
        )
        val fontOption = PersianFontOption.fromId(
            bootPrefs.getString(BOOT_KEY_SELECTED_FONT, PersianFontOption.VAZIRMATN.id)
                ?: PersianFontOption.VAZIRMATN.id
        )
        val fontScale = bootPrefs.getFloat(BOOT_KEY_FONT_SCALE, 1.0f).coerceIn(0.85f, 1.35f)
        val isLiquidGlassEnabled = bootPrefs.getBoolean(BOOT_KEY_LIQUID_GLASS, true)
        return UserSettings(
            themeMode = themeMode,
            colorPalette = colorPalette,
            selectedFont = fontOption,
            fontScale = fontScale,
            isLiquidGlassEnabled = isLiquidGlassEnabled
        )
    }

    private fun mirrorBootAppearance(settings: UserSettings) {
        bootPrefs.edit()
            .putString(BOOT_KEY_THEME_MODE, settings.themeMode.id)
            .putString(BOOT_KEY_COLOR_PALETTE, settings.colorPalette.id)
            .putString(BOOT_KEY_SELECTED_FONT, settings.selectedFont.id)
            .putFloat(BOOT_KEY_FONT_SCALE, settings.fontScale)
            .putBoolean(BOOT_KEY_LIQUID_GLASS, settings.isLiquidGlassEnabled)
            .apply()
    }

    val settingsFlow: Flow<UserSettings> = appContext.dataStore.data.map { prefs ->
        val themeMode = ThemeMode.fromId(prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.id)
        val colorPalette = ColorPaletteTheme.fromId(
            prefs[Keys.COLOR_PALETTE] ?: ColorPaletteTheme.SHIRAZ_TURQUOISE.id
        )
        val fontOption = PersianFontOption.fromId(
            prefs[Keys.SELECTED_FONT] ?: PersianFontOption.VAZIRMATN.id
        )
        val fontScale = (prefs[Keys.FONT_SCALE] ?: 1.0f).coerceIn(0.85f, 1.35f)
        val isLiquidGlassEnabled = prefs[Keys.LIQUID_GLASS_ENABLED] ?: true
        val rawBookmarks = prefs[Keys.BOOKMARKED_IDS]
        val bookmarks = if (rawBookmarks.isNullOrEmpty()) {
            emptySet()
        } else {
            rawBookmarks.mapNotNullTo(HashSet(rawBookmarks.size)) { it.toIntOrNull() }
        }
        val recentIds = parseRecentIds(prefs[Keys.RECENT_FAL_IDS])

        UserSettings(
            themeMode = themeMode,
            colorPalette = colorPalette,
            selectedFont = fontOption,
            fontScale = fontScale,
            isLiquidGlassEnabled = isLiquidGlassEnabled,
            bookmarkedIds = bookmarks,
            recentFalIds = recentIds
        )
    }.distinctUntilChanged().onEach { settings ->
        mirrorBootAppearance(settings)
    }

    suspend fun setThemeMode(themeMode: ThemeMode) {
        bootPrefs.edit().putString(BOOT_KEY_THEME_MODE, themeMode.id).apply()
        appContext.dataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = themeMode.id
        }
    }

    suspend fun setColorPalette(palette: ColorPaletteTheme) {
        bootPrefs.edit().putString(BOOT_KEY_COLOR_PALETTE, palette.id).apply()
        appContext.dataStore.edit { prefs ->
            prefs[Keys.COLOR_PALETTE] = palette.id
        }
    }

    suspend fun setSelectedFont(font: PersianFontOption) {
        bootPrefs.edit().putString(BOOT_KEY_SELECTED_FONT, font.id).apply()
        appContext.dataStore.edit { prefs ->
            prefs[Keys.SELECTED_FONT] = font.id
        }
    }

    suspend fun setFontScale(scale: Float) {
        val clamped = scale.coerceIn(0.85f, 1.35f)
        bootPrefs.edit().putFloat(BOOT_KEY_FONT_SCALE, clamped).apply()
        appContext.dataStore.edit { prefs ->
            prefs[Keys.FONT_SCALE] = clamped
        }
    }

    suspend fun setLiquidGlassEnabled(enabled: Boolean) {
        bootPrefs.edit().putBoolean(BOOT_KEY_LIQUID_GLASS, enabled).apply()
        appContext.dataStore.edit { prefs ->
            prefs[Keys.LIQUID_GLASS_ENABLED] = enabled
        }
    }

    suspend fun toggleBookmark(ghazalId: Int) {
        appContext.dataStore.edit { prefs ->
            val current = prefs[Keys.BOOKMARKED_IDS]?.toMutableSet() ?: mutableSetOf()
            val keyStr = ghazalId.toString()
            if (!current.add(keyStr)) {
                current.remove(keyStr)
            }
            prefs[Keys.BOOKMARKED_IDS] = current
        }
    }

    suspend fun recordRecentFal(ghazalId: Int) {
        appContext.dataStore.edit { prefs ->
            val existing = parseRecentIds(prefs[Keys.RECENT_FAL_IDS])
            val updated = ArrayList<Int>(MAX_RECENT_ITEMS)
            updated.add(ghazalId)
            for (i in existing.indices) {
                val id = existing[i]
                if (id != ghazalId) {
                    updated.add(id)
                    if (updated.size >= MAX_RECENT_ITEMS) break
                }
            }
            prefs[Keys.RECENT_FAL_IDS] = updated.joinToString(",")
        }
    }

    suspend fun clearRecentFals() {
        appContext.dataStore.edit { prefs ->
            prefs.remove(Keys.RECENT_FAL_IDS)
        }
    }

    private fun parseRecentIds(csv: String?): List<Int> {
        if (csv.isNullOrBlank()) return emptyList()
        val parts = csv.split(',')
        val out = ArrayList<Int>(parts.size)
        for (i in parts.indices) {
            parts[i].trim().toIntOrNull()?.let { out.add(it) }
        }
        return out
    }

    private companion object {
        const val MAX_RECENT_ITEMS = 25
        const val BOOT_PREFS_NAME = "falush_boot_prefs"
        const val BOOT_KEY_THEME_MODE = "boot_theme_mode"
        const val BOOT_KEY_COLOR_PALETTE = "boot_color_palette"
        const val BOOT_KEY_SELECTED_FONT = "boot_selected_font"
        const val BOOT_KEY_FONT_SCALE = "boot_font_scale"
        const val BOOT_KEY_LIQUID_GLASS = "boot_liquid_glass"
    }
}
