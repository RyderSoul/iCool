package com.example.c001apk.compose.ui.home.topic

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.c001apk.compose.logic.model.HomeFeedResponse
import com.example.c001apk.compose.logic.model.TopicBean
import com.example.c001apk.compose.logic.providable.LocalUserPreferences
import com.example.c001apk.compose.logic.state.LoadingState
import com.example.c001apk.compose.ui.component.cards.LoadingCard
import com.example.c001apk.compose.ui.home.FollowedCirclesGridCard
import com.example.c001apk.compose.ui.home.TabType
import com.example.c001apk.compose.ui.theme.IosHairlineDivider
import com.example.c001apk.compose.ui.theme.IosRadii
import com.example.c001apk.compose.ui.theme.IosSectionHeader
import com.example.c001apk.compose.ui.theme.IosSpacing
import com.example.c001apk.compose.ui.theme.LocalBottomBarHeight
import com.example.c001apk.compose.ui.theme.LocalIosColors

/**
 * Created by bggRGjQaUbCoE on 2024/6/11
 */
@Composable
fun HomeTopicScreen(
    type: TabType,
    isActive: Boolean = true,
    refreshState: Boolean = false,
    resetRefreshState: () -> Unit = {},
    followedItems: List<HomeFeedResponse.Data>,
    onLogin: () -> Unit,
    onViewUser: (String) -> Unit,
    onViewFeed: (String, Boolean) -> Unit,
    onOpenLink: (String, String?) -> Unit,
    onCopyText: (String?) -> Unit,
) {

    val ios = LocalIosColors.current
    val prefs = LocalUserPreferences.current
    val bottomBarHeight = LocalBottomBarHeight.current
    val navBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val viewModel =
        hiltViewModel<HomeTopicViewModel, HomeTopicViewModel.ViewModelFactory>(key = type.name) { factory ->
            factory.create(
                url = when (type) {
                    TabType.TOPIC -> "/v6/page/dataList?url=V11_VERTICAL_TOPIC&title=话题&page=1"
                    TabType.PRODUCT -> "/v6/product/categoryList"
                    else -> throw IllegalArgumentException("invalid type: $type")
                }
            )
        }

    val followAllUrl = if (type == TabType.TOPIC) {
        "#/topic/userFollowTagList"
    } else {
        "#/product/followProductList"
    }
    val followAllTitle = if (type == TabType.TOPIC) "我关注的话题" else "我关注的数码吧"
    var selectedCategoryKey by rememberSaveable(type.name) { mutableStateOf("") }
    val saveableStateHolder = rememberSaveableStateHolder()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ios.bgGrouped)
    ) {
        when (val loading = viewModel.loadingState) {
            LoadingState.Loading, LoadingState.Empty, is LoadingState.Error -> {
                LoadingCard(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = IosSpacing.ScreenHorizontal)
                        .padding(bottom = bottomBarHeight + navBottomPadding),
                    state = loading,
                    onClick = if (loading is LoadingState.Loading) null else viewModel::loadMore
                )
            }

            is LoadingState.Success -> {
                @Suppress("UNCHECKED_CAST")
                val response =
                    (loading as LoadingState.Success<List<HomeFeedResponse.Data>>).response
                val rawTabList = remember(response, type) {
                    when (type) {
                        TabType.TOPIC -> response.getOrNull(0)?.entities?.map {
                            TopicBean(it.url.orEmpty(), it.title.orEmpty())
                        }.orEmpty()

                        TabType.PRODUCT -> response.map {
                            TopicBean(it.url.orEmpty(), it.title.orEmpty())
                        }

                        else -> emptyList()
                    }
                }

                // For TOPIC: guarantee a single stable "我的关注" entry at the top of the left rail
                // For PRODUCT: keep clean category tabs in a full-width top pill bar; "我的关注" scrolls inside the Hot tab
                val tabList = remember(rawTabList, type) {
                    if (type == TabType.TOPIC) {
                        val hasFollow = rawTabList.any { isFollowTopicTab(it) }
                        if (hasFollow) rawTabList
                        else listOf(TopicBean(followAllUrl, "我的关注")) + rawTabList
                    } else {
                        rawTabList
                    }
                }

                val defaultIndex = remember(tabList, type) {
                    when (type) {
                        TabType.TOPIC -> {
                            val hotIndex = tabList.indexOfFirst { it.title == "热门" }
                            when {
                                hotIndex >= 0 -> hotIndex
                                tabList.size > 1 -> 1
                                else -> 0
                            }
                        }

                        else -> 0
                    }
                }

                if (tabList.isEmpty()) {
                    LoadingCard(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = IosSpacing.ScreenHorizontal)
                            .padding(bottom = bottomBarHeight + navBottomPadding),
                        state = LoadingState.Empty,
                        onClick = viewModel::loadMore
                    )
                } else {
                    val activeIndex = tabList.indexOfFirst { tabKeyOf(it) == selectedCategoryKey }
                        .takeIf { it >= 0 }
                        ?: defaultIndex.coerceIn(0, tabList.lastIndex)
                    val activeTab = tabList[activeIndex]

                    if (type == TabType.PRODUCT) {
                        ProductCategoryShowcase(
                            tabList = tabList,
                            activeIndex = activeIndex,
                            defaultIndex = defaultIndex,
                            activeTab = activeTab,
                            isActive = isActive,
                            refreshState = refreshState,
                            resetRefreshState = resetRefreshState,
                            followedItems = followedItems,
                            isLogin = prefs.isLogin,
                            followAllUrl = followAllUrl,
                            followAllTitle = followAllTitle,
                            saveableStateHolder = saveableStateHolder,
                            onSelectTab = { selectedCategoryKey = tabKeyOf(it) },
                            onLogin = onLogin,
                            onViewUser = onViewUser,
                            onViewFeed = onViewFeed,
                            onOpenLink = onOpenLink,
                            onCopyText = onCopyText,
                        )
                    } else {
                        TopicLeftRailShowcase(
                            tabList = tabList,
                            activeIndex = activeIndex,
                            activeTab = activeTab,
                            isActive = isActive,
                            refreshState = refreshState,
                            resetRefreshState = resetRefreshState,
                            isLogin = prefs.isLogin,
                            bottomBarHeight = bottomBarHeight + navBottomPadding,
                            saveableStateHolder = saveableStateHolder,
                            onSelectTab = { selectedCategoryKey = tabKeyOf(it) },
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
}

private fun tabKeyOf(tab: TopicBean): String = tab.url.ifBlank { tab.title }

private fun isFollowTopicTab(tab: TopicBean): Boolean =
    tab.url.contains("userFollowTagList", ignoreCase = true) ||
        tab.url.contains("followProductList", ignoreCase = true) ||
        tab.title == "我的关注"

@Composable
private fun TopicLeftRailShowcase(
    tabList: List<TopicBean>,
    activeIndex: Int,
    activeTab: TopicBean,
    isActive: Boolean,
    refreshState: Boolean,
    resetRefreshState: () -> Unit,
    isLogin: Boolean,
    bottomBarHeight: androidx.compose.ui.unit.Dp,
    saveableStateHolder: androidx.compose.runtime.saveable.SaveableStateHolder,
    onSelectTab: (TopicBean) -> Unit,
    onLogin: () -> Unit,
    onViewUser: (String) -> Unit,
    onViewFeed: (String, Boolean) -> Unit,
    onOpenLink: (String, String?) -> Unit,
    onCopyText: (String?) -> Unit,
) {
    val ios = LocalIosColors.current
    val railState = rememberLazyListState()

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(ios.bgGrouped)
    ) {
        LazyColumn(
            state = railState,
            modifier = Modifier
                .fillMaxHeight()
                .width(88.dp)
                .background(ios.surfaceCard),
            contentPadding = PaddingValues(
                start = 6.dp,
                end = 6.dp,
                top = 10.dp,
                bottom = 16.dp + bottomBarHeight,
            ),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            itemsIndexed(
                items = tabList,
                key = { _, item -> tabKeyOf(item) }
            ) { index, item ->
                val selected = index == activeIndex
                val pillBg by animateColorAsState(
                    targetValue = if (selected) {
                        MaterialTheme.colorScheme.primary.copy(
                            alpha = if (ios.isDark) 0.20f else 0.10f
                        )
                    } else {
                        Color.Transparent
                    },
                    animationSpec = tween(180),
                    label = "topicRailPill",
                )
                val textColor by animateColorAsState(
                    targetValue = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        ios.labelSecondary
                    },
                    animationSpec = tween(180),
                    label = "topicRailText",
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(IosRadii.Media))
                        .background(pillBg, RoundedCornerShape(IosRadii.Media))
                        .clickable { onSelectTab(item) }
                        .padding(vertical = 11.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    if (selected) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .padding(start = 2.dp)
                                .width(3.dp)
                                .height(18.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(MaterialTheme.colorScheme.primary)
                        )
                    }
                    Text(
                        text = item.title,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 8.dp),
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 13.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        ),
                        color = textColor,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(0.5.dp)
                .background(ios.separatorHairline)
        )

        Box(
            modifier = Modifier
                .fillMaxHeight()
                .weight(1f)
                .background(ios.bgGrouped)
        ) {
            if (isFollowTopicTab(activeTab) && !isLogin) {
                LaunchedEffect(refreshState, isActive) {
                    if (refreshState && isActive) resetRefreshState()
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp, vertical = 20.dp),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    FollowedCirclesGridCard(
                        title = "我的关注",
                        items = emptyList(),
                        isLogin = false,
                        emptyHint = "登录后查看你关注的话题圈子",
                        onOpenLink = onOpenLink,
                        onMoreClick = {},
                        onLoginClick = onLogin,
                    )
                }
            } else {
                saveableStateHolder.SaveableStateProvider(key = tabKeyOf(activeTab)) {
                    TopicProductGridScreen(
                        url = activeTab.url,
                        title = activeTab.title,
                        mode = GridVisualMode.TOPIC,
                        isActive = isActive,
                        refreshState = refreshState,
                        resetRefreshState = resetRefreshState,
                        showRankBadges = false,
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

@Composable
private fun ProductCategoryShowcase(
    tabList: List<TopicBean>,
    activeIndex: Int,
    defaultIndex: Int,
    activeTab: TopicBean,
    isActive: Boolean,
    refreshState: Boolean,
    resetRefreshState: () -> Unit,
    followedItems: List<HomeFeedResponse.Data>,
    isLogin: Boolean,
    followAllUrl: String,
    followAllTitle: String,
    saveableStateHolder: androidx.compose.runtime.saveable.SaveableStateHolder,
    onSelectTab: (TopicBean) -> Unit,
    onLogin: () -> Unit,
    onViewUser: (String) -> Unit,
    onViewFeed: (String, Boolean) -> Unit,
    onOpenLink: (String, String?) -> Unit,
    onCopyText: (String?) -> Unit,
) {
    val ios = LocalIosColors.current
    val categoryRowState = rememberLazyListState()

    LaunchedEffect(activeIndex) {
        val scrollTarget = (activeIndex - 1).coerceAtLeast(0)
        categoryRowState.animateScrollToItem(scrollTarget)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ios.bgGrouped)
    ) {
        LazyRow(
            state = categoryRowState,
            modifier = Modifier
                .fillMaxWidth()
                .background(ios.surfaceCard)
                .padding(vertical = 10.dp),
            contentPadding = PaddingValues(horizontal = IosSpacing.ScreenHorizontal),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            itemsIndexed(
                items = tabList,
                key = { _, item -> tabKeyOf(item) },
            ) { index, item ->
                val selected = index == activeIndex
                val bgColor by animateColorAsState(
                    targetValue = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        ios.surfaceElevated
                    },
                    animationSpec = tween(180),
                    label = "productCategoryBg",
                )
                val textColor by animateColorAsState(
                    targetValue = if (selected) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        ios.labelPrimary
                    },
                    animationSpec = tween(180),
                    label = "productCategoryText",
                )

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(bgColor, CircleShape)
                        .then(
                            if (!selected) {
                                Modifier.border(0.5.dp, ios.cardBorder, CircleShape)
                            } else {
                                Modifier
                            }
                        )
                        .clickable { onSelectTab(item) }
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 13.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                        ),
                        color = textColor,
                        maxLines = 1,
                    )
                }
            }
        }
        IosHairlineDivider()

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            val isDefaultHot = activeIndex == defaultIndex
            saveableStateHolder.SaveableStateProvider(key = tabKeyOf(activeTab)) {
                TopicProductGridScreen(
                    url = activeTab.url,
                    title = activeTab.title,
                    mode = GridVisualMode.PRODUCT,
                    isActive = isActive,
                    refreshState = refreshState,
                    resetRefreshState = resetRefreshState,
                    showRankBadges = isDefaultHot,
                    onViewUser = onViewUser,
                    onViewFeed = onViewFeed,
                    onOpenLink = onOpenLink,
                    onCopyText = onCopyText,
                    topHeaderContent = if (isDefaultHot) {
                        {
                            if (!isLogin || followedItems.isNotEmpty()) {
                                item(
                                    key = "product_followed_header",
                                    span = { GridItemSpan(3) },
                                ) {
                                    FollowedCirclesGridCard(
                                        title = "我的关注",
                                        items = followedItems,
                                        isLogin = isLogin,
                                        emptyHint = "登录后直达你关注的数码吧",
                                        onOpenLink = onOpenLink,
                                        onMoreClick = { onOpenLink(followAllUrl, followAllTitle) },
                                        onLoginClick = onLogin,
                                        modifier = Modifier.padding(bottom = 4.dp),
                                    )
                                }
                            }
                            item(
                                key = "product_hot_section_title",
                                span = { GridItemSpan(3) },
                            ) {
                                IosSectionHeader(
                                    title = "热门数码",
                                    modifier = Modifier.padding(top = 2.dp),
                                )
                            }
                        }
                    } else {
                        null
                    },
                )
            }
        }
    }
}
