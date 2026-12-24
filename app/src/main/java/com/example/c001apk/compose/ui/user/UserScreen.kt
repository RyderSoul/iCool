package com.example.c001apk.compose.ui.user

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.c001apk.compose.logic.providable.LocalUserPreferences
import com.example.c001apk.compose.logic.state.LoadingState
import com.example.c001apk.compose.ui.component.FooterCard
import com.example.c001apk.compose.ui.component.ItemCard
import com.example.c001apk.compose.ui.component.cards.LoadingCard
import com.example.c001apk.compose.ui.component.cards.UserInfoCard
import com.example.c001apk.compose.ui.theme.IosDimens
import com.example.c001apk.compose.ui.theme.IosGlassIconButton
import com.example.c001apk.compose.ui.theme.IosHairlineDivider
import com.example.c001apk.compose.ui.theme.IosSpacing
import com.example.c001apk.compose.ui.theme.LocalBottomBarHeight
import com.example.c001apk.compose.ui.theme.LocalIosColors
import com.example.c001apk.compose.util.DateUtils.timeStamp2Date
import com.example.c001apk.compose.util.ReportType
import com.example.c001apk.compose.util.ShareType
import com.example.c001apk.compose.util.composeClick
import com.example.c001apk.compose.util.copyText
import com.example.c001apk.compose.util.getShareText
import com.example.c001apk.compose.util.makeToast
import com.example.c001apk.compose.util.shareText

