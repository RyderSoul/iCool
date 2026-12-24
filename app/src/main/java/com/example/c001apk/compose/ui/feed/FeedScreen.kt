package com.example.c001apk.compose.ui.feed

import android.app.Activity.RESULT_OK
import android.content.Intent
import android.os.Build.VERSION.SDK_INT
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring.StiffnessLow
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Message
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityOptionsCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.c001apk.compose.R
import com.example.c001apk.compose.constant.Constants.EMPTY_STRING
import com.example.c001apk.compose.logic.model.HomeFeedResponse
import com.example.c001apk.compose.logic.providable.LocalUserPreferences
import com.example.c001apk.compose.logic.state.LoadingState
import com.example.c001apk.compose.ui.base.LikeType
import com.example.c001apk.compose.ui.component.ArticleItem
import com.example.c001apk.compose.ui.component.BackButton
import com.example.c001apk.compose.ui.component.CaptchaVerificationDialog
import com.example.c001apk.compose.ui.component.FooterCard
import com.example.c001apk.compose.ui.component.ItemCard
import com.example.c001apk.compose.ui.component.cards.FeedCard
import com.example.c001apk.compose.ui.component.cards.FeedHeader
import com.example.c001apk.compose.ui.component.cards.FeedReplyCard
import com.example.c001apk.compose.ui.component.cards.FeedReplySortCard
import com.example.c001apk.compose.ui.component.cards.LoadingCard
import com.example.c001apk.compose.ui.feed.reply.ReplyActivity
import com.example.c001apk.compose.ui.theme.GlassEffectMode
import com.example.c001apk.compose.ui.theme.IosDimens
import com.example.c001apk.compose.ui.theme.IosGlassSurface
import com.example.c001apk.compose.ui.theme.IosHairlineDivider
import com.example.c001apk.compose.ui.theme.IosRadii
import com.example.c001apk.compose.ui.theme.IosSpacing
import com.example.c001apk.compose.ui.theme.LocalGlassEffectMode
import com.example.c001apk.compose.ui.theme.LocalHazeState
import com.example.c001apk.compose.ui.theme.LocalIosColors
import com.example.c001apk.compose.ui.theme.iosHazeChild
import com.example.c001apk.compose.ui.theme.usesNativeBlur
import com.example.c001apk.compose.util.ReportType
import com.example.c001apk.compose.util.ShareType
import com.example.c001apk.compose.util.Utils.richToString
import com.example.c001apk.compose.util.copyText
import com.example.c001apk.compose.util.getAllLinkAndText
import com.example.c001apk.compose.util.getShareText
import com.example.c001apk.compose.util.makeToast
import com.example.c001apk.compose.util.noRippleClickable
import com.example.c001apk.compose.util.shareText
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.haze
import kotlinx.coroutines.launch

