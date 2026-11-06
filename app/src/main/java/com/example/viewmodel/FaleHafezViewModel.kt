package com.example.viewmodel

import android.app.Application
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.HafezRepository
import com.example.data.UserPreferencesRepository
import com.example.data.UserSettings
import com.example.model.Ghazal
import com.example.ui.theme.ColorPaletteTheme
import com.example.ui.theme.PersianFontOption
import com.example.ui.theme.ThemeMode
import com.example.util.PersianNumerals
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppTab(val id: String) {
    NIYYAT("niyyat"),
    DIVAN("divan"),
    RECENT_FALS("recent_fals"),
    BOOKMARKS("bookmarks")
}

@Immutable
data class FaleHafezUiState(
    val isLoading: Boolean = true,
    val allGhazals: List<Ghazal> = emptyList(),
    val filteredGhazals: List<Ghazal> = emptyList(),
    val searchQuery: String = "",
    val activeTab: AppTab = AppTab.NIYYAT,
    val currentFalGhazal: Ghazal? = null,
    val falDrawSequence: Int = 0,
    val sessionHistoryIds: List<Int> = emptyList(),
    val settings: UserSettings = UserSettings(),
    val isTypographySheetOpen: Boolean = false,
    val toastMessage: String? = null
)

class FaleHafezViewModel(application: Application) : AndroidViewModel(application) {
    private val hafezRepository = HafezRepository(application.applicationContext)
    private val preferencesRepository = UserPreferencesRepository(application.applicationContext)

    private val _allGhazals = MutableStateFlow<List<Ghazal>>(emptyList())
    private val _searchQuery = MutableStateFlow("")
    private val _activeTab = MutableStateFlow(AppTab.NIYYAT)
    private val _currentFalGhazal = MutableStateFlow<Ghazal?>(null)
    private val _falDrawSequence = MutableStateFlow(0)
    private val _sessionDrawnIds = MutableStateFlow<Set<Int>>(emptySet())
    private val _isTypographySheetOpen = MutableStateFlow(false)
    private val _toastMessage = MutableStateFlow<String?>(null)

    private val filteredGhazalsFlow = combine(_allGhazals, _searchQuery) { ghazals, query ->
        filterGhazalsFast(ghazals, query)
    }.flowOn(Dispatchers.Default)

    val uiState: StateFlow<FaleHafezUiState> = combine(
        _allGhazals,
        filteredGhazalsFlow,
        _searchQuery,
        _activeTab,
        _currentFalGhazal,
        _falDrawSequence,
        preferencesRepository.settingsFlow,
        _isTypographySheetOpen,
        _toastMessage
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val ghazals = values[0] as List<Ghazal>
        @Suppress("UNCHECKED_CAST")
        val filtered = values[1] as List<Ghazal>
        val query = values[2] as String
        val tab = values[3] as AppTab
        val currentFal = values[4] as Ghazal?
        val drawSeq = values[5] as Int
        val settings = values[6] as UserSettings
        val sheetOpen = values[7] as Boolean
        val toast = values[8] as String?

        FaleHafezUiState(
            isLoading = ghazals.isEmpty(),
            allGhazals = ghazals,
            filteredGhazals = filtered,
            searchQuery = query,
            activeTab = tab,
            currentFalGhazal = currentFal,
            falDrawSequence = drawSeq,
            sessionHistoryIds = settings.recentFalIds,
            settings = settings,
            isTypographySheetOpen = sheetOpen,
            toastMessage = toast
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FaleHafezUiState()
    )

    init {
        viewModelScope.launch {
            val loaded = hafezRepository.getAllGhazals()
            _allGhazals.value = loaded
        }
    }

    private fun filterGhazalsFast(all: List<Ghazal>, rawQuery: String): List<Ghazal> {
        if (rawQuery.isBlank()) return all
        val normalized = PersianNumerals.normalizeForSearch(rawQuery)
        if (normalized.isEmpty()) return all

        val queryNumber = normalized.toIntOrNull()
        return all.filter { ghazal ->
            if (queryNumber != null && ghazal.id == queryNumber) {
                true
            } else {
                ghazal.searchIndexText.contains(normalized)
            }
        }
    }

    fun drawNewFal() {
        val all = _allGhazals.value
        if (all.isEmpty()) return

        val currentDrawn = _sessionDrawnIds.value
        val selected = hafezRepository.drawCryptographicRandomGhazal(
            allGhazals = all,
            drawnIdsInSession = currentDrawn
        )

        val updatedDrawn = if (currentDrawn.size + 1 >= all.size) {
            setOf(selected.id)
        } else {
            currentDrawn + selected.id
        }
        _sessionDrawnIds.value = updatedDrawn
        _currentFalGhazal.value = selected
        _falDrawSequence.update { it + 1 }
        _activeTab.value = AppTab.NIYYAT

        viewModelScope.launch {
            preferencesRepository.recordRecentFal(selected.id)
        }
    }

    fun returnToNiyyatLanding() {
        _currentFalGhazal.value = null
        _activeTab.value = AppTab.NIYYAT
    }

    fun openSpecificGhazal(ghazal: Ghazal) {
        _currentFalGhazal.value = ghazal
        _falDrawSequence.update { it + 1 }
        _activeTab.value = AppTab.NIYYAT
    }

    fun navigateAdjacentGhazal(delta: Int) {
        val all = _allGhazals.value
        val current = _currentFalGhazal.value ?: return
        if (all.isEmpty()) return
        val newIndex = ((current.id - 1 + delta) % all.size + all.size) % all.size
        _currentFalGhazal.value = all[newIndex]
        _falDrawSequence.update { it + 1 }
    }

    fun selectTab(tab: AppTab) {
        if (tab == AppTab.NIYYAT && _activeTab.value == AppTab.NIYYAT && _currentFalGhazal.value != null) {
            // Tapping the Niyyat tab while viewing a Fal returns to the main Niyyat landing page
            _currentFalGhazal.value = null
        } else {
            _activeTab.value = tab
        }
    }

    fun clearRecentFals() {
        viewModelScope.launch {
            preferencesRepository.clearRecentFals()
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setTypographySheetOpen(open: Boolean) {
        _isTypographySheetOpen.value = open
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            preferencesRepository.setThemeMode(mode)
        }
    }

    fun setColorPalette(palette: ColorPaletteTheme) {
        viewModelScope.launch {
            preferencesRepository.setColorPalette(palette)
        }
    }

    fun cycleThemeMode() {
        val current = uiState.value.settings.themeMode
        val next = when (current) {
            ThemeMode.SYSTEM -> ThemeMode.LIGHT
            ThemeMode.LIGHT -> ThemeMode.DARK
            ThemeMode.DARK -> ThemeMode.LIGHT
        }
        setThemeMode(next)
    }

    fun setSelectedFont(font: PersianFontOption) {
        viewModelScope.launch {
            preferencesRepository.setSelectedFont(font)
        }
    }

    fun setFontScale(scale: Float) {
        viewModelScope.launch {
            preferencesRepository.setFontScale(scale)
        }
    }

    fun toggleBookmark(ghazalId: Int) {
        viewModelScope.launch {
            preferencesRepository.toggleBookmark(ghazalId)
        }
    }

    fun showToast(message: String) {
        _toastMessage.value = message
    }

    fun clearToast() {
        _toastMessage.value = null
    }
}
