package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.GhazalSummary
import com.example.ui.theme.LocalEditorialColors
import com.example.util.PersianNumerals
import kotlin.math.abs

@Composable
fun DivanBrowserScreen(
    isLoading: Boolean = false,
    hasError: Boolean = false,
    allCount: Int,
    filteredSummaries: List<GhazalSummary>,
    searchQuery: String,
    appliedQuery: String = searchQuery,
    bookmarkedIds: Set<Int>,
    isActiveTab: Boolean = true,
    onSearchQueryChange: (String) -> Unit,
    onSelectGhazalId: (Int) -> Unit,
    onToggleBookmark: (Int) -> Unit,
    onRetryLoad: () -> Unit = {},
    onBackToNiyyat: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(enabled = isActiveTab) {
        onBackToNiyyat()
    }

    val colors = LocalEditorialColors.current
    val focusManager = LocalFocusManager.current
    val listState = rememberLazyListState()
    val showClearSearch = searchQuery.isNotEmpty()
    val onClearSearch = remember(onSearchQueryChange) {
        { onSearchQueryChange("") }
    }
    val countSummaryText = remember(filteredSummaries.size, allCount, isLoading) {
        if (isLoading && allCount == 0) {
            "در حال آماده‌سازی دیوان…"
        } else {
            "نمایش ${PersianNumerals.toPersian(filteredSummaries.size)} از ${PersianNumerals.toPersian(allCount)} غزل"
        }
    }

    // Reset scroll to top when the applied search filter changes
    LaunchedEffect(appliedQuery) {
        if (listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0) {
            listState.scrollToItem(0)
        }
    }

    // Clear IME focus only after a deliberate vertical drag so frame 1 of scroll never hitches
    val clearFocusOnDragConnection = remember(focusManager) {
        var accumulatedDrag = 0f
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (source == NestedScrollSource.UserInput) {
                    accumulatedDrag += abs(available.y)
                    if (accumulatedDrag > 28f) {
                        accumulatedDrag = 0f
                        focusManager.clearFocus(force = false)
                    }
                }
                return Offset.Zero
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(if (colors.isLiquidGlass) Color.Transparent else colors.paperBackground),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 820.dp)
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = {
                    Text(
                        text = stringResource(R.string.search_hint),
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.inkSecondary
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = null,
                        tint = colors.accentTurquoise
                    )
                },
                trailingIcon = {
                    if (showClearSearch) {
                        IconButton(
                            onClick = onClearSearch,
                            modifier = Modifier.testTag("clear_search_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Clear,
                                contentDescription = "پاک کردن جستجو",
                                tint = colors.inkSecondary
                            )
                        }
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = colors.cardSurface,
                    unfocusedContainerColor = colors.cardSurface,
                    focusedBorderColor = colors.accentTurquoise,
                    unfocusedBorderColor = colors.hairlineBorder,
                    focusedTextColor = colors.inkPrimary,
                    unfocusedTextColor = colors.inkPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("divan_search_input")
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = countSummaryText,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.accentTurquoise,
                    modifier = Modifier.testTag("divan_count_summary")
                )
                Text(
                    text = "انتخاب غزل برای مطالعه و تفسیر",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.inkSecondary
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            when {
                hasError && allCount == 0 -> {
                    DivanErrorState(onRetry = onRetryLoad)
                }

                isLoading && allCount == 0 -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("divan_loading_state"),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = colors.accentTurquoise)
                    }
                }

                allCount > 0 && filteredSummaries.isEmpty() && showClearSearch -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 48.dp)
                            .testTag("empty_divan_search_state"),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = colors.accentTurquoiseSoft,
                            modifier = Modifier.size(68.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Search,
                                    contentDescription = null,
                                    tint = colors.accentTurquoise,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "غزلی با این عبارت یافت نشد",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = colors.inkPrimary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "عبارت دیگری بنویسید یا شمارهٔ غزل را از ۱ تا ۴۹۵ جستجو کنید.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.inkSecondary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        OutlinedButton(
                            onClick = onClearSearch,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, colors.accentTurquoise)
                        ) {
                            Text(
                                text = "پاک کردن جستجو",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.accentTurquoise
                            )
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        state = listState,
                        contentPadding = PaddingValues(bottom = 115.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .nestedScroll(clearFocusOnDragConnection)
                            .testTag("divan_ghazal_list")
                    ) {
                        items(
                            items = filteredSummaries,
                            key = { it.id },
                            contentType = { "ghazal_card" }
                        ) { summary ->
                            val isBookmarked = summary.id in bookmarkedIds
                            val onCardClick = remember(summary.id, onSelectGhazalId) {
                                { onSelectGhazalId(summary.id) }
                            }
                            val onBookmarkClick = remember(summary.id, onToggleBookmark) {
                                { onToggleBookmark(summary.id) }
                            }

                            GhazalEditorialCard(
                                summary = summary,
                                isBookmarked = isBookmarked,
                                onClick = onCardClick,
                                onToggleBookmark = onBookmarkClick
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DivanErrorState(onRetry: () -> Unit) {
    val colors = LocalEditorialColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 48.dp)
            .testTag("divan_error_state"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "خطا در بارگذاری دیوان حافظ",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = colors.inkPrimary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "لطفاً دوباره تلاش کنید.",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.inkSecondary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(14.dp))
        OutlinedButton(
            onClick = onRetry,
            shape = CircleShape,
            border = BorderStroke(1.dp, colors.accentTurquoise)
        ) {
            Text(
                text = "تلاش مجدد",
                style = MaterialTheme.typography.labelLarge,
                color = colors.accentTurquoise
            )
        }
    }
}

@Composable
fun RecentFalsScreen(
    isLoading: Boolean = false,
    recentSummaries: List<GhazalSummary>,
    bookmarkedIds: Set<Int>,
    isActiveTab: Boolean = true,
    onSelectGhazalId: (Int) -> Unit,
    onToggleBookmark: (Int) -> Unit,
    onClearRecent: () -> Unit,
    onBackToNiyyat: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(enabled = isActiveTab) {
        onBackToNiyyat()
    }

    val colors = LocalEditorialColors.current
    val recentCountSubtitle = remember(recentSummaries.size) {
        "${PersianNumerals.toPersian(recentSummaries.size)} تفأل ثبت‌شده"
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(if (colors.isLiquidGlass) Color.Transparent else colors.paperBackground),
        contentAlignment = Alignment.TopCenter
    ) {
        when {
            isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = colors.accentTurquoise)
                }
            }

            recentSummaries.isEmpty() -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 460.dp)
                        .padding(horizontal = 32.dp, vertical = 64.dp)
                        .testTag("empty_recent_state"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = CircleShape,
                        color = colors.accentTurquoiseSoft,
                        modifier = Modifier.size(80.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.History,
                                contentDescription = null,
                                tint = colors.accentTurquoise,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = stringResource(R.string.empty_recent_title),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.inkPrimary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.empty_recent_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.inkSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }

            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 820.dp)
                        .padding(horizontal = 20.dp)
                ) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = stringResource(R.string.history_section_title),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = colors.inkPrimary
                            )
                            Text(
                                text = recentCountSubtitle,
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.accentTurquoise
                            )
                        }

                        OutlinedButton(
                            onClick = onClearRecent,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, colors.hairlineBorder),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("clear_recent_fals_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = null,
                                tint = colors.inkSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "پاک‌سازی تاریخچه",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.inkSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 115.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("recent_ghazal_list")
                    ) {
                        items(
                            items = recentSummaries,
                            key = { it.id },
                            contentType = { "ghazal_card" }
                        ) { summary ->
                            val isBookmarked = summary.id in bookmarkedIds
                            val onCardClick = remember(summary.id, onSelectGhazalId) {
                                { onSelectGhazalId(summary.id) }
                            }
                            val onBookmarkClick = remember(summary.id, onToggleBookmark) {
                                { onToggleBookmark(summary.id) }
                            }

                            GhazalEditorialCard(
                                summary = summary,
                                isBookmarked = isBookmarked,
                                onClick = onCardClick,
                                onToggleBookmark = onBookmarkClick
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BookmarksScreen(
    isLoading: Boolean = false,
    bookmarkedSummaries: List<GhazalSummary>,
    isActiveTab: Boolean = true,
    onSelectGhazalId: (Int) -> Unit,
    onToggleBookmark: (Int) -> Unit,
    onBackToNiyyat: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(enabled = isActiveTab) {
        onBackToNiyyat()
    }

    val colors = LocalEditorialColors.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(if (colors.isLiquidGlass) Color.Transparent else colors.paperBackground),
        contentAlignment = Alignment.TopCenter
    ) {
        when {
            isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = colors.accentTurquoise)
                }
            }

            bookmarkedSummaries.isEmpty() -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 460.dp)
                        .padding(horizontal = 32.dp, vertical = 64.dp)
                        .testTag("empty_bookmarks_state"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Surface(
                        shape = CircleShape,
                        color = colors.accentTurquoiseSoft,
                        modifier = Modifier.size(80.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.MenuBook,
                                contentDescription = null,
                                tint = colors.accentTurquoise,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = stringResource(R.string.empty_bookmarks_title),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.inkPrimary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.empty_bookmarks_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.inkSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }

            else -> {
                LazyColumn(
                    contentPadding = PaddingValues(
                        start = 20.dp,
                        end = 20.dp,
                        top = 12.dp,
                        bottom = 115.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 820.dp)
                        .testTag("bookmarks_ghazal_list")
                ) {
                    items(
                        items = bookmarkedSummaries,
                        key = { it.id },
                        contentType = { "ghazal_card" }
                    ) { summary ->
                        val onCardClick = remember(summary.id, onSelectGhazalId) {
                            { onSelectGhazalId(summary.id) }
                        }
                        val onBookmarkClick = remember(summary.id, onToggleBookmark) {
                            { onToggleBookmark(summary.id) }
                        }

                        GhazalEditorialCard(
                            summary = summary,
                            isBookmarked = true,
                            onClick = onCardClick,
                            onToggleBookmark = onBookmarkClick
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GhazalEditorialCard(
    summary: GhazalSummary,
    isBookmarked: Boolean,
    onClick: () -> Unit,
    onToggleBookmark: () -> Unit
) {
    val colors = LocalEditorialColors.current
    val cardShape = remember { RoundedCornerShape(22.dp) }
    val badgeShape = remember { RoundedCornerShape(16.dp) }
    val cardBg = if (colors.isLiquidGlass) colors.glassSurface else colors.cardSurface
    val cardBorder = if (colors.isLiquidGlass) colors.glassHighlightBorder else colors.hairlineBorder

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(cardBg, cardShape)
            .border(1.dp, cardBorder, cardShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag("ghazal_card_${summary.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(colors.accentTurquoiseSoft, badgeShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = summary.numberFa,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.accentTurquoise
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = summary.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.inkPrimary
                )
                Text(
                    text = "• ${summary.coupletsCountFa} بیت",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.accentGold
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            if (summary.previewVerse.isNotEmpty()) {
                Text(
                    text = summary.previewVerse,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.inkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(CircleShape)
                .clickable(onClick = onToggleBookmark)
                .padding(8.dp)
                .testTag("bookmark_item_btn_${summary.id}"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                contentDescription = stringResource(R.string.bookmark_toggle),
                tint = if (isBookmarked) colors.accentTurquoise else colors.inkSecondary
            )
        }
    }
}
