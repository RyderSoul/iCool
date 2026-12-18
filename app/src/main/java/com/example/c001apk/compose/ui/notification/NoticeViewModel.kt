package com.example.c001apk.compose.ui.notification

import androidx.lifecycle.viewModelScope
import com.example.c001apk.compose.constant.Constants.EMPTY_STRING
import com.example.c001apk.compose.logic.repository.BlackListRepo
import com.example.c001apk.compose.logic.repository.NetworkRepo
import com.example.c001apk.compose.logic.state.LoadingState
import com.example.c001apk.compose.ui.base.BaseViewModel
import com.example.c001apk.compose.ui.ffflist.FFFContentViewModel.ActionType
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Created by bggRGjQaUbCoE on 2024/6/13
 */
@HiltViewModel(assistedFactory = NoticeViewModel.ViewModelFactory::class)
class NoticeViewModel @AssistedInject constructor(
    @Assisted val url: String,
    networkRepo: NetworkRepo,
    blackListRepo: BlackListRepo,
) : BaseViewModel(networkRepo, blackListRepo) {

    @AssistedFactory
    interface ViewModelFactory {
        fun create(url: String): NoticeViewModel
    }

    init {
        fetchData()
    }

    override suspend fun customFetchData() = networkRepo.getMessage(url, page, lastItem)

    var isTop = 0
    var ukey: String = EMPTY_STRING

    fun onHandleMessage(actionType: ActionType) {
        val targetUkey = ukey
        val currentIsTop = isTop
        if (targetUkey.isBlank()) return
        val actionUrl = when (actionType) {
            ActionType.TOP -> "/v6/message/${if (currentIsTop == 1) "removeTop" else "addTop"}"
            ActionType.DELETE -> "/v6/message/deleteChat"
            ActionType.DELETE_ALL -> EMPTY_STRING
        }
        if (actionUrl.isEmpty()) return
        viewModelScope.launch(Dispatchers.IO) {
            networkRepo.deleteMessage(actionUrl, targetUkey, null)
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
                                                val actionItem = current.find { it.ukey == targetUkey }
                                                current.toMutableList().also { list ->
                                                    if (actionItem != null) {
                                                        list.remove(actionItem)
                                                        list.add(0, actionItem.copy(isTop = 1))
                                                    }
                                                }
                                            } else {
                                                current.map {
                                                    if (it.ukey == targetUkey) it.copy(isTop = 0)
                                                    else it
                                                }
                                            }
                                        }

                                        ActionType.DELETE -> current.filterNot { it.ukey == targetUkey }
                                        ActionType.DELETE_ALL -> current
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

    fun resetUnRead(ukey: String) {
        val current = (loadingState as? LoadingState.Success)?.response ?: return
        val updated = current.map { item ->
            if (item.ukey == ukey) item.copy(unreadNum = 0)
            else item
        }
        loadingState = LoadingState.Success(updated)
    }

}