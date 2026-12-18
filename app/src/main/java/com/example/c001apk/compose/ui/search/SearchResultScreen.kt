package com.example.c001apk.compose.ui.search

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.c001apk.compose.ui.component.BackButton
import com.example.c001apk.compose.ui.theme.IosHairlineDivider
import com.example.c001apk.compose.ui.theme.IosRadii
import com.example.c001apk.compose.ui.theme.IosSpacing
import com.example.c001apk.compose.ui.theme.LocalIosColors
import com.example.c001apk.compose.util.ReportType
import com.example.c001apk.compose.util.decode
import kotlinx.coroutines.launch

/**
 * Created by bggRGjQaUbCoE on 2024/6/9
 */

enum class SearchType {
    FEED, APP, GAME, PRODUCT, USER, TOPIC
}

enum class SearchFeedType {
    ALL, FEED, ARTICLE, COOLPIC, COMMENT, RATING, ANSWER, QUESTION, VOTE
}

enum class SearchOrderType {
    DATELINE, HOT, REPLY
}

private fun SearchType.displayLabel(): String = when (this) {
    SearchType.FEED -> "动态"
    SearchType.APP -> "应用"
    SearchType.GAME -> "游戏"
    SearchType.PRODUCT -> "数码"
    SearchType.USER -> "用户"
    SearchType.TOPIC -> "话题"
}

private fun SearchFeedType.displayLabel(): String = when (this) {
    SearchFeedType.ALL -> "全部"
    SearchFeedType.FEED -> "动态"
    SearchFeedType.ARTICLE -> "图文"
    SearchFeedType.COOLPIC -> "酷图"
    SearchFeedType.COMMENT -> "点评"
    SearchFeedType.RATING -> "评分"
    SearchFeedType.ANSWER -> "回答"
    SearchFeedType.QUESTION -> "提问"
    SearchFeedType.VOTE -> "投票"
}

