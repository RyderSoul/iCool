package com.example.c001apk.compose.ui.message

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.c001apk.compose.logic.providable.LocalUserPreferences
import com.example.c001apk.compose.ui.component.FooterCard
import com.example.c001apk.compose.ui.component.ItemCard
import com.example.c001apk.compose.ui.component.cards.MessageFFFCard
import com.example.c001apk.compose.ui.component.cards.MessageHeaderCard
import com.example.c001apk.compose.ui.component.cards.MessageListCard
import com.example.c001apk.compose.ui.component.cards.MessageWidgetCard
import com.example.c001apk.compose.ui.component.cards.backgroundList
import com.example.c001apk.compose.ui.component.cards.iconList
import com.example.c001apk.compose.ui.component.cards.titleList
import com.example.c001apk.compose.ui.notification.NoticeType
import com.example.c001apk.compose.ui.theme.IosDimens
import com.example.c001apk.compose.ui.theme.IosGroupedCard
import com.example.c001apk.compose.ui.theme.IosHairlineDivider
import com.example.c001apk.compose.ui.theme.IosRadii
import com.example.c001apk.compose.ui.theme.IosSectionHeader
import com.example.c001apk.compose.ui.theme.IosSpacing
import com.example.c001apk.compose.ui.theme.LocalBottomBarHeight
import com.example.c001apk.compose.ui.theme.LocalIosColors
import com.example.c001apk.compose.util.ReportType
import com.example.c001apk.compose.util.makeToast

