package com.example.c001apk.compose.ui.home.app

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Update
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.view.isVisible
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.c001apk.compose.logic.model.UpdateCheckItem
import com.example.c001apk.compose.logic.providable.LocalUserPreferences
import com.example.c001apk.compose.logic.state.LoadingState
import com.example.c001apk.compose.ui.component.cards.LoadingCard
import com.example.c001apk.compose.ui.theme.IosGroupedCard
import com.example.c001apk.compose.ui.theme.IosRadii
import com.example.c001apk.compose.ui.theme.IosSpacing
import com.example.c001apk.compose.ui.theme.IosSquircleIcon
import com.example.c001apk.compose.ui.theme.IosTagPill
import com.example.c001apk.compose.ui.theme.LocalBottomBarHeight
import com.example.c001apk.compose.ui.theme.LocalIosColors
import com.example.c001apk.compose.util.isScrollingUp
import com.example.c001apk.compose.util.longVersionCodeCompat

/**
 * Created by bggRGjQaUbCoE on 2024/6/9
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppListScreen(
    isActive: Boolean,
    refreshState: Boolean,
    resetRefreshState: () -> Unit,
    onViewApp: (String) -> Unit,
    onCheckUpdate: (List<UpdateCheckItem>) -> Unit
) {

    val ios = LocalIosColors.current
    val viewModel = hiltViewModel<AppListViewModel>()
    val prefs = LocalUserPreferences.current
    val context = LocalContext.current
    val view = LocalView.current
    val state = rememberPullToRefreshState()
    val lazyListState = rememberLazyListState()
    val bottomBarHeight = LocalBottomBarHeight.current
    val navBottomPadding = if (bottomBarHeight > 0.dp) {
        WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    } else {
        0.dp
    }

    LaunchedEffect(isActive) {
        if (isActive) {
            viewModel.ensureLoaded()
        }
    }

    LaunchedEffect(refreshState) {
        if (refreshState) {
            resetRefreshState()
            if (view.isVisible) {
                viewModel.refresh()
                lazyListState.scrollToItem(0)
            }
        }
    }

    PullToRefreshBox(
        modifier = Modifier
            .fillMaxSize()
            .background(ios.bgGrouped),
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
        if (viewModel.isLoading && viewModel.appList.isEmpty()) {
            LoadingCard(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = IosSpacing.ScreenHorizontal)
                    .padding(bottom = bottomBarHeight + navBottomPadding),
                state = LoadingState.Loading,
            )
        } else if (!viewModel.isLoading && viewModel.appList.isEmpty()) {
            LoadingCard(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = IosSpacing.ScreenHorizontal)
                    .padding(bottom = bottomBarHeight + navBottomPadding),
                state = LoadingState.Empty,
                onClick = viewModel::refresh,
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                state = lazyListState,
                contentPadding = PaddingValues(
                    start = IosSpacing.ScreenHorizontal,
                    end = IosSpacing.ScreenHorizontal,
                    top = 12.dp,
                    bottom = 16.dp + bottomBarHeight + navBottomPadding,
                ),
                verticalArrangement = Arrangement.spacedBy(IosSpacing.CardGap),
            ) {
                if (prefs.checkUpdate) {
                    item(key = "update_check_banner") {
                        IosGroupedCard(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(IosRadii.Card),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onCheckUpdate(viewModel.dataList) }
                                    .padding(IosSpacing.CardPadding),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                IosSquircleIcon(
                                    imageVector = Icons.Rounded.SystemUpdate,
                                    backgroundColor = ios.accentBlue,
                                    size = 36.dp,
                                    iconSize = 20.dp,
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Text(
                                        text = "应用更新检测",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = ios.labelPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "已扫描 ${viewModel.appList.size} 个本地应用",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFeatureSettings = "tnum",
                                        ),
                                        color = ios.labelSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                IosTagPill(
                                    text = "检查更新",
                                    containerColor = MaterialTheme.colorScheme.primary.copy(
                                        alpha = if (ios.isDark) 0.22f else 0.12f
                                    ),
                                    contentColor = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }

                items(
                    items = viewModel.appList,
                    key = { it.packageInfo.packageName }
                ) { app ->
                    IosGroupedCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(IosRadii.Card),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onViewApp(app.packageInfo.packageName) }
                                .padding(IosSpacing.CardPadding),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            AsyncImage(
                                model = ImageRequest.Builder(context)
                                    .data(app.packageInfo)
                                    .crossfade(true)
                                    .build(),
                                contentDescription = app.label,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(IosRadii.Media))
                                    .background(ios.artworkPlaceholder)
                                    .border(
                                        width = 0.5.dp,
                                        color = ios.artworkBorder,
                                        shape = RoundedCornerShape(IosRadii.Media),
                                    )
                            )

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = app.label,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ios.labelPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = app.packageInfo.packageName,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ios.labelSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                val versionName = app.packageInfo.versionName ?: "—"
                                Text(
                                    text = "v$versionName (${app.packageInfo.longVersionCodeCompat})",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = ios.labelTertiary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }

                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = null,
                                tint = ios.labelTertiary,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }

        if (prefs.checkUpdate && viewModel.appList.isNotEmpty()) {
            AnimatedVisibility(
                visible = lazyListState.isScrollingUp(),
                enter = slideInVertically { it * 2 },
                exit = slideOutVertically { it * 2 },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(
                        end = 20.dp,
                        bottom = 16.dp + bottomBarHeight + navBottomPadding,
                    )
            ) {
                FloatingActionButton(
                    onClick = { onCheckUpdate(viewModel.dataList) },
                    shape = CircleShape,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    elevation = FloatingActionButtonDefaults.elevation(
                        defaultElevation = 6.dp,
                        pressedElevation = 8.dp,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Update,
                        contentDescription = "检查更新",
                    )
                }
            }
        }

    }

}