package com.example

import android.app.Activity
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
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
import android.os.Looper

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

        val outDir = File("/.aistudio/artifacts/brain/3abaf6e7-980b-4452-8a31-c8193a1fab2c")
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
}