/**
 * Created by bggRGjQaUbCoE on 2024/6/4
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserScreen(
    uid: String,
    onBackClick: () -> Unit,
    onViewUser: (String) -> Unit,
    onViewFeed: (String, Boolean) -> Unit,
    onOpenLink: (String, String?) -> Unit,
    onCopyText: (String?) -> Unit,
    onSearch: (String, String, String) -> Unit,
    onViewFFFList: (String, String) -> Unit,
    onReport: (String, ReportType) -> Unit,
    onPMUser: (String, String) -> Unit,
) {

    val ios = LocalIosColors.current
    val bottomBarHeight = LocalBottomBarHeight.current
    val isLogin = LocalUserPreferences.current.isLogin
    val layoutDirection = LocalLayoutDirection.current
    val context = LocalContext.current
    val state = rememberPullToRefreshState()
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
    val viewModel =
        hiltViewModel<UserViewModel, UserViewModel.ViewModelFactory>(key = uid) { factory ->
            factory.create(uid)
        }
    var showUserInfoDialog by remember { mutableStateOf(false) }
    var dropdownMenuExpanded by remember { mutableStateOf(false) }
    val lazyListState = rememberLazyListState()
    val firstVisibleItemIndex by remember { derivedStateOf { lazyListState.firstVisibleItemIndex } }
    val isScrolled by remember { derivedStateOf { firstVisibleItemIndex > 0 } }
    val topBarColor by animateColorAsState(
        targetValue = if (isScrolled) ios.glassTintBar else Color.Transparent,
        label = "user_topbar_color",
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = ios.bgGrouped,
        topBar = {
            Column {
                TopAppBar(
                    expandedHeight = IosDimens.NavBarHeight,
                    windowInsets = WindowInsets.systemBars
                        .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top),
                    navigationIcon = {
                        Box(modifier = Modifier.padding(start = IosSpacing.CardListHorizontal)) {
                            IosGlassIconButton(
                                onClick = composeClick { onBackClick() },
                                size = 34.dp,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ArrowBackIosNew,
                                    contentDescription = "返回",
                                    tint = ios.labelPrimary,
                                    modifier = Modifier.size(17.dp),
                                )
                            }
                        }
                    },
                    title = {
                        AnimatedVisibility(
                            visible = isScrolled,
                            enter = fadeIn(),
                            exit = fadeOut(),
                        ) {
                            Text(
                                text = (viewModel.userState as? LoadingState.Success)?.response?.username
                                    ?: uid,
                                style = MaterialTheme.typography.titleMedium,
                                color = ios.labelPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    },
                    actions = {
                        if (viewModel.userState is LoadingState.Success) {
                            Row(
                                modifier = Modifier
                                    .wrapContentSize(Alignment.TopEnd)
                                    .padding(end = IosSpacing.CardListHorizontal),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                IosGlassIconButton(
                                    onClick = {
                                        onSearch(viewModel.username, "user", viewModel.uid)
                                    },
                                    size = 34.dp,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Search,
                                        contentDescription = "搜索",
                                        tint = ios.labelPrimary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                                Box {
                                    IosGlassIconButton(
                                        onClick = { dropdownMenuExpanded = true },
                                        size = 34.dp,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.MoreHoriz,
                                            contentDescription = "更多",
                                            tint = ios.labelPrimary,
                                            modifier = Modifier.size(19.dp),
                                        )
                                    }
                                    DropdownMenu(
                                        expanded = dropdownMenuExpanded,
                                        onDismissRequest = { dropdownMenuExpanded = false },
                                        containerColor = ios.surfaceCard,
                                        shape = RoundedCornerShape(16.dp),
                                        border = BorderStroke(0.5.dp, ios.cardBorder),
                                    ) {
                                        listOf("复制主页链接", "分享主页", "详细资料")
                                            .forEachIndexed { index, menu ->
                                                DropdownMenuItem(
                                                    text = { Text(menu, color = ios.labelPrimary) },
                                                    onClick = {
                                                        dropdownMenuExpanded = false
                                                        when (index) {
                                                            0 -> context.copyText(
                                                                getShareText(ShareType.USER, uid)
                                                            )

                                                            1 -> context.shareText(
                                                                getShareText(ShareType.USER, uid)
                                                            )

                                                            2 -> showUserInfoDialog = true
                                                        }
                                                    }
                                                )
                                            }
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = if (viewModel.isBlocked) "取消屏蔽" else "屏蔽用户",
                                                    color = ios.labelPrimary,
                                                )
                                            },
                                            onClick = {
                                                dropdownMenuExpanded = false
                                                viewModel.onBlockUser(viewModel.uid)
                                            }
                                        )
                                        if (isLogin) {
                                            DropdownMenuItem(
                                                text = { Text("举报", color = ios.accentRed) },
                                                onClick = {
                                                    dropdownMenuExpanded = false
                                                    onReport(uid, ReportType.USER)
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = topBarColor,
                        scrolledContainerColor = topBarColor,
                    ),
                    scrollBehavior = scrollBehavior
                )
                AnimatedVisibility(
                    visible = isScrolled,
                    enter = fadeIn(),
                    exit = fadeOut(),
                ) {
                    IosHairlineDivider()
                }
            }
        }
    ) { paddingValues ->

        PullToRefreshBox(
            modifier = Modifier.padding(
                start = paddingValues.calculateLeftPadding(layoutDirection),
                end = paddingValues.calculateRightPadding(layoutDirection),
            ),
            state = state,
            isRefreshing = viewModel.isRefreshing,
            onRefresh = {
                viewModel.isPull = true
                viewModel.refresh()
            },
            indicator = {
                PullToRefreshDefaults.Indicator(
                    modifier = Modifier.align(Alignment.TopCenter),
                    isRefreshing = viewModel.isRefreshing,
                    state = state,
                    containerColor = ios.surfaceElevated,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .nestedScroll(scrollBehavior.nestedScrollConnection),
                contentPadding = PaddingValues(
                    bottom = 12.dp + paddingValues.calculateBottomPadding() + bottomBarHeight
                ),
                verticalArrangement = Arrangement.spacedBy(IosSpacing.CardGap),
                state = lazyListState
            ) {

                when (viewModel.userState) {
                    LoadingState.Loading, LoadingState.Empty, is LoadingState.Error -> {
                        item(key = "userState") {
                            Box(modifier = Modifier.fillParentMaxSize()) {
                                LoadingCard(
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .padding(horizontal = IosSpacing.ScreenHorizontal),
                                    state = viewModel.userState,
                                    onClick = if (viewModel.userState is LoadingState.Loading) null
                                    else viewModel::refresh
                                )
                            }
                        }
                    }

                    is LoadingState.Success -> {
                        item(key = "userInfo") {
                            UserInfoCard(
                                data = (viewModel.userState as LoadingState.Success).response,
                                onFollow = viewModel::onFollowUser,
                                onPMUser = onPMUser,
                                onViewFFFList = onViewFFFList,
                            )
                        }
                    }
                }

                if (viewModel.userState is LoadingState.Success) {

                    ItemCard(
                        loadingState = viewModel.loadingState,
                        loadMore = viewModel::loadMore,
                        isEnd = viewModel.isEnd,
                        onViewUser = { uid ->
                            if (uid != viewModel.uid) {
                                onViewUser(uid)
                            }
                        },
                        onViewFeed = onViewFeed,
                        onOpenLink = onOpenLink,
                        onCopyText = onCopyText,
                        onReport = onReport,
                        onLike = viewModel::onLike,
                        onDelete = { id, deleteType, _ ->
                            viewModel.onDelete(id, deleteType)
                        },
                        onBlockUser = { uid, _ ->
                            viewModel.onBlockUser(uid)
                        },
                    )

                    FooterCard(
                        modifier = Modifier.padding(horizontal = IosSpacing.CardListHorizontal),
                        footerState = viewModel.footerState,
                        loadMore = viewModel::loadMore,
                    )
                }

            }
        }

    }

    if (showUserInfoDialog && viewModel.userState is LoadingState.Success) {
        val data = (viewModel.userState as LoadingState.Success).response
        val regDays = ((System.currentTimeMillis() / 1000 - (data.regdate ?: 0)) / 24 / 3600)
        val infoRows = listOf(
            "UID" to (data.uid ?: "—"),
            "等级" to "Lv.${data.level ?: "0"}",
            "性别" to if (data.gender == 0) "女" else if (data.gender == 1) "男" else "未知",
            "注册时长" to "$regDays 天",
            "注册时间" to timeStamp2Date(data.regdate ?: 0),
        )
        AlertDialog(
            onDismissRequest = { showUserInfoDialog = false },
            shape = RoundedCornerShape(24.dp),
            containerColor = ios.surfaceCard,
            confirmButton = {
                TextButton(
                    onClick = { showUserInfoDialog = false }
                ) {
                    Text(
                        text = "确定",
                        color = ios.accentBlue,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            },
            title = {
                Text(
                    modifier = Modifier.fillMaxWidth(),
                    text = data.username.orEmpty(),
                    style = MaterialTheme.typography.titleLarge,
                    color = ios.labelPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    infoRows.forEachIndexed { index, (label, value) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodySmall,
                                color = ios.labelSecondary,
                            )
                            Text(
                                text = value,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFeatureSettings = "tnum",
                                    fontWeight = FontWeight.Medium,
                                ),
                                color = ios.labelPrimary,
                            )
                        }
                        if (index < infoRows.lastIndex) {
                            IosHairlineDivider()
                        }
                    }
                }
            },
        )
    }

    LaunchedEffect(viewModel.toastText) {
        viewModel.toastText?.let {
            viewModel.resetToastText()
            context.makeToast(it)
        }
    }

}
