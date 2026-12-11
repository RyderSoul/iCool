package com.example.c001apk.compose.ui.home.topic

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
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
import com.example.c001apk.compose.logic.state.LoadingState
import com.example.c001apk.compose.ui.carousel.CarouselContentScreen
import com.example.c001apk.compose.ui.component.cards.LoadingCard
import com.example.c001apk.compose.ui.home.TabType
import com.example.c001apk.compose.ui.theme.IosRadii
import com.example.c001apk.compose.ui.theme.IosSpacing
import com.example.c001apk.compose.ui.theme.LocalBottomBarHeight
import com.example.c001apk.compose.ui.theme.LocalIosColors
import kotlinx.coroutines.launch

/**
 * Created by bggRGjQaUbCoE on 2024/6/11
 */
@Composable
fun HomeTopicScreen(
    type: TabType,
    onViewUser: (String) -> Unit,
    onViewFeed: (String, Boolean) -> Unit,
    onOpenLink: (String, String?) -> Unit,
    onCopyText: (String?) -> Unit,
) {

    val ios = LocalIosColors.current
    val bottomBarHeight = LocalBottomBarHeight.current
    val navBottomPadding = if (bottomBarHeight > 0.dp) {
        WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    } else {
        0.dp
    }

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
    val scope = rememberCoroutineScope()
    val currentIndex = when (type) {
        TabType.TOPIC -> 1
        TabType.PRODUCT -> 0
        else -> throw IllegalArgumentException("invalid type: $type")
    }
    val listState = rememberLazyListState()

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
                val response = (loading as LoadingState.Success<List<HomeFeedResponse.Data>>).response
                val tabList = when (type) {
                    TabType.TOPIC -> response.getOrNull(0)?.entities?.map {
                        TopicBean(it.url.orEmpty(), it.title.orEmpty())
                    }

                    TabType.PRODUCT -> response.map {
                        TopicBean(it.url.orEmpty(), it.title.orEmpty())
                    }

                    else -> throw IllegalArgumentException("invalid type: $type")
                }

                if (tabList.isNullOrEmpty()) {
                    LoadingCard(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = IosSpacing.ScreenHorizontal)
                            .padding(bottom = bottomBarHeight + navBottomPadding),
                        state = LoadingState.Empty,
                        onClick = viewModel::loadMore
                    )
                } else {
                    val pageState = rememberPagerState(
                        initialPage = currentIndex.coerceIn(0, tabList.lastIndex),
                        pageCount = { tabList.size }
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(ios.bgGrouped)
                    ) {
                        LazyColumn(
                            state = listState,
                            modifier = Modifier
                                .fillMaxHeight()
                                .width(92.dp)
                                .background(ios.surfaceCard),
                            contentPadding = PaddingValues(
                                start = 8.dp,
                                end = 8.dp,
                                top = 12.dp,
                                bottom = 16.dp + bottomBarHeight + navBottomPadding,
                            ),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            itemsIndexed(
                                items = tabList,
                                key = { index, item -> "${index}_${item.title}" }
                            ) { index, item ->
                                val selected = index == pageState.currentPage
                                val pillBg by animateColorAsState(
                                    targetValue = if (selected) {
                                        MaterialTheme.colorScheme.primary.copy(
                                            alpha = if (ios.isDark) 0.22f else 0.12f
                                        )
                                    } else {
                                        Color.Transparent
                                    },
                                    animationSpec = tween(200),
                                    label = "topicRailPill",
                                )
                                val textColor by animateColorAsState(
                                    targetValue = if (selected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        ios.labelSecondary
                                    },
                                    animationSpec = tween(200),
                                    label = "topicRailText",
                                )

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(IosRadii.Media))
                                        .background(pillBg, RoundedCornerShape(IosRadii.Media))
                                        .clickable {
                                            scope.launch {
                                                pageState.scrollToPage(index)
                                            }
                                        }
                                        .padding(horizontal = 8.dp, vertical = 11.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = item.title,
                                        textAlign = TextAlign.Center,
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

                        VerticalPager(
                            state = pageState,
                            modifier = Modifier
                                .fillMaxHeight()
                                .weight(1f)
                                .background(ios.bgGrouped),
                            userScrollEnabled = false,
                        ) { index ->
                            CarouselContentScreen(
                                url = tabList[index].url,
                                title = tabList[index].title,
                                paddingValues = PaddingValues(),
                                refreshState = null,
                                resetRefreshState = {},
                                onViewUser = onViewUser,
                                onViewFeed = onViewFeed,
                                onOpenLink = onOpenLink,
                                onCopyText = onCopyText,
                                isHomeFeed = false,
                            )
                        }
                    }
                }
            }
        }
    }

}