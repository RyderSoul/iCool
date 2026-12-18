package com.example.c001apk.compose.ui.carousel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.c001apk.compose.logic.model.HomeFeedResponse
import com.example.c001apk.compose.logic.repository.BlackListRepo
import com.example.c001apk.compose.logic.repository.NetworkRepo
import com.example.c001apk.compose.ui.base.BaseViewModel
import com.example.c001apk.compose.util.FeedItemKeys
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel

/**
 * Created by bggRGjQaUbCoE on 2024/6/11
 */
@HiltViewModel(assistedFactory = CarouselViewModel.ViewModelFactory::class)
class CarouselViewModel @AssistedInject constructor(
    @Assisted val isInit: Boolean,
    @Assisted("url") val url: String,
    @Assisted("title") val title: String,
    networkRepo: NetworkRepo,
    blackListRepo: BlackListRepo,
) : BaseViewModel(networkRepo, blackListRepo) {

    @AssistedFactory
    interface ViewModelFactory {
        fun create(
            isInit: Boolean,
            @Assisted("url") url: String,
            @Assisted("title") title: String,
        ): CarouselViewModel
    }

    init {
        fetchData()
    }

    var pageTitle by mutableStateOf("")
        private set

    override fun onRawSuccessOnMain(rawResponse: List<HomeFeedResponse.Data>) {
        if (isInit && page == 1) {
            pageTitle = rawResponse.lastOrNull()?.extraDataArr?.pageTitle ?: title
        }
    }

    override suspend fun customFetchData() =
        networkRepo.getDataList(url, title, null, lastItem, page)

    override fun handleLoadMore(response: List<HomeFeedResponse.Data>): List<HomeFeedResponse.Data> {
        return FeedItemKeys.deduplicateFeedItems(response)
    }

}