package com.example.c001apk.compose.ui.ffflist

import androidx.lifecycle.viewModelScope
import com.example.c001apk.compose.constant.Constants.EMPTY_STRING
import com.example.c001apk.compose.logic.repository.BlackListRepo
import com.example.c001apk.compose.logic.repository.NetworkRepo
import com.example.c001apk.compose.logic.state.LoadingState
import com.example.c001apk.compose.ui.base.BaseViewModel
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Created by bggRGjQaUbCoE on 2024/6/12
 */
@HiltViewModel(assistedFactory = FFFContentViewModel.ViewModelFactory::class)
class FFFContentViewModel @AssistedInject constructor(
    @Assisted("url") val url: String,
    @Assisted("uid") val uid: String?,
    @Assisted("id") val id: String?,
    @Assisted val showDefault: Int?,
    networkRepo: NetworkRepo,
    blackListRepo: BlackListRepo,
) : BaseViewModel(networkRepo, blackListRepo) {

    @AssistedFactory
    interface ViewModelFactory {
        fun create(
            @Assisted("url") url: String,
            @Assisted("uid") uid: String?,
            @Assisted("id") id: String?,
            @Assisted showDefault: Int?,
        ): FFFContentViewModel
    }

    init {
        fetchData()
    }

    override suspend fun customFetchData() =
        networkRepo.getFollowList(url, uid, id, showDefault, page, lastItem)

    enum class ActionType {
        TOP, DELETE, DELETE_ALL
    }

    var isTop = 0
    var actionId: String = EMPTY_STRING
    var targetId: String = EMPTY_STRING
    var targetType: String = EMPTY_STRING

    fun onHandleRecentHistory(actionType: ActionType) {
        val currentIsTop = isTop
        val currentActionId = actionId
        val currentTargetId = targetId
        val currentTargetType = targetType
        val actionUrl = "/v6/user/" + when (actionType) {
            ActionType.TOP -> if (currentIsTop == 0) "addToTop" else "removeFromTop"
            ActionType.DELETE -> "delete"
            ActionType.DELETE_ALL -> "clear"
        } + "RecentHistory"
        val postData = when (actionType) {
            ActionType.TOP -> if (currentIsTop == 1) mapOf("id" to currentActionId)
            else mapOf(
                "targetId" to currentTargetId,
                "targetType" to currentTargetType,
            )

            ActionType.DELETE -> mapOf("id" to currentActionId)
            ActionType.DELETE_ALL -> mapOf()
        }
        viewModelScope.launch(Dispatchers.IO) {
            networkRepo.postDelete(actionUrl, postData)
                .collect { result ->
                    val data = result.getOrNull()
                    withContext(Dispatchers.Main) {
                        if (data != null) {
                            if (!data.message.isNullOrEmpty()) {
                                toastText = data.message
                            } else if (data.data?.count?.contains("成功") == true) {
                                val current = (loadingState as? LoadingState.Success)?.response
                                if (current != null) {
                                    val updated = when (actionType) {
                                        ActionType.TOP -> {
                                            if (currentIsTop == 0) {
                                                val actionItem = current.find { it.targetId == currentTargetId }
                                                current.toMutableList().also { list ->
                                                    if (actionItem != null) {
                                                        list.remove(actionItem)
                                                        list.add(0, actionItem.copy(isTop = 1))
                                                    }
                                                }
                                            } else {
                                                current.map {
                                                    if (it.targetId == currentTargetId) it.copy(isTop = 0)
                                                    else it
                                                }
                                            }
                                        }

                                        ActionType.DELETE -> current.filterNot { item -> item.targetId == currentTargetId }
                                        ActionType.DELETE_ALL -> emptyList()
                                    }
                                    loadingState = LoadingState.Success(updated)
                                }
                                toastText = data.data.count
                            }
                        } else {
                            toastText = result.exceptionOrNull()?.message ?: "response is null"
                            result.exceptionOrNull()?.printStackTrace()
                        }
                    }
                }
        }
    }

}