package com.example.c001apk.compose.ui.home

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.c001apk.compose.logic.model.UpdateCheckItem
import com.example.c001apk.compose.logic.providable.LocalUserPreferences
import com.example.c001apk.compose.ui.component.CoilLoader
import com.example.c001apk.compose.ui.home.app.AppListScreen
import com.example.c001apk.compose.ui.home.feed.HomeFeedScreen
import com.example.c001apk.compose.ui.home.topic.HomeTopicScreen
import com.example.c001apk.compose.ui.theme.IosHairlineDivider
import com.example.c001apk.compose.ui.theme.IosRadii
import com.example.c001apk.compose.ui.theme.LocalIosColors
import com.example.c001apk.compose.util.ReportType
import kotlinx.coroutines.launch

/**
 * Created by bggRGjQaUbCoE on 2024/6/5
 */

enum class TabType {
    FOLLOW, FEED, HOT, TOPIC, PRODUCT, APP, COOLPIC
}

fun TabType.displayTitle(): String = when (this) {
    TabType.FOLLOW -> "关注"
    TabType.FEED -> "推荐"
    TabType.HOT -> "热榜"
    TabType.TOPIC -> "话题"
    TabType.PRODUCT -> "数码"
    TabType.APP -> "应用"
    TabType.COOLPIC -> "酷图"
}