/**
 * Created by bggRGjQaUbCoE on 2024/6/4
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedScreen(
    modifier: Modifier = Modifier,
    isCompat: Boolean = true,
    onBackClick: () -> Unit,
    id: String,
    isViewReply: Boolean,
    onViewUser: (String) -> Unit,
    onViewFeed: (String, Boolean) -> Unit,
    onOpenLink: (String, String?) -> Unit,
    onOpenWebPage: (String) -> Unit = { url -> onOpenLink(url, null) },
    onCopyText: (String?) -> Unit,
    onReport: (String, ReportType) -> Unit,
    onLogin: () -> Unit = {},
) {

    val viewModel =
        hiltViewModel<FeedViewModel, FeedViewModel.ViewModelFactory>(key = if (isCompat) id else "KEY") { factory ->
            factory.create(id, isViewReply)
        }

    val ios = LocalIosColors.current
    val glassMode = LocalGlassEffectMode.current
    val prefs = LocalUserPreferences.current
    val isLogin = prefs.isLogin
    val context = LocalContext.current
    val layoutDirection = LocalLayoutDirection.current
    val state = rememberPullToRefreshState()
    val lazyListState = rememberLazyListState()
    var dropdownMenuExpanded by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val detailHazeState = remember { HazeState() }
    val bottomSheetState = rememberModalBottomSheetState(true)
    var openBottomSheet by remember { mutableStateOf(false) }
    var viewReply by remember { mutableStateOf(false) }
    var selected by rememberSaveable { mutableIntStateOf(0) }
    val shouldShowSortCard by remember {
        derivedStateOf { lazyListState.firstVisibleItemIndex > viewModel.itemSize - 1 }
    }
    val shouldShowTopCard by remember {
        derivedStateOf { lazyListState.firstVisibleItemIndex > 0 }
    }

    fun onShowTotalReply(id: String, uid: String, frid: String?) {
        openBottomSheet = true
        viewModel.openReplyThread(id, uid, frid)
    }

    fun setReplyType(index: Int) {
        selected = index
        viewModel.listType = when (index) {
            0 -> "lastupdate_desc"
            1 -> "dateline_desc"
            2 -> "popular"
            else -> EMPTY_STRING
        }
        viewModel.fromFeedAuthor = if (index == 3) 1 else 0
    }

    LaunchedEffect(id) {
        if (id != viewModel.id) {
            viewReply = false
            setReplyType(0)
            viewModel.refresh(id, isViewReply)
        }
    }

    val articleList = viewModel.articleList

    LaunchedEffect(viewModel.feedState, viewModel.isViewReply, viewModel.itemSize) {
        if (viewModel.feedState is LoadingState.Success && viewModel.isViewReply) {
            viewModel.isViewReply = false
            lazyListState.scrollToItem(viewModel.itemSize)
        }
    }

    val replyLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result: ActivityResult ->
            if (result.resultCode == RESULT_OK) {
                val data = if (SDK_INT >= 33)
                    result.data?.getParcelableExtra(
                        "response_data", HomeFeedResponse.Data::class.java
                    )
                else
                    result.data?.getParcelableExtra("response_data")
                data?.let {
                    viewModel.updateReply(it)
                    context.makeToast("回复成功")
                    if (viewModel.replyType == "feed" && shouldShowSortCard) {
                        scope.launch {
                            lazyListState.scrollToItem(viewModel.itemSize)
                        }
                    }
                }
            }
            if (!openBottomSheet) {
                viewModel.isSheet = false
            }
        }

    fun launchReply() {
        val intent = Intent(context, ReplyActivity::class.java)
        intent.putExtra("type", viewModel.replyType)
        intent.putExtra("rid", viewModel.replyId)
        intent.putExtra("username", viewModel.replyName)
        val options = ActivityOptionsCompat.makeCustomAnimation(
            context, R.anim.anim_bottom_sheet_slide_up, R.anim.anim_bottom_sheet_slide_down
        )
        replyLauncher.launch(intent, options)
    }

    val topBarHazeStyle = remember(ios.bgGrouped, ios.hazeTintBar, ios.glassTintBar, glassMode) {
        HazeStyle(
            backgroundColor = ios.bgGrouped,
            tint = HazeTint(ios.hazeTintBar),
            blurRadius = when (glassMode) {
                GlassEffectMode.LIGHTWEIGHT -> 15.dp
                GlassEffectMode.REALTIME -> 22.dp
                GlassEffectMode.OFF -> 0.dp
            },
            noiseFactor = if (glassMode == GlassEffectMode.REALTIME) 0.025f else 0f,
            fallbackTint = HazeTint(ios.glassTintBar),
        )
    }
    val bottomScrimBrush = remember(ios.bgGrouped, ios.isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color.Transparent,
                ios.bgGrouped.copy(alpha = if (ios.isDark) 0.78f else 0.86f),
            )
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = ios.bgGrouped,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (glassMode.usesNativeBlur) {
                            Modifier.iosHazeChild(
                                state = detailHazeState,
                                style = topBarHazeStyle,
                                glassMode = glassMode,
                            )
                        } else {
                            Modifier.background(ios.glassTintBar)
                        }
                    )
            ) {
                TopAppBar(
                    expandedHeight = IosDimens.NavBarHeight,
                    windowInsets = WindowInsets.systemBars
                        .only(
                            WindowInsetsSides.Top
                                    + if (isCompat) WindowInsetsSides.Horizontal else WindowInsetsSides.End
                        ),
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        scrolledContainerColor = Color.Transparent,
                    ),
                    navigationIcon = {
                        BackButton {
                            if (!isCompat) {
                                viewModel.resetState()
                            }
                            onBackClick()
                        }
                    },
                    title = {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                // Exactly the bar height: TopAppBarLayout centres the title slot, so an
                                // equal-height box keeps both the type name and collapsed author centred.
                                .height(IosDimens.NavBarHeight)
                                .noRippleClickable {
                                    scope.launch {
                                        lazyListState.scrollToItem(
                                            if (shouldShowSortCard || viewReply) {
                                                viewReply = false
                                                0
                                            } else {
                                                viewReply = true
                                                viewModel.itemSize
                                            }
                                        )
                                    }
                                },
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            androidx.compose.animation.AnimatedVisibility(
                                visible = !shouldShowTopCard,
                                enter = fadeIn(animationSpec = spring(stiffness = StiffnessLow)),
                                exit = fadeOut(animationSpec = spring(stiffness = StiffnessLow))
                            ) {
                                Text(
                                    text = viewModel.feedTypeName,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = ios.labelPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            if (viewModel.feedState is LoadingState.Success) {
                                androidx.compose.animation.AnimatedVisibility(
                                    visible = shouldShowTopCard,
                                    enter = fadeIn(animationSpec = spring(stiffness = StiffnessLow)),
                                    exit = fadeOut(animationSpec = spring(stiffness = StiffnessLow))
                                ) {
                                    FeedHeader(
                                        data = (viewModel.feedState as LoadingState.Success).response,
                                        onViewUser = onViewUser,
                                        isFeedContent = true,
                                        onReport = onReport,
                                        isFeedTop = true,
                                        onBlockUser = {},
                                    )
                                }
                            }
                        }
                    },
                    actions = {
                        if (viewModel.feedState is LoadingState.Success) {
                            Box(Modifier.wrapContentSize(Alignment.TopEnd)) {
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
                                    containerColor = ios.surfaceCard,
                                    shape = RoundedCornerShape(14.dp),
                                ) {
                                    listOf("复制链接", "分享动态")
                                        .forEachIndexed { index, menu ->
                                            DropdownMenuItem(
                                                text = { Text(menu) },
                                                onClick = {
                                                    dropdownMenuExpanded = false
                                                    when (index) {
                                                        0 -> context.copyText(
                                                            getShareText(ShareType.FEED, id)
                                                        )

                                                        1 -> context.shareText(
                                                            getShareText(ShareType.FEED, id)
                                                        )
                                                    }
                                                }
                                            )
                                        }
                                    DropdownMenuItem(
                                        text = { Text(if (viewModel.isFav) "取消收藏" else "收藏") },
                                        onClick = {
                                            dropdownMenuExpanded = false
                                            viewModel.onFav()
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text(if (viewModel.isBlocked) "取消屏蔽" else "屏蔽作者") },
                                        onClick = {
                                            dropdownMenuExpanded = false
                                            viewModel.blockUser()
                                        }
                                    )
                                    if (isLogin) {
                                        DropdownMenuItem(
                                            text = { Text("举报", color = ios.accentRed) },
                                            onClick = {
                                                dropdownMenuExpanded = false
                                                onReport(id, ReportType.FEED)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                )
                // Keep the 0.5 dp in layout (stable Scaffold top padding) but hide the seam while the
                // sticky comment header is merged under the nav bar.
                IosHairlineDivider(
                    modifier = Modifier.alpha(if (shouldShowSortCard) 0f else 1f)
                )
            }
        },
        bottomBar = {
            val successState = viewModel.feedState as? LoadingState.Success
            if (successState != null) {
                val response = successState.response
                val isLiked = response.userAction?.like == 1
                val likeNum = response.likenum.orEmpty()
                val replyNum = response.replynum.orEmpty()
                val likeColor by animateColorAsState(
                    targetValue = if (isLiked) MaterialTheme.colorScheme.primary else ios.labelPrimary,
                    label = "feed_bottom_like_color",
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(bottomScrimBrush)
                ) {
                    CompositionLocalProvider(
                        LocalHazeState provides if (glassMode.usesNativeBlur) detailHazeState else null
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .windowInsetsPadding(
                                    WindowInsets.navigationBars.only(
                                        WindowInsetsSides.Bottom
                                                + if (isCompat) WindowInsetsSides.Start else WindowInsetsSides.End
                                    )
                                )
                                .padding(
                                    horizontal = IosSpacing.L,
                                    vertical = IosDimens.ToolbarVerticalPadding,
                                ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(IosSpacing.M),
                        ) {
                            IosGlassSurface(
                                modifier = Modifier
                                    .weight(1f)
                                    .widthIn(min = 96.dp)
                                    .height(IosDimens.ToolbarHeight),
                                shape = CircleShape,
                                containerColor = ios.glassTintSurface,
                                shadowElevation = 12.dp,
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clickable {
                                            if (isLogin) {
                                                viewModel.replyId = viewModel.id
                                                viewModel.replyUid = viewModel.feedUid
                                                viewModel.replyName = viewModel.feedUsername
                                                viewModel.replyType = "feed"
                                                launchReply()
                                            } else {
                                                onLogin()
                                            }
                                        }
                                        .padding(horizontal = IosSpacing.L),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(IosSpacing.M),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = null,
                                        tint = ios.labelSecondary,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Text(
                                        text = if (isLogin) "写评论…" else "登录后评论",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Medium,
                                        ),
                                        color = ios.labelSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }

                            IosGlassSurface(
                                modifier = Modifier.height(IosDimens.ToolbarHeight),
                                shape = CircleShape,
                                containerColor = ios.glassTintSurface,
                                shadowElevation = 12.dp,
                            ) {
                                // fillMaxHeight: without it the Row wraps and sits ~5 dp high in the capsule.
                                Row(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .padding(horizontal = IosSpacing.Xs),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    FeedBottomPillAction(
                                        icon = if (isLiked) Icons.Rounded.ThumbUp else Icons.Outlined.ThumbUp,
                                        label = likeNum.ifBlank { "赞" },
                                        contentDescription = "点赞",
                                        tint = likeColor,
                                        onClick = {
                                            if (isLogin) {
                                                viewModel.onLike(
                                                    response.id.orEmpty(),
                                                    response.userAction?.like ?: 0,
                                                    LikeType.FEED
                                                )
                                            } else {
                                                onLogin()
                                            }
                                        },
                                    )
                                    FeedBottomPillAction(
                                        icon = Icons.AutoMirrored.Outlined.Message,
                                        label = replyNum.ifBlank { "评论" },
                                        contentDescription = "评论",
                                        tint = ios.labelPrimary,
                                        onClick = {
                                            scope.launch {
                                                lazyListState.animateScrollToItem(viewModel.itemSize)
                                            }
                                        },
                                    )
                                    FeedBottomPillAction(
                                        icon = if (viewModel.isFav) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                                        label = if (viewModel.isFav) "已藏" else "收藏",
                                        contentDescription = if (viewModel.isFav) "取消收藏" else "收藏",
                                        tint = if (viewModel.isFav) ios.accentOrange else ios.labelPrimary,
                                        onClick = { viewModel.onFav() },
                                    )
                                    FeedBottomPillAction(
                                        icon = Icons.Rounded.IosShare,
                                        label = "分享",
                                        contentDescription = "分享动态",
                                        tint = ios.labelPrimary,
                                        onClick = { context.shareText(getShareText(ShareType.FEED, id)) },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
    ) { paddingValues ->

        CompositionLocalProvider(LocalHazeState provides null) {
        PullToRefreshBox(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (glassMode.usesNativeBlur) Modifier.haze(state = detailHazeState)
                    else Modifier
                )
                .padding(
                    end = paddingValues.calculateRightPadding(layoutDirection),
                    start = if (isCompat) paddingValues.calculateLeftPadding(layoutDirection) else 0.dp
                ),
            state = state,
            isRefreshing = viewModel.isRefreshing,
            onRefresh = {
                viewModel.isPull = true
                viewModel.refresh()
            },
            indicator = {
                PullToRefreshDefaults.Indicator(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = paddingValues.calculateTopPadding()),
                    isRefreshing = viewModel.isRefreshing,
                    state = state,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    top = paddingValues.calculateTopPadding(),
                    bottom = paddingValues.calculateBottomPadding(),
                ),
                state = lazyListState
            ) {
                when (viewModel.feedState) {
                    LoadingState.Loading, LoadingState.Empty, is LoadingState.Error -> {
                        item(key = "feedState") {
                            val feedWebUrl = "https://www.coolapk.com/feed/${viewModel.id.substringBefore("&")}"
                            Box(modifier = Modifier.fillParentMaxSize()) {
                                LoadingCard(
                                    modifier = Modifier.align(Alignment.Center),
                                    state = viewModel.feedState,
                                    onClick = if (viewModel.feedState is LoadingState.Loading) null
                                    else viewModel::refresh,
                                    onVerifyCaptcha = { captchaType ->
                                        viewModel.openCaptchaVerification(
                                            captchaType = captchaType,
                                            retryTarget = FeedViewModel.CaptchaRetryTarget.FEED,
                                        )
                                    },
                                    onOpenWebFallback = { onOpenWebPage(feedWebUrl) },
                                    isFeed = true,
                                )
                            }
                        }
                    }

                    is LoadingState.Success -> {
                        val response = (viewModel.feedState as LoadingState.Success).response
                        if (!articleList.isNullOrEmpty()) {
                            ArticleItem(
                                response = response,
                                articleList = articleList,
                                onOpenLink = onOpenLink,
                                onCopyText = onCopyText,
                                onLike = {
                                    if (isLogin) {
                                        viewModel.onLike(
                                            response.id.orEmpty(),
                                            response.userAction?.like ?: 0,
                                            LikeType.FEED
                                        )
                                    }
                                },
                                onViewUser = onViewUser,
                            )
                        } else {
                            item(key = "header") {
                                FeedHeader(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(ios.surfaceCard)
                                        .padding(horizontal = IosSpacing.ScreenHorizontal, vertical = 10.dp),
                                    data = response,
                                    onViewUser = onViewUser,
                                    isFeedContent = true,
                                    isFeedTop = false,
                                )
                            }
                            item(key = "feed") {
                                FeedCard(
                                    isFeedContent = true,
                                    data = response,
                                    onViewUser = onViewUser,
                                    onViewFeed = onViewFeed,
                                    onOpenLink = onOpenLink,
                                    onCopyText = onCopyText,
                                    onReport = onReport,
                                    onLike = viewModel::onLike,
                                    onDelete = { id, deleteType, frid ->
                                        viewModel.frid = frid
                                        viewModel.onDelete(id, deleteType)
                                    },
                                    onBlockUser = {},
                                )
                            }
                        }

                        item(key = "sort") {
                            FeedReplySortCard(
                                replyCount = viewModel.replyCount,
                                selected = selected,
                                showTopGap = true,
                                updateSortReply = { index ->
                                    setReplyType(index)
                                    if (shouldShowSortCard)
                                        viewModel.isViewReply = true
                                    viewModel.refresh()
                                }
                            )
                        }

                        if (viewModel.listType == "lastupdate_desc") {
                            if (!response.topReplyRows.isNullOrEmpty()) {
                                response.topReplyRows?.getOrNull(0)?.let { reply ->
                                    item(key = "topReplyRows") {
                                        FeedReplyCard(
                                            data = reply,
                                            onViewUser = onViewUser,
                                            onShowTotalReply = ::onShowTotalReply,
                                            onOpenLink = onOpenLink,
                                            onCopyText = onCopyText,
                                            onReport = onReport,
                                            onLike = viewModel::onLike,
                                            onDelete = { id, deleteType, frid ->
                                                viewModel.frid = frid
                                                viewModel.onDelete(id, deleteType)
                                            },
                                            onBlockUser = { uid, frid ->
                                                viewModel.frid = frid
                                                viewModel.onBlockUser(uid)
                                            },
                                            onReply = { rid, uid, username, frid ->
                                                viewModel.replyId = rid
                                                viewModel.replyUid = uid
                                                viewModel.replyName = username
                                                viewModel.frid = frid
                                                viewModel.replyType = "reply"
                                                launchReply()
                                            },
                                        )
                                        IosHairlineDivider(insetStart = IosSpacing.ScreenHorizontal)
                                    }
                                }
                            }

                            if (!response.replyMeRows.isNullOrEmpty()) {
                                response.replyMeRows?.getOrNull(0)?.let { reply ->
                                    item(key = "replyMeRows") {
                                        FeedReplyCard(
                                            data = reply,
                                            onViewUser = onViewUser,
                                            onShowTotalReply = ::onShowTotalReply,
                                            onOpenLink = onOpenLink,
                                            onCopyText = onCopyText,
                                            onReport = onReport,
                                            onLike = viewModel::onLike,
                                            onDelete = { id, deleteType, frid ->
                                                viewModel.frid = frid
                                                viewModel.onDelete(id, deleteType)
                                            },
                                            onBlockUser = { uid, frid ->
                                                viewModel.frid = frid
                                                viewModel.onBlockUser(uid)
                                            },
                                            onReply = { rid, uid, username, frid ->
                                                viewModel.replyId = rid
                                                viewModel.replyUid = uid
                                                viewModel.replyName = username
                                                viewModel.frid = frid
                                                viewModel.replyType = "reply"
                                                launchReply()
                                            },
                                        )
                                        IosHairlineDivider(insetStart = IosSpacing.ScreenHorizontal)
                                    }
                                }
                            }
                        }
                    }
                }

                if (viewModel.feedState is LoadingState.Success) {

                    ItemCard(
                        loadingState = viewModel.loadingState,
                        loadMore = viewModel::loadMore,
                        isEnd = viewModel.isEnd,
                        onViewUser = onViewUser,
                        onViewFeed = onViewFeed,
                        onOpenLink = onOpenLink,
                        onCopyText = onCopyText,
                        onShowTotalReply = ::onShowTotalReply,
                        onReport = onReport,
                        onLike = viewModel::onLike,
                        onDelete = { id, deleteType, frid ->
                            viewModel.frid = frid
                            viewModel.onDelete(id, deleteType)
                        },
                        onBlockUser = { uid, frid ->
                            viewModel.frid = frid
                            viewModel.onBlockUser(uid)
                        },
                        onFollowUser = viewModel::onFollowUser,
                        onReply = { rid, uid, username, frid ->
                            viewModel.replyId = rid
                            viewModel.replyUid = uid
                            viewModel.replyName = username
                            viewModel.frid = frid
                            viewModel.replyType = "reply"
                            launchReply()
                        },
                        onVerifyCaptcha = { captchaType ->
                            viewModel.openCaptchaVerification(
                                captchaType = captchaType,
                                retryTarget = FeedViewModel.CaptchaRetryTarget.REPLY_LIST,
                            )
                        },
                        onOpenWebFallback = {
                            onOpenWebPage("https://www.coolapk.com/feed/${viewModel.id.substringBefore("&")}")
                        },
                        compactLoading = true,
                    )

                    FooterCard(
                        footerState = viewModel.footerState,
                        loadMore = viewModel::loadMore,
                        onVerifyCaptcha = { captchaType ->
                            viewModel.openCaptchaVerification(
                                captchaType = captchaType,
                                retryTarget = FeedViewModel.CaptchaRetryTarget.REPLY_FOOTER,
                            )
                        },
                        onOpenWebFallback = {
                            onOpenWebPage("https://www.coolapk.com/feed/${viewModel.id.substringBefore("&")}")
                        },
                        isFeed = true
                    )

                }

            }
            if (shouldShowSortCard) {
                Box(modifier = Modifier.padding(top = paddingValues.calculateTopPadding())) {
                    FeedReplySortCard(
                        replyCount = viewModel.replyCount,
                        selected = selected,
                        containerColor = ios.glassTintBar,
                        updateSortReply = { index ->
                            setReplyType(index)
                            viewModel.isViewReply = true
                            viewModel.refresh()
                        }
                    )
                }
            }

        }
        }

    }

    fun resetBottomSheet() {
        openBottomSheet = false
        viewModel.resetReplyState(clearTarget = true)
    }

    if (openBottomSheet) {

        ModalBottomSheet(
            onDismissRequest = {
                resetBottomSheet()
            },
            sheetState = bottomSheetState,
            shape = RoundedCornerShape(topStart = IosRadii.GroupedCard, topEnd = IosRadii.GroupedCard),
            containerColor = ios.surfaceCard,
        ) {
            LazyColumn(modifier = Modifier.fillMaxSize()) {

                ItemCard(
                    loadingState = viewModel.replyLoadingState,
                    loadMore = viewModel::loadMoreReply,
                    isEnd = viewModel.isEndReply,
                    onViewUser = { uid ->
                        resetBottomSheet()
                        onViewUser(uid)
                    },
                    onViewFeed = { id, isViewReply ->
                        resetBottomSheet()
                        onViewFeed(id, isViewReply)
                    },
                    onOpenLink = { url, title ->
                        resetBottomSheet()
                        onOpenLink(url, title)
                    },
                    onCopyText = {
                        context.copyText(it?.getAllLinkAndText?.richToString())
                    },
                    onReport = { id, type ->
                        resetBottomSheet()
                        onReport(id, type)
                    },
                    isTotalReply = true,
                    onLike = { id, like, likeType ->
                        viewModel.onLikeReply(id, like, likeType)
                    },
                    onDelete = { id, deleteType, _ ->
                        viewModel.onDeleteRely(id, deleteType)
                    },
                    onBlockUser = { uid, _ ->
                        viewModel.onBlockReplyUser(uid)
                    },
                    isReply2Reply = !viewModel.frid.isNullOrEmpty(),
                    onShowTotalReply = { id, uid, frid ->
                        viewModel.openReplyThread(id, uid, frid)
                    },
                    onReply = { rid, uid, username, _ ->
                        viewModel.isSheet = true
                        viewModel.replyId = rid
                        viewModel.replyUid = uid
                        viewModel.replyName = username
                        viewModel.frid = null
                        viewModel.replyType = "reply"
                        launchReply()
                    },
                    onVerifyCaptcha = { captchaType ->
                        viewModel.openCaptchaVerification(
                            captchaType = captchaType,
                            retryTarget = FeedViewModel.CaptchaRetryTarget.SUB_REPLY,
                        )
                    },
                    onOpenWebFallback = {
                        resetBottomSheet()
                        onOpenWebPage("https://www.coolapk.com/feed/${viewModel.id.substringBefore("&")}")
                    },
                )

                FooterCard(
                    footerState = viewModel.replyFooterState,
                    loadMore = viewModel::loadMoreReply,
                    onVerifyCaptcha = { captchaType ->
                        viewModel.openCaptchaVerification(
                            captchaType = captchaType,
                            retryTarget = FeedViewModel.CaptchaRetryTarget.SUB_REPLY,
                        )
                    },
                    onOpenWebFallback = {
                        resetBottomSheet()
                        onOpenWebPage("https://www.coolapk.com/feed/${viewModel.id.substringBefore("&")}")
                    },
                    isFeed = true
                )
            }
        }
    }

    if (viewModel.showCaptchaDialog) {
        val feedWebUrl = "https://www.coolapk.com/feed/${viewModel.id.substringBefore("&")}"
        CaptchaVerificationDialog(
            captchaBitmap = viewModel.captchaBitmap,
            captchaType = viewModel.activeCaptchaType,
            isLoadingImage = viewModel.isLoadingCaptchaImage,
            isSubmitting = viewModel.isSubmittingCaptcha,
            errorMessage = viewModel.captchaErrorText,
            isLoggedIn = isLogin,
            onRefreshImage = { viewModel.refreshCaptchaImage(clearError = true) },
            onSubmitCode = viewModel::submitManualCaptcha,
            onOpenWebFallback = { onOpenWebPage(feedWebUrl) },
            onLoginClick = onLogin,
            onDismiss = viewModel::dismissCaptchaDialog,
        )
    }

    LaunchedEffect(viewModel.toastText) {
        viewModel.toastText?.let {
            viewModel.resetToastText()
            context.makeToast(it)
        }
    }

}

@Composable
private fun FeedBottomPillAction(
    icon: ImageVector,
    label: String,
    contentDescription: String,
    tint: Color,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .width(46.dp)
            .fillMaxHeight()
            .clip(CircleShape)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(19.dp),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                lineHeight = 13.sp,
                fontWeight = FontWeight.Medium,
                fontFeatureSettings = "tnum",
            ),
            color = tint,
            maxLines = 1,
        )
    }
}