private fun SearchOrderType.displayLabel(): String = when (this) {
    SearchOrderType.DATELINE -> "最新"
    SearchOrderType.HOT -> "最热"
    SearchOrderType.REPLY -> "最新回复"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchResultScreen(
    onBackClick: () -> Unit,
    keyword: String,
    title: String?,
    pageType: String?,
    pageParam: String?,
    onViewUser: (String) -> Unit,
    onViewFeed: (String, Boolean) -> Unit,
    onOpenLink: (String, String?) -> Unit,
    onCopyText: (String?) -> Unit,
    initialPage: Int = 0,
    updateInitPage: (Int) -> Unit,
    onReport: (String, ReportType) -> Unit,
) {
    val ios = LocalIosColors.current
    val layoutDirection = LocalLayoutDirection.current
    val tabList = SearchType.entries
    var dropdownMenuExpanded by remember { mutableStateOf(false) }
    val pagerState = rememberPagerState(
        initialPage = initialPage,
        pageCount = { if (pageType.isNullOrEmpty()) tabList.size else 1 },
    )
    var refreshState by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    var typeMenuExpanded by remember { mutableStateOf(false) }
    var orderMenuExpanded by remember { mutableStateOf(false) }
    var feedType by rememberSaveable { mutableStateOf(SearchFeedType.ALL) }
    var orderType by rememberSaveable { mutableStateOf(SearchOrderType.DATELINE) }

    LaunchedEffect(pagerState.currentPage) {
        updateInitPage(pagerState.currentPage)
    }

    val pillBg = if (ios.isDark) ios.surfaceElevated else ios.surfaceCard
    val pillShape = RoundedCornerShape(IosRadii.SearchField)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = ios.bgGrouped,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ios.glassTintBar),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(
                            WindowInsets.systemBars
                                .only(WindowInsetsSides.Start + WindowInsetsSides.Top + WindowInsetsSides.End)
                        )
                        .padding(start = 4.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BackButton { onBackClick() }

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 40.dp)
                            .clip(pillShape)
                            .background(pillBg, pillShape)
                            .border(0.5.dp, ios.cardBorder, pillShape)
                            .clickable { onBackClick() }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = ios.labelSecondary,
                            modifier = Modifier.size(17.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = keyword.decode,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium,
                                ),
                                color = ios.labelPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (!title.isNullOrEmpty()) {
                                Text(
                                    text = title,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ios.labelSecondary,
                                )
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = pagerState.currentPage == 0,
                        enter = fadeIn(),
                        exit = fadeOut(),
                    ) {
                        Box {
                            IconButton(onClick = { dropdownMenuExpanded = true }) {
                                Icon(
                                    imageVector = Icons.Rounded.Tune,
                                    contentDescription = "筛选",
                                    tint = ios.labelPrimary,
                                )
                            }
                            DropdownMenu(
                                expanded = dropdownMenuExpanded,
                                onDismissRequest = { dropdownMenuExpanded = false },
                                shape = RoundedCornerShape(16.dp),
                                containerColor = ios.surfaceCard,
                                border = BorderStroke(0.5.dp, ios.cardBorder),
                            ) {
                                listOf(
                                    "类型 · ${feedType.displayLabel()}",
                                    "排序 · ${orderType.displayLabel()}",
                                ).forEachIndexed { index, menu ->
                                    DropdownMenuItem(
                                        text = { Text(menu, color = ios.labelPrimary) },
                                        onClick = {
                                            dropdownMenuExpanded = false
                                            when (index) {
                                                0 -> typeMenuExpanded = true
                                                1 -> orderMenuExpanded = true
                                            }
                                        },
                                        trailingIcon = {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                                contentDescription = null,
                                                tint = ios.labelTertiary,
                                            )
                                        },
                                    )
                                }
                            }
                        }
                    }
                }

                if (pageType.isNullOrEmpty()) {
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .windowInsetsPadding(
                                WindowInsets.systemBars
                                    .only(WindowInsetsSides.Start + WindowInsetsSides.End)
                            )
                            .padding(bottom = 10.dp),
                        contentPadding = PaddingValues(horizontal = IosSpacing.ScreenHorizontal),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        itemsIndexed(tabList) { index, tab ->
                            val selected = pagerState.currentPage == index
                            val tabPillBg by animateColorAsState(
                                targetValue = if (selected) MaterialTheme.colorScheme.primary else ios.surfaceCard,
                                animationSpec = tween(180),
                                label = "searchTabBg",
                            )
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(
                                        color = tabPillBg,
                                        shape = CircleShape,
                                    )
                                    .then(
                                        if (selected) Modifier
                                        else Modifier.border(0.5.dp, ios.cardBorder, CircleShape)
                                    )
                                    .clickable {
                                        if (pagerState.currentPage == index) {
                                            refreshState = true
                                        } else {
                                            scope.launch { pagerState.animateScrollToPage(index) }
                                        }
                                    }
                                    .padding(horizontal = 14.dp, vertical = 6.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = tab.displayLabel(),
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                    ),
                                    color = if (selected) MaterialTheme.colorScheme.onPrimary else ios.labelSecondary,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = pagerState.currentPage == 0) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = IosSpacing.ScreenHorizontal)
                            .padding(bottom = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box {
                            FilterPillChip(
                                label = "类型：${feedType.displayLabel()}",
                                active = feedType != SearchFeedType.ALL,
                                onClick = { typeMenuExpanded = true },
                            )
                            DropdownMenu(
                                expanded = typeMenuExpanded,
                                onDismissRequest = { typeMenuExpanded = false },
                                shape = RoundedCornerShape(16.dp),
                                containerColor = ios.surfaceCard,
                                border = BorderStroke(0.5.dp, ios.cardBorder),
                            ) {
                                SearchFeedType.entries.forEach { feed ->
                                    val isSelected = feedType == feed
                                    DropdownMenuItem(
                                        modifier = Modifier.background(
                                            if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                                            else Color.Transparent
                                        ),
                                        text = {
                                            Text(
                                                text = feed.displayLabel(),
                                                color = if (isSelected) MaterialTheme.colorScheme.primary else ios.labelPrimary,
                                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                            )
                                        },
                                        trailingIcon = {
                                            if (isSelected) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(18.dp),
                                                )
                                            }
                                        },
                                        onClick = {
                                            typeMenuExpanded = false
                                            feedType = feed
                                        },
                                    )
                                }
                            }
                        }

                        Box {
                            FilterPillChip(
                                label = "排序：${orderType.displayLabel()}",
                                active = orderType != SearchOrderType.DATELINE,
                                onClick = { orderMenuExpanded = true },
                            )
                            DropdownMenu(
                                expanded = orderMenuExpanded,
                                onDismissRequest = { orderMenuExpanded = false },
                                shape = RoundedCornerShape(16.dp),
                                containerColor = ios.surfaceCard,
                                border = BorderStroke(0.5.dp, ios.cardBorder),
                            ) {
                                SearchOrderType.entries.forEach { order ->
                                    val isSelected = orderType == order
                                    DropdownMenuItem(
                                        modifier = Modifier.background(
                                            if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                                            else Color.Transparent
                                        ),
                                        text = {
                                            Text(
                                                text = order.displayLabel(),
                                                color = if (isSelected) MaterialTheme.colorScheme.primary else ios.labelPrimary,
                                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                            )
                                        },
                                        trailingIcon = {
                                            if (isSelected) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(18.dp),
                                                )
                                            }
                                        },
                                        onClick = {
                                            orderMenuExpanded = false
                                            orderType = order
                                        },
                                    )
                                }
                            }
                        }
                    }
                }

                IosHairlineDivider()
            }
        },
    ) { paddingValues ->
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxSize()
                .padding(top = paddingValues.calculateTopPadding()),
        ) { index ->
            SearchContentScreen(
                isActive = pagerState.currentPage == index,
                searchType = SearchType.valueOf(SearchType.entries[index].name),
                keyword = keyword.decode,
                pageType = pageType,
                pageParam = pageParam,
                refreshState = refreshState,
                resetRefreshState = { refreshState = false },
                feedType = feedType,
                orderType = orderType,
                paddingValues = PaddingValues(
                    start = paddingValues.calculateLeftPadding(layoutDirection),
                    bottom = paddingValues.calculateBottomPadding(),
                ),
                onViewUser = onViewUser,
                onViewFeed = onViewFeed,
                onOpenLink = onOpenLink,
                onCopyText = onCopyText,
                onReport = onReport,
            )
        }
    }
}

@Composable
private fun FilterPillChip(
    label: String,
    active: Boolean,
    onClick: () -> Unit,
) {
    val ios = LocalIosColors.current
    val bgColor = if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f) else ios.surfaceCard
    val borderColor = if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f) else ios.cardBorder
    val contentColor = if (active) MaterialTheme.colorScheme.primary else ios.labelSecondary

    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(bgColor, CircleShape)
            .border(0.5.dp, borderColor, CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
            ),
            color = contentColor,
            maxLines = 1,
        )
        Icon(
            imageVector = Icons.Rounded.ExpandMore,
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(15.dp),
        )
    }
}
