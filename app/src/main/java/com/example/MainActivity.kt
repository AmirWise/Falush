package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.ReportDrawnWhen
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.Ghazal
import com.example.ui.components.EditorialTopBar
import com.example.ui.components.FloatingBottomDock
import com.example.ui.components.TypographyAndThemeSheet
import com.example.ui.screens.BookmarksScreen
import com.example.ui.screens.DivanBrowserScreen
import com.example.ui.screens.NiyyatAndFalScreen
import com.example.ui.screens.RecentFalsScreen
import com.example.ui.theme.ColorPaletteTheme
import com.example.ui.theme.FaleHafezTheme
import com.example.ui.theme.LiquidAmbientBackground
import com.example.ui.theme.LocalEditorialColors
import com.example.ui.theme.LocalLiquidBackdrop
import com.example.ui.theme.PersianFontOption
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.liquidBackdropSource
import com.example.ui.theme.rememberLiquidBackdropState
import com.example.viewmodel.AppTab
import com.example.viewmodel.FaleHafezUiState
import com.example.viewmodel.FaleHafezViewModel
import com.example.viewmodel.ToastEvent
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    private val falViewModel: FaleHafezViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            FaleHafezAppRoot(viewModel = falViewModel)
        }
    }
}

@Composable
fun FaleHafezAppRoot(viewModel: FaleHafezViewModel) {
    val themeState by viewModel.themeState.collectAsStateWithLifecycle()
    val chromeState by viewModel.chromeState.collectAsStateWithLifecycle()
    val niyyatReady by viewModel.niyyatState.collectAsStateWithLifecycle()
    val isSystemDark = isSystemInDarkTheme()

    ReportDrawnWhen { !niyyatReady.isLoading }

    val openTypographySheet = remember(viewModel) { { viewModel.setTypographySheetOpen(true) } }
    val dismissTypographySheet = remember(viewModel) { { viewModel.setTypographySheetOpen(false) } }
    val toggleTheme = remember(viewModel, isSystemDark) {
        { viewModel.cycleThemeMode(isSystemDark) }
    }
    val backToNiyyatTab = remember(viewModel) { { viewModel.selectTab(AppTab.NIYYAT) } }

    FaleHafezTheme(
        themeMode = themeState.themeMode,
        colorPalette = themeState.colorPalette,
        selectedFont = themeState.selectedFont,
        fontScale = themeState.fontScale,
        isLiquidGlassEnabled = themeState.isLiquidGlassEnabled
    ) {
        val colors = LocalEditorialColors.current
        val backdropState = rememberLiquidBackdropState(enabled = themeState.isLiquidGlassEnabled)

        CompositionLocalProvider(LocalLiquidBackdrop provides backdropState) {
            Box(modifier = Modifier.fillMaxSize()) {
                Scaffold(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colors.paperBackground),
                    containerColor = colors.paperBackground,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    topBar = {
                        EditorialTopBar(
                            onOpenTypographySheet = openTypographySheet,
                            onToggleTheme = toggleTheme
                        )
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .liquidBackdropSource(backdropState)
                        ) {
                            LiquidAmbientBackground(modifier = Modifier.fillMaxSize())

                            RetainedTabHost(
                                activeTab = chromeState.activeTab,
                                modifier = Modifier.fillMaxSize()
                            ) { tab, isActive ->
                                when (tab) {
                                    AppTab.NIYYAT -> {
                                        val niyyat by viewModel.niyyatState.collectAsStateWithLifecycle()
                                        NiyyatAndFalScreen(
                                            currentFal = niyyat.currentFal,
                                            falDrawSequence = niyyat.falDrawSequence,
                                            recentSummaries = niyyat.recentSummaries,
                                            bookmarkedIds = niyyat.bookmarkedIds,
                                            isActiveTab = isActive,
                                            onDrawFal = viewModel::drawNewFal,
                                            onReturnToNiyyat = viewModel::returnToNiyyatLanding,
                                            onBackFromReader = viewModel::returnFromReaderBack,
                                            onSelectHistoryGhazalId = viewModel::openGhazalById,
                                            onNavigateAdjacent = viewModel::navigateAdjacentGhazal,
                                            onToggleBookmark = viewModel::toggleBookmark,
                                            onShowToast = viewModel::showToast
                                        )
                                    }

                                    AppTab.DIVAN -> {
                                        val divan by viewModel.divanState.collectAsStateWithLifecycle()
                                        val immediateSearchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
                                        DivanBrowserScreen(
                                            isLoading = divan.isLoading,
                                            hasError = divan.hasError,
                                            allCount = divan.totalCount,
                                            filteredSummaries = divan.filteredSummaries,
                                            searchQuery = immediateSearchQuery,
                                            appliedQuery = divan.appliedQuery,
                                            bookmarkedIds = divan.bookmarkedIds,
                                            isActiveTab = isActive,
                                            onSearchQueryChange = viewModel::updateSearchQuery,
                                            onSelectGhazalId = viewModel::openGhazalById,
                                            onToggleBookmark = viewModel::toggleBookmark,
                                            onRetryLoad = viewModel::retryLoad,
                                            onBackToNiyyat = backToNiyyatTab
                                        )
                                    }

                                    AppTab.RECENT_FALS -> {
                                        val recent by viewModel.recentState.collectAsStateWithLifecycle()
                                        RecentFalsScreen(
                                            isLoading = recent.isLoading,
                                            recentSummaries = recent.recentSummaries,
                                            bookmarkedIds = recent.bookmarkedIds,
                                            isActiveTab = isActive,
                                            onSelectGhazalId = viewModel::openGhazalById,
                                            onToggleBookmark = viewModel::toggleBookmark,
                                            onClearRecent = viewModel::clearRecentFals,
                                            onBackToNiyyat = backToNiyyatTab
                                        )
                                    }

                                    AppTab.BOOKMARKS -> {
                                        val bookmarks by viewModel.bookmarksState.collectAsStateWithLifecycle()
                                        BookmarksScreen(
                                            isLoading = bookmarks.isLoading,
                                            bookmarkedSummaries = bookmarks.bookmarkedSummaries,
                                            isActiveTab = isActive,
                                            onSelectGhazalId = viewModel::openGhazalById,
                                            onToggleBookmark = viewModel::toggleBookmark,
                                            onBackToNiyyat = backToNiyyatTab
                                        )
                                    }
                                }
                            }
                        }

                        EditorialToastOverlay(
                            toastEvent = chromeState.toastEvent,
                            onClearToast = viewModel::clearToast,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(horizontal = 24.dp, vertical = 92.dp)
                        )

                        FloatingBottomDock(
                            activeTab = chromeState.activeTab,
                            onSelectTab = viewModel::selectTab,
                            modifier = Modifier.align(Alignment.BottomCenter)
                        )
                    }
                }

                AnimatedVisibility(
                    visible = chromeState.isTypographySheetOpen,
                    enter = fadeIn(animationSpec = tween(160)),
                    exit = fadeOut(animationSpec = tween(130))
                ) {
                    TypographyAndThemeSheet(
                        selectedFont = themeState.selectedFont,
                        selectedPalette = themeState.colorPalette,
                        fontScale = themeState.fontScale,
                        themeMode = themeState.themeMode,
                        isLiquidGlassEnabled = themeState.isLiquidGlassEnabled,
                        onSelectFont = viewModel::setSelectedFont,
                        onSelectPalette = viewModel::setColorPalette,
                        onChangeFontScale = viewModel::setFontScale,
                        onSelectThemeMode = viewModel::setThemeMode,
                        onToggleLiquidGlass = viewModel::setLiquidGlassEnabled,
                        onDismiss = dismissTypographySheet
                    )
                }
            }
        }
    }
}