/**
 * Created by bggRGjQaUbCoE on 2024/6/2
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessageScreen(
    isActive: Boolean = true,
    hasAppUpdate: Boolean = false,
    showSettingsAction: Boolean = true,
    onOpenSettings: () -> Unit = {},
    onLogin: () -> Unit,
    onViewUser: (String) -> Unit,
    onViewFeed: (String, Boolean) -> Unit,
    onOpenLink: (String, String?) -> Unit,
    onCopyText: (String?) -> Unit,
    onViewFFFList: (String?, String) -> Unit,
    onReport: (String, ReportType) -> Unit,
    onViewNotice: (String) -> Unit,
    onViewHistory: (String) -> Unit,
) {

    val ios = LocalIosColors.current
    val context = LocalContext.current
    val layoutDirection = LocalLayoutDirection.current
    val prefs = LocalUserPreferences.current
    val viewModel =
        hiltViewModel<MessageViewModel, MessageViewModel.ViewModelFactory> { factory ->
            factory.create(url = "/v6/notification/list")
        }
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    val state = rememberPullToRefreshState()

    LaunchedEffect(isActive, prefs.isLogin) {
        if (isActive && prefs.isLogin && viewModel.fffList.isEmpty()) {
            viewModel.refresh()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = ios.bgGrouped,
    ) { paddingValues ->
        PullToRefreshBox(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = paddingValues.calculateTopPadding(),
                    start = paddingValues.calculateLeftPadding(layoutDirection),
                    end = paddingValues.calculateRightPadding(layoutDirection),
                ),
            state = state,
            isRefreshing = viewModel.isRefreshing,
            onRefresh = viewModel::refresh,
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
            val navBottomPadding = if (paddingValues.calculateBottomPadding() == 0.dp) {
                WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
            } else {
                0.dp
            }
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    top = 4.dp,
                    bottom = 12.dp + paddingValues.calculateBottomPadding() + LocalBottomBarHeight.current + navBottomPadding,
                ),
                verticalArrangement = Arrangement.spacedBy(IosSpacing.CardGap)
            ) {
                item(key = "largeTitle") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                start = IosSpacing.CardListHorizontal + 4.dp,
                                end = IosSpacing.CardListHorizontal,
                                top = 2.dp,
                                bottom = 0.dp,
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "消息",
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontSize = 26.sp,
                                lineHeight = 32.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = ios.labelPrimary,
                        )
                        if (showSettingsAction) {
                            Box(modifier = Modifier.size(IosDimens.AvatarS)) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                        .background(ios.surfaceCard, CircleShape)
                                        .border(0.5.dp, ios.cardBorder, CircleShape)
                                        .clickable(onClick = onOpenSettings),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Settings,
                                        contentDescription = if (hasAppUpdate) "设置（有新版本）" else "设置",
                                        tint = ios.labelPrimary.copy(alpha = 0.82f),
                                        modifier = Modifier.size(17.5.dp),
                                    )
                                }
                                if (hasAppUpdate) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .offset(x = (-1).dp, y = 1.dp)
                                            .size(7.5.dp)
                                            .clip(CircleShape)
                                            .background(ios.accentRed, CircleShape)
                                            .border(1.5.dp, ios.bgGrouped, CircleShape)
                                    )
                                }
                            }
                        }
                    }
                }

                item(key = "header") {
                    MessageHeaderCard(
                        modifier = Modifier.padding(horizontal = IosSpacing.CardListHorizontal),
                        isLogin = prefs.isLogin,
                        userAvatar = prefs.userAvatar,
                        userName = prefs.username,
                        level = prefs.level,
                        experience = prefs.experience,
                        nextLevelExperience = prefs.nextLevelExperience,
                        onLogin = onLogin,
                        onLogout = {
                            showLogoutDialog = true
                        },
                        onViewUser = onViewUser
                    )
                }

                if (prefs.isLogin) {
                    item(key = "fff") {
                        MessageFFFCard(
                            modifier = Modifier.padding(horizontal = IosSpacing.CardListHorizontal),
                            fffList = viewModel.fffList,
                            onViewFFFList = onViewFFFList,
                        )
                    }
                }

                item(key = "noticeGroup") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = IosSpacing.CardListHorizontal),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        IosSectionHeader(
                            title = "互动通知",
                            compact = true,
                        )
                        IosGroupedCard(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(IosRadii.Card),
                        ) {
                            repeat(5) { index ->
                                MessageListCard(
                                    background = backgroundList[index],
                                    imageVector = iconList[index],
                                    title = titleList[index],
                                    count = if (prefs.isLogin) viewModel.badgeList.getOrNull(index) else null,
                                    onViewNotice = {
                                        if (prefs.isLogin) {
                                            viewModel.clearBadge(index)
                                            onViewNotice(NoticeType.entries[index].name)
                                        } else {
                                            onLogin()
                                        }
                                    },
                                    inGroup = true,
                                )
                                if (index < 4) {
                                    IosHairlineDivider(insetStart = IosDimens.GroupedRowIconInset)
                                }
                            }
                        }
                    }
                }

                item(key = "widget") {
                    MessageWidgetCard(
                        modifier = Modifier.padding(horizontal = IosSpacing.CardListHorizontal),
                        isLogin = prefs.isLogin,
                        onLogin = onLogin,
                        onViewFFFList = onViewFFFList,
                        onViewHistory = onViewHistory,
                    )
                }

                if (prefs.isLogin) {
                    ItemCard(
                        loadingState = viewModel.loadingState,
                        loadMore = viewModel::loadMore,
                        isEnd = viewModel.isEnd,
                        onViewUser = onViewUser,
                        onViewFeed = onViewFeed,
                        onOpenLink = onOpenLink,
                        onCopyText = onCopyText,
                        onReport = onReport,
                        onBlockUser = { uid, _ ->
                            viewModel.onBlockUser(uid)
                        },
                        onDeleteNotice = { id ->
                            viewModel.deleteId = id
                            showDeleteDialog = true
                        },
                        compactLoading = true,
                    )

                    FooterCard(
                        modifier = Modifier.padding(horizontal = IosSpacing.CardListHorizontal),
                        footerState = viewModel.footerState,
                        loadMore = viewModel::loadMore,
                        isFeed = false
                    )
                }

            }
        }

    }

    when {
        showLogoutDialog -> {
            AlertDialog(
                onDismissRequest = { showLogoutDialog = false },
                shape = RoundedCornerShape(24.dp),
                containerColor = ios.surfaceCard,
                confirmButton = {
                    TextButton(
                        onClick = {
                            viewModel.onLogout()
                            showLogoutDialog = false
                        }
                    ) {
                        Text(
                            text = "确定",
                            color = ios.accentRed,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showLogoutDialog = false }
                    ) {
                        Text(
                            text = "取消",
                            color = ios.labelSecondary,
                        )
                    }
                },
                title = {
                    Text(
                        text = "确定退出登录？",
                        modifier = Modifier.fillMaxWidth(),
                        style = MaterialTheme.typography.titleLarge,
                        color = ios.labelPrimary,
                    )
                }
            )
        }

        showDeleteDialog -> {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                shape = RoundedCornerShape(24.dp),
                containerColor = ios.surfaceCard,
                confirmButton = {
                    TextButton(
                        onClick = {
                            viewModel.onPostDelete()
                            showDeleteDialog = false
                        }
                    ) {
                        Text(
                            text = "确定",
                            color = ios.accentRed,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showDeleteDialog = false }
                    ) {
                        Text(
                            text = "取消",
                            color = ios.labelSecondary,
                        )
                    }
                },
                title = {
                    Text(
                        text = "确定删除此条消息？",
                        modifier = Modifier.fillMaxWidth(),
                        style = MaterialTheme.typography.titleLarge,
                        color = ios.labelPrimary,
                    )
                }
            )
        }
    }

    LaunchedEffect(viewModel.toastText) {
        viewModel.toastText?.let {
            context.makeToast(it)
            viewModel.resetToastText()
        }
    }

}
