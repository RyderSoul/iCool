package com.example.c001apk.compose.ui.topic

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
fun TopicContentScreen(
    isActive: Boolean = true,
    refreshState: Boolean,
    resetRefreshState: () -> Unit,
    entityType: String,
    id: String?,
    url: String,
    title: String,
    sortType: ProductSortType,
    paddingValues: PaddingValues,
    onViewUser: (String) -> Unit,
    onViewFeed: (String, Boolean) -> Unit,
    onOpenLink: (String, String?) -> Unit,
    onCopyText: (String?) -> Unit,
    onReport: (String, ReportType) -> Unit,
    isScrollingUp: ((Boolean) -> Unit)? = null,
) {
    val context = LocalContext.current
    val viewModel =
        hiltViewModel<TopicContentViewModel, TopicContentViewModel.ViewModelFactory>(key = title) { factory ->
            factory.create(url, title)
        }

    if (entityType == "product" && title == "讨论") {
        LaunchedEffect(sortType) {
            if (sortType != viewModel.sortType) {
                val newTitle = when (sortType) {
                    ProductSortType.REPLY -> "最近回复"
                    ProductSortType.HOT -> "热度排序"
                    ProductSortType.DATELINE -> "最新发布"
                }
                val newUrl = "/page?url=/product/feedList?type=feed&id=$id&" + when (sortType) {
                    ProductSortType.REPLY -> "ignoreEntityById=1"
                    ProductSortType.HOT -> "listType=rank_score"
                    ProductSortType.DATELINE -> "ignoreEntityById=1&listType=dateline_desc"
                }
                viewModel.switchProductSort(sortType, newTitle, newUrl)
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
        isScrollingUp = isScrollingUp,
    )

    LaunchedEffect(viewModel.toastText) {
        viewModel.toastText?.let {
            viewModel.resetToastText()
            context.makeToast(it)
        }
    }
}