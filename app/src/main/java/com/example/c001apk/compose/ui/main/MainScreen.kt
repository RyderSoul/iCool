package com.example.c001apk.compose.ui.main

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.SaveableStateHolder
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.c001apk.compose.logic.model.UpdateCheckItem
import com.example.c001apk.compose.ui.component.SlideTransition
import com.example.c001apk.compose.ui.home.HomeScreen
import com.example.c001apk.compose.ui.message.MessageScreen
import com.example.c001apk.compose.ui.settings.SettingsScreen
import com.example.c001apk.compose.ui.theme.IosGlassIconButton
import com.example.c001apk.compose.ui.theme.IosGlassSurface
import com.example.c001apk.compose.ui.theme.LocalBottomBarHeight
import com.example.c001apk.compose.ui.theme.LocalIosColors
import com.example.c001apk.compose.util.ReportType

/**
 * Created by bggRGjQaUbCoE on 2024/5/30
 */
@Composable
fun MainScreen(
    selectIndex: Int,
    setSelectIndex: (Int) -> Unit,
    badge: Int,
    resetBadge: () -> Unit,
    onParamsClick: () -> Unit,
    onAboutClick: () -> Unit,
    onViewUser: (String) -> Unit,
    onViewFeed: (String, Boolean) -> Unit,
    onSearch: () -> Unit,
    onOpenLink: (String, String?) -> Unit,
    onCopyText: (String?) -> Unit,
    onViewApp: (String) -> Unit,
    onLogin: () -> Unit,
    onCheckUpdate: (List<UpdateCheckItem>) -> Unit,
    onViewFFFList: (String?, String) -> Unit,
    onReport: (String, ReportType) -> Unit,
    onViewNotice: (String) -> Unit,
    onViewBlackList: (String) -> Unit,
    onViewHistory: (String) -> Unit,
    widthSizeClass: WindowWidthSizeClass,
) {

    val ios = LocalIosColors.current
    val screens = listOf(
        Router.HOME,
        Router.MESSAGE,
        Router.SETTINGS
    )

    val savableStateHolder = rememberSaveableStateHolder()
    var refreshState by remember { mutableStateOf(false) }

    val onSelectTab: (Int) -> Unit = { targetIndex ->
        if (selectIndex == 0 && targetIndex == 0) {
            refreshState = true
        } else if (targetIndex == 1 && badge != 0) {
            resetBadge()
        }
        setSelectIndex(targetIndex)
    }

    if (widthSizeClass == WindowWidthSizeClass.Compact) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ios.bgGrouped)
        ) {
            CompositionLocalProvider(LocalBottomBarHeight provides 88.dp) {
                MainPageContent(
                    modifier = Modifier.fillMaxSize(),
                    selectIndex = selectIndex,
                    savableStateHolder = savableStateHolder,
                    refreshState = refreshState,
                    onRefresh = { refreshState = true },
                    resetRefreshState = { refreshState = false },
                    onParamsClick = onParamsClick,
                    onAboutClick = onAboutClick,
                    onViewUser = onViewUser,
                    onViewFeed = onViewFeed,
                    onSearch = onSearch,
                    onOpenLink = onOpenLink,
                    onCopyText = onCopyText,
                    onViewApp = onViewApp,
                    onLogin = onLogin,
                    onCheckUpdate = onCheckUpdate,
                    onViewFFFList = onViewFFFList,
                    onReport = onReport,
                    onViewNotice = onViewNotice,
                    onViewBlackList = onViewBlackList,
                    onViewHistory = onViewHistory,
                )
            }

            SplitFloatingGlassDock(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                screens = screens,
                selectIndex = selectIndex,
                badge = badge,
                onSelectTab = onSelectTab,
                onSearch = onSearch,
            )
        }
    } else {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .background(ios.bgGrouped)
        ) {
            NavigationRail(
                containerColor = ios.surfaceCard,
            ) {
                screens.forEachIndexed { index, screen ->
                    val selected = selectIndex == index
                    NavigationRailItem(
                        selected = selected,
                        onClick = { onSelectTab(index) },
                        icon = {
                            TabBadgedIcon(
                                screen = screen,
                                selected = selected,
                                showBadge = index == 1 && badge > 0,
                                badge = badge,
                                badgeColor = ios.accentRed,
                                tint = if (selected) MaterialTheme.colorScheme.primary else ios.labelSecondary,
                            )
                        },
                        label = {
                            Text(text = stringResource(id = screen.stringId!!))
                        },
                        alwaysShowLabel = false,
                        colors = NavigationRailItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primary.copy(
                                alpha = if (ios.isDark) 0.22f else 0.13f
                            ),
                            unselectedIconColor = ios.labelSecondary,
                            unselectedTextColor = ios.labelSecondary,
                        ),
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(0.5.dp)
                    .background(ios.separatorHairline)
            )

            CompositionLocalProvider(LocalBottomBarHeight provides 0.dp) {
                MainPageContent(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    selectIndex = selectIndex,
                    savableStateHolder = savableStateHolder,
                    refreshState = refreshState,
                    onRefresh = { refreshState = true },
                    resetRefreshState = { refreshState = false },
                    onParamsClick = onParamsClick,
                    onAboutClick = onAboutClick,
                    onViewUser = onViewUser,
                    onViewFeed = onViewFeed,
                    onSearch = onSearch,
                    onOpenLink = onOpenLink,
                    onCopyText = onCopyText,
                    onViewApp = onViewApp,
                    onLogin = onLogin,
                    onCheckUpdate = onCheckUpdate,
                    onViewFFFList = onViewFFFList,
                    onReport = onReport,
                    onViewNotice = onViewNotice,
                    onViewBlackList = onViewBlackList,
                    onViewHistory = onViewHistory,
                )
            }
        }
    }

    BackHandler(enabled = selectIndex != 0) {
        setSelectIndex(0)
    }

}

