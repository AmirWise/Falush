package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Search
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.Ghazal
import com.example.ui.theme.LocalEditorialColors
import com.example.util.PersianNumerals

@Composable
fun DivanBrowserScreen(
    allCount: Int,
    filteredGhazals: List<Ghazal>,
    searchQuery: String,
    bookmarkedIds: Set<Int>,
    onSearchQueryChange: (String) -> Unit,
    onSelectGhazal: (Ghazal) -> Unit,
    onToggleBookmark: (Int) -> Unit,
    onBackToNiyyat: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler {
        onBackToNiyyat()
    }

    val colors = LocalEditorialColors.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.paperBackground),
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
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { onSearchQueryChange("") },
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
                    text = "نمایش ${PersianNumerals.toPersian(filteredGhazals.size)} از ${PersianNumerals.toPersian(allCount)} غزل",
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

            LazyColumn(
                contentPadding = PaddingValues(bottom = 115.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("divan_ghazal_list")
            ) {
                items(
                    items = filteredGhazals,
                    key = { it.id },
                    contentType = { "ghazal_card" }
                ) { ghazal ->
                    GhazalEditorialCard(
                        ghazal = ghazal,
                        isBookmarked = ghazal.id in bookmarkedIds,
                        onClick = { onSelectGhazal(ghazal) },
                        onToggleBookmark = { onToggleBookmark(ghazal.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun RecentFalsScreen(
    allGhazals: List<Ghazal>,
    recentIds: List<Int>,
    bookmarkedIds: Set<Int>,
    onSelectGhazal: (Ghazal) -> Unit,
    onToggleBookmark: (Int) -> Unit,
    onClearRecent: () -> Unit,
    onBackToNiyyat: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler {
        onBackToNiyyat()
    }

    val colors = LocalEditorialColors.current
    val recentGhazals = remember(allGhazals, recentIds) {
        if (allGhazals.isEmpty()) emptyList()
        else recentIds.mapNotNull { id -> allGhazals.getOrNull(id - 1) }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.paperBackground),
        contentAlignment = Alignment.TopCenter
    ) {
        if (recentGhazals.isEmpty()) {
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
        } else {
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
                            text = "${PersianNumerals.toPersian(recentGhazals.size)} تفأل ثبت‌شده",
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
                        items = recentGhazals,
                        key = { it.id },
                        contentType = { "ghazal_card" }
                    ) { ghazal ->
                        GhazalEditorialCard(
                            ghazal = ghazal,
                            isBookmarked = ghazal.id in bookmarkedIds,
                            onClick = { onSelectGhazal(ghazal) },
                            onToggleBookmark = { onToggleBookmark(ghazal.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BookmarksScreen(
    allGhazals: List<Ghazal>,
    bookmarkedIds: Set<Int>,
    onSelectGhazal: (Ghazal) -> Unit,
    onToggleBookmark: (Int) -> Unit,
    onBackToNiyyat: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler {
        onBackToNiyyat()
    }

    val colors = LocalEditorialColors.current
    val bookmarkedGhazals = remember(allGhazals, bookmarkedIds) {
        allGhazals.filter { it.id in bookmarkedIds }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.paperBackground),
        contentAlignment = Alignment.TopCenter
    ) {
        if (bookmarkedGhazals.isEmpty()) {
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
                            imageVector = Icons.Outlined.MenuBook,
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
        } else {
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
                    items = bookmarkedGhazals,
                    key = { it.id },
                    contentType = { "ghazal_card" }
                ) { ghazal ->
                    GhazalEditorialCard(
                        ghazal = ghazal,
                        isBookmarked = true,
                        onClick = { onSelectGhazal(ghazal) },
                        onToggleBookmark = { onToggleBookmark(ghazal.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun GhazalEditorialCard(
    ghazal: Ghazal,
    isBookmarked: Boolean,
    onClick: () -> Unit,
    onToggleBookmark: () -> Unit
) {
    val colors = LocalEditorialColors.current

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = colors.cardSurface,
        border = BorderStroke(1.dp, colors.hairlineBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .testTag("ghazal_card_${ghazal.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = colors.accentTurquoiseSoft,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = ghazal.numberFa,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.accentTurquoise
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = ghazal.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.inkPrimary
                    )
                    Text(
                        text = "• ${ghazal.coupletsCountFa} بیت",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.accentGold
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                if (ghazal.previewVerse.isNotEmpty()) {
                    Text(
                        text = ghazal.previewVerse,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.inkSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            IconButton(
                onClick = onToggleBookmark,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("bookmark_item_btn_${ghazal.id}")
            ) {
                Icon(
                    imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = stringResource(R.string.bookmark_toggle),
                    tint = if (isBookmarked) colors.accentTurquoise else colors.inkSecondary
                )
            }
        }
    }
}
