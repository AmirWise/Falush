package com.example.data

import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.ColorPaletteTheme
import com.example.ui.theme.PersianFontOption
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "fale_hafez_preferences")

@Immutable
data class UserSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val colorPalette: ColorPaletteTheme = ColorPaletteTheme.SHIRAZ_TURQUOISE,
    val selectedFont: PersianFontOption = PersianFontOption.VAZIRMATN,
    val fontScale: Float = 1.0f,
    val bookmarkedIds: Set<Int> = emptySet(),
    val recentFalIds: List<Int> = emptyList()
)

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val COLOR_PALETTE = stringPreferencesKey("color_palette")
        val SELECTED_FONT = stringPreferencesKey("selected_font")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val BOOKMARKED_IDS = stringSetPreferencesKey("bookmarked_ghazal_ids")
        val RECENT_FAL_IDS = stringPreferencesKey("recent_fal_ids_csv")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        val themeMode = ThemeMode.fromId(prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.id)
        val colorPalette = ColorPaletteTheme.fromId(
            prefs[Keys.COLOR_PALETTE] ?: ColorPaletteTheme.SHIRAZ_TURQUOISE.id
        )
        val fontOption = PersianFontOption.fromId(
            prefs[Keys.SELECTED_FONT] ?: PersianFontOption.VAZIRMATN.id
        )
        val fontScale = (prefs[Keys.FONT_SCALE] ?: 1.0f).coerceIn(0.85f, 1.35f)
        val bookmarks = prefs[Keys.BOOKMARKED_IDS]
            ?.mapNotNull { it.toIntOrNull() }
            ?.toSet()
            ?: emptySet()
        val recentIds = prefs[Keys.RECENT_FAL_IDS]
            ?.split(",")
            ?.mapNotNull { it.trim().toIntOrNull() }
            ?: emptyList()

        UserSettings(
            themeMode = themeMode,
            colorPalette = colorPalette,
            selectedFont = fontOption,
            fontScale = fontScale,
            bookmarkedIds = bookmarks,
            recentFalIds = recentIds
        )
    }

    suspend fun setThemeMode(themeMode: ThemeMode) {
        context.dataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = themeMode.id
        }
    }

    suspend fun setColorPalette(palette: ColorPaletteTheme) {
        context.dataStore.edit { prefs ->
            prefs[Keys.COLOR_PALETTE] = palette.id
        }
    }

    suspend fun setSelectedFont(font: PersianFontOption) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SELECTED_FONT] = font.id
        }
    }

    suspend fun setFontScale(scale: Float) {
        context.dataStore.edit { prefs ->
            prefs[Keys.FONT_SCALE] = scale.coerceIn(0.85f, 1.35f)
        }
    }

    suspend fun toggleBookmark(ghazalId: Int) {
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.BOOKMARKED_IDS]?.toMutableSet() ?: mutableSetOf()
            val keyStr = ghazalId.toString()
            if (keyStr in current) {
                current.remove(keyStr)
            } else {
                current.add(keyStr)
            }
            prefs[Keys.BOOKMARKED_IDS] = current
        }
    }

    suspend fun recordRecentFal(ghazalId: Int) {
        context.dataStore.edit { prefs ->
            val existing = prefs[Keys.RECENT_FAL_IDS]
                ?.split(",")
                ?.mapNotNull { it.trim().toIntOrNull() }
                ?: emptyList()
            val updated = (listOf(ghazalId) + existing.filterNot { it == ghazalId }).take(25)
            prefs[Keys.RECENT_FAL_IDS] = updated.joinToString(",")
        }
    }

    suspend fun clearRecentFals() {
        context.dataStore.edit { prefs ->
            prefs.remove(Keys.RECENT_FAL_IDS)
        }
    }
}
