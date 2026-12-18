package com.example.c001apk.compose.ui.app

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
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
import com.example.c001apk.compose.ui.component.cards.AppInfoCard
import com.example.c001apk.compose.ui.component.cards.LoadingCard
import com.example.c001apk.compose.ui.feed.reply.ReplyActivity
import com.example.c001apk.compose.ui.theme.IosHairlineDivider
import com.example.c001apk.compose.ui.theme.IosSpacing
import com.example.c001apk.compose.ui.theme.LocalIosColors
import com.example.c001apk.compose.util.ReportType
import com.example.c001apk.compose.util.downloadApk
import com.example.c001apk.compose.util.makeToast
import com.google.accompanist.drawablepainter.rememberDrawablePainter
import kotlinx.coroutines.launch
import me.onebone.toolbar.CollapsingToolbarScaffold
import me.onebone.toolbar.ExperimentalToolbarApi
import me.onebone.toolbar.ScrollStrategy
import me.onebone.toolbar.rememberCollapsingToolbarScaffoldState

/**
 * Created by bggRGjQaUbCoE on 2024/6/10
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalToolbarApi::class)
@Composable
fun AppScreen(
    onBackClick: () -> Unit,
    packageName: String,
    onViewUser: (String) -> Unit,
    onViewFeed: (String, Boolean) -> Unit,
    onOpenLink: (String, String?) -> Unit,
    onCopyText: (String?) -> Unit,
    onSearch: (String, String, String) -> Unit,
    onReport: (String, ReportType) -> Unit,
) {
    val ios = LocalIosColors.current
    val isLogin = LocalUserPreferences.current.isLogin
    val viewModel =
        hiltViewModel<AppViewModel, AppViewModel.ViewModelFactory>(key = packageName) { factory ->
            factory.create(packageName)
        }

    val context = LocalContext.current

    val tabList = remember { listOf("最近回复", "最新发布", "热度排序") }
    var dropdownMenuExpanded by remember { mutableStateOf(false) }

    val pagerState = rememberPagerState(
        initialPage = 0,
        pageCount = { tabList.size },
    )
    val scope = rememberCoroutineScope()
    var refreshState by remember { mutableStateOf(false) }

    val state = rememberCollapsingToolbarScaffoldState()
    val isToolbarCollapsed by remember {
        androidx.compose.runtime.derivedStateOf { state.toolbarState.progress < 0.25f }
    }

    val windowInsets = WindowInsets.systemBars
    var isScrollingUp by remember { mutableStateOf(false) }

    CollapsingToolbarScaffold(
        state = state,
        scrollStrategy = ScrollStrategy.ExitUntilCollapsed,
        modifier = Modifier
            .fillMaxSize()
            .background(ios.bgGrouped),
        toolbar = {
            TopAppBar(
                windowInsets = WindowInsets.systemBars
                    .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top),
                navigationIcon = {
                    BackButton { onBackClick() }
                },
                title = {
                    Text(
                        modifier = Modifier
                            .graphicsLayer {
                                alpha = if (state.toolbarState.progress == 0f) 1f else 0f
                            },
                        text = viewModel.title,
                        style = MaterialTheme.typography.titleLarge,
                        color = ios.labelPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                actions = {
                    if (viewModel.appState is LoadingState.Success) {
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
                                            viewModel.onGetFollowApk()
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
                                    onSearch(viewModel.title, "apk", viewModel.id)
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
                                                viewModel.onGetFollowApk()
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
                                            viewModel.blockApp()
                                        },
                                    )
                                }
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = if (isToolbarCollapsed) ios.glassTintBar else Color.Transparent,
                    scrolledContainerColor = ios.glassTintBar,
                ),
            )
            if (viewModel.appState !is LoadingState.Error) {
                AppInfoCard(
                    modifier = Modifier
                        .padding(top = 58.dp)
                        .windowInsetsPadding(windowInsets.only(WindowInsetsSides.Start + WindowInsetsSides.Top))
                        .parallax(0.5f)
                        .graphicsLayer {
                            alpha = state.toolbarState.progress
                        },
                    data = (viewModel.appState as? LoadingState.Success)?.response,
                    onDownloadApk = viewModel::onGetDownloadLink,
                )
            }
        },
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            when (viewModel.appState) {
                LoadingState.Loading, LoadingState.Empty, is LoadingState.Error -> {
                    Box(modifier = Modifier.fillMaxSize()) {
                        LoadingCard(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(horizontal = 10.dp),
                            state = viewModel.appState,
                            onClick = if (viewModel.appState is LoadingState.Loading) null
                            else viewModel::refresh,
                        )
                    }
                }

                is LoadingState.Success -> {
                    if (viewModel.commentStatus == 1) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(ios.glassTintBar),
                        ) {
                            LazyRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .windowInsetsPadding(windowInsets.only(WindowInsetsSides.Start))
                                    .padding(vertical = 10.dp),
                                contentPadding = PaddingValues(horizontal = IosSpacing.ScreenHorizontal),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                itemsIndexed(tabList) { index, tab ->
                                    val selected = pagerState.currentPage == index
                                    val pillBg by animateColorAsState(
                                        targetValue = if (selected) MaterialTheme.colorScheme.primary else ios.surfaceCard,
                                        animationSpec = tween(180),
                                        label = "appTabBg",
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
                                            text = tab,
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
                            AppContentScreen(
                                isActive = pagerState.currentPage == index,
                                refreshState = refreshState,
                                resetRefreshState = {
                                    refreshState = false
                                },
                                id = viewModel.id,
                                appCommentSort = when (index) {
                                    0 -> EMPTY_STRING
                                    1 -> "&sort=dateline_desc"
                                    2 -> "&sort=popular"
                                    else -> EMPTY_STRING
                                },
                                appCommentTitle = when (index) {
                                    0 -> "最近回复"
                                    1 -> "最新发布"
                                    2 -> "热度排序"
                                    else -> "最近回复"
                                },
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
                    } else {
                        IosHairlineDivider()
                        Box(modifier = Modifier.fillMaxSize()) {
                            Text(
                                modifier = Modifier
                                    .padding(16.dp)
                                    .align(Alignment.Center),
                                text = viewModel.commentStatusText,
                                color = ios.labelSecondary,
                            )
                        }
                    }
                }
            }
        }

        if (isLogin) {
            AnimatedVisibility(
                visible = isScrollingUp,
                enter = slideInVertically { it * 2 },
                exit = slideOutVertically { it * 2 },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(20.dp),
            ) {
                FloatingActionButton(
                    shape = CircleShape,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    onClick = {
                        val intent = Intent(context, ReplyActivity::class.java)
                        intent.putExtra("type", "createFeed")
                        intent.putExtra("targetType", "apk")
                        intent.putExtra(
                            "targetId",
                            "${1000000000 + (viewModel.id.toIntOrNull() ?: 4599)}",
                        )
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
    }

    LaunchedEffect(viewModel.downloadApk) {
        if (viewModel.downloadApk) {
            val url = viewModel.downloadUrl
            val fileName = "${viewModel.title}-${viewModel.versionName}-${viewModel.versionCode}.apk"
            viewModel.reset()
            context.downloadApk(url, fileName)
        }
    }

    LaunchedEffect(viewModel.toastText) {
        viewModel.toastText?.let {
            viewModel.resetToastText()
            context.makeToast(it)
        }
    }
}
