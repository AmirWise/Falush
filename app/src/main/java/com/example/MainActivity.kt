package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.EditorialTopBar
import com.example.ui.components.FloatingBottomDock
import com.example.ui.components.TypographyAndThemeSheet
import com.example.ui.screens.BookmarksScreen
import com.example.ui.screens.DivanBrowserScreen
import com.example.ui.screens.NiyyatAndFalScreen
import com.example.ui.screens.RecentFalsScreen
import com.example.ui.theme.ColorPaletteTheme
import com.example.ui.theme.FaleHafezTheme
import com.example.ui.theme.LocalEditorialColors
import com.example.ui.theme.PersianFontOption
import com.example.ui.theme.ThemeMode
import com.example.viewmodel.AppTab
import com.example.viewmodel.FaleHafezUiState
import com.example.viewmodel.FaleHafezViewModel
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val falViewModel: FaleHafezViewModel = viewModel()
            val uiState by falViewModel.uiState.collectAsStateWithLifecycle()
            val openTypographySheet = remember(falViewModel) { { falViewModel.setTypographySheetOpen(true) } }
            val dismissTypographySheet = remember(falViewModel) { { falViewModel.setTypographySheetOpen(false) } }

            FaleHafezTheme(
                themeMode = uiState.settings.themeMode,
                colorPalette = uiState.settings.colorPalette,
                selectedFont = uiState.settings.selectedFont,
                fontScale = uiState.settings.fontScale
            ) {
                FaleHafezAppContent(
                    uiState = uiState,
                    onDrawFal = falViewModel::drawNewFal,
                    onReturnToNiyyat = falViewModel::returnToNiyyatLanding,
                    onSelectGhazal = falViewModel::openSpecificGhazal,
                    onNavigateAdjacent = falViewModel::navigateAdjacentGhazal,
                    onSelectTab = falViewModel::selectTab,
                    onSearchQueryChange = falViewModel::updateSearchQuery,
                    onToggleBookmark = falViewModel::toggleBookmark,
                    onClearRecentFals = falViewModel::clearRecentFals,
                    onOpenTypographySheet = openTypographySheet,
                    onDismissTypographySheet = dismissTypographySheet,
                    onToggleTheme = falViewModel::cycleThemeMode,
                    onSelectThemeMode = falViewModel::setThemeMode,
                    onSelectPalette = falViewModel::setColorPalette,
                    onSelectFont = falViewModel::setSelectedFont,
                    onChangeFontScale = falViewModel::setFontScale,
                    onShowToast = falViewModel::showToast,
                    onClearToast = falViewModel::clearToast
                )
            }
        }
    }
}

@Composable
fun FaleHafezAppContent(
    uiState: FaleHafezUiState,
    onDrawFal: () -> Unit,
    onReturnToNiyyat: () -> Unit,
    onSelectGhazal: (com.example.model.Ghazal) -> Unit,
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

    LaunchedEffect(uiState.toastMessage) {
        if (uiState.toastMessage != null) {
            delay(2200)
            onClearToast()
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
                selectedFont = uiState.settings.selectedFont,
                selectedPalette = uiState.settings.colorPalette,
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
            Crossfade(
                targetState = uiState.activeTab,
                animationSpec = tween(durationMillis = 140),
                label = "main_tab_page_transition",
                modifier = Modifier.fillMaxSize()
            ) { targetTab ->
                when (targetTab) {
                    AppTab.NIYYAT -> {
                        NiyyatAndFalScreen(
                            currentFal = uiState.currentFalGhazal,
                            falDrawSequence = uiState.falDrawSequence,
                            allGhazals = uiState.allGhazals,
                            sessionHistoryIds = uiState.sessionHistoryIds,
                            bookmarkedIds = uiState.settings.bookmarkedIds,
                            onDrawFal = onDrawFal,
                            onReturnToNiyyat = onReturnToNiyyat,
                            onSelectHistoryGhazal = onSelectGhazal,
                            onNavigateAdjacent = onNavigateAdjacent,
                            onToggleBookmark = onToggleBookmark,
                            onShowToast = onShowToast
                        )
                    }

                    AppTab.DIVAN -> {
                        DivanBrowserScreen(
                            allCount = uiState.allGhazals.size,
                            filteredGhazals = uiState.filteredGhazals,
                            searchQuery = uiState.searchQuery,
                            bookmarkedIds = uiState.settings.bookmarkedIds,
                            onSearchQueryChange = onSearchQueryChange,
                            onSelectGhazal = onSelectGhazal,
                            onToggleBookmark = onToggleBookmark,
                            onBackToNiyyat = { onSelectTab(AppTab.NIYYAT) }
                        )
                    }

                    AppTab.RECENT_FALS -> {
                        RecentFalsScreen(
                            allGhazals = uiState.allGhazals,
                            recentIds = uiState.sessionHistoryIds,
                            bookmarkedIds = uiState.settings.bookmarkedIds,
                            onSelectGhazal = onSelectGhazal,
                            onToggleBookmark = onToggleBookmark,
                            onClearRecent = onClearRecentFals,
                            onBackToNiyyat = { onSelectTab(AppTab.NIYYAT) }
                        )
                    }

                    AppTab.BOOKMARKS -> {
                        BookmarksScreen(
                            allGhazals = uiState.allGhazals,
                            bookmarkedIds = uiState.settings.bookmarkedIds,
                            onSelectGhazal = onSelectGhazal,
                            onToggleBookmark = onToggleBookmark,
                            onBackToNiyyat = { onSelectTab(AppTab.NIYYAT) }
                        )
                    }
                }
            }

            // Floating Pill Toast Confirmation above the Dock
            AnimatedVisibility(
                visible = uiState.toastMessage != null,
                enter = fadeIn() + slideInVertically { it / 2 },
                exit = fadeOut() + slideOutVertically { it / 2 },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 24.dp, vertical = 92.dp)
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
                            text = uiState.toastMessage.orEmpty(),
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.paperBackground
                        )
                    }
                }
            }

            // Modern 4-Tab Floating Bottom Navigation Dock
            FloatingBottomDock(
                activeTab = uiState.activeTab,
                recentFalsCount = uiState.sessionHistoryIds.size,
                bookmarksCount = uiState.settings.bookmarkedIds.size,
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
                onSelectFont = onSelectFont,
                onSelectPalette = onSelectPalette,
                onChangeFontScale = onChangeFontScale,
                onSelectThemeMode = onSelectThemeMode,
                onDismiss = onDismissTypographySheet
            )
        }
    }
}