@Composable
private fun SplitFloatingGlassDock(
    screens: List<Router>,
    selectIndex: Int,
    badge: Int,
    onSelectTab: (Int) -> Unit,
    onSearch: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ios = LocalIosColors.current

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IosGlassSurface(
            modifier = Modifier
                .weight(1f)
                .height(58.dp),
            shape = CircleShape,
            shadowElevation = 14.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                screens.forEachIndexed { index, screen ->
                    val selected = selectIndex == index
                    val pillColor by animateColorAsState(
                        targetValue = if (selected) {
                            MaterialTheme.colorScheme.primary.copy(
                                alpha = if (ios.isDark) 0.22f else 0.13f
                            )
                        } else {
                            Color.Transparent
                        },
                        animationSpec = tween(200),
                        label = "dockTabPill",
                    )
                    val contentColor by animateColorAsState(
                        targetValue = if (selected) MaterialTheme.colorScheme.primary else ios.labelSecondary,
                        animationSpec = tween(200),
                        label = "dockTabContent",
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(pillColor, CircleShape)
                            .clickable(
                                role = Role.Tab,
                                onClick = { onSelectTab(index) },
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        TabBadgedIcon(
                            screen = screen,
                            selected = selected,
                            showBadge = index == 1 && badge > 0,
                            badge = badge,
                            badgeColor = ios.accentRed,
                            tint = contentColor,
                            iconSize = 20.dp,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(id = screen.stringId!!),
                            fontSize = 11.sp,
                            lineHeight = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = contentColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        IosGlassIconButton(
            onClick = onSearch,
            size = 58.dp,
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = "搜索",
                tint = ios.labelPrimary,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

@Composable
private fun TabBadgedIcon(
    screen: Router,
    selected: Boolean,
    showBadge: Boolean,
    badge: Int,
    badgeColor: Color,
    tint: Color,
    iconSize: androidx.compose.ui.unit.Dp = 22.dp,
) {
    BadgedBox(
        badge = {
            AnimatedVisibility(
                visible = showBadge,
                enter = scaleIn(animationSpec = tween(250)),
                exit = scaleOut(animationSpec = tween(250)),
            ) {
                Badge(
                    containerColor = badgeColor,
                    contentColor = Color.White,
                ) {
                    Text(
                        text = if (badge > 99) "99+" else badge.toString(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            fontFeatureSettings = "tnum",
                        ),
                    )
                }
            }
        }
    ) {
        Icon(
            imageVector = if (selected) screen.selectedIcon!! else screen.unselectedIcon!!,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(iconSize),
        )
    }
}

@Composable
private fun MainPageContent(
    selectIndex: Int,
    savableStateHolder: SaveableStateHolder,
    refreshState: Boolean,
    onRefresh: () -> Unit,
    resetRefreshState: () -> Unit,
    onParamsClick: () -> Unit,
    onAboutClick: () -> Unit,
    onViewUser: (String) -> Unit,
    onViewFeed: (String, Boolean) -> Unit,
    onSearch: () -> Unit,
    onOpenLink: (String, String?) -> Unit,
    onCopyText: (String?) -> Unit,
    onViewApp: (String) -> Unit,
    onLogin: () -> Unit,
    onCheckUpdate: (List<UpdateCheckItem>) -> Unit,
    onViewFFFList: (String?, String) -> Unit,
    onReport: (String, ReportType) -> Unit,
    onViewNotice: (String) -> Unit,
    onViewBlackList: (String) -> Unit,
    onViewHistory: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedContent(
        modifier = modifier,
        label = "home-content",
        targetState = selectIndex,
        transitionSpec = {
            SlideTransition.slideLeft.enterTransition()
                .togetherWith(SlideTransition.slideLeft.exitTransition())
        },
    ) { page ->
        savableStateHolder.SaveableStateProvider(
            key = page,
            content = {
                when (page) {
                    0 -> HomeScreen(
                        refreshState = refreshState,
                        onRefresh = onRefresh,
                        resetRefreshState = resetRefreshState,
                        onViewUser = onViewUser,
                        onViewFeed = onViewFeed,
                        onSearch = onSearch,
                        onOpenLink = onOpenLink,
                        onCopyText = onCopyText,
                        onViewApp = onViewApp,
                        onCheckUpdate = onCheckUpdate,
                        onReport = onReport,
                    )

                    1 -> MessageScreen(
                        onLogin = onLogin,
                        onViewUser = onViewUser,
                        onViewFeed = onViewFeed,
                        onOpenLink = onOpenLink,
                        onCopyText = onCopyText,
                        onViewFFFList = onViewFFFList,
                        onReport = onReport,
                        onViewNotice = onViewNotice,
                        onViewHistory = onViewHistory,
                    )

                    2 -> SettingsScreen(
                        onParamsClick = onParamsClick,
                        onAboutClick = onAboutClick,
                        onViewBlackList = onViewBlackList,
                    )
                }
            }
        )
    }
}