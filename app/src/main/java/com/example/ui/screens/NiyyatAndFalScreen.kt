package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.Couplet
import com.example.model.Ghazal
import com.example.ui.theme.LocalEditorialColors
import com.example.util.CopyShareHelper
import com.example.util.PersianNumerals
import kotlinx.coroutines.launch

private val FastSmoothEasing = CubicBezierEasing(0.22f, 1.0f, 0.36f, 1.0f)

private enum class FalContentViewMode(val id: String, val labelFa: String) {
    COMBINED("combined", "شعر و تفسیر"),
    TAFSIR_ONLY("tafsir", "تفسیر فال"),
    POEM_ONLY("poem", "متن غزل")
}

@Composable
fun NiyyatAndFalScreen(
    currentFal: Ghazal?,
    falDrawSequence: Int,
    allGhazals: List<Ghazal>,
    sessionHistoryIds: List<Int>,
    bookmarkedIds: Set<Int>,
    onDrawFal: () -> Unit,
    onReturnToNiyyat: () -> Unit,
    onSelectHistoryGhazal: (Ghazal) -> Unit,
    onNavigateAdjacent: (Int) -> Unit,
    onToggleBookmark: (Int) -> Unit,
    onShowToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (currentFal != null) {
        BackHandler {
            onReturnToNiyyat()
        }
    }

    androidx.compose.animation.Crossfade(
        targetState = currentFal,
        animationSpec = tween(140, easing = FastSmoothEasing),
        label = "niyyat_fal_transition",
        modifier = modifier.fillMaxSize()
    ) { ghazal ->
        if (ghazal == null) {
            NiyyatLandingView(
                allGhazals = allGhazals,
                sessionHistoryIds = sessionHistoryIds,
                onDrawFal = onDrawFal,
                onSelectHistoryGhazal = onSelectHistoryGhazal
            )
        } else {
            FalReadingEditorialView(
                ghazal = ghazal,
                isBookmarked = ghazal.id in bookmarkedIds,
                onRedrawFal = onDrawFal,
                onReturnToNiyyat = onReturnToNiyyat,
                onNavigateAdjacent = onNavigateAdjacent,
                onToggleBookmark = { onToggleBookmark(ghazal.id) },
                onShowToast = onShowToast
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NiyyatLandingView(
    allGhazals: List<Ghazal>,
    sessionHistoryIds: List<Int>,
    onDrawFal: () -> Unit,
    onSelectHistoryGhazal: (Ghazal) -> Unit
) {
    val colors = LocalEditorialColors.current
    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.paperBackground),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 680.dp)
                .verticalScroll(scrollState)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Compact Modern Rounded Hero Card (28.dp corners)
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = colors.cardSurface,
                border = BorderStroke(1.dp, colors.hairlineBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_niyyat_medallion_1793977744739),
                        contentDescription = stringResource(R.string.cd_niyyat_medallion),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp)
                            .height(144.dp)
                            .clip(RoundedCornerShape(20.dp))
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Surface(
                        shape = CircleShape,
                        color = colors.accentTurquoiseSoft
                    ) {
                        Text(
                            text = "تفأل به دیوان لسان‌الغیب",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = colors.accentTurquoise,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = stringResource(R.string.niyyat_heading),
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = colors.inkPrimary,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = colors.elevatedSurface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp)
                    ) {
                        Text(
                            text = "«${stringResource(R.string.niyyat_invocation)}»",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.inkPrimary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = stringResource(R.string.niyyat_instruction),
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.inkSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Full-Width Generously Sized Rounded Editorial Hold-to-Draw Button
                    HoldToDrawFalButton(
                        onDrawComplete = onDrawFal
                    )
                }
            }

            // Recent Fals on Home Screen: Strictly limited to maximum 3 items (.take(3))
            val homeRecentIds = androidx.compose.runtime.remember(sessionHistoryIds) {
                sessionHistoryIds.take(3)
            }
            if (homeRecentIds.isNotEmpty() && allGhazals.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = stringResource(R.string.history_section_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.inkSecondary,
                        modifier = Modifier.padding(bottom = 8.dp, start = 4.dp)
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        homeRecentIds.forEach { id ->
                            val ghazal = allGhazals.getOrNull(id - 1)
                            if (ghazal != null) {
                                Surface(
                                    shape = CircleShape,
                                    color = colors.cardSurface,
                                    border = BorderStroke(1.dp, colors.hairlineBorder),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clickable { onSelectHistoryGhazal(ghazal) }
                                        .testTag("history_chip_${ghazal.id}")
                                ) {
                                    Text(
                                        text = ghazal.title,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Medium,
                                        color = colors.inkPrimary,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Subtle Editorial Ownership Footer (وایز استودیو | Wise Studio)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .testTag("home_wise_studio_footer")
            ) {
                Text(
                    text = "طراحی و توسعه توسط ",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.inkSecondary.copy(alpha = 0.75f)
                )
                Text(
                    text = stringResource(R.string.wise_studio_credit),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.accentTurquoise
                )
            }

            Spacer(modifier = Modifier.height(105.dp))
        }
    }
}

@Composable
private fun HoldToDrawFalButton(
    onDrawComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalEditorialColors.current
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    val interactionSource = androidx.compose.runtime.remember {
        androidx.compose.foundation.interaction.MutableInteractionSource()
    }
    val isPressed by interactionSource.collectIsPressedAsState()
    val progress = androidx.compose.runtime.remember { androidx.compose.animation.core.Animatable(0f) }
    var showBriefTapHint by androidx.compose.runtime.remember { mutableStateOf(false) }

    androidx.compose.runtime.LaunchedEffect(isPressed) {
        if (isPressed) {
            showBriefTapHint = false
            haptic.performHapticFeedback(
                androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress
            )
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = 2000,
                    easing = androidx.compose.animation.core.LinearEasing
                )
            )
            if (progress.value >= 0.99f) {
                haptic.performHapticFeedback(
                    androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress
                )
                onDrawComplete()
                progress.snapTo(0f)
            }
        } else {
            val stoppedAt = progress.value
            if (stoppedAt > 0.01f && stoppedAt < 0.35f) {
                showBriefTapHint = true
            }
            if (stoppedAt > 0f && stoppedAt < 0.99f) {
                progress.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(durationMillis = 240, easing = FastSmoothEasing)
                )
            } else {
                progress.snapTo(0f)
            }
        }
    }

    val isHolding = isPressed
    val isPastMidpoint by androidx.compose.runtime.remember {
        androidx.compose.runtime.derivedStateOf { progress.value > 0.45f }
    }
    val buttonScaleState = androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (isHolding) 0.98f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "hold_btn_scale"
    )

    // Hardware-accelerated zero-clipping, zero-Path, DrawScope-only button
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(88.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {}
            )
            .testTag("draw_fal_button"),
        contentAlignment = Alignment.Center
    ) {
        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
            val p = progress.value.coerceIn(0f, 1f)
            val cornerPx = 24.dp.toPx()
            val cr = androidx.compose.ui.geometry.CornerRadius(cornerPx, cornerPx)

            // 1. Base card surface + subtle turquoise wash
            drawRoundRect(
                color = colors.elevatedSurface,
                cornerRadius = cr
            )
            drawRoundRect(
                color = colors.accentTurquoise.copy(alpha = 0.14f),
                cornerRadius = cr
            )

            // 2. Smooth RTL hardware-accelerated rounded progress fill (zero Path/clip overhead!)
            if (p > 0.005f) {
                val fillW = (size.width * p).coerceIn(0f, size.width)
                drawRoundRect(
                    color = colors.accentTurquoise.copy(alpha = 0.90f),
                    topLeft = androidx.compose.ui.geometry.Offset(size.width - fillW, 0f),
                    size = androidx.compose.ui.geometry.Size(fillW, size.height),
                    cornerRadius = cr
                )
            }

            // 3. Crisp perimeter border
            drawRoundRect(
                color = if (isHolding) colors.accentGold.copy(alpha = 0.88f) else colors.accentTurquoise.copy(alpha = 0.55f),
                cornerRadius = cr,
                style = androidx.compose.ui.graphics.drawscope.Stroke(
                    width = (if (isHolding) 1.5.dp else 1.dp).toPx()
                )
            )
        }

        // Foreground Content Row (Harmonious RTL Editorial Layout)
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Right (Start in RTL): Squircle Turquoise/Gold Icon Badge
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .background(
                        color = if (isHolding) colors.accentGold.copy(alpha = 0.24f) else colors.accentTurquoise,
                        shape = RoundedCornerShape(17.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = if (isHolding) colors.accentGold else Color.White,
                    modifier = Modifier.size(25.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            // Center: Title & Dynamic Interactive Hint
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = if (isHolding) {
                        stringResource(R.string.btn_holding_fal)
                    } else {
                        stringResource(R.string.btn_draw_fal)
                    },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (isPastMidpoint) Color.White else colors.inkPrimary,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = when {
                        isHolding -> "نگه دارید تا نوار نورانی کامل شود…"
                        showBriefTapHint -> "کمی بیشتر نگه دارید تا فال گشوده شود"
                        else -> stringResource(R.string.btn_draw_fal_hint)
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = when {
                        isPastMidpoint -> Color.White.copy(alpha = 0.92f)
                        showBriefTapHint -> colors.accentGold
                        else -> colors.accentTurquoise
                    },
                    maxLines = 1
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Left (End in RTL): Sleek Orbital Progress Ring showing exact completion visually
            Box(
                modifier = Modifier.size(42.dp),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                    val p = progress.value.coerceIn(0f, 1f)
                    val strokeW = 3.2.dp.toPx()
                    val radius = (size.minDimension - strokeW) / 2f
                    val centerPt = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height / 2f)

                    drawCircle(
                        color = if (p > 0.85f) {
                            Color.White.copy(alpha = 0.3f)
                        } else {
                            colors.accentTurquoise.copy(alpha = 0.25f)
                        },
                        radius = radius,
                        center = centerPt,
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = strokeW)
                    )

                    if (p > 0.005f) {
                        drawArc(
                            color = if (p > 0.85f) Color.White else colors.accentGold,
                            startAngle = -90f,
                            sweepAngle = 360f * p,
                            useCenter = false,
                            topLeft = androidx.compose.ui.geometry.Offset(centerPt.x - radius, centerPt.y - radius),
                            size = androidx.compose.ui.geometry.Size(radius * 2f, radius * 2f),
                            style = androidx.compose.ui.graphics.drawscope.Stroke(
                                width = strokeW,
                                cap = androidx.compose.ui.graphics.StrokeCap.Round
                            )
                        )
                    }

                    drawCircle(
                        color = when {
                            p > 0.85f -> Color.White
                            isHolding -> colors.accentGold
                            else -> colors.accentTurquoise
                        },
                        radius = (4.dp + (2.5.dp * p)).toPx(),
                        center = centerPt
                    )
                }
            }
        }
    }
}

