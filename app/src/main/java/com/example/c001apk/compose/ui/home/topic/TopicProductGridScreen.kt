package com.example.c001apk.compose.ui.home.topic

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.c001apk.compose.logic.model.HomeFeedResponse
import com.example.c001apk.compose.logic.state.FooterState
import com.example.c001apk.compose.logic.state.LoadingState
import com.example.c001apk.compose.ui.carousel.CarouselViewModel
import com.example.c001apk.compose.ui.component.CoilLoader
import com.example.c001apk.compose.ui.component.cards.AppCard
import com.example.c001apk.compose.ui.component.cards.AppCardType
import com.example.c001apk.compose.ui.component.cards.CarouselCard
import com.example.c001apk.compose.ui.component.cards.FeedCard
import com.example.c001apk.compose.ui.component.cards.IconMiniGridCard
import com.example.c001apk.compose.ui.component.cards.IconMiniScrollCard
import com.example.c001apk.compose.ui.component.cards.LoadingCard
import com.example.c001apk.compose.ui.component.cards.TitleCard
import com.example.c001apk.compose.ui.theme.IosRadii
import com.example.c001apk.compose.ui.theme.IosSpacing
import com.example.c001apk.compose.ui.theme.LocalBottomBarHeight
import com.example.c001apk.compose.ui.theme.LocalIosColors
import com.example.c001apk.compose.util.makeToast

