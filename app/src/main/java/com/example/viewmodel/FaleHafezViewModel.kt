package com.example.viewmodel

import android.app.Application
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.data.HafezRepository
import com.example.data.UserPreferencesRepository
import com.example.data.UserSettings
import com.example.model.Ghazal
import com.example.model.GhazalSummary
import com.example.ui.theme.ColorPaletteTheme
import com.example.ui.theme.PersianFontOption
import com.example.ui.theme.ThemeMode
import com.example.util.PersianNumerals
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

enum class AppTab(val id: String) {
    NIYYAT("niyyat"),
    DIVAN("divan"),
    RECENT_FALS("recent_fals"),
    BOOKMARKS("bookmarks");

    companion object {
        fun fromId(id: String?): AppTab = entries.find { it.id == id } ?: NIYYAT
    }
}

@Immutable
data class ThemeUiState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val colorPalette: ColorPaletteTheme = ColorPaletteTheme.SHIRAZ_TURQUOISE,
    val selectedFont: PersianFontOption = PersianFontOption.VAZIRMATN,
    val fontScale: Float = 1.0f,
    val isLiquidGlassEnabled: Boolean = true
)

@Immutable
data class ToastEvent(
    val id: Long,
    val message: String
)

@Immutable
data class AppChromeUiState(
    val activeTab: AppTab = AppTab.NIYYAT,
    val isTypographySheetOpen: Boolean = false,
    val toastEvent: ToastEvent? = null
)

@Immutable
data class NiyyatUiState(
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
    val currentFal: Ghazal? = null,
    val falDrawSequence: Int = 0,
    val recentSummaries: List<GhazalSummary> = emptyList(),
    val bookmarkedIds: Set<Int> = emptySet(),
    val canReturnToOriginTab: Boolean = false
)

@Immutable
data class DivanUiState(
    val isLoading: Boolean = true,
    val hasError: Boolean = false,
    val totalCount: Int = 0,
    val filteredSummaries: List<GhazalSummary> = emptyList(),
    val appliedQuery: String = "",
    val bookmarkedIds: Set<Int> = emptySet()
)

@Immutable
data class RecentFalsUiState(
    val isLoading: Boolean = true,
    val recentSummaries: List<GhazalSummary> = emptyList(),
    val bookmarkedIds: Set<Int> = emptySet()
)