@Composable
private fun FalReadingEditorialView(
    ghazal: Ghazal,
    isBookmarked: Boolean,
    onRedrawFal: () -> Unit,
    onReturnToNiyyat: () -> Unit,
    onNavigateAdjacent: (Int) -> Unit,
    onToggleBookmark: () -> Unit,
    onShowToast: (String) -> Unit
) {
    val colors = LocalEditorialColors.current
    val context = LocalContext.current
    val scrollState = rememberScrollState()
    var viewMode by rememberSaveable { mutableStateOf(FalContentViewMode.COMBINED) }

    val toastPoemCopied = stringResource(R.string.toast_copied_poem)
    val toastTafsirCopied = stringResource(R.string.toast_copied_tafsir)
    val toastFullCopied = stringResource(R.string.toast_copied_full)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.paperBackground),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 860.dp)
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .testTag("fal_reading_view")
        ) {
            // 1. Unified Compact Header Bar: Navigation Row + Prominent Actions Row + Segmented Mode Switcher
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = colors.cardSurface,
                border = BorderStroke(1.dp, colors.hairlineBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    // Row A: Prev Ghazal | Title & Couplets Count | Next Ghazal & Bookmark
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = colors.elevatedSurface,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .clickable { onNavigateAdjacent(-1) }
                                .testTag("prev_ghazal_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                                    contentDescription = stringResource(R.string.prev_ghazal),
                                    tint = colors.inkPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = ghazal.title,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = colors.inkPrimary,
                                maxLines = 1,
                                modifier = Modifier.testTag("ghazal_title_text")
                            )
                            Text(
                                text = "${ghazal.coupletsCountFa} ${stringResource(R.string.couplets_count_suffix)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.accentTurquoise
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = if (isBookmarked) colors.accentTurquoiseSoft else colors.elevatedSurface,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .clickable(onClick = onToggleBookmark)
                                    .testTag("bookmark_toggle_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                        contentDescription = stringResource(R.string.bookmark_toggle),
                                        tint = if (isBookmarked) colors.accentTurquoise else colors.inkPrimary,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }

                            Surface(
                                shape = CircleShape,
                                color = colors.elevatedSurface,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .clickable { onNavigateAdjacent(1) }
                                    .testTag("next_ghazal_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                                        contentDescription = stringResource(R.string.next_ghazal),
                                        tint = colors.inkPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Row B: Clear, Full-Width Action Buttons: [فال مجدد] & [صفحهٔ اصلی (نیت مجدد)]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = onRedrawFal,
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                                horizontal = 14.dp,
                                vertical = 9.dp
                            ),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.accentTurquoise,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .testTag("redraw_fal_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.btn_redraw_fal),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1
                            )
                        }

                        OutlinedButton(
                            onClick = onReturnToNiyyat,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, colors.hairlineBorder),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                                horizontal = 14.dp,
                                vertical = 9.dp
                            ),
                            modifier = Modifier
                                .weight(1.15f)
                                .height(42.dp)
                                .testTag("back_to_niyyat_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AutoAwesome,
                                contentDescription = null,
                                tint = colors.accentTurquoise,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.btn_back_to_niyyat),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.inkPrimary,
                                maxLines = 1
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Quick Segmented View Switcher: [شعر و تفسیر] | [تفسیر فال] | [متن غزل]
                    // Zero-scroll instant access to Tafsir or Poem!
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = colors.elevatedSurface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            FalContentViewMode.entries.forEach { mode ->
                                val selected = viewMode == mode
                                val pillBg by animateColorAsState(
                                    targetValue = if (selected) colors.cardSurface else Color.Transparent,
                                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                    label = "mode_pill_bg"
                                )
                                val textTint by animateColorAsState(
                                    targetValue = if (selected) colors.accentTurquoise else colors.inkSecondary,
                                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                    label = "mode_pill_tint"
                                )
                                val icon = when (mode) {
                                    FalContentViewMode.COMBINED -> Icons.Outlined.ViewAgenda
                                    FalContentViewMode.TAFSIR_ONLY -> Icons.Outlined.AutoAwesome
                                    FalContentViewMode.POEM_ONLY -> Icons.Outlined.MenuBook
                                }

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = pillBg,
                                    border = if (selected) BorderStroke(1.dp, colors.hairlineBorder) else null,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { viewMode = mode }
                                        .testTag("view_mode_${mode.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(vertical = 7.dp, horizontal = 6.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = null,
                                            tint = textTint,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = mode.labelFa,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = textTint,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 2. Main Content Area (Zero SubcomposeLayout overhead)
            val containerMaxWidth = androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp.dp
            val isDualColumn = containerMaxWidth >= 700.dp && viewMode == FalContentViewMode.COMBINED
            val isWideCouplets = containerMaxWidth >= 520.dp

            if (isDualColumn) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier.weight(0.95f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CompactTafsirCard(
                            ghazal = ghazal,
                            onCopyTafsir = {
                                CopyShareHelper.copyToClipboard(
                                    context = context,
                                    label = "تفسیر ${ghazal.title}",
                                    text = ghazal.formatTafsirOnly()
                                )
                                onShowToast(toastTafsirCopied)
                            },
                            onShareTafsir = {
                                val shared = CopyShareHelper.shareOrFallbackCopy(
                                    context = context,
                                    subject = "تفسیر ${ghazal.title}",
                                    text = ghazal.formatTafsirOnly()
                                )
                                if (!shared) onShowToast(toastTafsirCopied)
                            }
                        )
                    }

                    Box(modifier = Modifier.weight(1.05f)) {
                        CompactPoemCard(
                            ghazal = ghazal,
                            isWideCouplets = true,
                            onCopyPoem = {
                                CopyShareHelper.copyToClipboard(
                                    context = context,
                                    label = ghazal.title,
                                    text = ghazal.formatPoemOnly()
                                )
                                onShowToast(toastPoemCopied)
                            },
                            onSharePoem = {
                                val shared = CopyShareHelper.shareOrFallbackCopy(
                                    context = context,
                                    subject = ghazal.title,
                                    text = ghazal.formatPoemOnly()
                                )
                                if (!shared) onShowToast(toastPoemCopied)
                            }
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (viewMode == FalContentViewMode.TAFSIR_ONLY) {
                        CompactTafsirCard(
                            ghazal = ghazal,
                            onCopyTafsir = {
                                CopyShareHelper.copyToClipboard(
                                    context = context,
                                    label = "تفسیر ${ghazal.title}",
                                    text = ghazal.formatTafsirOnly()
                                )
                                onShowToast(toastTafsirCopied)
                            },
                            onShareTafsir = {
                                val shared = CopyShareHelper.shareOrFallbackCopy(
                                    context = context,
                                    subject = "تفسیر ${ghazal.title}",
                                    text = ghazal.formatTafsirOnly()
                                )
                                if (!shared) onShowToast(toastTafsirCopied)
                            }
                        )
                    } else if (viewMode == FalContentViewMode.POEM_ONLY) {
                        CompactPoemCard(
                            ghazal = ghazal,
                            isWideCouplets = isWideCouplets,
                            onCopyPoem = {
                                CopyShareHelper.copyToClipboard(
                                    context = context,
                                    label = ghazal.title,
                                    text = ghazal.formatPoemOnly()
                                )
                                onShowToast(toastPoemCopied)
                            },
                            onSharePoem = {
                                val shared = CopyShareHelper.shareOrFallbackCopy(
                                    context = context,
                                    subject = ghazal.title,
                                    text = ghazal.formatPoemOnly()
                                )
                                if (!shared) onShowToast(toastPoemCopied)
                            }
                        )
                    } else {
                        CompactTafsirCard(
                            ghazal = ghazal,
                            onCopyTafsir = {
                                CopyShareHelper.copyToClipboard(
                                    context = context,
                                    label = "تفسیر ${ghazal.title}",
                                    text = ghazal.formatTafsirOnly()
                                )
                                onShowToast(toastTafsirCopied)
                            },
                            onShareTafsir = {
                                val shared = CopyShareHelper.shareOrFallbackCopy(
                                    context = context,
                                    subject = "تفسیر ${ghazal.title}",
                                    text = ghazal.formatTafsirOnly()
                                )
                                if (!shared) onShowToast(toastTafsirCopied)
                            }
                        )

                        CompactPoemCard(
                            ghazal = ghazal,
                            isWideCouplets = isWideCouplets,
                            onCopyPoem = {
                                CopyShareHelper.copyToClipboard(
                                    context = context,
                                    label = ghazal.title,
                                    text = ghazal.formatPoemOnly()
                                )
                                onShowToast(toastPoemCopied)
                            },
                            onSharePoem = {
                                val shared = CopyShareHelper.shareOrFallbackCopy(
                                    context = context,
                                    subject = ghazal.title,
                                    text = ghazal.formatPoemOnly()
                                )
                                if (!shared) onShowToast(toastPoemCopied)
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 3. Compact Single-Row Full Fal Copy/Share Bar
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = colors.accentTurquoiseSoft,
                border = BorderStroke(1.dp, colors.accentTurquoise.copy(alpha = 0.28f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            CopyShareHelper.copyToClipboard(
                                context = context,
                                label = "فال حافظ - ${ghazal.title}",
                                text = ghazal.formatFullFal()
                            )
                            onShowToast(toastFullCopied)
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.accentTurquoise,
                            contentColor = Color.White
                        ),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(
                            horizontal = 12.dp,
                            vertical = 10.dp
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("copy_full_fal_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.copy_full_fal),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            val shared = CopyShareHelper.shareOrFallbackCopy(
                                context = context,
                                subject = "فال حافظ - ${ghazal.title}",
                                text = ghazal.formatFullFal()
                            )
                            if (!shared) onShowToast(toastFullCopied)
                        },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, colors.accentTurquoise),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(
                            horizontal = 12.dp,
                            vertical = 10.dp
                        ),
                        modifier = Modifier
                            .weight(0.85f)
                            .testTag("share_full_fal_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = null,
                            tint = colors.accentTurquoise,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.share_full_fal),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = colors.inkPrimary,
                            maxLines = 1
                        )
                    }
                }
            }

            // Bottom clearance for Floating Dock
            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

@Composable
private fun CompactTafsirCard(
    ghazal: Ghazal,
    onCopyTafsir: () -> Unit,
    onShareTafsir: () -> Unit
) {
    val colors = LocalEditorialColors.current

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = colors.cardSurface,
        border = BorderStroke(1.5.dp, colors.accentTurquoise.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tafsir_section_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            // Header row with title + inline compact copy/share chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .background(colors.accentTurquoiseSoft, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = colors.accentTurquoise,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = stringResource(R.string.section_tafsir_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = colors.accentTurquoise
                    )
                }

                // Inline Compact Copy & Share Pills for Tafsir
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CompactInlineActionPill(
                        label = stringResource(R.string.copy_tafsir),
                        icon = Icons.Outlined.ContentCopy,
                        testTag = "copy_tafsir_button",
                        onClick = onCopyTafsir
                    )
                    CompactInlineActionPill(
                        label = "اشتراک",
                        icon = Icons.Outlined.Share,
                        testTag = "share_tafsir_button",
                        onClick = onShareTafsir
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.elevatedSurface, RoundedCornerShape(16.dp))
            ) {
                Text(
                    text = ghazal.tafsir,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkPrimary,
                    textAlign = TextAlign.Start,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                        .testTag("tafsir_body_text")
                )
            }
        }
    }
}

@Composable
private fun CompactPoemCard(
    ghazal: Ghazal,
    isWideCouplets: Boolean,
    onCopyPoem: () -> Unit,
    onSharePoem: () -> Unit
) {
    val colors = LocalEditorialColors.current

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = colors.cardSurface,
        border = BorderStroke(1.dp, colors.hairlineBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            // Header row with title + inline compact copy/share chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = colors.elevatedSurface,
                        modifier = Modifier.size(30.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.MenuBook,
                                contentDescription = null,
                                tint = colors.accentGold,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Text(
                        text = stringResource(R.string.section_poem_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = colors.inkPrimary
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CompactInlineActionPill(
                        label = stringResource(R.string.copy_poem),
                        icon = Icons.Outlined.ContentCopy,
                        testTag = "copy_poem_button",
                        onClick = onCopyPoem
                    )
                    CompactInlineActionPill(
                        label = "اشتراک",
                        icon = Icons.Outlined.Share,
                        testTag = "share_poem_button",
                        onClick = onSharePoem
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Unified Continuous Book-Page Sheet for Couplets (saves 55% vertical height!)
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = colors.elevatedSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("poem_couplets_container")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    ghazal.couplets.forEachIndexed { index, couplet ->
                        CompactCoupletRow(
                            index = index + 1,
                            couplet = couplet,
                            isWideLayout = isWideCouplets
                        )
                        if (index < ghazal.couplets.lastIndex) {
                            HorizontalDivider(
                                thickness = 0.75.dp,
                                color = colors.hairlineBorder,
                                modifier = Modifier.padding(vertical = 7.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactCoupletRow(
    index: Int,
    couplet: Couplet,
    isWideLayout: Boolean
) {
    val colors = LocalEditorialColors.current

    if (isWideLayout) {
        // Side-by-side hemistichs on wide phones/tablets
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = PersianNumerals.toPersian(index),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = colors.accentTurquoise
            )
            Text(
                text = couplet.m1,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.inkPrimary,
                textAlign = TextAlign.Right,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "✦",
                style = MaterialTheme.typography.labelMedium,
                color = colors.accentGold
            )
            Text(
                text = couplet.m2,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.inkPrimary,
                textAlign = TextAlign.Left,
                modifier = Modifier.weight(1f)
            )
        }
    } else {
        // Ultra-compact staggered couplet for standard mobile screens
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${PersianNumerals.toPersian(index)}.",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.accentTurquoise,
                    modifier = Modifier.padding(end = 6.dp)
                )
                Text(
                    text = couplet.m1,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = colors.inkPrimary,
                    textAlign = TextAlign.Right,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (couplet.m2.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = couplet.m2,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkSecondary,
                    textAlign = TextAlign.Left,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp)
                )
            }
        }
    }
}

@Composable
private fun CompactInlineActionPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    testTag: String,
    onClick: () -> Unit
) {
    val colors = LocalEditorialColors.current

    Surface(
        shape = CircleShape,
        color = colors.elevatedSurface,
        border = BorderStroke(1.dp, colors.hairlineBorder),
        modifier = Modifier
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = colors.accentTurquoise,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.inkPrimary
            )
        }
    }
}
