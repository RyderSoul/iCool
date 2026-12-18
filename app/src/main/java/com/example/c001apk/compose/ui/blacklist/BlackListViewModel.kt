package com.example.c001apk.compose.ui.blacklist

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.c001apk.compose.logic.model.StringEntity
import com.example.c001apk.compose.logic.repository.BlackListRepo
import com.google.gson.Gson
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Created by bggRGjQaUbCoE on 2024/6/16
 */
@HiltViewModel(assistedFactory = BlackListViewModel.ViewModelFactory::class)
class BlackListViewModel @AssistedInject constructor(
    @Assisted val type: BlackListType = BlackListType.USER,
    private val blackListRepo: BlackListRepo
) : ViewModel() {

    @AssistedFactory
    interface ViewModelFactory {
        fun create(type: BlackListType): BlackListViewModel
    }

    val blackList: Flow<List<StringEntity>> = when (type) {
        BlackListType.USER -> blackListRepo.loadAllUserListFlow()
        BlackListType.TOPIC -> blackListRepo.loadAllTopicListFlow()
    }

    fun clearAll() {
        viewModelScope.launch(Dispatchers.IO) {
            when (type) {
                BlackListType.USER -> blackListRepo.deleteAllUser()
                BlackListType.TOPIC -> blackListRepo.deleteAllTopic()
            }
        }
    }

    fun delete(data: String) {
        viewModelScope.launch(Dispatchers.IO) {
            when (type) {
                BlackListType.USER -> blackListRepo.deleteUid(data)
                BlackListType.TOPIC -> blackListRepo.deleteTopic(data)
            }
        }
    }

    var toastText by mutableStateOf<String?>(null)
        private set

    fun save(data: String) {
        viewModelScope.launch(Dispatchers.IO) {
            when (type) {
                BlackListType.USER -> {
                    if (blackListRepo.checkUid(data)) {
                        withContext(Dispatchers.Main) { toast() }
                    } else {
                        blackListRepo.insertUid(data)
                    }
                }

                BlackListType.TOPIC -> {
                    if (blackListRepo.checkTopic(data)) {
                        withContext(Dispatchers.Main) { toast() }
                    } else {
                        blackListRepo.insertTopic(data)
                    }
                }
            }
        }
    }

    private fun toast() {
        toastText = "已存在"
    }

    fun reset() {
        toastText = null
    }

    fun insertList(list: List<StringEntity>) {
        viewModelScope.launch(Dispatchers.IO) {
            when (type) {
                BlackListType.USER -> blackListRepo.insertUidList(list)
                BlackListType.TOPIC -> blackListRepo.insertTopicList(list)
            }
        }
    }

    fun parseImportJson(rawJson: String): Result<List<String>> = parseImportJsonStatic(rawJson)

    companion object {
        private val SHARED_GSON = Gson()

        fun parseImportJsonStatic(rawJson: String): Result<List<String>> {
            return runCatching {
                val parsed = SHARED_GSON.fromJson(rawJson, Array<String?>::class.java)
                    ?: throw IllegalArgumentException("备份文件内容为空或格式无效")
                parsed.asSequence()
                    .filterNotNull()
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                    .distinct()
                    .toList()
            }
        }
    }

}