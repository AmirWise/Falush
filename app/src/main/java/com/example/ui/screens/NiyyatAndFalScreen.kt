package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.ViewAgenda
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.Couplet
import com.example.model.Ghazal
import com.example.model.GhazalSummary
import com.example.ui.theme.LocalEditorialColors
import com.example.ui.theme.springPressScale
import com.example.util.CopyShareHelper
import com.example.util.PersianNumerals
import kotlinx.coroutines.launch

private val FastSmoothEasing = CubicBezierEasing(0.22f, 1.0f, 0.36f, 1.0f)
private const val HOLD_DRAW_DURATION_MS = 1350

private enum class FalContentViewMode(val id: String, val labelFa: String) {
    COMBINED("combined", "شعر و تفسیر"),
    TAFSIR_ONLY("tafsir", "تفسیر فال"),
    POEM_ONLY("poem", "متن غزل")
}

@Composable
fun NiyyatAndFalScreen(
    currentFal: Ghazal?,
    falDrawSequence: Int,
    recentSummaries: List<GhazalSummary>,
    bookmarkedIds: Set<Int>,
    isActiveTab: Boolean = true,
    onDrawFal: () -> Unit,
    onReturnToNiyyat: () -> Unit,
    onBackFromReader: () -> Unit = onReturnToNiyyat,
    onSelectHistoryGhazalId: (Int) -> Unit,
    onNavigateAdjacent: (Int) -> Unit,
    onToggleBookmark: (Int) -> Unit,
    onShowToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(enabled = isActiveTab && currentFal != null) {
        onBackFromReader()
    }

    AnimatedContent(
        targetState = currentFal,
        transitionSpec = {
            fadeIn(animationSpec = tween(140, easing = FastSmoothEasing)) togetherWith
                fadeOut(animationSpec = tween(110, easing = FastSmoothEasing))
        },
        contentKey = { it != null },
        label = "niyyat_fal_transition",
        modifier = modifier.fillMaxSize()
    ) { ghazal ->
        if (ghazal == null) {
            NiyyatLandingView(
                recentHistorySummaries = recentSummaries,
                onDrawFal = onDrawFal,
                onSelectHistoryGhazalId = onSelectHistoryGhazalId
            )
        } else {
            val isBookmarked = ghazal.id in bookmarkedIds
            val onToggleCurrentBookmark = remember(ghazal.id, onToggleBookmark) {
                { onToggleBookmark(ghazal.id) }
            }

            FalReadingEditorialView(
                ghazal = ghazal,
                falDrawSequence = falDrawSequence,
                isBookmarked = isBookmarked,
                onRedrawFal = onDrawFal,
                onReturnToNiyyat = onReturnToNiyyat,
                onNavigateAdjacent = onNavigateAdjacent,
                onToggleBookmark = onToggleCurrentBookmark,
                onShowToast = onShowToast
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NiyyatLandingView(
    recentHistorySummaries: List<GhazalSummary>,
    onDrawFal: () -> Unit,
    onSelectHistoryGhazalId: (Int) -> Unit
) {
    val colors = LocalEditorialColors.current
    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (colors.isLiquidGlass) Color.Transparent else colors.paperBackground),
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
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = if (colors.isLiquidGlass) colors.glassSurface else colors.cardSurface,
                border = BorderStroke(
                    1.dp,
                    if (colors.isLiquidGlass) colors.glassHighlightBorder else colors.hairlineBorder
                ),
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

                    HoldToDrawFalButton(
                        onDrawComplete = onDrawFal
                    )
                }
            }

            if (recentHistorySummaries.isNotEmpty()) {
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
                        recentHistorySummaries.forEach { summary ->
                            val onHistoryChipClick = remember(summary.id, onSelectHistoryGhazalId) {
                                { onSelectHistoryGhazalId(summary.id) }
                            }
                            Surface(
                                onClick = onHistoryChipClick,
                                shape = CircleShape,
                                color = colors.cardSurface,
                                border = BorderStroke(1.dp, colors.hairlineBorder),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("history_chip_${summary.id}")
                            ) {
                                Text(
                                    text = summary.title,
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

            Spacer(modifier = Modifier.height(16.dp))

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
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val coroutineScope = rememberCoroutineScope()
    var isHolding by remember { mutableStateOf(false) }
    val progress = remember { Animatable(0f) }
    var showBriefTapHint by remember { mutableStateOf(false) }

    val baseWashColor = remember(colors.accentTurquoise) { colors.accentTurquoise.copy(alpha = 0.14f) }
    val fillColor = remember(colors.accentTurquoise) { colors.accentTurquoise.copy(alpha = 0.90f) }
    val borderHoldingColor = remember(colors.accentGold) { colors.accentGold.copy(alpha = 0.88f) }
    val borderIdleColor = remember(colors.accentTurquoise) { colors.accentTurquoise.copy(alpha = 0.55f) }
    val ringBgActiveColor = remember { Color.White.copy(alpha = 0.3f) }
    val ringBgIdleColor = remember(colors.accentTurquoise) { colors.accentTurquoise.copy(alpha = 0.25f) }
    val cornerRadius = remember(density) {
        val px = with(density) { 24.dp.toPx() }
        CornerRadius(px, px)
    }
    val borderHoldingStroke = remember(density) { Stroke(width = with(density) { 1.5.dp.toPx() }) }
    val borderIdleStroke = remember(density) { Stroke(width = with(density) { 1.dp.toPx() }) }
    val ringStrokeWidthPx = remember(density) { with(density) { 3.2.dp.toPx() } }
    val ringTrackStroke = remember(ringStrokeWidthPx) { Stroke(width = ringStrokeWidthPx) }
    val ringArcStroke = remember(ringStrokeWidthPx) { Stroke(width = ringStrokeWidthPx, cap = StrokeCap.Round) }

    val isPastMidpoint by remember {
        derivedStateOf { progress.value > 0.45f }
    }

    // Immediate pointer-down detection avoids TapGestureDetector's 100ms scroll-container delay
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(88.dp)
            .springPressScale(pressed = isHolding, pressedScale = 0.968f)
            .semantics { role = Role.Button }
            .pointerInput(onDrawComplete) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    isHolding = true
                    showBriefTapHint = false
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)

                    val animJob = coroutineScope.launch {
                        progress.animateTo(
                            targetValue = 1f,
                            animationSpec = tween(
                                durationMillis = HOLD_DRAW_DURATION_MS,
                                easing = LinearEasing
                            )
                        )
                        if (progress.value >= 0.99f) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            isHolding = false
                            onDrawComplete()
                            progress.snapTo(0f)
                        }
                    }

                    waitForUpOrCancellation()
                    if (isHolding) {
                        isHolding = false
                        animJob.cancel()
                        val stoppedAt = progress.value
                        if (stoppedAt < 0.99f) {
                            showBriefTapHint = true
                            coroutineScope.launch {
                                progress.animateTo(
                                    targetValue = 0f,
                                    animationSpec = tween(durationMillis = 200, easing = FastSmoothEasing)
                                )
                            }
                        }
                    }
                }
            }
            .testTag("draw_fal_button"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val p = progress.value.coerceIn(0f, 1f)

            drawRoundRect(
                color = colors.elevatedSurface,
                cornerRadius = cornerRadius
            )
            drawRoundRect(
                color = baseWashColor,
                cornerRadius = cornerRadius
            )

            if (p > 0.005f) {
                val fillW = (size.width * p).coerceIn(0f, size.width)
                drawRoundRect(
                    color = fillColor,
                    topLeft = Offset(size.width - fillW, 0f),
                    size = Size(fillW, size.height),
                    cornerRadius = cornerRadius
                )
            }

            drawRoundRect(
                color = if (isHolding) borderHoldingColor else borderIdleColor,
                cornerRadius = cornerRadius,
                style = if (isHolding) borderHoldingStroke else borderIdleStroke
            )
        }

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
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

            Box(
                modifier = Modifier.size(42.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val p = progress.value.coerceIn(0f, 1f)
                    val radius = (size.minDimension - ringStrokeWidthPx) / 2f
                    val centerPt = Offset(size.width / 2f, size.height / 2f)

                    drawCircle(
                        color = if (p > 0.85f) ringBgActiveColor else ringBgIdleColor,
                        radius = radius,
                        center = centerPt,
                        style = ringTrackStroke
                    )

                    if (p > 0.005f) {
                        drawArc(
                            color = if (p > 0.85f) Color.White else colors.accentGold,
                            startAngle = -90f,
                            sweepAngle = 360f * p,
                            useCenter = false,
                            topLeft = Offset(centerPt.x - radius, centerPt.y - radius),
                            size = Size(radius * 2f, radius * 2f),
                            style = ringArcStroke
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
    falDrawSequence: Int,
    isBookmarked: Boolean,
    onRedrawFal: () -> Unit,
    onReturnToNiyyat: () -> Unit,
    onNavigateAdjacent: (Int) -> Unit,
    onToggleBookmark: () -> Unit,
    onShowToast: (String) -> Unit
) {
    val colors = LocalEditorialColors.current
    val context = LocalContext.current
    val listState = rememberLazyListState()
    var viewMode by rememberSaveable { mutableStateOf(FalContentViewMode.COMBINED) }

    LaunchedEffect(ghazal.id, falDrawSequence) {
        if (listState.firstVisibleItemIndex != 0 || listState.firstVisibleItemScrollOffset != 0) {
            listState.scrollToItem(0)
        }
    }

    val toastPoemCopied = stringResource(R.string.toast_copied_poem)
    val toastTafsirCopied = stringResource(R.string.toast_copied_tafsir)
    val toastFullCopied = stringResource(R.string.toast_copied_full)
    val toastCopyFailed = "خطا در کپی کردن متن"

    val onPrevGhazal = remember(onNavigateAdjacent) { { onNavigateAdjacent(-1) } }
    val onNextGhazal = remember(onNavigateAdjacent) { { onNavigateAdjacent(1) } }

    val onCopyTafsirAction = remember(ghazal.id, context, onShowToast, toastTafsirCopied) {
        {
            val ok = CopyShareHelper.copyToClipboard(
                context = context,
                label = "تفسیر ${ghazal.title}",
                text = ghazal.formatTafsirOnly()
            )
            onShowToast(if (ok) toastTafsirCopied else toastCopyFailed)
        }
    }
    val onShareTafsirAction = remember(ghazal.id, context, onShowToast, toastTafsirCopied) {
        {
            val shared = CopyShareHelper.shareOrFallbackCopy(
                context = context,
                subject = "تفسیر ${ghazal.title}",
                text = ghazal.formatTafsirOnly()
            )
            if (!shared) onShowToast(toastTafsirCopied)
        }
    }
    val onCopyPoemAction = remember(ghazal.id, context, onShowToast, toastPoemCopied) {
        {
            val ok = CopyShareHelper.copyToClipboard(
                context = context,
                label = ghazal.title,
                text = ghazal.formatPoemOnly()
            )
            onShowToast(if (ok) toastPoemCopied else toastCopyFailed)
        }
    }
    val onSharePoemAction = remember(ghazal.id, context, onShowToast, toastPoemCopied) {
        {
            val shared = CopyShareHelper.shareOrFallbackCopy(
                context = context,
                subject = ghazal.title,
                text = ghazal.formatPoemOnly()
            )
            if (!shared) onShowToast(toastPoemCopied)
        }
    }
    val onCopyFullFalAction = remember(ghazal.id, context, onShowToast, toastFullCopied) {
        {
            val ok = CopyShareHelper.copyToClipboard(
                context = context,
                label = "فال حافظ - ${ghazal.title}",
                text = ghazal.formatFullFal()
            )
            onShowToast(if (ok) toastFullCopied else toastCopyFailed)
        }
    }
    val onShareFullFalAction = remember(ghazal.id, context, onShowToast, toastFullCopied) {
        {
            val shared = CopyShareHelper.shareOrFallbackCopy(
                context = context,
                subject = "فال حافظ - ${ghazal.title}",
                text = ghazal.formatFullFal()
            )
            if (!shared) onShowToast(toastFullCopied)
        }
    }

    val screenWidthDp = LocalConfiguration.current.screenWidthDp
    val isDualColumn = screenWidthDp >= 700 && viewMode == FalContentViewMode.COMBINED
    val isWideCouplets = screenWidthDp >= 520

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (colors.isLiquidGlass) Color.Transparent else colors.paperBackground),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 110.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 860.dp)
                .testTag("fal_reading_view")
        ) {
            item(key = "fal_header", contentType = "fal_header") {
                FalHeaderCard(
                    ghazal = ghazal,
                    isBookmarked = isBookmarked,
                    viewMode = viewMode,
                    onPrevGhazal = onPrevGhazal,
                    onNextGhazal = onNextGhazal,
                    onToggleBookmark = onToggleBookmark,
                    onRedrawFal = onRedrawFal,
                    onReturnToNiyyat = onReturnToNiyyat,
                    onSelectViewMode = { viewMode = it }
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            if (isDualColumn) {
                item(key = "dual_column_content", contentType = "dual_column") {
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
                                onCopyTafsir = onCopyTafsirAction,
                                onShareTafsir = onShareTafsirAction
                            )
                        }

                        Box(modifier = Modifier.weight(1.05f)) {
                            CompactPoemCardFull(
                                ghazal = ghazal,
                                isWideCouplets = true,
                                onCopyPoem = onCopyPoemAction,
                                onSharePoem = onSharePoemAction
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }
            } else {
                if (viewMode == FalContentViewMode.COMBINED || viewMode == FalContentViewMode.TAFSIR_ONLY) {
                    item(key = "tafsir_card", contentType = "tafsir_card") {
                        CompactTafsirCard(
                            ghazal = ghazal,
                            onCopyTafsir = onCopyTafsirAction,
                            onShareTafsir = onShareTafsirAction
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }

                if (viewMode == FalContentViewMode.COMBINED || viewMode == FalContentViewMode.POEM_ONLY) {
                    item(key = "poem_header", contentType = "poem_header") {
                        PoemCardHeader(
                            onCopyPoem = onCopyPoemAction,
                            onSharePoem = onSharePoemAction
                        )
                    }

                    val lastIndex = ghazal.couplets.lastIndex
                    itemsIndexed(
                        items = ghazal.couplets,
                        key = { index, _ -> "couplet_${ghazal.id}_$index" },
                        contentType = { _, _ -> "couplet_row" }
                    ) { index, couplet ->
                        LazyCoupletItem(
                            index = index + 1,
                            couplet = couplet,
                            isLast = index == lastIndex,
                            isWideCouplets = isWideCouplets
                        )
                    }

                    item(key = "poem_footer_spacer", contentType = "spacer") {
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
            }

            item(key = "full_actions_bar", contentType = "full_actions_bar") {
                FullFalActionsBar(
                    onCopyFull = onCopyFullFalAction,
                    onShareFull = onShareFullFalAction
                )
            }
        }
    }
}

@Composable
private fun FalHeaderCard(
    ghazal: Ghazal,
    isBookmarked: Boolean,
    viewMode: FalContentViewMode,
    onPrevGhazal: () -> Unit,
    onNextGhazal: () -> Unit,
    onToggleBookmark: () -> Unit,
    onRedrawFal: () -> Unit,
    onReturnToNiyyat: () -> Unit,
    onSelectViewMode: (FalContentViewMode) -> Unit
) {
    val colors = LocalEditorialColors.current

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = if (colors.isLiquidGlass) colors.glassSurface else colors.cardSurface,
        border = BorderStroke(
            1.dp,
            if (colors.isLiquidGlass) colors.glassHighlightBorder else colors.hairlineBorder
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onPrevGhazal,
                    shape = CircleShape,
                    color = colors.elevatedSurface,
                    modifier = Modifier
                        .size(38.dp)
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
                        onClick = onToggleBookmark,
                        shape = CircleShape,
                        color = if (isBookmarked) colors.accentTurquoiseSoft else colors.elevatedSurface,
                        modifier = Modifier
                            .size(38.dp)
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
                        onClick = onNextGhazal,
                        shape = CircleShape,
                        color = colors.elevatedSurface,
                        modifier = Modifier
                            .size(38.dp)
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

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onRedrawFal,
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 9.dp),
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
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 9.dp),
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
                        val onSelectMode = remember(mode, onSelectViewMode) {
                            { onSelectViewMode(mode) }
                        }
                        ModeSwitcherTab(
                            mode = mode,
                            selected = selected,
                            onClick = onSelectMode,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ModeSwitcherTab(
    mode: FalContentViewMode,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalEditorialColors.current
    val pillBgState = animateColorAsState(
        targetValue = if (selected) colors.cardSurface else Color.Transparent,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "mode_pill_bg"
    )
    val textTintState = animateColorAsState(
        targetValue = if (selected) colors.accentTurquoise else colors.inkSecondary,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "mode_pill_tint"
    )
    val icon = when (mode) {
        FalContentViewMode.COMBINED -> Icons.Outlined.ViewAgenda
        FalContentViewMode.TAFSIR_ONLY -> Icons.Outlined.AutoAwesome
        FalContentViewMode.POEM_ONLY -> Icons.AutoMirrored.Outlined.MenuBook
    }
    val painter = rememberVectorPainter(icon)
    val baseStyle = MaterialTheme.typography.labelLarge
    val textStyle = remember(baseStyle, selected) {
        baseStyle.copy(fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium)
    }
    val tintProducer = remember(textTintState) {
        ColorProducer { textTintState.value }
    }
    val density = LocalDensity.current
    val cornerPx = remember(density) { with(density) { 12.dp.toPx() } }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .drawBehind {
                val bg = pillBgState.value
                if (bg.alpha > 0f) {
                    drawRoundRect(
                        color = bg,
                        cornerRadius = CornerRadius(cornerPx, cornerPx)
                    )
                }
            }
            .then(
                if (selected) {
                    Modifier.border(1.dp, colors.hairlineBorder, RoundedCornerShape(12.dp))
                } else {
                    Modifier
                }
            )
            .clickable(onClick = onClick)
            .padding(vertical = 7.dp, horizontal = 6.dp)
            .testTag("view_mode_${mode.id}"),
        contentAlignment = Alignment.Center
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Canvas(modifier = Modifier.size(15.dp)) {
                with(painter) {
                    draw(
                        size = size,
                        colorFilter = ColorFilter.tint(textTintState.value)
                    )
                }
            }
            Spacer(modifier = Modifier.width(5.dp))
            BasicText(
                text = mode.labelFa,
                style = textStyle,
                color = tintProducer,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun PoemCardHeader(
    onCopyPoem: () -> Unit,
    onSharePoem: () -> Unit
) {
    val colors = LocalEditorialColors.current
    val shape = remember { RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp) }

    Surface(
        shape = shape,
        color = if (colors.isLiquidGlass) colors.glassSurface else colors.cardSurface,
        border = BorderStroke(
            1.dp,
            if (colors.isLiquidGlass) colors.glassHighlightBorder else colors.hairlineBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("poem_couplets_container")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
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
                            imageVector = Icons.AutoMirrored.Outlined.MenuBook,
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
    }
}

@Composable
private fun LazyCoupletItem(
    index: Int,
    couplet: Couplet,
    isLast: Boolean,
    isWideCouplets: Boolean
) {
    val colors = LocalEditorialColors.current
    val shape = remember(isLast) {
        if (isLast) {
            RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
        } else {
            RoundedCornerShape(0.dp)
        }
    }

    Surface(
        shape = shape,
        color = if (colors.isLiquidGlass) colors.glassSurface else colors.cardSurface,
        modifier = Modifier
            .fillMaxWidth()
            .drawBehind {
                val strokePx = 1.dp.toPx()
                drawLine(
                    color = colors.hairlineBorder,
                    start = Offset(0f, 0f),
                    end = Offset(0f, size.height),
                    strokeWidth = strokePx
                )
                drawLine(
                    color = colors.hairlineBorder,
                    start = Offset(size.width, 0f),
                    end = Offset(size.width, size.height),
                    strokeWidth = strokePx
                )
                if (isLast) {
                    drawLine(
                        color = colors.hairlineBorder,
                        start = Offset(0f, size.height),
                        end = Offset(size.width, size.height),
                        strokeWidth = strokePx
                    )
                }
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = colors.elevatedSurface,
                        shape = if (isLast) {
                            RoundedCornerShape(bottomStart = 18.dp, bottomEnd = 18.dp)
                        } else {
                            RoundedCornerShape(0.dp)
                        }
                    )
                    .padding(horizontal = 14.dp, vertical = 9.dp)
            ) {
                CompactCoupletRow(
                    index = index,
                    couplet = couplet,
                    isWideLayout = isWideCouplets
                )
            }
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(0.75.dp)
                        .background(colors.hairlineBorder)
                )
            } else {
                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }
}

@Composable
private fun FullFalActionsBar(
    onCopyFull: () -> Unit,
    onShareFull: () -> Unit
) {
    val colors = LocalEditorialColors.current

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
                onClick = onCopyFull,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.accentTurquoise,
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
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
                onClick = onShareFull,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, colors.accentTurquoise),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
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
        color = if (colors.isLiquidGlass) colors.glassSurface else colors.cardSurface,
        border = BorderStroke(
            1.5.dp,
            colors.accentTurquoise.copy(alpha = if (colors.isLiquidGlass) 0.42f else 0.35f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tafsir_section_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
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
private fun CompactPoemCardFull(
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
                                imageVector = Icons.AutoMirrored.Outlined.MenuBook,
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
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 7.dp)
                                    .height(0.75.dp)
                                    .background(colors.hairlineBorder)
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
    val indexFa = remember(index) {
        PersianNumerals.toPersian(index)
    }

    if (isWideLayout) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = indexFa,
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
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$indexFa.",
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
    icon: ImageVector,
    testTag: String,
    onClick: () -> Unit
) {
    val colors = LocalEditorialColors.current

    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = colors.elevatedSurface,
        border = BorderStroke(1.dp, colors.hairlineBorder),
        modifier = Modifier.testTag(testTag)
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