/**
 * Composes only the active tab while preserving each tab's saveable scroll and UI state,
 * eliminating background layout/recomposition work on hidden 495-item LazyColumns.
 */
@Composable
private fun RetainedTabHost(
    activeTab: AppTab,
    modifier: Modifier = Modifier,
    content: @Composable (tab: AppTab, isActive: Boolean) -> Unit
) {
    val saveableStateHolder = rememberSaveableStateHolder()

    Box(modifier = modifier) {
        saveableStateHolder.SaveableStateProvider(key = activeTab.id) {
            content(activeTab, true)
        }
    }
}

/**
 * Stateless presentation entry point preserved for screenshot & UI test compatibility.
 */
@Composable
fun FaleHafezAppContent(
    uiState: FaleHafezUiState,
    onDrawFal: () -> Unit,
    onReturnToNiyyat: () -> Unit,
    onSelectGhazal: (Ghazal) -> Unit,
    onNavigateAdjacent: (Int) -> Unit,
    onSelectTab: (AppTab) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onToggleBookmark: (Int) -> Unit,
    onClearRecentFals: () -> Unit,
    onOpenTypographySheet: () -> Unit,
    onDismissTypographySheet: () -> Unit,
    onToggleTheme: () -> Unit,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onSelectPalette: (ColorPaletteTheme) -> Unit,
    onSelectFont: (PersianFontOption) -> Unit,
    onChangeFontScale: (Float) -> Unit,
    onShowToast: (String) -> Unit,
    onClearToast: () -> Unit
) {
    val colors = LocalEditorialColors.current
    val backToNiyyatTab = remember(onSelectTab) { { onSelectTab(AppTab.NIYYAT) } }

    val summaryById = remember(uiState.allGhazals) {
        uiState.allGhazals.associate { it.id to it.toSummary() }
    }
    val recentSummaries = remember(summaryById, uiState.sessionHistoryIds) {
        uiState.sessionHistoryIds.mapNotNull { summaryById[it] }
    }
    val filteredSummaries = remember(uiState.filteredGhazals) {
        uiState.filteredGhazals.map { it.toSummary() }
    }
    val bookmarkedSummaries = remember(uiState.allGhazals, uiState.settings.bookmarkedIds) {
        uiState.allGhazals
            .filter { it.id in uiState.settings.bookmarkedIds }
            .map { it.toSummary() }
    }
    val onSelectById = remember(uiState.allGhazals, onSelectGhazal) {
        { id: Int ->
            val found = uiState.allGhazals.getOrNull(id - 1)?.takeIf { it.id == id }
                ?: uiState.allGhazals.find { it.id == id }
            if (found != null) onSelectGhazal(found)
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.paperBackground),
        containerColor = colors.paperBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            EditorialTopBar(
                onOpenTypographySheet = onOpenTypographySheet,
                onToggleTheme = onToggleTheme
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            RetainedTabHost(
                activeTab = uiState.activeTab,
                modifier = Modifier.fillMaxSize()
            ) { targetTab, isActive ->
                when (targetTab) {
                    AppTab.NIYYAT -> {
                        NiyyatAndFalScreen(
                            currentFal = uiState.currentFalGhazal,
                            falDrawSequence = uiState.falDrawSequence,
                            recentSummaries = recentSummaries.take(3),
                            bookmarkedIds = uiState.settings.bookmarkedIds,
                            isActiveTab = isActive,
                            onDrawFal = onDrawFal,
                            onReturnToNiyyat = onReturnToNiyyat,
                            onSelectHistoryGhazalId = onSelectById,
                            onNavigateAdjacent = onNavigateAdjacent,
                            onToggleBookmark = onToggleBookmark,
                            onShowToast = onShowToast
                        )
                    }

                    AppTab.DIVAN -> {
                        DivanBrowserScreen(
                            isLoading = uiState.isLoading,
                            allCount = uiState.allGhazals.size,
                            filteredSummaries = filteredSummaries,
                            searchQuery = uiState.searchQuery,
                            bookmarkedIds = uiState.settings.bookmarkedIds,
                            isActiveTab = isActive,
                            onSearchQueryChange = onSearchQueryChange,
                            onSelectGhazalId = onSelectById,
                            onToggleBookmark = onToggleBookmark,
                            onBackToNiyyat = backToNiyyatTab
                        )
                    }

                    AppTab.RECENT_FALS -> {
                        RecentFalsScreen(
                            isLoading = uiState.isLoading,
                            recentSummaries = recentSummaries,
                            bookmarkedIds = uiState.settings.bookmarkedIds,
                            isActiveTab = isActive,
                            onSelectGhazalId = onSelectById,
                            onToggleBookmark = onToggleBookmark,
                            onClearRecent = onClearRecentFals,
                            onBackToNiyyat = backToNiyyatTab
                        )
                    }

                    AppTab.BOOKMARKS -> {
                        BookmarksScreen(
                            isLoading = uiState.isLoading,
                            bookmarkedSummaries = bookmarkedSummaries,
                            isActiveTab = isActive,
                            onSelectGhazalId = onSelectById,
                            onToggleBookmark = onToggleBookmark,
                            onBackToNiyyat = backToNiyyatTab
                        )
                    }
                }
            }

            EditorialToastOverlay(
                toastEvent = uiState.toastMessage?.let { ToastEvent(id = it.hashCode().toLong(), message = it) },
                onClearToast = onClearToast,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 24.dp, vertical = 92.dp)
            )

            FloatingBottomDock(
                activeTab = uiState.activeTab,
                onSelectTab = onSelectTab,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }

        if (uiState.isTypographySheetOpen) {
            TypographyAndThemeSheet(
                selectedFont = uiState.settings.selectedFont,
                selectedPalette = uiState.settings.colorPalette,
                fontScale = uiState.settings.fontScale,
                themeMode = uiState.settings.themeMode,
                isLiquidGlassEnabled = uiState.settings.isLiquidGlassEnabled,
                onSelectFont = onSelectFont,
                onSelectPalette = onSelectPalette,
                onChangeFontScale = onChangeFontScale,
                onSelectThemeMode = onSelectThemeMode,
                onDismiss = onDismissTypographySheet
            )
        }
    }
}

@Composable
private fun EditorialToastOverlay(
    toastEvent: ToastEvent?,
    onClearToast: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalEditorialColors.current

    LaunchedEffect(toastEvent?.id) {
        if (toastEvent != null) {
            delay(2200)
            onClearToast()
        }
    }

    AnimatedVisibility(
        visible = toastEvent != null,
        enter = fadeIn() + slideInVertically { it / 2 },
        exit = fadeOut() + slideOutVertically { it / 2 },
        modifier = modifier
    ) {
        Surface(
            shape = CircleShape,
            color = colors.inkPrimary,
            border = BorderStroke(1.dp, colors.accentGold.copy(alpha = 0.5f)),
            modifier = Modifier.testTag("editorial_toast_banner")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.CheckCircle,
                    contentDescription = null,
                    tint = colors.accentGold,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = toastEvent?.message.orEmpty(),
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.paperBackground
                )
            }
        }
    }
}
