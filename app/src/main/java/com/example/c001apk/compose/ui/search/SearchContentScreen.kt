package com.example.c001apk.compose.ui.search

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.c001apk.compose.ui.component.CommonScreen
import com.example.c001apk.compose.util.ReportType
import com.example.c001apk.compose.util.makeToast

/**
 * Created by bggRGjQaUbCoE on 2024/6/9
 */
@Composable
fun SearchContentScreen(
    isActive: Boolean = true,
    searchType: SearchType,
    keyword: String,
    pageType: String?,
    pageParam: String?,
    refreshState: Boolean,
    resetRefreshState: () -> Unit,
    feedType: SearchFeedType,
    orderType: SearchOrderType,
    paddingValues: PaddingValues,
    onViewUser: (String) -> Unit,
    onViewFeed: (String, Boolean) -> Unit,
    onOpenLink: (String, String?) -> Unit,
    onCopyText: (String?) -> Unit,
    onReport: (String, ReportType) -> Unit,
) {
    val context = LocalContext.current
    val viewModel =
        hiltViewModel<SearchContentViewModel, SearchContentViewModel.ViewModelFactory>(key = keyword + searchType.name) { factory ->
            factory.create(
                type = when (searchType) {
                    SearchType.FEED -> "feed"
                    SearchType.APP -> "apk"
                    SearchType.GAME -> "game"
                    SearchType.PRODUCT -> "product"
                    SearchType.USER -> "user"
                    SearchType.TOPIC -> "feedTopic"
                },
                keyword = keyword, pageType = pageType, pageParam = pageParam
            )
        }

    if (searchType == SearchType.FEED) {
        LaunchedEffect(feedType) {
            if (feedType != viewModel.searchFeedType) {
                val apiFeedType = when (feedType) {
                    SearchFeedType.ALL -> "all"
                    SearchFeedType.FEED -> "feed"
                    SearchFeedType.ARTICLE -> "feedArticle"
                    SearchFeedType.COOLPIC -> "picture"
                    SearchFeedType.COMMENT -> "comment"
                    SearchFeedType.RATING -> "rating"
                    SearchFeedType.ANSWER -> "answer"
                    SearchFeedType.QUESTION -> "question"
                    SearchFeedType.VOTE -> "vote"
                }
                viewModel.switchFeedType(feedType, apiFeedType)
            }
        }

        LaunchedEffect(orderType) {
            if (orderType != viewModel.sortType) {
                val apiSort = when (orderType) {
                    SearchOrderType.DATELINE -> "default"
                    SearchOrderType.HOT -> "hot"
                    SearchOrderType.REPLY -> "reply"
                }
                viewModel.switchOrderType(orderType, apiSort)
            }
        }
    }

    CommonScreen(
        viewModel = viewModel,
        isActive = isActive,
        refreshState = refreshState,
        resetRefreshState = resetRefreshState,
        paddingValues = paddingValues,
        onViewUser = onViewUser,
        onViewFeed = onViewFeed,
        onOpenLink = onOpenLink,
        onCopyText = onCopyText,
        onReport = onReport,
    )

    LaunchedEffect(viewModel.toastText) {
        viewModel.toastText?.let {
            viewModel.resetToastText()
            context.makeToast(it)
        }
    }
}