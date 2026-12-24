package com.example.c001apk.compose.ui.main

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.SaveableStateHolder
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityOptionsCompat
import androidx.core.content.ContextCompat
import com.example.c001apk.compose.R
import com.example.c001apk.compose.logic.model.UpdateCheckItem
import com.example.c001apk.compose.logic.providable.LocalUserPreferences
import com.example.c001apk.compose.ui.feed.reply.ReplyActivity
import com.example.c001apk.compose.ui.home.HomeScreen
import com.example.c001apk.compose.ui.message.MessageScreen
import com.example.c001apk.compose.ui.theme.IosDimens
import com.example.c001apk.compose.ui.theme.IosGlassIconButton
import com.example.c001apk.compose.ui.theme.IosGlassSurface
import com.example.c001apk.compose.ui.theme.IosSpacing
import com.example.c001apk.compose.ui.theme.LocalBottomBarHeight
import com.example.c001apk.compose.ui.theme.LocalGlassEffectMode
import com.example.c001apk.compose.ui.theme.LocalHazeState
import com.example.c001apk.compose.ui.theme.LocalIosColors
import com.example.c001apk.compose.ui.theme.usesNativeBlur
import com.example.c001apk.compose.util.ReportType
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.haze
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Created by bggRGjQaUbCoE on 2024/5/30
 */