@Immutable
data class BookmarksUiState(
    val isLoading: Boolean = true,
    val bookmarkedSummaries: List<GhazalSummary> = emptyList()
)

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

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
class FaleHafezViewModel @JvmOverloads constructor(
    application: Application,
    private val savedStateHandle: SavedStateHandle = SavedStateHandle()
) : AndroidViewModel(application) {
    private val hafezRepository = HafezRepository(application.applicationContext)
    private val preferencesRepository = UserPreferencesRepository(application.applicationContext)

    private val bootSettings = preferencesRepository.readBootSettings()

    private val _summaries = MutableStateFlow<List<GhazalSummary>>(emptyList())
    private val _hasLoadError = MutableStateFlow(false)
    private val _searchQuery = MutableStateFlow(savedStateHandle.get<String>(KEY_SEARCH_QUERY).orEmpty())
    private val _activeTab = MutableStateFlow(AppTab.fromId(savedStateHandle.get<String>(KEY_ACTIVE_TAB)))
    private val _currentFalGhazal = MutableStateFlow<Ghazal?>(null)
    private val _falDrawSequence = MutableStateFlow(0)
    private val _sessionDrawnIds = MutableStateFlow(
        savedStateHandle.get<IntArray>(KEY_SESSION_DRAWN_IDS)?.toHashSet() ?: emptySet()
    )
    private val _readerOriginTab = MutableStateFlow(
        savedStateHandle.get<String>(KEY_READER_ORIGIN_TAB)?.let { AppTab.fromId(it) }
    )
    private val _savedNiyyatFalId = MutableStateFlow(savedStateHandle.get<Int>(KEY_SAVED_NIYYAT_FAL_ID))
    private val _isTypographySheetOpen = MutableStateFlow(false)
    private val _toastEvent = MutableStateFlow<ToastEvent?>(null)
    private val _isSettingsLoaded = MutableStateFlow(false)

    // Optimistic theme overrides eliminate rapid-tap stale reads and DataStore latency flashes
    private val _optimisticThemeMode = MutableStateFlow<ThemeMode?>(null)
    private val _optimisticPalette = MutableStateFlow<ColorPaletteTheme?>(null)
    private val _optimisticFont = MutableStateFlow<PersianFontOption?>(null)
    private val _optimisticFontScale = MutableStateFlow<Float?>(null)
    private val _optimisticLiquidGlass = MutableStateFlow<Boolean?>(null)

    private val drawMutex = Mutex()
    private var pendingDrawOnLoad = false
    private var toastCounter = 0L

    val isSettingsLoaded: StateFlow<Boolean> = _isSettingsLoaded.asStateFlow()

    /**
     * Synchronous search query stream for TextField input so IME composition
     * never waits on background filtering.
     */
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val persistedSettingsFlow: StateFlow<UserSettings> = preferencesRepository.settingsFlow
        .onEach { persisted ->
            _isSettingsLoaded.value = true
            _optimisticThemeMode.compareAndSet(persisted.themeMode, null)
            _optimisticPalette.compareAndSet(persisted.colorPalette, null)
            _optimisticFont.compareAndSet(persisted.selectedFont, null)
            _optimisticFontScale.compareAndSet(persisted.fontScale, null)
            _optimisticLiquidGlass.compareAndSet(persisted.isLiquidGlassEnabled, null)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = bootSettings
        )

    private val effectiveSettingsFlow: StateFlow<UserSettings> = combine(
        persistedSettingsFlow,
        _optimisticThemeMode,
        _optimisticPalette,
        _optimisticFont,
        _optimisticFontScale,
        _optimisticLiquidGlass
    ) { values ->
        val persisted = values[0] as UserSettings
        val mode = values[1] as ThemeMode?
        val palette = values[2] as ColorPaletteTheme?
        val font = values[3] as PersianFontOption?
        val scale = values[4] as Float?
        val liquidGlass = values[5] as Boolean?
        persisted.copy(
            themeMode = mode ?: persisted.themeMode,
            colorPalette = palette ?: persisted.colorPalette,
            selectedFont = font ?: persisted.selectedFont,
            fontScale = scale ?: persisted.fontScale,
            isLiquidGlassEnabled = liquidGlass ?: persisted.isLiquidGlassEnabled
        )
    }.distinctUntilChanged().stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = bootSettings
    )

    val themeState: StateFlow<ThemeUiState> = effectiveSettingsFlow
        .map { settings ->
            ThemeUiState(
                themeMode = settings.themeMode,
                colorPalette = settings.colorPalette,
                selectedFont = settings.selectedFont,
                fontScale = settings.fontScale,
                isLiquidGlassEnabled = settings.isLiquidGlassEnabled
            )
        }
        .distinctUntilChanged()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = ThemeUiState(
                themeMode = bootSettings.themeMode,
                colorPalette = bootSettings.colorPalette,
                selectedFont = bootSettings.selectedFont,
                fontScale = bootSettings.fontScale,
                isLiquidGlassEnabled = bootSettings.isLiquidGlassEnabled
            )
        )

    val chromeState: StateFlow<AppChromeUiState> = combine(
        _activeTab,
        _isTypographySheetOpen,
        _toastEvent
    ) { tab, sheetOpen, toast ->
        AppChromeUiState(
            activeTab = tab,
            isTypographySheetOpen = sheetOpen,
            toastEvent = toast
        )
    }.distinctUntilChanged().stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = AppChromeUiState(activeTab = _activeTab.value)
    )

    private val recentSummariesFlow = combine(
        _summaries,
        effectiveSettingsFlow.map { it.recentFalIds }.distinctUntilChanged()
    ) { summaries, recentIds ->
        resolveSummariesByIds(summaries, recentIds)
    }.distinctUntilChanged()

    private val bookmarkedIdsFlow = effectiveSettingsFlow
        .map { it.bookmarkedIds }
        .distinctUntilChanged()

    val niyyatState: StateFlow<NiyyatUiState> = combine(
        _summaries,
        _hasLoadError,
        _currentFalGhazal,
        _falDrawSequence,
        recentSummariesFlow,
        bookmarkedIdsFlow,
        _readerOriginTab
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val summaries = values[0] as List<GhazalSummary>
        val hasError = values[1] as Boolean
        val currentFal = values[2] as Ghazal?
        val drawSeq = values[3] as Int
        @Suppress("UNCHECKED_CAST")
        val recent = values[4] as List<GhazalSummary>
        @Suppress("UNCHECKED_CAST")
        val bookmarks = values[5] as Set<Int>
        val originTab = values[6] as AppTab?

        NiyyatUiState(
            isLoading = summaries.isEmpty() && !hasError,
            hasError = hasError,
            currentFal = currentFal,
            falDrawSequence = drawSeq,
            recentSummaries = recent.take(3),
            bookmarkedIds = bookmarks,
            canReturnToOriginTab = originTab != null && originTab != AppTab.NIYYAT
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = NiyyatUiState()
    )

    private val debouncedSearchQueryFlow = _searchQuery
        .map { it }
        .distinctUntilChanged()
        .debounce { query ->
            val trimmed = query.trim()
            if (trimmed.isEmpty() || PersianNumerals.toEnglishDigits(trimmed).toIntOrNull() != null) {
                0L
            } else {
                90L
            }
        }

    private val filteredSummariesFlow = combine(_summaries, debouncedSearchQueryFlow) { summaries, query ->
        summaries to query
    }.mapLatest { (summaries, query) ->
        if (summaries.isEmpty()) {
            query to emptyList()
        } else if (query.isBlank()) {
            query to summaries
        } else {
            query to hafezRepository.searchSummaries(query)
        }
    }.flowOn(Dispatchers.Default)

    val divanState: StateFlow<DivanUiState> = combine(
        _summaries,
        _hasLoadError,
        filteredSummariesFlow,
        bookmarkedIdsFlow
    ) { summaries, hasError, (appliedQuery, filtered), bookmarks ->
        DivanUiState(
            isLoading = summaries.isEmpty() && !hasError,
            hasError = hasError,
            totalCount = summaries.size,
            filteredSummaries = filtered,
            appliedQuery = appliedQuery,
            bookmarkedIds = bookmarks
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DivanUiState()
    )

    val recentState: StateFlow<RecentFalsUiState> = combine(
        _summaries,
        recentSummariesFlow,
        bookmarkedIdsFlow
    ) { summaries, recent, bookmarks ->
        RecentFalsUiState(
            isLoading = summaries.isEmpty() && !_hasLoadError.value,
            recentSummaries = recent,
            bookmarkedIds = bookmarks
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = RecentFalsUiState()
    )

    val bookmarksState: StateFlow<BookmarksUiState> = combine(
        _summaries,
        bookmarkedIdsFlow
    ) { summaries, bookmarks ->
        val items = if (summaries.isEmpty() || bookmarks.isEmpty()) {
            emptyList()
        } else {
            summaries.filter { it.id in bookmarks }
        }
        BookmarksUiState(
            isLoading = summaries.isEmpty() && !_hasLoadError.value,
            bookmarkedSummaries = items
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BookmarksUiState()
    )

    /**
     * Backward-compatible monolithic UiState flow used by legacy Robolectric tests.
     * In production, MainActivity subscribes only to sliced flows above so full 495-Ghazal
     * objects are never loaded into memory unless this compatibility flow is collected.
     */
    private val lazyAllGhazalsFlow = flow {
        emit(runCatching { hafezRepository.getAllGhazals() }.getOrDefault(emptyList()))
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val uiState: StateFlow<FaleHafezUiState> = combine(
        lazyAllGhazalsFlow,
        divanState,
        _searchQuery,
        chromeState,
        niyyatState,
        effectiveSettingsFlow
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val allGhazals = values[0] as List<Ghazal>
        val divan = values[1] as DivanUiState
        val query = values[2] as String
        val chrome = values[3] as AppChromeUiState
        val niyyat = values[4] as NiyyatUiState
        val settings = values[5] as UserSettings

        val ghazalById = if (allGhazals.isEmpty()) {
            emptyMap()
        } else {
            allGhazals.associateBy { it.id }
        }
        val filteredFull = if (allGhazals.isEmpty()) {
            emptyList()
        } else {
            divan.filteredSummaries.mapNotNull { ghazalById[it.id] }
        }

        FaleHafezUiState(
            isLoading = allGhazals.isEmpty() && niyyat.isLoading,
            allGhazals = allGhazals,
            filteredGhazals = filteredFull,
            searchQuery = query,
            activeTab = chrome.activeTab,
            currentFalGhazal = niyyat.currentFal,
            falDrawSequence = niyyat.falDrawSequence,
            sessionHistoryIds = settings.recentFalIds,
            settings = settings,
            isTypographySheetOpen = chrome.isTypographySheetOpen,
            toastMessage = chrome.toastEvent?.message
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FaleHafezUiState()
    )

    init {
        loadDivanDataset()
    }

    fun retryLoad() {
        loadDivanDataset()
    }

    private fun loadDivanDataset() {
        viewModelScope.launch {
            _hasLoadError.value = false
            val loadedSummaries = runCatching { hafezRepository.getGhazalSummaries() }.getOrNull()
            if (loadedSummaries.isNullOrEmpty()) {
                _hasLoadError.value = true
                return@launch
            }
            _summaries.value = loadedSummaries

            // Restore previously viewed Ghazal after process death if none was opened meanwhile
            if (_currentFalGhazal.value == null) {
                val savedFalId = savedStateHandle.get<Int>(KEY_CURRENT_FAL_ID)
                if (savedFalId != null) {
                    val restored = runCatching { hafezRepository.getGhazalById(savedFalId) }.getOrNull()
                    if (restored != null) {
                        _currentFalGhazal.value = restored
                    }
                }
            }

            if (pendingDrawOnLoad) {
                pendingDrawOnLoad = false
                drawNewFal()
            }
        }
    }

    private fun resolveSummariesByIds(
        summaries: List<GhazalSummary>,
        ids: List<Int>
    ): List<GhazalSummary> {
        if (summaries.isEmpty() || ids.isEmpty()) return emptyList()
        return ids.mapNotNull { id ->
            summaries.getOrNull(id - 1)?.takeIf { it.id == id } ?: summaries.find { it.id == id }
        }
    }

    fun drawNewFal() {
        val summaries = _summaries.value
        if (summaries.isEmpty()) {
            pendingDrawOnLoad = true
            return
        }

        viewModelScope.launch {
            drawMutex.withLock {
                val total = _summaries.value.size
                if (total == 0) return@withLock

                val currentDrawn = _sessionDrawnIds.value
                val selected = hafezRepository.drawCryptographicRandomGhazalById(
                    totalCount = total,
                    drawnIdsInSession = currentDrawn
                )

                val updatedDrawn = if (currentDrawn.size + 1 >= total) {
                    setOf(selected.id)
                } else {
                    currentDrawn + selected.id
                }
                _sessionDrawnIds.value = updatedDrawn
                savedStateHandle[KEY_SESSION_DRAWN_IDS] = updatedDrawn.toIntArray()

                setReaderOrigin(null)
                _savedNiyyatFalId.value = selected.id
                savedStateHandle[KEY_SAVED_NIYYAT_FAL_ID] = selected.id
                setCurrentFalAndPersist(selected, AppTab.NIYYAT)
                _falDrawSequence.update { it + 1 }

                withContext(NonCancellable) {
                    preferencesRepository.recordRecentFal(selected.id)
                }
            }
        }
    }

    fun returnToNiyyatLanding() {
        setReaderOrigin(null)
        _savedNiyyatFalId.value = null
        savedStateHandle[KEY_SAVED_NIYYAT_FAL_ID] = null
        setCurrentFalAndPersist(null, AppTab.NIYYAT)
    }

    fun returnFromReaderBack() {
        val origin = _readerOriginTab.value
        if (origin != null && origin != AppTab.NIYYAT) {
            setReaderOrigin(null)
            _activeTab.value = origin
            savedStateHandle[KEY_ACTIVE_TAB] = origin.id

            val savedNiyyatId = _savedNiyyatFalId.value
            if (savedNiyyatId != null) {
                viewModelScope.launch {
                    val restored = runCatching { hafezRepository.getGhazalById(savedNiyyatId) }.getOrNull()
                    _currentFalGhazal.value = restored
                    savedStateHandle[KEY_CURRENT_FAL_ID] = restored?.id
                }
            } else {
                _currentFalGhazal.value = null
                savedStateHandle[KEY_CURRENT_FAL_ID] = null
            }
        } else {
            returnToNiyyatLanding()
        }
    }

    fun openGhazalById(ghazalId: Int) {
        val currentTab = _activeTab.value
        if (currentTab != AppTab.NIYYAT) {
            setReaderOrigin(currentTab)
        }
        viewModelScope.launch {
            val loaded = runCatching { hafezRepository.getGhazalById(ghazalId) }.getOrNull() ?: return@launch
            setCurrentFalAndPersist(loaded, AppTab.NIYYAT)
            _falDrawSequence.update { it + 1 }
        }
    }

    fun openSpecificGhazal(ghazal: Ghazal) {
        val currentTab = _activeTab.value
        if (currentTab != AppTab.NIYYAT) {
            setReaderOrigin(currentTab)
        }
        setCurrentFalAndPersist(ghazal, AppTab.NIYYAT)
        _falDrawSequence.update { it + 1 }
    }

    fun navigateAdjacentGhazal(delta: Int) {
        val current = _currentFalGhazal.value ?: return
        val total = _summaries.value.size.takeIf { it > 0 } ?: 495
        viewModelScope.launch {
            val next = runCatching {
                hafezRepository.getAdjacentGhazal(current.id, delta, total)
            }.getOrNull() ?: return@launch
            _currentFalGhazal.value = next
            savedStateHandle[KEY_CURRENT_FAL_ID] = next.id
            if (_readerOriginTab.value == null) {
                _savedNiyyatFalId.value = next.id
                savedStateHandle[KEY_SAVED_NIYYAT_FAL_ID] = next.id
            }
            _falDrawSequence.update { it + 1 }
        }
    }

    fun selectTab(tab: AppTab) {
        if (tab == AppTab.NIYYAT && _activeTab.value == AppTab.NIYYAT && _currentFalGhazal.value != null) {
            returnToNiyyatLanding()
        } else {
            if (tab != AppTab.NIYYAT) {
                setReaderOrigin(null)
            }
            _activeTab.value = tab
            savedStateHandle[KEY_ACTIVE_TAB] = tab.id
        }
    }

    private fun setReaderOrigin(origin: AppTab?) {
        _readerOriginTab.value = origin
        savedStateHandle[KEY_READER_ORIGIN_TAB] = origin?.id
    }

    private fun setCurrentFalAndPersist(ghazal: Ghazal?, tab: AppTab) {
        _currentFalGhazal.value = ghazal
        _activeTab.value = tab
        savedStateHandle[KEY_CURRENT_FAL_ID] = ghazal?.id
        savedStateHandle[KEY_ACTIVE_TAB] = tab.id
    }

    fun clearRecentFals() {
        viewModelScope.launch {
            preferencesRepository.clearRecentFals()
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        savedStateHandle[KEY_SEARCH_QUERY] = query
    }

    fun setTypographySheetOpen(open: Boolean) {
        _isTypographySheetOpen.value = open
    }

    fun setThemeMode(mode: ThemeMode) {
        _optimisticThemeMode.value = mode
        viewModelScope.launch {
            withContext(NonCancellable) {
                preferencesRepository.setThemeMode(mode)
            }
        }
    }

    fun setColorPalette(palette: ColorPaletteTheme) {
        _optimisticPalette.value = palette
        viewModelScope.launch {
            withContext(NonCancellable) {
                preferencesRepository.setColorPalette(palette)
            }
        }
    }

    fun cycleThemeMode(isSystemDark: Boolean = false) {
        val current = _optimisticThemeMode.value ?: persistedSettingsFlow.value.themeMode
        val next = when (current) {
            ThemeMode.SYSTEM -> if (isSystemDark) ThemeMode.LIGHT else ThemeMode.DARK
            ThemeMode.LIGHT -> ThemeMode.DARK
            ThemeMode.DARK -> ThemeMode.LIGHT
        }
        setThemeMode(next)
    }

    fun setSelectedFont(font: PersianFontOption) {
        _optimisticFont.value = font
        viewModelScope.launch {
            withContext(NonCancellable) {
                preferencesRepository.setSelectedFont(font)
            }
        }
    }

    fun setFontScale(scale: Float) {
        val clamped = scale.coerceIn(0.85f, 1.35f)
        _optimisticFontScale.value = clamped
        viewModelScope.launch {
            withContext(NonCancellable) {
                preferencesRepository.setFontScale(clamped)
            }
        }
    }

    fun setLiquidGlassEnabled(enabled: Boolean) {
        _optimisticLiquidGlass.value = enabled
        viewModelScope.launch {
            withContext(NonCancellable) {
                preferencesRepository.setLiquidGlassEnabled(enabled)
            }
        }
    }

    fun toggleBookmark(ghazalId: Int) {
        viewModelScope.launch {
            withContext(NonCancellable) {
                preferencesRepository.toggleBookmark(ghazalId)
            }
        }
    }

    fun showToast(message: String) {
        toastCounter += 1L
        _toastEvent.value = ToastEvent(id = toastCounter, message = message)
    }

    fun clearToast() {
        _toastEvent.value = null
    }

    companion object {
        private const val KEY_ACTIVE_TAB = "active_tab_id"
        private const val KEY_CURRENT_FAL_ID = "current_fal_id"
        private const val KEY_SEARCH_QUERY = "search_query"
        private const val KEY_READER_ORIGIN_TAB = "reader_origin_tab_id"
        private const val KEY_SAVED_NIYYAT_FAL_ID = "saved_niyyat_fal_id"
        private const val KEY_SESSION_DRAWN_IDS = "session_drawn_ids"
    }
}
