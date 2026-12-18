package com.example.c001apk.compose.ui.carousel

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.c001apk.compose.logic.model.HomeFeedResponse
import com.example.c001apk.compose.logic.model.TopicBean
import com.example.c001apk.compose.logic.state.LoadingState
import com.example.c001apk.compose.ui.component.BackButton
import com.example.c001apk.compose.ui.component.CommonScreen
import com.example.c001apk.compose.ui.component.cards.LoadingCard
import com.example.c001apk.compose.ui.theme.IosHairlineDivider
import com.example.c001apk.compose.ui.theme.LocalIosColors
import com.example.c001apk.compose.util.ReportType
import com.example.c001apk.compose.util.decode
import com.example.c001apk.compose.util.makeToast
import kotlinx.coroutines.launch

/**
 * Created by bggRGjQaUbCoE on 2024/6/11
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CarouselScreen(
    onBackClick: () -> Unit,
    url: String,
    title: String,
    onViewUser: (String) -> Unit,
    onViewFeed: (String, Boolean) -> Unit,
    onOpenLink: (String, String?) -> Unit,
    onCopyText: (String?) -> Unit,
    onReport: (String, ReportType) -> Unit,
) {

    val viewModel =
        hiltViewModel<CarouselViewModel, CarouselViewModel.ViewModelFactory>(key = url + title) { factory ->
            factory.create(isInit = true, url = url.decode, title = title)
        }

    val ios = LocalIosColors.current
    val layoutDirection = LocalLayoutDirection.current
    val scope = rememberCoroutineScope()
    var refreshState by remember { mutableStateOf(false) }

    var pagerState: PagerState

    val context = LocalContext.current
    LaunchedEffect(viewModel.toastText) {
        viewModel.toastText?.let {
            viewModel.resetToastText()
            context.makeToast(it)
        }
    }

    val hasTabGrid = (viewModel.loadingState as? LoadingState.Success<List<HomeFeedResponse.Data>>)
        ?.response
        ?.any { it.entityTemplate == "iconTabLinkGridCard" } == true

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
                        .only(WindowInsetsSides.Start + WindowInsetsSides.Top),
                    navigationIcon = {
                        BackButton { onBackClick() }
                    },
                    title = {
                        Text(
                            text = viewModel.pageTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = ios.labelPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        scrolledContainerColor = Color.Transparent,
                    ),
                )
                if (!hasTabGrid) {
                    IosHairlineDivider()
                }
            }
        }
    ) { paddingValues ->

        Column(modifier = Modifier.padding(top = paddingValues.calculateTopPadding())) {
            when (viewModel.loadingState) {
                LoadingState.Loading, LoadingState.Empty, is LoadingState.Error -> {
                    Box(modifier = Modifier.fillMaxSize()) {
                        LoadingCard(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(horizontal = 10.dp),
                            state = viewModel.loadingState,
                            onClick = if (viewModel.loadingState is LoadingState.Loading) null
                            else viewModel::loadMore
                        )
                    }
                }

                is LoadingState.Success -> {
                    val dataList =
                        (viewModel.loadingState as LoadingState.Success<List<HomeFeedResponse.Data>>).response

                    val isIconTabLinkGridCard =
                        dataList.find { it.entityTemplate == "iconTabLinkGridCard" }
                    if (isIconTabLinkGridCard == null) {
                        CommonScreen(
                            viewModel = viewModel,
                            refreshState = null,
                            resetRefreshState = {},
                            paddingValues = PaddingValues(
                                start = paddingValues.calculateLeftPadding(layoutDirection),
                                bottom = paddingValues.calculateBottomPadding(),
                            ),
                            onViewUser = onViewUser,
                            onViewFeed = onViewFeed,
                            onOpenLink = onOpenLink,
                            onCopyText = onCopyText,
                            onReport = onReport,
                        )
                    } else {
                        isIconTabLinkGridCard.entities?.map {
                            TopicBean(it.url.orEmpty(), it.title.orEmpty())
                        }?.let { tabList ->
                            pagerState = rememberPagerState(pageCount = { tabList.size })
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(ios.glassTintBar)
                                    .padding(
                                        start = paddingValues.calculateLeftPadding(layoutDirection),
                                        end = paddingValues.calculateRightPadding(layoutDirection),
                                    ),
                            ) {
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 10.dp),
                                ) {
                                    itemsIndexed(tabList) { index, tab ->
                                        val selected = pagerState.currentPage == index
                                        val pillBg by animateColorAsState(
                                            targetValue = if (selected) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                ios.surfaceCard
                                            },
                                            animationSpec = tween(200),
                                            label = "carouselTabBg",
                                        )
                                        val pillTextColor by animateColorAsState(
                                            targetValue = if (selected) {
                                                MaterialTheme.colorScheme.onPrimary
                                            } else {
                                                ios.labelSecondary
                                            },
                                            animationSpec = tween(200),
                                            label = "carouselTabText",
                                        )
                                        Box(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(pillBg, CircleShape)
                                                .then(
                                                    if (selected) {
                                                        Modifier
                                                    } else {
                                                        Modifier.border(0.5.dp, ios.cardBorder, CircleShape)
                                                    }
                                                )
                                                .clickable {
                                                    if (selected) {
                                                        refreshState = true
                                                    } else {
                                                        scope.launch { pagerState.animateScrollToPage(index) }
                                                    }
                                                }
                                                .padding(horizontal = 14.dp, vertical = 7.dp),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                text = tab.title,
                                                style = MaterialTheme.typography.labelLarge.copy(
                                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                                ),
                                                color = pillTextColor,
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
                                CarouselContentScreen(
                                    isActive = pagerState.currentPage == index,
                                    url = tabList[index].url,
                                    title = tabList[index].title,
                                    paddingValues = PaddingValues(
                                        start = paddingValues.calculateLeftPadding(layoutDirection),
                                        bottom = paddingValues.calculateBottomPadding(),
                                    ),
                                    refreshState = refreshState,
                                    resetRefreshState = { refreshState = false },
                                    onViewUser = onViewUser,
                                    onViewFeed = onViewFeed,
                                    onOpenLink = onOpenLink,
                                    onCopyText = onCopyText,
                                    onReport = onReport,
                                )
                            }
                        }
                    }
                }
            }
        }
    }

}