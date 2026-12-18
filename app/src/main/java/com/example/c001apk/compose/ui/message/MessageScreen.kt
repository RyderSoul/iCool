package com.example.c001apk.compose.ui.message

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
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
                ),
            state = state,
            isRefreshing = viewModel.isRefreshing,
            onRefresh = viewModel::refresh,
            indicator = {
                PullToRefreshDefaults.Indicator(
                    modifier = Modifier.align(Alignment.TopCenter),
                    isRefreshing = viewModel.isRefreshing,
                    state = state,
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
                    top = 8.dp,
                    bottom = 16.dp + paddingValues.calculateBottomPadding() + LocalBottomBarHeight.current + navBottomPadding,
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item(key = "largeTitle") {
                    Text(
                        text = "消息",
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = ios.labelPrimary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 4.dp),
                    )
                }

                item(key = "header") {
                    MessageHeaderCard(
                        modifier = Modifier.padding(horizontal = IosSpacing.ScreenHorizontal),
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
                            modifier = Modifier.padding(horizontal = IosSpacing.ScreenHorizontal),
                            fffList = viewModel.fffList,
                            onViewFFFList = onViewFFFList,
                        )
                    }
                }

                item(key = "widget") {
                    MessageWidgetCard(
                        modifier = Modifier.padding(horizontal = IosSpacing.ScreenHorizontal),
                        isLogin = prefs.isLogin,
                        onLogin = onLogin,
                        onViewFFFList = onViewFFFList,
                        onViewHistory = onViewHistory,
                    )
                }

                item(key = "noticeSectionTitle") {
                    IosSectionHeader(
                        title = "互动通知",
                        modifier = Modifier.padding(horizontal = IosSpacing.ScreenHorizontal),
                    )
                }

                item(key = "noticeGroup") {
                    IosGroupedCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = IosSpacing.ScreenHorizontal),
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
                                IosHairlineDivider(insetStart = 58.dp)
                            }
                        }
                    }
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
                        modifier = Modifier.padding(horizontal = IosSpacing.ScreenHorizontal),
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