@Composable
fun MainScreen(
    selectIndex: Int,
    setSelectIndex: (Int) -> Unit,
    badge: Int,
    resetBadge: () -> Unit,
    hasAppUpdate: Boolean = false,
    onOpenSettings: () -> Unit,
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
    onViewHistory: (String) -> Unit,
    widthSizeClass: WindowWidthSizeClass,
) {

    val ios = LocalIosColors.current
    val glassMode = LocalGlassEffectMode.current
    val prefs = LocalUserPreferences.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val screens = remember {
        listOf(
            Router.HOME,
            Router.MESSAGE,
        )
    }
    val bottomScrimBrush = remember(ios.bgGrouped, ios.isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color.Transparent,
                ios.bgGrouped.copy(alpha = if (ios.isDark) 0.68f else 0.78f),
            )
        )
    }

    val pagerState = rememberPagerState(
        initialPage = selectIndex.coerceIn(0, screens.lastIndex),
        pageCount = { screens.size },
    )
    val mainHazeState = remember { HazeState() }
    val savableStateHolder = rememberSaveableStateHolder()
    var refreshState by remember { mutableStateOf(false) }

    LaunchedEffect(pagerState.settledPage) {
        if (selectIndex != pagerState.settledPage) {
            setSelectIndex(pagerState.settledPage)
        }
        if (pagerState.settledPage == 1 && badge != 0) {
            resetBadge()
        }
    }

    LaunchedEffect(selectIndex) {
        val target = selectIndex.coerceIn(0, screens.lastIndex)
        if (!pagerState.isScrollInProgress &&
            pagerState.settledPage != target &&
            pagerState.targetPage != target
        ) {
            pagerState.animateScrollToPage(target)
        }
    }

    val onSelectTab: (Int, Boolean) -> Unit = { targetIndex, fromTap ->
        val clamped = targetIndex.coerceIn(0, screens.lastIndex)
        if (pagerState.settledPage == 0 && clamped == 0) {
            if (fromTap) {
                refreshState = true
            }
        } else if (pagerState.currentPage != clamped || pagerState.targetPage != clamped) {
            scope.launch {
                pagerState.animateScrollToPage(clamped)
            }
        }
    }

    val onCreateFeed: () -> Unit = {
        if (prefs.isLogin) {
            val intent = Intent(context, ReplyActivity::class.java)
            intent.putExtra("type", "createFeed")
            val animationBundle = ActivityOptionsCompat.makeCustomAnimation(
                context,
                R.anim.anim_bottom_sheet_slide_up,
                R.anim.anim_bottom_sheet_slide_down
            ).toBundle()
            ContextCompat.startActivity(context, intent, animationBundle)
        } else {
            onLogin()
        }
    }

    if (widthSizeClass == WindowWidthSizeClass.Compact) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ios.bgGrouped)
        ) {
            CompositionLocalProvider(
                LocalBottomBarHeight provides 70.dp,
                LocalHazeState provides null,
            ) {
                MainPagerContent(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(
                            if (glassMode.usesNativeBlur) Modifier.haze(state = mainHazeState)
                            else Modifier
                        ),
                    pagerState = pagerState,
                    savableStateHolder = savableStateHolder,
                    refreshState = refreshState,
                    onRefresh = { refreshState = true },
                    resetRefreshState = { refreshState = false },
                    hasAppUpdate = hasAppUpdate,
                    showSettingsAction = true,
                    onOpenSettings = onOpenSettings,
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
                    onViewHistory = onViewHistory,
                )
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(74.dp)
                    .background(bottomScrimBrush)
            )

            CompositionLocalProvider(
                LocalHazeState provides if (glassMode.usesNativeBlur) mainHazeState else null
            ) {
                SplitFloatingGlassDock(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = IosSpacing.ScreenHorizontal, vertical = 7.dp),
                    screens = screens,
                    pagerState = pagerState,
                    badge = badge,
                    onSelectTab = onSelectTab,
                    onCreateFeed = onCreateFeed,
                    onSearch = onSearch,
                )
            }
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
                    val selected = pagerState.settledPage == index
                    NavigationRailItem(
                        selected = selected,
                        onClick = { onSelectTab(index, true) },
                        icon = {
                            TabBadgedIcon(
                                screen = screen,
                                selected = selected,
                                showBadge = index == 1 && badge > 0,
                                badge = badge,
                                badgeColor = ios.accentRed,
                                badgeContentColor = ios.mediaOverlayContent,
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
                Spacer(modifier = Modifier.weight(1f))
                NavigationRailItem(
                    selected = false,
                    onClick = onOpenSettings,
                    icon = {
                        BadgedBox(
                            badge = {
                                if (hasAppUpdate) {
                                    Badge(containerColor = ios.accentRed)
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = stringResource(id = R.string.settings),
                                tint = ios.labelSecondary,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    },
                    label = {
                        Text(text = stringResource(id = R.string.settings))
                    },
                    alwaysShowLabel = false,
                    colors = NavigationRailItemDefaults.colors(
                        unselectedIconColor = ios.labelSecondary,
                        unselectedTextColor = ios.labelSecondary,
                    ),
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(0.5.dp)
                    .background(ios.separatorHairline)
            )

            CompositionLocalProvider(LocalBottomBarHeight provides 0.dp) {
                MainPagerContent(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    pagerState = pagerState,
                    savableStateHolder = savableStateHolder,
                    refreshState = refreshState,
                    onRefresh = { refreshState = true },
                    resetRefreshState = { refreshState = false },
                    hasAppUpdate = hasAppUpdate,
                    showSettingsAction = false,
                    onOpenSettings = onOpenSettings,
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
                    onViewHistory = onViewHistory,
                )
            }
        }
    }

    BackHandler(enabled = pagerState.settledPage != 0) {
        onSelectTab(0, false)
    }

}

@Composable
private fun SplitFloatingGlassDock(
    screens: List<Router>,
    pagerState: PagerState,
    badge: Int,
    onSelectTab: (Int, Boolean) -> Unit,
    onCreateFeed: () -> Unit,
    onSearch: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ios = LocalIosColors.current
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val tabCount = screens.size

    var isDragging by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(pagerState.currentPage.toFloat()) }
    var lastHapticTab by remember { mutableIntStateOf(pagerState.currentPage) }

    val lensScale by animateFloatAsState(
        targetValue = if (isDragging) 1.04f else 1.0f,
        animationSpec = spring(dampingRatio = 0.68f, stiffness = Spring.StiffnessMedium),
        label = "dockLiquidLensScale",
    )
    val highlightedTab by remember(pagerState, tabCount) {
        derivedStateOf {
            val raw = if (isDragging) {
                dragFraction
            } else {
                (pagerState.currentPage + pagerState.currentPageOffsetFraction)
                    .coerceIn(0f, (tabCount - 1).toFloat())
            }
            raw.roundToInt().coerceIn(0, tabCount - 1)
        }
    }
    val isHomeTab = highlightedTab == 0
    val primaryColor = MaterialTheme.colorScheme.primary
    val lensBorderBrush = remember(
        ios.isDark,
        ios.dockLensBorder,
        ios.mediaOverlayContent,
        primaryColor,
        isDragging,
    ) {
        Brush.verticalGradient(
            colors = if (ios.isDark) {
                listOf(
                    ios.mediaOverlayContent.copy(alpha = if (isDragging) 0.42f else 0.24f),
                    ios.mediaOverlayContent.copy(alpha = 0.08f),
                )
            } else {
                listOf(
                    primaryColor.copy(alpha = if (isDragging) 0.30f else 0.22f),
                    ios.dockLensBorder,
                )
            }
        )
    }

    val latestOnSelectTab by rememberUpdatedState(onSelectTab)

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IosGlassSurface(
            modifier = Modifier
                .weight(1f, fill = false)
                .widthIn(min = 148.dp, max = 176.dp)
                .height(IosDimens.DockHeight),
            shape = CircleShape,
            shadowElevation = 14.dp,
            blurRadius = 26.dp,
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 4.dp, vertical = 4.dp)
                    .pointerInput(tabCount) {
                        detectHorizontalDragGestures(
                            onDragStart = { startOffset ->
                                isDragging = true
                                val tabWidthPx = size.width.toFloat() / tabCount
                                val touchedTab = if (tabWidthPx > 0f) {
                                    (startOffset.x / tabWidthPx).toInt().coerceIn(0, tabCount - 1)
                                } else {
                                    pagerState.currentPage
                                }
                                dragFraction = if (touchedTab == pagerState.currentPage) {
                                    pagerState.currentPage.toFloat()
                                } else {
                                    ((startOffset.x - tabWidthPx / 2f) / tabWidthPx)
                                        .coerceIn(0f, (tabCount - 1).toFloat())
                                }
                                val initialSnapped = dragFraction.roundToInt().coerceIn(0, tabCount - 1)
                                if (initialSnapped != pagerState.currentPage) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                lastHapticTab = initialSnapped
                            },
                            onHorizontalDrag = { change, dragAmount ->
                                change.consume()
                                val tabWidthPx = size.width.toFloat() / tabCount
                                if (tabWidthPx > 0f) {
                                    dragFraction = (dragFraction + dragAmount / tabWidthPx)
                                        .coerceIn(0f, (tabCount - 1).toFloat())
                                    val snapped = dragFraction.roundToInt().coerceIn(0, tabCount - 1)
                                    if (snapped != lastHapticTab) {
                                        lastHapticTab = snapped
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                }
                            },
                            onDragEnd = {
                                val target = dragFraction.roundToInt().coerceIn(0, tabCount - 1)
                                isDragging = false
                                latestOnSelectTab(target, false)
                            },
                            onDragCancel = {
                                isDragging = false
                            },
                        )
                    },
            ) {
                val tabWidth = maxWidth / tabCount
                val tabWidthPx = with(density) { tabWidth.toPx() }
                val lensFill = if (ios.isDark) {
                    ios.dockLensFill.copy(alpha = if (isDragging) 0.22f else 0.15f)
                } else {
                    primaryColor.copy(alpha = if (isDragging) 0.16f else 0.11f)
                }

                // Draggable liquid glass lens indicator (reads fraction in layout phase — zero per-frame Dock recomposition)
                Box(
                    modifier = Modifier
                        .offset {
                            val fraction = if (isDragging) {
                                dragFraction
                            } else {
                                (pagerState.currentPage + pagerState.currentPageOffsetFraction)
                                    .coerceIn(0f, (tabCount - 1).toFloat())
                            }
                            IntOffset(
                                x = (fraction * tabWidthPx).roundToInt(),
                                y = 0,
                            )
                        }
                        .width(tabWidth)
                        .fillMaxHeight()
                        .graphicsLayer {
                            scaleX = lensScale
                            scaleY = lensScale
                        }
                        .then(
                            if (!ios.isDark) {
                                Modifier
                                    .shadow(
                                        elevation = if (isDragging) 5.dp else 2.dp,
                                        shape = CircleShape,
                                        clip = false,
                                        ambientColor = primaryColor.copy(alpha = 0.10f),
                                        spotColor = ios.mediaViewerBackdrop.copy(alpha = 0.10f),
                                    )
                                    .background(ios.dockLensFill, CircleShape)
                            } else {
                                Modifier
                            }
                        )
                        .clip(CircleShape)
                        .background(lensFill, CircleShape)
                        .border(
                            width = if (isDragging) 1.dp else 0.75.dp,
                            brush = lensBorderBrush,
                            shape = CircleShape,
                        )
                )

                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val unselectedColor = ios.labelPrimary.copy(alpha = if (ios.isDark) 0.72f else 0.68f)
                    screens.forEachIndexed { index, screen ->
                        val selected = highlightedTab == index
                        val contentColor by animateColorAsState(
                            targetValue = if (selected) MaterialTheme.colorScheme.primary else unselectedColor,
                            animationSpec = tween(180),
                            label = "dockTabContent",
                        )

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .selectable(
                                    selected = selected,
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    role = Role.Tab,
                                    onClick = { onSelectTab(index, true) },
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
                                badgeContentColor = ios.mediaOverlayContent,
                                tint = contentColor,
                                iconSize = 20.dp,
                            )
                            Spacer(modifier = Modifier.height(1.dp))
                            Text(
                                text = stringResource(id = screen.stringId!!),
                                fontSize = 10.5.sp,
                                lineHeight = 12.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                color = contentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        IosGlassIconButton(
            onClick = if (isHomeTab) onCreateFeed else onSearch,
            size = IosDimens.DockHeight,
        ) {
            Crossfade(
                targetState = isHomeTab,
                animationSpec = tween(180),
                label = "dockRightOrbIcon",
            ) { showCompose ->
                if (showCompose) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "发布动态",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(21.dp),
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "搜索",
                        tint = ios.labelPrimary,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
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
    badgeContentColor: Color = LocalIosColors.current.mediaOverlayContent,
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
                    contentColor = badgeContentColor,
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
private fun MainPagerContent(
    pagerState: PagerState,
    savableStateHolder: SaveableStateHolder,
    refreshState: Boolean,
    onRefresh: () -> Unit,
    resetRefreshState: () -> Unit,
    hasAppUpdate: Boolean,
    showSettingsAction: Boolean,
    onOpenSettings: () -> Unit,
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
    onViewHistory: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    HorizontalPager(
        state = pagerState,
        modifier = modifier,
        beyondViewportPageCount = 0,
        userScrollEnabled = pagerState.currentPage != 0,
    ) { page ->
        savableStateHolder.SaveableStateProvider(
            key = page,
            content = {
                when (page) {
                    0 -> HomeScreen(
                        refreshState = refreshState,
                        onRefresh = onRefresh,
                        resetRefreshState = resetRefreshState,
                        hasAppUpdate = hasAppUpdate,
                        showSettingsAction = showSettingsAction,
                        onOpenSettings = onOpenSettings,
                        onLogin = onLogin,
                        onViewUser = onViewUser,
                        onViewFeed = onViewFeed,
                        onSearch = onSearch,
                        onOpenLink = onOpenLink,
                        onCopyText = onCopyText,
                        onViewApp = onViewApp,
                        onCheckUpdate = onCheckUpdate,
                        onViewFFFList = onViewFFFList,
                        onReport = onReport,
                    )

                    1 -> MessageScreen(
                        isActive = pagerState.settledPage == 1,
                        hasAppUpdate = hasAppUpdate,
                        showSettingsAction = showSettingsAction,
                        onOpenSettings = onOpenSettings,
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
                }
            }
        )
    }
}
