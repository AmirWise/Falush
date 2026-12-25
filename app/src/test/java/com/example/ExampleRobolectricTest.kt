package com.example

import android.app.Activity
import android.app.Application
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import android.view.View
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.printToString
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.test.core.app.ApplicationProvider
import com.example.data.HafezRepository
import com.example.data.UserSettings
import com.example.ui.theme.ColorPaletteTheme
import com.example.ui.theme.FaleHafezTheme
import com.example.ui.theme.PersianFontOption
import com.example.ui.theme.ThemeMode
import com.example.util.CopyShareHelper
import com.example.util.PersianNumerals
import com.example.viewmodel.AppTab
import com.example.viewmodel.FaleHafezUiState
import com.example.viewmodel.FaleHafezViewModel
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `verify app name and complete 495 Ghazals with Tafsir loaded offline`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("فالوش", appName)

        val repo = HafezRepository(context)
        val ghazals = repo.loadFromAssetsBlocking()
        assertEquals(495, ghazals.size)

        ghazals.forEachIndexed { idx, ghazal ->
            assertEquals(idx + 1, ghazal.id)
            assertEquals(PersianNumerals.toPersian(idx + 1), ghazal.numberFa)
            assertTrue("Ghazal ${ghazal.id} must have couplets", ghazal.couplets.isNotEmpty())
            assertTrue("Ghazal ${ghazal.id} must have tafsir", ghazal.tafsir.isNotBlank())
        }
    }

    @Test
    fun `verify cryptographic random selector avoids session repeats and granular copy works`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = HafezRepository(context)
        val ghazals = repo.loadFromAssetsBlocking()

        val drawnIds = mutableSetOf<Int>()
        repeat(25) {
            val drawn = repo.drawCryptographicRandomGhazal(ghazals, drawnIds)
            assertFalse("Drawn Ghazal must not repeat in session", drawn.id in drawnIds)
            drawnIds.add(drawn.id)
        }
        assertEquals(25, drawnIds.size)

        val firstGhazal = ghazals.first()
        val poemText = firstGhazal.formatPoemOnly()
        val tafsirText = firstGhazal.formatTafsirOnly()
        val fullText = firstGhazal.formatFullFal()

        assertTrue(poemText.contains(firstGhazal.couplets.first().m1))
        assertFalse(poemText.contains(firstGhazal.tafsir))
        assertTrue(tafsirText.contains(firstGhazal.tafsir))
        assertTrue(fullText.contains(firstGhazal.couplets.first().m1))
        assertTrue(fullText.contains(firstGhazal.tafsir))

        assertTrue(CopyShareHelper.copyToClipboard(context, "poem", poemText))
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        assertNotNull(clipboard.primaryClip)
        assertEquals(poemText, clipboard.primaryClip?.getItemAt(0)?.text?.toString())
    }

    @Test
    fun `capture Play Store preview screenshots across screens`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = HafezRepository(context)
        val ghazals = repo.loadFromAssetsBlocking()

        val outDir = File(System.getProperty("java.io.tmpdir"), "falush-playstore-shots")
        outDir.mkdirs()

        var currentState by mutableStateOf(
            FaleHafezUiState(
                isLoading = false,
                allGhazals = ghazals,
                filteredGhazals = ghazals,
                activeTab = AppTab.NIYYAT,
                currentFalGhazal = null,
                sessionHistoryIds = listOf(1, 27, 316),
                settings = UserSettings(
                    themeMode = ThemeMode.DARK,
                    colorPalette = ColorPaletteTheme.SHIRAZ_TURQUOISE,
                    selectedFont = PersianFontOption.VAZIRMATN,
                    bookmarkedIds = setOf(1, 316),
                    recentFalIds = listOf(1, 27, 316)
                )
            )
        )

        var rootView: View? = null

        composeTestRule.setContent {
            rootView = androidx.compose.ui.platform.LocalView.current
            FaleHafezTheme(
                themeMode = currentState.settings.themeMode,
                colorPalette = currentState.settings.colorPalette,
                selectedFont = currentState.settings.selectedFont,
                fontScale = currentState.settings.fontScale
            ) {
                FaleHafezAppContent(
                    uiState = currentState,
                    onDrawFal = {},
                    onReturnToNiyyat = {},
                    onSelectGhazal = {},
                    onNavigateAdjacent = {},
                    onSelectTab = {},
                    onSearchQueryChange = {},
                    onToggleBookmark = {},
                    onClearRecentFals = {},
                    onOpenTypographySheet = {},
                    onDismissTypographySheet = {},
                    onToggleTheme = {},
                    onSelectThemeMode = {},
                    onSelectPalette = {},
                    onSelectFont = {},
                    onChangeFontScale = {},
                    onShowToast = {},
                    onClearToast = {}
                )
            }
        }

        fun saveShot(fileName: String) {
            composeTestRule.waitForIdle()
            shadowOf(Looper.getMainLooper()).idle()
            val v = requireNotNull(rootView)
            val width = v.width.coerceAtLeast(1080)
            val height = v.height.coerceAtLeast(2400)
            val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            v.draw(canvas)
            FileOutputStream(File(outDir, fileName)).use { fos ->
                bmp.compress(Bitmap.CompressFormat.PNG, 100, fos)
            }
        }

        // 1. Niyyat Home Screen (Dark Shiraz Turquoise)
        saveShot("playstore_1_home_niyyat.png")

        // 2. Fal Reading Screen with instant Tafsir + Return to Home button
        currentState = currentState.copy(
            currentFalGhazal = ghazals[315],
            falDrawSequence = 1
        )
        composeTestRule.mainClock.advanceTimeBy(500)
        saveShot("playstore_2_fal_reading.png")

        // 3. Divan Browser Screen (Light Saffron Theme)
        currentState = currentState.copy(
            activeTab = AppTab.DIVAN,
            currentFalGhazal = null,
            settings = currentState.settings.copy(
                themeMode = ThemeMode.LIGHT,
                colorPalette = ColorPaletteTheme.PERSIAN_SAFFRON
            )
        )
        composeTestRule.mainClock.advanceTimeBy(500)
        saveShot("playstore_3_divan_list.png")

        // 4. Recent Fals Screen (Dark Lapis Theme)
        currentState = currentState.copy(
            activeTab = AppTab.RECENT_FALS,
            settings = currentState.settings.copy(
                themeMode = ThemeMode.DARK,
                colorPalette = ColorPaletteTheme.NAJAF_LAPIS
            )
        )
        composeTestRule.mainClock.advanceTimeBy(500)
        saveShot("playstore_4_recent_fals.png")

        assertTrue(File(outDir, "playstore_1_home_niyyat.png").exists())
        assertTrue(File(outDir, "playstore_2_fal_reading.png").exists())
        assertTrue(File(outDir, "playstore_3_divan_list.png").exists())
        assertTrue(File(outDir, "playstore_4_recent_fals.png").exists())
    }

    @Test
    fun `verify full 495-draw session exhaustion and normalized search index`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = HafezRepository(context)
        val ghazals = repo.loadFromAssetsBlocking()

        val drawnIds = HashSet<Int>(ghazals.size)
        repeat(ghazals.size) {
            val drawn = repo.drawCryptographicRandomGhazal(ghazals, drawnIds)
            assertFalse("Ghazal ${drawn.id} repeated before session exhausted", drawn.id in drawnIds)
            drawnIds.add(drawn.id)
        }
        assertEquals(495, drawnIds.size)

        // Verify streaming JsonReader populated searchIndexText cleanly for first & last ghazals
        assertTrue(ghazals.first().searchIndexText.startsWith("1 "))
        assertTrue(ghazals.last().searchIndexText.startsWith("495 "))
        assertTrue(ghazals.first().searchIndexText.contains("ساقی"))
    }

    @Test
    fun `verify ViewModel restores state from SavedStateHandle and filters multi-word queries`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val handle = SavedStateHandle(
            mapOf(
                "active_tab_id" to AppTab.DIVAN.id,
                "current_fal_id" to 3,
                "search_query" to "ترک شیرازی"
            )
        )
        val viewModel = FaleHafezViewModel(app, handle)
        var latestState = FaleHafezUiState()

        composeTestRule.setContent {
            val collected = viewModel.uiState.collectAsStateWithLifecycle()
            latestState = collected.value
        }

        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            shadowOf(Looper.getMainLooper()).idle()
            !latestState.isLoading &&
                latestState.currentFalGhazal?.id == 3 &&
                latestState.filteredGhazals.any { it.id == 3 }
        }

        assertEquals(AppTab.DIVAN, latestState.activeTab)
        assertEquals(3, latestState.currentFalGhazal?.id)
        assertEquals("ترک شیرازی", latestState.searchQuery)
        assertTrue(latestState.filteredGhazals.any { it.id == 3 })

        // Adjacent wrap-around navigation from Ghazal 1 -> 495
        viewModel.openSpecificGhazal(latestState.allGhazals.first())
        viewModel.navigateAdjacentGhazal(-1)
        composeTestRule.waitUntil(timeoutMillis = 3_000) {
            shadowOf(Looper.getMainLooper()).idle()
            latestState.currentFalGhazal?.id == 495
        }
        assertEquals(495, latestState.currentFalGhazal?.id)
    }

    @Test
    fun `verify empty Divan search state renders gracefully`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val ghazals = HafezRepository(context).loadFromAssetsBlocking()
        val emptyState = FaleHafezUiState(
            isLoading = false,
            allGhazals = ghazals,
            filteredGhazals = emptyList(),
            searchQuery = "عبارت_ناموجود_تست",
            activeTab = AppTab.DIVAN
        )

        composeTestRule.setContent {
            FaleHafezTheme {
                FaleHafezAppContent(
                    uiState = emptyState,
                    onDrawFal = {},
                    onReturnToNiyyat = {},
                    onSelectGhazal = {},
                    onNavigateAdjacent = {},
                    onSelectTab = {},
                    onSearchQueryChange = {},
                    onToggleBookmark = {},
                    onClearRecentFals = {},
                    onOpenTypographySheet = {},
                    onDismissTypographySheet = {},
                    onToggleTheme = {},
                    onSelectThemeMode = {},
                    onSelectPalette = {},
                    onSelectFont = {},
                    onChangeFontScale = {},
                    onShowToast = {},
                    onClearToast = {}
                )
            }
        }

        composeTestRule.onNodeWithTag("empty_divan_search_state").assertIsDisplayed()
    }

    @Test
    fun `verify precompiled SQLite repository parity and Persian search correctness`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = HafezRepository(context)
        val jsonGhazals = repo.loadFromAssetsBlocking()
        val summaries = repo.getGhazalSummaries()

        assertEquals(495, summaries.size)
        assertEquals(jsonGhazals.first().title, summaries.first().title)
        assertEquals(jsonGhazals.last().title, summaries.last().title)

        val g1 = repo.getGhazalById(1)
        assertNotNull(g1)
        assertEquals(jsonGhazals.first().couplets, g1?.couplets)
        assertEquals(jsonGhazals.first().tafsir, g1?.tafsir)

        // Exact numeric ID matching without 176-item substring pollution
        val hit1 = repo.searchSummaries("1")
        assertEquals(listOf(1), hit1.map { it.id })

        val hit125 = repo.searchSummaries("۱۲۵")
        assertEquals(listOf(125), hit125.map { it.id })

        val hitTitle1 = repo.searchSummaries("شماره ۱")
        assertEquals(listOf(1), hitTitle1.map { it.id })

        // Diacritic, compound ZWNJ/space, Alef-madda, and Hamza search variants
        assertTrue(repo.searchSummaries("کاملاً").isNotEmpty())
        assertEquals(
            repo.searchSummaries("کاملاً").map { it.id },
            repo.searchSummaries("کاملا").map { it.id }
        )
        assertTrue(repo.searchSummaries("میرود").any { it.id == 5 })
        assertTrue(repo.searchSummaries("می‌رود").any { it.id == 5 })
        assertTrue(repo.searchSummaries("صاحبدلان").any { it.id == 5 })
        assertTrue(repo.searchSummaries("اسمان").isNotEmpty())
        assertEquals(
            repo.searchSummaries("آئین").map { it.id },
            repo.searchSummaries("آیین").map { it.id }
        )
    }

    @Test
    fun `verify reader back navigation preserves origin tab and rapid theme toggle is deterministic`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = FaleHafezViewModel(app, SavedStateHandle())

        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            shadowOf(Looper.getMainLooper()).idle()
            !viewModel.niyyatState.value.isLoading
        }

        // Draw a Fal on Niyyat, then browse Divan and open Ghazal 10
        viewModel.drawNewFal()
        composeTestRule.waitUntil(timeoutMillis = 3_000) {
            shadowOf(Looper.getMainLooper()).idle()
            viewModel.niyyatState.value.currentFal != null
        }
        val drawnId = viewModel.niyyatState.value.currentFal!!.id

        viewModel.selectTab(AppTab.DIVAN)
        assertEquals(AppTab.DIVAN, viewModel.chromeState.value.activeTab)

        viewModel.openGhazalById(10)
        composeTestRule.waitUntil(timeoutMillis = 3_000) {
            shadowOf(Looper.getMainLooper()).idle()
            viewModel.niyyatState.value.currentFal?.id == 10
        }

        // System Back from reader returns to DIVAN and restores the previously drawn Fal
        viewModel.returnFromReaderBack()
        composeTestRule.waitUntil(timeoutMillis = 3_000) {
            shadowOf(Looper.getMainLooper()).idle()
            viewModel.chromeState.value.activeTab == AppTab.DIVAN &&
                viewModel.niyyatState.value.currentFal?.id == drawnId
        }
        assertEquals(AppTab.DIVAN, viewModel.chromeState.value.activeTab)
        assertEquals(drawnId, viewModel.niyyatState.value.currentFal?.id)

        // Rapid consecutive theme toggles must alternate without stale reads
        viewModel.setThemeMode(ThemeMode.LIGHT)
        viewModel.cycleThemeMode(isSystemDark = false)
        assertEquals(ThemeMode.DARK, viewModel.themeState.value.themeMode)
        viewModel.cycleThemeMode(isSystemDark = false)
        assertEquals(ThemeMode.LIGHT, viewModel.themeState.value.themeMode)
    }

    @Test
    fun `verify loading state does not flash empty recent or bookmarks screens`() {
        val loadingState = FaleHafezUiState(
            isLoading = true,
            allGhazals = emptyList(),
            activeTab = AppTab.RECENT_FALS,
            sessionHistoryIds = listOf(1, 2),
            settings = UserSettings(bookmarkedIds = setOf(1), recentFalIds = listOf(1, 2))
        )

        composeTestRule.setContent {
            FaleHafezTheme {
                FaleHafezAppContent(
                    uiState = loadingState,
                    onDrawFal = {},
                    onReturnToNiyyat = {},
                    onSelectGhazal = {},
                    onNavigateAdjacent = {},
                    onSelectTab = {},
                    onSearchQueryChange = {},
                    onToggleBookmark = {},
                    onClearRecentFals = {},
                    onOpenTypographySheet = {},
                    onDismissTypographySheet = {},
                    onToggleTheme = {},
                    onSelectThemeMode = {},
                    onSelectPalette = {},
                    onSelectFont = {},
                    onChangeFontScale = {},
                    onShowToast = {},
                    onClearToast = {}
                )
            }
        }

        composeTestRule.onNodeWithTag("empty_recent_state").assertDoesNotExist()
    }

    @Test
    fun `verify authentic 495 tafsirs completeness and uniqueness`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val ghazals = HafezRepository(context).loadFromAssetsBlocking()
        assertEquals(495, ghazals.size)

        val uniqueTafsirs = HashSet<String>(495)
        ghazals.forEach { g ->
            assertTrue("Ghazal ${g.id} tafsir blank", g.tafsir.isNotBlank())
            assertFalse("Ghazal ${g.id} has placeholder tafsir", g.tafsir.contains("ثبت نشده"))
            assertTrue("Ghazal ${g.id} tafsir too short", g.tafsir.length >= 120)
            uniqueTafsirs.add(g.tafsir.trim())
        }
        assertEquals(495, uniqueTafsirs.size)
        assertTrue(ghazals[142].tafsir.startsWith("گل مراد تو"))
        assertTrue(ghazals[451].tafsir.contains("تردید"))
        assertTrue(ghazals[459].tafsir.contains("گاهی اوقات"))
    }

    @Test
    fun `benchmark SQLite repository startup lookup and Persian search latency`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = HafezRepository(context)

        val t0 = System.nanoTime()
        val summaries = repo.getGhazalSummaries()
        val summaryMs = (System.nanoTime() - t0) / 1_000_000.0
        assertEquals(495, summaries.size)

        val t1 = System.nanoTime()
        val g316 = repo.getGhazalById(316)
        val lookupMs = (System.nanoTime() - t1) / 1_000_000.0
        assertNotNull(g316)

        val t2 = System.nanoTime()
        val hit125 = repo.searchSummaries("۱۲۵")
        val hitLove = repo.searchSummaries("عشق")
        val hitMulti = repo.searchSummaries("ترک شیرازی")
        val searchMs = (System.nanoTime() - t2) / 1_000_000.0

        assertEquals(listOf(125), hit125.map { it.id })
        assertTrue(hitLove.isNotEmpty())
        assertTrue(hitMulti.any { it.id == 3 })

        println("FALUSH_BENCHMARK summaries=${summaryMs}ms lookup=${lookupMs}ms search3=${searchMs}ms")
        assertTrue("Summaries load took too long: ${summaryMs}ms", summaryMs < 3000.0)
        assertTrue("Lookup took too long: ${lookupMs}ms", lookupMs < 500.0)
        assertTrue("Search took too long: ${searchMs}ms", searchMs < 1500.0)
    }

    @Test
    fun `verify Settings sheet opens toggles Liquid Glass switches fonts and closes without crash`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = FaleHafezViewModel(app, SavedStateHandle())

        composeTestRule.setContent {
            FaleHafezAppRoot(viewModel = viewModel)
        }

        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            shadowOf(Looper.getMainLooper()).idle()
            !viewModel.niyyatState.value.isLoading
        }

        assertTrue(viewModel.themeState.value.isLiquidGlassEnabled)

        composeTestRule.onNodeWithTag("typography_switcher_button").performClick()
        shadowOf(Looper.getMainLooper()).idle()
        composeTestRule.waitForIdle()
        runCatching {
            composeTestRule.onNodeWithTag("typography_sheet").assertIsDisplayed()
        }.onFailure { err ->
            println("DEBUG_SETTINGS_TREE:\n" + composeTestRule.onRoot(useUnmergedTree = true).printToString())
            throw err
        }

        // Toggle Liquid Glass off and back on
        composeTestRule.onNodeWithTag("liquid_glass_toggle").performClick()
        shadowOf(Looper.getMainLooper()).idle()
        composeTestRule.waitForIdle()
        assertFalse(viewModel.themeState.value.isLiquidGlassEnabled)

        composeTestRule.onNodeWithTag("liquid_glass_toggle").performClick()
        shadowOf(Looper.getMainLooper()).idle()
        composeTestRule.waitForIdle()
        assertTrue(viewModel.themeState.value.isLiquidGlassEnabled)

        // Switch palette without crash
        composeTestRule.onNodeWithTag("palette_option_najaf_lapis").performClick()
        shadowOf(Looper.getMainLooper()).idle()
        composeTestRule.waitForIdle()
        assertEquals(ColorPaletteTheme.NAJAF_LAPIS, viewModel.themeState.value.colorPalette)

        composeTestRule.onNodeWithTag("close_settings_sheet_button").performClick()
        shadowOf(Looper.getMainLooper()).idle()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("typography_sheet").assertDoesNotExist()
    }

    @Test
    fun `verify hold to draw fal button requires 1350ms hold duration`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val viewModel = FaleHafezViewModel(app, SavedStateHandle())

        composeTestRule.setContent {
            FaleHafezAppRoot(viewModel = viewModel)
        }

        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            shadowOf(Looper.getMainLooper()).idle()
            !viewModel.niyyatState.value.isLoading
        }

        // Disable autoAdvance so down(center) does not drain the 1350ms animation immediately
        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.onNodeWithTag("draw_fal_button").performTouchInput {
            down(center)
        }
        composeTestRule.mainClock.advanceTimeBy(800)
        composeTestRule.onNodeWithTag("draw_fal_button").performTouchInput {
            up()
        }
        composeTestRule.mainClock.autoAdvance = true
        composeTestRule.waitForIdle()
        shadowOf(Looper.getMainLooper()).idle()
        assertEquals(null, viewModel.niyyatState.value.currentFal)

        // Full 1450ms hold MUST draw fal
        composeTestRule.mainClock.autoAdvance = false
        composeTestRule.onNodeWithTag("draw_fal_button").performTouchInput {
            down(center)
        }
        composeTestRule.mainClock.advanceTimeBy(1450)
        composeTestRule.onNodeWithTag("draw_fal_button").performTouchInput {
            up()
        }
        composeTestRule.mainClock.autoAdvance = true
        composeTestRule.waitUntil(timeoutMillis = 3_000) {
            shadowOf(Looper.getMainLooper()).idle()
            viewModel.niyyatState.value.currentFal != null
        }
        assertNotNull(viewModel.niyyatState.value.currentFal)
    }
}