enum class GridVisualMode {
    TOPIC,
    PRODUCT,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopicProductGridScreen(
    url: String,
    title: String,
    mode: GridVisualMode,
    isActive: Boolean = true,
    refreshState: Boolean = false,
    resetRefreshState: () -> Unit = {},
    showRankBadges: Boolean = false,
    onViewUser: (String) -> Unit,
    onViewFeed: (String, Boolean) -> Unit,
    onOpenLink: (String, String?) -> Unit,
    onCopyText: (String?) -> Unit,
    topHeaderContent: (LazyGridScope.() -> Unit)? = null,
) {
    val ios = LocalIosColors.current
    val context = LocalContext.current
    val viewModel =
        hiltViewModel<CarouselViewModel, CarouselViewModel.ViewModelFactory>(
            key = "${mode.name}_${title}_${url}"
        ) { factory ->
            factory.create(isInit = false, url = url, title = title)
        }

    val pullRefreshState = rememberPullToRefreshState()
    val gridState = rememberLazyGridState()
    val bottomBarHeight = LocalBottomBarHeight.current
    val navBottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    LaunchedEffect(refreshState, isActive) {
        if (refreshState && isActive) {
            resetRefreshState()
            viewModel.refresh()
            gridState.scrollToItem(0)
        }
    }

    val shouldLoadMore by remember {
        derivedStateOf {
            val total = gridState.layoutInfo.totalItemsCount
            val lastVisible = gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            total > 0 && lastVisible >= total - 4
        }
    }

    LaunchedEffect(shouldLoadMore, viewModel.loadingState, viewModel.isEnd) {
        if (shouldLoadMore &&
            viewModel.loadingState is LoadingState.Success &&
            !viewModel.isEnd &&
            !viewModel.isLoadMore &&
            !viewModel.isRefreshing
        ) {
            viewModel.loadMore()
        }
    }

    PullToRefreshBox(
        modifier = Modifier
            .fillMaxSize()
            .background(ios.bgGrouped),
        state = pullRefreshState,
        isRefreshing = viewModel.isRefreshing,
        onRefresh = viewModel::refresh,
        indicator = {
            PullToRefreshDefaults.Indicator(
                modifier = Modifier.align(Alignment.TopCenter),
                isRefreshing = viewModel.isRefreshing,
                state = pullRefreshState,
                containerColor = ios.surfaceElevated,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    ) {
        val horizontalPadding = if (mode == GridVisualMode.PRODUCT) IosSpacing.ScreenHorizontal else 10.dp
        val itemGap = if (mode == GridVisualMode.PRODUCT) 10.dp else 8.dp
        val verticalGap = if (mode == GridVisualMode.PRODUCT) 10.dp else 12.dp
        val successItems = (viewModel.loadingState as? LoadingState.Success)?.response
        val uniqueKeys = remember(successItems) {
            if (successItems == null) {
                emptyList()
            } else {
                val seen = HashMap<String, Int>(successItems.size)
                successItems.mapIndexed { index, item ->
                    val rawKey = item.entityId?.takeIf { it.isNotBlank() }
                        ?: "${item.entityType}_${item.url}_$index"
                    val count = seen[rawKey] ?: 0
                    seen[rawKey] = count + 1
                    if (count == 0) rawKey else "${rawKey}#$count"
                }
            }
        }
        val rankMap = remember(successItems, showRankBadges, mode) {
            if (!showRankBadges || successItems == null) {
                emptyMap()
            } else {
                var rank = 0
                buildMap(4) {
                    for (idx in successItems.indices) {
                        if (isGridCardEntity(successItems[idx], mode)) {
                            rank++
                            put(idx, rank)
                            if (rank >= 4) break
                        }
                    }
                }
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            state = gridState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = horizontalPadding,
                end = horizontalPadding,
                top = 12.dp,
                bottom = 20.dp + bottomBarHeight + navBottomPadding,
            ),
            horizontalArrangement = Arrangement.spacedBy(itemGap),
            verticalArrangement = Arrangement.spacedBy(verticalGap),
        ) {
            topHeaderContent?.invoke(this)

            when (val loading = viewModel.loadingState) {
                LoadingState.Loading, LoadingState.Empty, is LoadingState.Error -> {
                    item(
                        key = "grid_loading_state",
                        span = { GridItemSpan(3) },
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            LoadingCard(
                                state = loading,
                                onClick = if (loading is LoadingState.Loading) null else viewModel::refresh,
                            )
                        }
                    }
                }

                is LoadingState.Success -> {
                    val items = loading.response

                    itemsIndexed(
                        items = items,
                        key = { index, item ->
                            uniqueKeys.getOrElse(index) { "${item.entityType}_${item.url}_$index" }
                        },
                        contentType = { _, item ->
                            if (isGridCardEntity(item, mode)) "grid_${mode.name}"
                            else "fallback_${item.entityType}_${item.entityTemplate}"
                        },
                        span = { _, item ->
                            if (isGridCardEntity(item, mode)) GridItemSpan(1)
                            else GridItemSpan(3)
                        },
                    ) { index, item ->
                        if (isGridCardEntity(item, mode)) {
                            when (mode) {
                                GridVisualMode.TOPIC -> TopicGridTile(
                                    data = item,
                                    onClick = { onOpenLink(item.url.orEmpty(), item.title) },
                                )

                                GridVisualMode.PRODUCT -> ProductGridTile(
                                    data = item,
                                    rank = rankMap[index],
                                    onClick = { onOpenLink(item.url.orEmpty(), item.title) },
                                )
                            }
                        } else {
                            FullSpanFallbackCard(
                                item = item,
                                onViewUser = onViewUser,
                                onViewFeed = onViewFeed,
                                onOpenLink = onOpenLink,
                                onCopyText = onCopyText,
                                onBlockUser = viewModel::onBlockUser,
                            )
                        }
                    }

                    if (viewModel.footerState !is FooterState.Success || viewModel.isEnd) {
                        item(
                            key = "grid_footer",
                            span = { GridItemSpan(3) },
                        ) {
                            LoadingCard(
                                state = viewModel.footerState,
                                onClick = if (viewModel.footerState is FooterState.Error) {
                                    viewModel::loadMore
                                } else {
                                    null
                                },
                                isFeed = false,
                            )
                        }
                    }
                }
            }
        }
    }

    LaunchedEffect(viewModel.toastText) {
        viewModel.toastText?.let {
            viewModel.resetToastText()
            context.makeToast(it)
        }
    }
}

private fun isGridCardEntity(item: HomeFeedResponse.Data, mode: GridVisualMode): Boolean {
    return when (mode) {
        GridVisualMode.TOPIC -> item.entityType in listOf("topic", "product", "apk")
        GridVisualMode.PRODUCT -> item.entityType in listOf("product", "topic", "apk")
    }
}

@Composable
private fun TopicGridTile(
    data: HomeFeedResponse.Data,
    onClick: () -> Unit,
) {
    val ios = LocalIosColors.current
    val tileShape = RoundedCornerShape(IosRadii.Media)
    val iconShape = RoundedCornerShape(IosRadii.Media)
    val statText = when {
        !data.hotNumTxt.isNullOrBlank() -> "${data.hotNumTxt}热度"
        !data.commentnumTxt.isNullOrBlank() -> "${data.commentnumTxt}讨论"
        !data.feedCommentNumTxt.isNullOrBlank() -> "${data.feedCommentNumTxt}讨论"
        !data.followNum.isNullOrBlank() -> "${data.followNum}关注"
        else -> ""
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(tileShape)
            .background(ios.surfaceCard, tileShape)
            .border(0.5.dp, ios.cardBorder, tileShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CoilLoader(
            url = data.logo,
            modifier = Modifier
                .size(52.dp)
                .clip(iconShape)
                .background(ios.artworkPlaceholder, iconShape)
                .border(0.5.dp, ios.artworkBorder, iconShape),
        )
        Spacer(modifier = Modifier.height(7.dp))
        Text(
            text = data.title.orEmpty(),
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 12.5.sp,
                lineHeight = 16.sp,
                fontWeight = FontWeight.Medium,
            ),
            color = ios.labelPrimary,
            maxLines = 1,
            textAlign = TextAlign.Center,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = statText.ifEmpty { " " },
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.5.sp,
                lineHeight = 13.sp,
                fontFeatureSettings = "tnum",
            ),
            color = ios.labelSecondary,
            maxLines = 1,
            textAlign = TextAlign.Center,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ProductGridTile(
    data: HomeFeedResponse.Data,
    rank: Int?,
    onClick: () -> Unit,
) {
    val ios = LocalIosColors.current
    val cardShape = RoundedCornerShape(IosRadii.Card)
    val thumbShape = RoundedCornerShape(IosRadii.Media)
    val badgeShape = RoundedCornerShape(bottomEnd = IosRadii.Thumb)
    val statText = when {
        !data.hotNumTxt.isNullOrBlank() -> "${data.hotNumTxt}热度"
        !data.feedCommentNumTxt.isNullOrBlank() -> "${data.feedCommentNumTxt}讨论"
        !data.commentnumTxt.isNullOrBlank() -> "${data.commentnumTxt}讨论"
        else -> ""
    }

    val rankColor = when (rank) {
        1 -> ios.accentRed
        2 -> ios.accentOrange
        3 -> ios.accentOrange.copy(alpha = 0.82f)
        4 -> MaterialTheme.colorScheme.primary
        else -> null
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(ios.surfaceCard, cardShape)
            .border(0.5.dp, ios.cardBorder, cardShape)
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            CoilLoader(
                url = data.logo,
                modifier = Modifier
                    .size(64.dp)
                    .clip(thumbShape)
                    .background(
                        if (ios.isDark) ios.surfaceElevated else ios.surfaceCard,
                        thumbShape,
                    )
                    .border(0.5.dp, ios.artworkBorder, thumbShape),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = data.title.orEmpty(),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 13.sp,
                    lineHeight = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = ios.labelPrimary,
                maxLines = 1,
                textAlign = TextAlign.Center,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = statText.ifEmpty { " " },
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    fontFeatureSettings = "tnum",
                ),
                color = ios.labelSecondary,
                maxLines = 1,
                textAlign = TextAlign.Center,
                overflow = TextOverflow.Ellipsis,
            )
        }

        if (rank != null && rankColor != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .clip(badgeShape)
                    .background(rankColor)
                    .padding(horizontal = 7.dp, vertical = 2.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "$rank",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = ios.mediaOverlayContent,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun FullSpanFallbackCard(
    item: HomeFeedResponse.Data,
    onViewUser: (String) -> Unit,
    onViewFeed: (String, Boolean) -> Unit,
    onOpenLink: (String, String?) -> Unit,
    onCopyText: (String?) -> Unit,
    onBlockUser: (String) -> Unit,
) {
    when {
        item.entityTemplate in listOf("imageCarouselCard_1", "imageCarouselCard_2", "imageSquareScrollCard") -> {
            CarouselCard(
                entities = item.entities,
                onOpenLink = onOpenLink,
            )
        }

        item.entityTemplate == "iconMiniScrollCard" -> {
            IconMiniScrollCard(
                data = item,
                onOpenLink = onOpenLink,
            )
        }

        item.entityTemplate == "iconMiniGridCard" -> {
            IconMiniGridCard(
                data = item,
                onOpenLink = onOpenLink,
            )
        }

        item.entityTemplate == "titleCard" -> {
            TitleCard(
                url = item.url.orEmpty(),
                title = item.title.orEmpty(),
                onOpenLink = onOpenLink,
            )
        }

        item.entityType == "feed" -> {
            FeedCard(
                isFeedContent = false,
                data = item,
                onViewUser = onViewUser,
                onViewFeed = onViewFeed,
                onOpenLink = onOpenLink,
                onCopyText = onCopyText,
                onBlockUser = onBlockUser,
            )
        }

        item.entityType in listOf("user", "contacts", "recentHistory") -> {
            AppCard(
                data = item,
                onOpenLink = onOpenLink,
                appCardType = when (item.entityType) {
                    "user" -> AppCardType.USER
                    "contacts" -> AppCardType.CONTACTS
                    else -> AppCardType.RECENT
                },
                onViewUser = onViewUser,
            )
        }
    }
}
