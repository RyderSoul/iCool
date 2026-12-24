package com.example.c001apk.compose.ui.home.feed

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.c001apk.compose.FollowType
import com.example.c001apk.compose.constant.Constants.EMPTY_STRING
import com.example.c001apk.compose.logic.model.HomeFeedResponse
import com.example.c001apk.compose.logic.providable.LocalUserPreferences
import com.example.c001apk.compose.ui.component.CommonScreen
import com.example.c001apk.compose.ui.home.FollowedCirclesGridCard
import com.example.c001apk.compose.ui.home.FollowedCirclesStrip
import com.example.c001apk.compose.ui.home.TabType
import com.example.c001apk.compose.ui.theme.IosSpacing
import com.example.c001apk.compose.ui.theme.LocalIosColors
import com.example.c001apk.compose.util.ReportType
import com.example.c001apk.compose.util.makeToast

/**
 * Created by bggRGjQaUbCoE on 2024/6/2
 */

private data class FollowFilterOption(
    val type: FollowType,
    val label: String,
    val title: String,
    val url: String,
)

private val followFilterOptions = listOf(
    FollowFilterOption(
        type = FollowType.ALL,
        label = "全部",
        title = "全部关注",
        url = "/page?url=V9_HOME_TAB_FOLLOW",
    ),
    FollowFilterOption(
        type = FollowType.USER,
        label = "好友关注",
        title = "好友关注",
        url = "/page?url=V9_HOME_TAB_FOLLOW&type=circle",
    ),
    FollowFilterOption(
        type = FollowType.TOPIC,
        label = "话题关注",
        title = "话题关注",
        url = "/page?url=V9_HOME_TAB_FOLLOW&type=topic",
    ),
    FollowFilterOption(
        type = FollowType.PRODUCT,
        label = "数码关注",
        title = "数码关注",
        url = "/page?url=V9_HOME_TAB_FOLLOW&type=product",
    ),
    FollowFilterOption(
        type = FollowType.APP,
        label = "应用关注",
        title = "应用关注",
        url = "/page?url=V9_HOME_TAB_FOLLOW&type=apk",
    ),
)

private fun followOptionOf(followType: FollowType): FollowFilterOption =
    followFilterOptions.firstOrNull { it.type == followType } ?: followFilterOptions.first()

@Composable
fun HomeFeedScreen(
    isActive: Boolean = true,
    refreshState: Boolean,
    resetRefreshState: () -> Unit,
    type: TabType,
    onViewUser: (String) -> Unit,
    onViewFeed: (String, Boolean) -> Unit,
    onOpenLink: (String, String?) -> Unit,
    onCopyText: (String?) -> Unit,
    onReport: (String, ReportType) -> Unit,
    followedCircles: List<HomeFeedResponse.Data> = emptyList(),
    onLogin: (() -> Unit)? = null,
    onViewFollowAll: (() -> Unit)? = null,
    isScrollingUp: ((Boolean) -> Unit)? = null,
) {

    val ios = LocalIosColors.current
    val context = LocalContext.current
    val prefs = LocalUserPreferences.current
    val lazyListState = rememberLazyListState()
    val reserveFollowedSlot = type == TabType.FEED && prefs.isLogin
    var selectedFollowType by rememberSaveable(prefs.followType) {
        mutableStateOf(prefs.followType)
    }
    val currentFollowOption = followOptionOf(selectedFollowType)

    val viewModel =
        hiltViewModel<HomeFeedViewModel, HomeFeedViewModel.ViewModelFactory>(key = type.name) { factory ->
            factory.create(
                type = type,
                dataListUrl = when (type) {
                    TabType.FOLLOW -> currentFollowOption.url
                    TabType.HOT -> "/page?url=V9_HOME_TAB_RANKING"
                    TabType.COOLPIC -> "/page?url=V11_FIND_COOLPIC"
                    else -> EMPTY_STRING
                },
                dataListTitle = when (type) {
                    TabType.FOLLOW -> currentFollowOption.title
                    TabType.HOT -> "热榜"
                    TabType.COOLPIC -> "酷图"
                    else -> EMPTY_STRING
                },
                installTime = prefs.installTime
            )
        }

    LaunchedEffect(selectedFollowType) {
        if (type == TabType.FOLLOW) {
            val opt = followOptionOf(selectedFollowType)
            if (viewModel.dataListUrl != opt.url || viewModel.dataListTitle != opt.title) {
                viewModel.switchFollowType(opt.url, opt.title)
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        if (type == TabType.FOLLOW && prefs.isLogin) {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ios.bgGrouped)
                    .padding(top = 7.dp, bottom = 5.dp),
                contentPadding = PaddingValues(horizontal = IosSpacing.CardListHorizontal),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items(
                    items = followFilterOptions,
                    key = { it.type.name },
                ) { option ->
                    val selected = selectedFollowType == option.type
                    val bgColor by animateColorAsState(
                        targetValue = if (selected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            ios.surfaceCard
                        },
                        animationSpec = tween(180),
                        label = "followFilterBg",
                    )
                    val borderColor by animateColorAsState(
                        targetValue = if (selected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            ios.cardBorder
                        },
                        animationSpec = tween(180),
                        label = "followFilterBorder",
                    )
                    val textColor by animateColorAsState(
                        targetValue = if (selected) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            ios.labelPrimary
                        },
                        animationSpec = tween(180),
                        label = "followFilterText",
                    )

                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(bgColor, CircleShape)
                            .border(0.5.dp, borderColor, CircleShape)
                            .clickable {
                                selectedFollowType = option.type
                            }
                            .padding(horizontal = 11.dp, vertical = 4.5.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = option.label,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontSize = 12.5.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            ),
                            color = textColor,
                            maxLines = 1,
                        )
                    }
                }
            }
        }

        CommonScreen(
            viewModel = viewModel,
            isActive = isActive,
            refreshState = refreshState,
            resetRefreshState = resetRefreshState,
            onViewUser = onViewUser,
            onViewFeed = onViewFeed,
            onOpenLink = onOpenLink,
            onCopyText = onCopyText,
            onReport = onReport,
            isHomeFeed = type == TabType.FEED,
            isScrollingUp = isScrollingUp,
            lazyListState = lazyListState,
            contentTopPadding = when {
                reserveFollowedSlot && followedCircles.isEmpty() -> 0.dp
                type == TabType.FOLLOW && prefs.isLogin -> 2.dp
                else -> 8.dp
            },
            headerContent = {
                if (reserveFollowedSlot) {
                    item(key = "home_followed_circles_strip", contentType = "followed_strip") {
                        AnimatedVisibility(
                            visible = followedCircles.isNotEmpty(),
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically(),
                        ) {
                            FollowedCirclesStrip(
                                items = followedCircles,
                                onOpenLink = onOpenLink,
                                onMoreClick = { onViewFollowAll?.invoke() },
                            )
                        }
                    }
                } else if (type == TabType.FOLLOW && !prefs.isLogin && onLogin != null) {
                    item(key = "follow_login_prompt", contentType = "follow_login_prompt") {
                        FollowedCirclesGridCard(
                            title = "我的关注",
                            items = emptyList(),
                            isLogin = false,
                            emptyHint = "登录后查看关注的好友、话题与数码吧",
                            onOpenLink = onOpenLink,
                            onMoreClick = { onViewFollowAll?.invoke() },
                            onLoginClick = onLogin,
                            modifier = Modifier.padding(horizontal = IosSpacing.CardListHorizontal),
                        )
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
