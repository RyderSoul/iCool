package com.example.c001apk.compose.ui.topic

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityOptionsCompat
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.c001apk.compose.R
import com.example.c001apk.compose.constant.Constants.EMPTY_STRING
import com.example.c001apk.compose.logic.providable.LocalUserPreferences
import com.example.c001apk.compose.logic.state.LoadingState
import com.example.c001apk.compose.ui.component.BackButton
import com.example.c001apk.compose.ui.component.cards.LoadingCard
import com.example.c001apk.compose.ui.feed.reply.ReplyActivity
import com.example.c001apk.compose.ui.theme.IosHairlineDivider
import com.example.c001apk.compose.ui.theme.IosSpacing
import com.example.c001apk.compose.ui.theme.LocalIosColors
import com.example.c001apk.compose.util.ReportType
import com.example.c001apk.compose.util.makeToast
import com.google.accompanist.drawablepainter.rememberDrawablePainter
import kotlinx.coroutines.launch

/**
 * Created by bggRGjQaUbCoE on 2024/6/9
 */

enum class ProductSortType {
    REPLY, HOT, DATELINE
}

private fun ProductSortType.displayLabel(): String = when (this) {
    ProductSortType.REPLY -> "最新回复"
    ProductSortType.HOT -> "热门"
    ProductSortType.DATELINE -> "最新发布"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopicScreen(
    onBackClick: () -> Unit,
    tag: String?,
    id: String?,
    onViewUser: (String) -> Unit,
    onViewFeed: (String, Boolean) -> Unit,
    onOpenLink: (String, String?) -> Unit,
    onCopyText: (String?) -> Unit,
    onSearch: (String, String, String) -> Unit,
    onReport: (String, ReportType) -> Unit,
) {
    val ios = LocalIosColors.current
    val prefs = LocalUserPreferences.current
    val isLogin = prefs.isLogin
    val viewModel =
        hiltViewModel<TopicViewModel, TopicViewModel.ViewModelFactory>(key = id) { factory ->
            factory.create(
                url = when {
                    !tag.isNullOrEmpty() -> "/v6/topic/newTagDetail"
                    !id.isNullOrEmpty() -> "/v6/product/detail"
                    else -> throw IllegalArgumentException("empty param")
                },
                tag = tag, id = id,
            )
        }

    val context = LocalContext.current
    val layoutDirection = LocalLayoutDirection.current
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    var dropdownMenuExpanded by remember { mutableStateOf(false) }
    var sortMenuExpanded by remember { mutableStateOf(false) }
    var pagerState: PagerState = rememberPagerState(pageCount = { 0 })
    val scope = rememberCoroutineScope()
    var refreshState by remember { mutableStateOf(false) }
    var sortType by rememberSaveable { mutableStateOf(ProductSortType.REPLY) }
    var isScrollingUp by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = ios.bgGrouped,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ios.glassTintBar),
            ) {
                TopAppBar(
                    windowInsets = WindowInsets.systemBars
                        .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top),
                    navigationIcon = {
                        BackButton { onBackClick() }
                    },
                    title = {
                        Text(
                            text = (viewModel.topicState as? LoadingState.Success)?.response?.title
                                ?: EMPTY_STRING,
                            style = MaterialTheme.typography.titleLarge,
                            color = ios.labelPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    actions = {
                        if (viewModel.topicState is LoadingState.Success) {
                            Row(
                                modifier = Modifier.wrapContentSize(Alignment.TopEnd),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                if (isLogin) {
                                    Box(
                                        modifier = Modifier
                                            .padding(end = 2.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (viewModel.isFollowed) ios.surfaceSecondaryFill
                                                else MaterialTheme.colorScheme.primary
                                            )
                                            .clickable {
                                                if (viewModel.entityType == "topic") {
                                                    viewModel.onGetFollow()
                                                } else {
                                                    viewModel.onPostFollow()
                                                }
                                            }
                                            .padding(horizontal = 12.dp, vertical = 6.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = if (viewModel.isFollowed) "已关注" else "+ 关注",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = FontWeight.SemiBold,
                                            ),
                                            color = if (viewModel.isFollowed) ios.labelSecondary
                                            else MaterialTheme.colorScheme.onPrimary,
                                            maxLines = 1,
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = {
                                        onSearch(
                                            viewModel.title,
                                            if (viewModel.entityType == "topic") "tag" else "product_phone",
                                            if (viewModel.entityType == "topic") viewModel.title else viewModel.id.orEmpty(),
                                        )
                                    },
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Search,
                                        contentDescription = "搜索",
                                        tint = ios.labelPrimary,
                                    )
                                }
                                Box {
                                    IconButton(onClick = { dropdownMenuExpanded = true }) {
                                        Icon(
                                            imageVector = Icons.Rounded.MoreHoriz,
                                            contentDescription = "更多",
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
                                        if (viewModel.entityType == "product"
                                            && viewModel.tabList?.getOrNull(pagerState.currentPage)?.title == "讨论"
                                        ) {
                                            DropdownMenuItem(
                                                text = { Text("排序", color = ios.labelPrimary) },
                                                onClick = {
                                                    dropdownMenuExpanded = false
                                                    sortMenuExpanded = true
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
                                        if (isLogin) {
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        text = if (viewModel.isFollowed) "取消关注" else "关注",
                                                        color = ios.labelPrimary,
                                                    )
                                                },
                                                onClick = {
                                                    dropdownMenuExpanded = false
                                                    if (viewModel.entityType == "topic")
                                                        viewModel.onGetFollow()
                                                    else
                                                        viewModel.onPostFollow()
                                                },
                                            )
                                        }
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = if (viewModel.isBlocked) "取消屏蔽" else "屏蔽",
                                                    color = if (viewModel.isBlocked) ios.labelPrimary else ios.accentRed,
                                                )
                                            },
                                            onClick = {
                                                dropdownMenuExpanded = false
                                                viewModel.blockTopic()
                                            },
                                        )
                                    }
                                    DropdownMenu(
                                        expanded = sortMenuExpanded,
                                        onDismissRequest = { sortMenuExpanded = false },
                                        shape = RoundedCornerShape(16.dp),
                                        containerColor = ios.surfaceCard,
                                        border = BorderStroke(0.5.dp, ios.cardBorder),
                                    ) {
                                        ProductSortType.entries.forEach { sort ->
                                            val isSelected = sort == sortType
                                            DropdownMenuItem(
                                                modifier = Modifier.background(
                                                    if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
                                                    else Color.Transparent
                                                ),
                                                text = {
                                                    Text(
                                                        text = sort.displayLabel(),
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
                                                    sortMenuExpanded = false
                                                    sortType = sort
                                                },
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        scrolledContainerColor = Color.Transparent,
                    ),
                    scrollBehavior = scrollBehavior,
                )
                if (viewModel.topicState !is LoadingState.Success) {
                    IosHairlineDivider()
                }
            }
        },
        floatingActionButton = {
            if (isLogin) {
                AnimatedVisibility(
                    visible = isScrollingUp,
                    enter = slideInVertically { it * 2 },
                    exit = slideOutVertically { it * 2 },
                ) {
                    FloatingActionButton(
                        shape = CircleShape,
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        onClick = {
                            val intent = Intent(context, ReplyActivity::class.java)
                            intent.putExtra("type", "createFeed")
                            intent.putExtra(
                                "targetType",
                                if (viewModel.entityType == "topic") "tag" else "product_phone",
                            )
                            intent.putExtra("targetId", viewModel.id)
                            if (viewModel.entityType == "topic")
                                intent.putExtra("title", viewModel.title)
                            val animationBundle = ActivityOptionsCompat.makeCustomAnimation(
                                context,
                                R.anim.anim_bottom_sheet_slide_up,
                                R.anim.anim_bottom_sheet_slide_down,
                            ).toBundle()
                            ContextCompat.startActivity(context, intent, animationBundle)
                        },
                    ) {
                        Icon(
                            painter = rememberDrawablePainter(
                                ResourcesCompat.getDrawable(
                                    context.resources,
                                    R.drawable.outline_note_alt_24,
                                    context.theme,
                                )
                            ),
                            contentDescription = "发帖",
                        )
                    }
                }
            }
        },
    ) { paddingValues ->
        Column(modifier = Modifier.padding(top = paddingValues.calculateTopPadding())) {
            when (viewModel.topicState) {
                LoadingState.Loading, LoadingState.Empty, is LoadingState.Error -> {
                    Box(modifier = Modifier.fillMaxSize()) {
                        LoadingCard(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(horizontal = 10.dp),
                            state = viewModel.topicState,
                            onClick = if (viewModel.topicState is LoadingState.Loading) null
                            else viewModel::refresh,
                        )
                    }
                }

                is LoadingState.Success -> {
                    viewModel.tabList?.let { tabList ->
                        val initialPage =
                            with(tabList.map { it.pageName }.indexOf(viewModel.selectedTab)) {
                                if (this == -1) 0 else this
                            }

                        pagerState = rememberPagerState(
                            initialPage = if (initialPage == -1) 0 else initialPage,
                            pageCount = { tabList.size },
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(ios.glassTintBar),
                        ) {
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
                                    val pillBg by animateColorAsState(
                                        targetValue = if (selected) MaterialTheme.colorScheme.primary else ios.surfaceCard,
                                        animationSpec = tween(180),
                                        label = "topicTabBg",
                                    )
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(
                                                color = pillBg,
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
                                            text = tab.title.orEmpty(),
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                            ),
                                            color = if (selected) MaterialTheme.colorScheme.onPrimary else ios.labelSecondary,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                            IosHairlineDivider()
                        }

                        HorizontalPager(
                            state = pagerState,
                        ) { index ->
                            TopicContentScreen(
                                isActive = pagerState.currentPage == index,
                                refreshState = refreshState,
                                resetRefreshState = {
                                    refreshState = false
                                },
                                paddingValues = PaddingValues(
                                    start = paddingValues.calculateLeftPadding(layoutDirection),
                                    bottom = paddingValues.calculateBottomPadding(),
                                ),
                                entityType = viewModel.entityType,
                                id = viewModel.id,
                                url = tabList[index].url.orEmpty(),
                                title = tabList[index].title.orEmpty(),
                                sortType = sortType,
                                onViewUser = onViewUser,
                                onViewFeed = onViewFeed,
                                onOpenLink = onOpenLink,
                                onCopyText = onCopyText,
                                onReport = onReport,
                                isScrollingUp = {
                                    isScrollingUp = it
                                },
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
