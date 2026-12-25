package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorProducer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.ColorPaletteTheme
import com.example.ui.theme.LiquidGlassContainer
import com.example.ui.theme.LocalEditorialColors
import com.example.ui.theme.PersianFontOption
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.springPressScale
import com.example.ui.theme.toFontFamily
import com.example.util.PersianNumerals
import com.example.viewmodel.AppTab
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun EditorialTopBar(
    onOpenTypographySheet: () -> Unit,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalEditorialColors.current
    val settingsInteraction = remember { MutableInteractionSource() }
    val settingsPressed by settingsInteraction.collectIsPressedAsState()
    val themeInteraction = remember { MutableInteractionSource() }
    val themePressed by themeInteraction.collectIsPressedAsState()
    val pillBg = if (colors.isLiquidGlass) colors.glassSurface else colors.cardSurface
    val pillBorder = if (colors.isLiquidGlass) colors.glassHighlightBorder else colors.hairlineBorder

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(if (colors.isLiquidGlass) colors.paperBackground.copy(alpha = 0.88f) else colors.paperBackground)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF0E0B0B),
                    border = BorderStroke(1.dp, colors.accentGold.copy(alpha = 0.45f)),
                    modifier = Modifier.size(44.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_falush_logo),
                        contentDescription = stringResource(R.string.app_name),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.padding(2.dp)
                    )
                }

                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.inkPrimary
                        )
                        Surface(
                            color = colors.accentTurquoiseSoft,
                            shape = CircleShape
                        ) {
                            Text(
                                text = "آفلاین",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.accentTurquoise,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = stringResource(R.string.app_subtitle),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.inkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .springPressScale(settingsPressed)
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .background(pillBg, CircleShape)
                        .border(1.dp, pillBorder, CircleShape)
                        .clickable(
                            interactionSource = settingsInteraction,
                            indication = null,
                            onClick = onOpenTypographySheet
                        )
                        .testTag("typography_switcher_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = "تنظیمات",
                            tint = colors.accentTurquoise,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "تنظیمات",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.inkPrimary
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .springPressScale(themePressed)
                        .minimumInteractiveComponentSize()
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(pillBg, CircleShape)
                        .border(1.dp, pillBorder, CircleShape)
                        .clickable(
                            interactionSource = themeInteraction,
                            indication = null,
                            onClick = onToggleTheme
                        )
                        .testTag("theme_toggle_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (colors.isDark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                        contentDescription = stringResource(R.string.cd_theme_toggle),
                        tint = if (colors.isDark) colors.accentGold else colors.inkPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
        HorizontalDivider(thickness = 0.75.dp, color = colors.hairlineBorder)
    }
}

@Composable
fun FloatingBottomDock(
    activeTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalEditorialColors.current
    val targetIndex = activeTab.ordinal.toFloat()
    val animatedTabIndexState = animateFloatAsState(
        targetValue = targetIndex,
        animationSpec = spring(
            dampingRatio = 0.66f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "dock_sliding_pill_index"
    )

    val onClickNiyyat = remember(onSelectTab) { { onSelectTab(AppTab.NIYYAT) } }
    val onClickDivan = remember(onSelectTab) { { onSelectTab(AppTab.DIVAN) } }
    val onClickRecent = remember(onSelectTab) { { onSelectTab(AppTab.RECENT_FALS) } }
    val onClickBookmarks = remember(onSelectTab) { { onSelectTab(AppTab.BOOKMARKS) } }
    val dockShape = remember { RoundedCornerShape(28.dp) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        LiquidGlassContainer(
            shape = dockShape,
            cornerRadiusDp = 28.dp,
            refractionStrengthPx = 22f,
            blurRadiusDp = 16.dp,
            tintOverride = if (colors.isLiquidGlass) colors.glassDockSurface else colors.dockSurface,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .testTag("floating_bottom_dock")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp)
                    .drawBehind {
                        val gapPx = 4.dp.toPx()
                        val pillWidth = ((size.width - gapPx * 3f) / 4f).coerceAtLeast(0f)
                        val idx = animatedTabIndexState.value
                        val visualIndex = if (layoutDirection == LayoutDirection.Rtl) {
                            3f - idx
                        } else {
                            idx
                        }
                        // Liquid droplet stretch during spring travel between tabs
                        val travel = abs(targetIndex - idx)
                        val stretch = (pillWidth * (travel * 0.26f).coerceAtMost(0.30f))
                        val center = visualIndex * (pillWidth + gapPx) + pillWidth * 0.5f
                        val morphedWidth = pillWidth + stretch
                        val pillX = (center - morphedWidth * 0.5f).coerceIn(0f, (size.width - morphedWidth).coerceAtLeast(0f))
                        val cornerPx = 22.dp.toPx()
                        drawRoundRect(
                            color = colors.accentTurquoise,
                            topLeft = Offset(pillX, 0f),
                            size = Size(morphedWidth, size.height),
                            cornerRadius = CornerRadius(cornerPx, cornerPx)
                        )
                        if (colors.isLiquidGlass) {
                            drawRoundRect(
                                color = Color.White.copy(alpha = 0.28f),
                                topLeft = Offset(pillX + 1.dp.toPx(), 1.dp.toPx()),
                                size = Size((morphedWidth - 2.dp.toPx()).coerceAtLeast(0f), (size.height - 2.dp.toPx()).coerceAtLeast(0f)),
                                cornerRadius = CornerRadius(cornerPx, cornerPx),
                                style = Stroke(width = 1.dp.toPx())
                            )
                        }
                    },
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DockTabPill(
                    selected = activeTab == AppTab.NIYYAT,
                    label = stringResource(R.string.tab_niyyat),
                    selectedIcon = Icons.Filled.AutoAwesome,
                    unselectedIcon = Icons.Outlined.AutoAwesome,
                    onClick = onClickNiyyat,
                    testTag = "nav_tab_niyyat",
                    modifier = Modifier.weight(1f)
                )

                DockTabPill(
                    selected = activeTab == AppTab.DIVAN,
                    label = stringResource(R.string.tab_divan),
                    selectedIcon = Icons.AutoMirrored.Filled.MenuBook,
                    unselectedIcon = Icons.AutoMirrored.Outlined.MenuBook,
                    onClick = onClickDivan,
                    testTag = "nav_tab_divan",
                    modifier = Modifier.weight(1f)
                )

                DockTabPill(
                    selected = activeTab == AppTab.RECENT_FALS,
                    label = stringResource(R.string.tab_recent_fals),
                    selectedIcon = Icons.Filled.History,
                    unselectedIcon = Icons.Outlined.History,
                    onClick = onClickRecent,
                    testTag = "nav_tab_recent",
                    modifier = Modifier.weight(1f)
                )

                DockTabPill(
                    selected = activeTab == AppTab.BOOKMARKS,
                    label = stringResource(R.string.tab_bookmarks),
                    selectedIcon = Icons.Filled.Bookmark,
                    unselectedIcon = Icons.Outlined.BookmarkBorder,
                    onClick = onClickBookmarks,
                    testTag = "nav_tab_bookmarks",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun DockTabPill(
    selected: Boolean,
    label: String,
    selectedIcon: ImageVector,
    unselectedIcon: ImageVector,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val colors = LocalEditorialColors.current
    // Read animated color & scale in Draw/Layer phase to avoid per-frame recompositions
    val contentTintState = animateColorAsState(
        targetValue = if (selected) Color.White else colors.inkSecondary,
        animationSpec = tween(160),
        label = "dock_pill_tint"
    )
    val iconScaleState = animateFloatAsState(
        targetValue = if (selected) 1.12f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "dock_icon_scale"
    )
    val painter = rememberVectorPainter(if (selected) selectedIcon else unselectedIcon)
    val labelBaseStyle = MaterialTheme.typography.labelMedium
    val labelStyle = remember(labelBaseStyle, selected) {
        labelBaseStyle.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
    }
    val tintProducer = remember(contentTintState) {
        ColorProducer { contentTintState.value }
    }

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 4.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Canvas(
                modifier = Modifier
                    .size(20.dp)
                    .graphicsLayer {
                        val s = iconScaleState.value
                        scaleX = s
                        scaleY = s
                    }
            ) {
                with(painter) {
                    draw(
                        size = size,
                        colorFilter = ColorFilter.tint(contentTintState.value)
                    )
                }
            }
            Spacer(modifier = Modifier.height(3.dp))
            BasicText(
                text = label,
                style = labelStyle,
                color = tintProducer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun PersianOrnamentDivider(
    modifier: Modifier = Modifier
) {
    val colors = LocalEditorialColors.current
    val gold = colors.accentGold
    val goldSoft = remember(gold) { gold.copy(alpha = 0.55f) }
    val hairline = colors.hairlineBorder
    val density = LocalDensity.current
    val ringStroke = remember(density) { Stroke(width = with(density) { 1.2.dp.toPx() }) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxWidth().height(20.dp)) {
            val midY = size.height / 2f
            val midX = size.width / 2f
            val gap = 28.dp.toPx()

            drawLine(
                color = hairline,
                start = Offset(0f, midY),
                end = Offset((midX - gap).coerceAtLeast(0f), midY),
                strokeWidth = 1.dp.toPx()
            )
            drawLine(
                color = hairline,
                start = Offset((midX + gap).coerceAtMost(size.width), midY),
                end = Offset(size.width, midY),
                strokeWidth = 1.dp.toPx()
            )

            val r = 4.5.dp.toPx()
            drawCircle(
                color = gold,
                radius = r,
                center = Offset(midX, midY),
                style = ringStroke
            )
            drawCircle(
                color = gold,
                radius = 1.8.dp.toPx(),
                center = Offset(midX, midY)
            )
            drawCircle(
                color = goldSoft,
                radius = 2.dp.toPx(),
                center = Offset(midX - 13.dp.toPx(), midY)
            )
            drawCircle(
                color = goldSoft,
                radius = 2.dp.toPx(),
                center = Offset(midX + 13.dp.toPx(), midY)
            )
        }
    }
}

@Composable
fun TypographyAndThemeSheet(
    selectedFont: PersianFontOption,
    selectedPalette: ColorPaletteTheme,
    fontScale: Float,
    themeMode: ThemeMode,
    isLiquidGlassEnabled: Boolean = true,
    onSelectFont: (PersianFontOption) -> Unit,
    onSelectPalette: (ColorPaletteTheme) -> Unit,
    onChangeFontScale: (Float) -> Unit,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onToggleLiquidGlass: (Boolean) -> Unit = {},
    onDismiss: () -> Unit
) {
    BackHandler(onBack = onDismiss)

    val colors = LocalEditorialColors.current
    val screenHeightDp = LocalConfiguration.current.screenHeightDp.dp
    // Keep slider dragging local so global MaterialTheme.typography only rebuilds once settled
    var sliderScale by remember(fontScale) { mutableFloatStateOf(fontScale) }

    val scrimInteraction = remember { MutableInteractionSource() }
    val sheetInteraction = remember { MutableInteractionSource() }
    val sheetShape = remember { RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp) }
    val optionCardShape = remember { RoundedCornerShape(20.dp) }
    val sheetBg = if (colors.isLiquidGlass) {
        colors.paperBackground.copy(alpha = if (colors.isDark) 0.94f else 0.96f)
    } else {
        colors.paperBackground
    }
    val sheetBorderColor = if (colors.isLiquidGlass) colors.glassHighlightBorder else colors.hairlineBorder

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.BottomCenter
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(Color.Black.copy(alpha = if (colors.isDark) 0.62f else 0.42f))
                .clickable(
                    interactionSource = scrimInteraction,
                    indication = null,
                    onClick = onDismiss
                )
        )

        Surface(
            shape = sheetShape,
            color = sheetBg,
            border = BorderStroke(1.dp, sheetBorderColor),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 600.dp)
                .heightIn(max = screenHeightDp * 0.88f)
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable(
                            interactionSource = sheetInteraction,
                            indication = null,
                            onClick = {}
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                ) {
                // Sheet drag indicator + header close button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp, start = 20.dp, end = 20.dp, bottom = 2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .width(42.dp)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(colors.inkSecondary.copy(alpha = 0.35f))
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .minimumInteractiveComponentSize()
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(colors.elevatedSurface, CircleShape)
                            .clickable(onClick = onDismiss)
                            .testTag("close_settings_sheet_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "بستن",
                            tint = colors.inkPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 22.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = screenHeightDp * 0.78f)
                        .testTag("typography_sheet")
                ) {
                    item(key = "header_controls") {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "تنظیمات ظاهر، پالت رنگی و قلم",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.inkPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "هر قلم با پیش‌نمایش زنده نمایش داده شده تا پیش از انتخاب، شکل واقعی آن را ببینید.",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.inkSecondary
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            // 0. Liquid Glass Theme Toggle (Default ON)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(optionCardShape)
                                    .background(
                                        if (isLiquidGlassEnabled) colors.accentTurquoiseSoft else colors.cardSurface,
                                        optionCardShape
                                    )
                                    .border(
                                        width = if (isLiquidGlassEnabled) 1.5.dp else 1.dp,
                                        color = if (isLiquidGlassEnabled) colors.accentTurquoise else colors.hairlineBorder,
                                        shape = optionCardShape
                                    )
                                    .clickable { onToggleLiquidGlass(!isLiquidGlassEnabled) }
                                    .padding(horizontal = 16.dp, vertical = 12.dp)
                                    .testTag("liquid_glass_toggle"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "نمای شیشه مایع (Liquid Glass)",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.inkPrimary
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "انکسار نور واقعی، فیزیک فنری و لبه‌های شیشه‌ای نرم (پیش‌فرض)",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.inkSecondary
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Switch(
                                    checked = isLiquidGlassEnabled,
                                    onCheckedChange = onToggleLiquidGlass,
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = colors.accentTurquoise,
                                        uncheckedThumbColor = colors.inkSecondary,
                                        uncheckedTrackColor = colors.elevatedSurface
                                    )
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // 1. Color Palette Selector
                            Text(
                                text = "پالت رنگی برنامه",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colors.inkPrimary
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                contentPadding = PaddingValues(vertical = 4.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(ColorPaletteTheme.entries, key = { it.id }) { palette ->
                                    val isSelected = palette == selectedPalette
                                    val onPaletteClick = remember(palette, onSelectPalette) {
                                        { onSelectPalette(palette) }
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(20.dp),
                                        color = if (isSelected) colors.accentTurquoiseSoft else colors.cardSurface,
                                        border = BorderStroke(
                                            width = if (isSelected) 2.dp else 1.dp,
                                            color = if (isSelected) colors.accentTurquoise else colors.hairlineBorder
                                        ),
                                        modifier = Modifier
                                            .width(152.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable(onClick = onPaletteClick)
                                    .testTag("palette_option_${palette.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(horizontalArrangement = Arrangement.spacedBy((-6).dp)) {
                                            Box(
                                                modifier = Modifier
                                                    .size(26.dp)
                                                    .clip(CircleShape)
                                                    .background(palette.previewPrimaryLight)
                                                    .border(1.5.dp, Color.White, CircleShape)
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .size(26.dp)
                                                    .clip(CircleShape)
                                                    .background(palette.previewSecondaryLight)
                                                    .border(1.5.dp, Color.White, CircleShape)
                                            )
                                        }

                                        if (isSelected) {
                                            Surface(
                                                shape = CircleShape,
                                                color = colors.accentTurquoise,
                                                modifier = Modifier.size(22.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = Icons.Filled.Check,
                                                        contentDescription = null,
                                                        tint = Color.White,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = palette.titleFa,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.inkPrimary,
                                        maxLines = 1
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = palette.subtitleFa,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.inkSecondary,
                                        maxLines = 2
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // 2. Light / Dark / System Mode Selector
                    Text(
                        text = "حالت روشنایی",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.inkPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = colors.cardSurface,
                        border = BorderStroke(1.dp, colors.hairlineBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ThemeMode.entries.forEach { mode ->
                                val isSelected = mode == themeMode
                                val onModeClick = remember(mode, onSelectThemeMode) {
                                    { onSelectThemeMode(mode) }
                                }
                                Surface(
                                    shape = RoundedCornerShape(15.dp),
                                    color = if (isSelected) colors.accentTurquoise else Color.Transparent,
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(15.dp))
                                        .clickable(onClick = onModeClick)
                                        .testTag("theme_mode_${mode.id}")
                                ) {
                                    Box(
                                        modifier = Modifier.padding(vertical = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = mode.labelFa,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) Color.White else colors.inkPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // 3. Font Scale Slider (smooth local drag; commits on release)
                    val percentageFa = remember(sliderScale) {
                        PersianNumerals.toPersian((sliderScale * 100).roundToInt())
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.font_scale_label),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.inkPrimary
                        )
                        Surface(
                            shape = CircleShape,
                            color = colors.accentTurquoiseSoft
                        ) {
                            Text(
                                text = "$percentageFa٪",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = colors.accentTurquoise,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Slider(
                        value = sliderScale,
                        onValueChange = { sliderScale = it },
                        onValueChangeFinished = { onChangeFontScale(sliderScale) },
                        valueRange = 0.85f..1.35f,
                        steps = 4,
                        colors = SliderDefaults.colors(
                            thumbColor = colors.accentTurquoise,
                            activeTrackColor = colors.accentTurquoise,
                            inactiveTrackColor = colors.hairlineBorder
                        ),
                        modifier = Modifier.testTag("font_scale_slider")
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(thickness = 1.dp, color = colors.hairlineBorder)
                    Spacer(modifier = Modifier.height(14.dp))

                    // 4. Local Persian Fonts Selector Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "انتخاب قلم اشعار و متون",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.inkPrimary
                        )
                        Surface(
                            shape = CircleShape,
                            color = colors.accentTurquoiseSoft
                        ) {
                            Text(
                                text = "پیش‌نمایش زندهٔ قلم",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.accentTurquoise,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            items(
                items = PersianFontOption.entries,
                key = { it.id },
                contentType = { "font_preview_card" }
            ) { fontOption ->
                val selected = fontOption == selectedFont
                val optionFontFamily = remember(fontOption) {
                    fontOption.toFontFamily()
                }
                val titleTextStyle = remember(fontOption, colors.inkPrimary) {
                    TextStyle(
                        fontFamily = optionFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        lineHeight = (28 * fontOption.lineHeightMultiplier).sp,
                        color = colors.inkPrimary
                    )
                }
                val previewTextStyle = remember(fontOption, colors.accentTurquoise, sliderScale) {
                    TextStyle(
                        fontFamily = optionFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = (15 * sliderScale).sp,
                        lineHeight = (26 * sliderScale * fontOption.lineHeightMultiplier).sp,
                        color = colors.accentTurquoise
                    )
                }
                val onSelectThisFont = remember(fontOption, onSelectFont) {
                    { onSelectFont(fontOption) }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(optionCardShape)
                        .background(if (selected) colors.accentTurquoiseSoft else colors.cardSurface, optionCardShape)
                        .border(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) colors.accentTurquoise else colors.hairlineBorder,
                            shape = optionCardShape
                        )
                        .clickable(onClick = onSelectThisFont)
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                        .testTag("font_option_${fontOption.id}"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = fontOption.titleFa,
                            style = titleTextStyle
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    color = if (selected) colors.cardSurface.copy(alpha = 0.7f) else colors.elevatedSurface,
                                    shape = RoundedCornerShape(12.dp)
                                )
                        ) {
                            Text(
                                text = "«دل می‌رود ز دستم صاحب‌دلان خدا را»",
                                style = previewTextStyle,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    RadioButton(
                        selected = selected,
                        onClick = onSelectThisFont,
                        colors = RadioButtonDefaults.colors(
                            selectedColor = colors.accentTurquoise,
                            unselectedColor = colors.inkSecondary
                        )
                    )
                }
            }

            item(key = "footer_credit") {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(thickness = 1.dp, color = colors.hairlineBorder)
                    Spacer(modifier = Modifier.height(14.dp))

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = colors.cardSurface,
                        border = BorderStroke(1.dp, colors.hairlineBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("wise_studio_credit_card")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "طراحی، توسعه و مالکیت اثر",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.inkSecondary
                            )
                            Surface(
                                shape = CircleShape,
                                color = colors.accentTurquoiseSoft
                            ) {
                                Text(
                                    text = stringResource(R.string.wise_studio_credit),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.accentTurquoise,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
            }
            }
        }
    }
}