@Composable
fun HomeScreen(
    refreshState: Boolean,
    resetRefreshState: () -> Unit,
    onRefresh: () -> Unit,
    hasAppUpdate: Boolean = false,
    showSettingsAction: Boolean = true,
    onOpenSettings: () -> Unit = {},
    onLogin: () -> Unit,
    onSearch: () -> Unit,
    onViewUser: (String) -> Unit,
    onViewFeed: (String, Boolean) -> Unit,
    onOpenLink: (String, String?) -> Unit,
    onCopyText: (String?) -> Unit,
    onViewApp: (String) -> Unit,
    onCheckUpdate: (List<UpdateCheckItem>) -> Unit,
    onViewFFFList: (String?, String) -> Unit,
    onReport: (String, ReportType) -> Unit,
) {

    val ios = LocalIosColors.current
    val prefs = LocalUserPreferences.current
    val scope = rememberCoroutineScope()
    val layoutDirection = LocalLayoutDirection.current
    val followedViewModel: FollowedCirclesViewModel = hiltViewModel()

    val tabList = TabType.entries
    val initialPage = tabList.indexOf(TabType.FEED)
    val pagerState = rememberPagerState(
        initialPage = initialPage,
        pageCount = {
            tabList.size
        }
    )
    val channelListState = rememberLazyListState()

    LaunchedEffect(prefs.isLogin, prefs.uid) {
        followedViewModel.loadIfNeeded(isLogin = prefs.isLogin, uid = prefs.uid)
    }

    LaunchedEffect(refreshState) {
        val currentTab = tabList.getOrNull(pagerState.settledPage)
        val usesFollowed = currentTab == TabType.FEED ||
            currentTab == TabType.TOPIC ||
            currentTab == TabType.PRODUCT
        if (refreshState && prefs.isLogin && usesFollowed) {
            followedViewModel.loadIfNeeded(isLogin = true, uid = prefs.uid, force = true)
        }
    }

    LaunchedEffect(pagerState.currentPage) {
        val current = pagerState.currentPage
        val targetIndex = when {
            current <= 2 -> 0
            else -> (current - 2).coerceAtLeast(0)
        }
        channelListState.animateScrollToItem(index = targetIndex)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = ios.bgGrouped,
        contentWindowInsets = WindowInsets.systemBars.only(
            WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom
        ),
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = paddingValues.calculateLeftPadding(layoutDirection),
                    end = paddingValues.calculateRightPadding(layoutDirection),
                ),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ios.surfaceCard)
                    .statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (prefs.isLogin) {
                        if (prefs.userAvatar.isNotBlank()) {
                            CoilLoader(
                                url = prefs.userAvatar,
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(ios.artworkPlaceholder, CircleShape)
                                    .border(0.5.dp, ios.artworkBorder, CircleShape)
                                    .clickable {
                                        if (prefs.uid.isNotBlank()) {
                                            onViewUser(prefs.uid)
                                        }
                                    },
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f))
                                    .clickable {
                                        if (prefs.uid.isNotBlank()) {
                                            onViewUser(prefs.uid)
                                        }
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = "个人主页",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(19.dp),
                                )
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
                                .clickable(onClick = onLogin),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = "登录",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(19.dp),
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(36.dp)
                            .clip(CircleShape)
                            .background(ios.surfaceElevated, CircleShape)
                            .border(0.5.dp, ios.cardBorder, CircleShape)
                            .clickable(onClick = onSearch)
                            .padding(horizontal = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "搜索",
                            tint = ios.labelTertiary,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "搜索动态、话题、应用",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.5.sp),
                            color = ios.labelSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    if (showSettingsAction) {
                        Box(modifier = Modifier.size(36.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                                    .background(ios.surfaceElevated, CircleShape)
                                    .border(0.5.dp, ios.cardBorder, CircleShape)
                                    .clickable(onClick = onOpenSettings),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Settings,
                                    contentDescription = if (hasAppUpdate) "设置（有新版本）" else "设置",
                                    tint = ios.labelPrimary.copy(alpha = 0.82f),
                                    modifier = Modifier.size(19.dp),
                                )
                            }
                            if (hasAppUpdate) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = (-1).dp, y = 1.dp)
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(ios.accentRed, CircleShape)
                                        .border(1.5.dp, ios.surfaceCard, CircleShape)
                                )
                            }
                        }
                    }
                }

                LazyRow(
                    state = channelListState,
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 0.dp, bottom = 4.dp),
                ) {
                    itemsIndexed(tabList) { index, tab ->
                        val selected = pagerState.currentPage == index
                        val textColor by animateColorAsState(
                            targetValue = if (selected) ios.labelPrimary else ios.labelSecondary,
                            animationSpec = tween(180),
                            label = "homeTabText",
                        )
                        val indicatorWidth by animateDpAsState(
                            targetValue = if (selected) 18.dp else 0.dp,
                            animationSpec = tween(200),
                            label = "homeTabIndicator",
                        )

                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(IosRadii.Thumb))
                                .clickable {
                                    if (selected) {
                                        onRefresh()
                                    } else {
                                        scope.launch { pagerState.animateScrollToPage(index) }
                                    }
                                }
                                .padding(horizontal = 4.dp, vertical = 3.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = tab.displayTitle(),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontSize = 15.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                ),
                                color = textColor,
                                maxLines = 1,
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Box(
                                modifier = Modifier
                                    .width(indicatorWidth)
                                    .height(2.5.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (selected) MaterialTheme.colorScheme.primary
                                        else Color.Transparent
                                    )
                            )
                        }
                    }
                }

                IosHairlineDivider()
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
            ) { index ->

                when (val type = TabType.entries[index]) {
                    TabType.FOLLOW, TabType.FEED, TabType.HOT, TabType.COOLPIC ->
                        HomeFeedScreen(
                            isActive = pagerState.settledPage == index,
                            refreshState = refreshState,
                            resetRefreshState = resetRefreshState,
                            type = type,
                            onViewUser = onViewUser,
                            onViewFeed = onViewFeed,
                            onOpenLink = onOpenLink,
                            onCopyText = onCopyText,
                            onReport = onReport,
                            followedCircles = if (type == TabType.FEED) followedViewModel.combinedCircles else emptyList(),
                            onLogin = onLogin,
                            onViewFollowAll = {
                                if (prefs.isLogin) {
                                    onOpenLink("#/topic/userFollowTagList", "我关注的话题")
                                } else {
                                    onLogin()
                                }
                            },
                            isScrollingUp = null,
                        )

                    TabType.APP -> AppListScreen(
                        isActive = pagerState.settledPage == index,
                        refreshState = refreshState,
                        resetRefreshState = resetRefreshState,
                        onViewApp = onViewApp,
                        onCheckUpdate = onCheckUpdate,
                    )

                    TabType.TOPIC, TabType.PRODUCT -> HomeTopicScreen(
                        type = type,
                        isActive = pagerState.settledPage == index,
                        refreshState = refreshState,
                        resetRefreshState = resetRefreshState,
                        followedItems = if (type == TabType.TOPIC) {
                            followedViewModel.followedTopics
                        } else {
                            followedViewModel.followedProducts
                        },
                        onLogin = onLogin,
                        onViewUser = onViewUser,
                        onViewFeed = onViewFeed,
                        onOpenLink = onOpenLink,
                        onCopyText = onCopyText,
                    )
                }

            }

        }

    }

}
