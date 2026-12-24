package com.example.c001apk.compose.ui.feed.reply

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.c001apk.compose.logic.model.HomeFeedResponse
import com.example.c001apk.compose.logic.model.OSSUploadPrepareModel
import com.example.c001apk.compose.logic.model.OSSUploadPrepareResponse
import com.example.c001apk.compose.logic.model.StringEntity
import com.example.c001apk.compose.logic.repository.NetworkRepo
import com.example.c001apk.compose.logic.repository.RecentEmojiRepo
import com.google.gson.Gson
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
open class ReplyViewModel @Inject constructor(
    private val recentEmojiRepo: RecentEmojiRepo,
    private val networkRepo: NetworkRepo
) : ViewModel() {

    internal open val ioDispatcher: CoroutineDispatcher
        get() = Dispatchers.IO

    internal open val vmScope: CoroutineScope
        get() = viewModelScope

    val recentList = recentEmojiRepo.loadAllListFlow()

    var isInit = true
    var type: String? = null
    var rid: String? = null

    var responseData: HomeFeedResponse.Data? = null
    var toastText = MutableStateFlow<String?>(null)
        private set

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()
    private var submitJob: Job? = null

    internal suspend fun awaitSubmitIdle() {
        submitJob?.join()
    }

    fun resetToast() {
        toastText.value = null
    }

    var replyAndFeedData = HashMap<String, String>()
    fun onPostReply() {
        if (!_isSubmitting.compareAndSet(false, true)) return
        val payload = HashMap(replyAndFeedData)
        val reqRid = rid.toString()
        val reqType = type.toString()
        submitJob = vmScope.launch(ioDispatcher) {
            try {
                networkRepo.postReply(payload, reqRid, reqType)
                    .collect { result ->
                        val response = result.getOrNull()
                        if (response != null) {
                            if (response.data != null) {
                                responseData = response.data
                                postFinished.value = true
                            } else {
                                toastText.value = response.message
                                if (NetworkRepo.isCaptchaError(response.error, response.messageStatus)) {
                                    onGetValidateCaptcha()
                                }
                            }
                        } else {
                            toastText.value = result.exceptionOrNull()?.message ?: "response is null"
                            result.exceptionOrNull()?.printStackTrace()
                        }
                    }
            } finally {
                _isSubmitting.value = false
            }
        }
    }

    var requestValidateData: HashMap<String, String?> = HashMap()
    fun onPostRequestValidate() {
        val payload = HashMap(requestValidateData)
        vmScope.launch(ioDispatcher) {
            networkRepo.postRequestValidate(payload)
                .collect { result ->
                    val response = result.getOrNull()
                    if (response != null) {
                        if (response.data != null) {
                            toastText.value = response.data.count
                            if (response.data.count == "验证通过") {
                                if (type == "createFeed")
                                    onPostCreateFeed()
                                else
                                    onPostReply()
                            }
                        } else if (response.message != null) {
                            toastText.value = response.message
                            if (response.message == "请输入正确的图形验证码") {
                                onGetValidateCaptcha()
                            }
                        }
                    } else {
                        toastText.value = result.exceptionOrNull()?.message ?: "response is null"
                        result.exceptionOrNull()?.printStackTrace()
                    }
                }
        }
    }


    var captchaImg = MutableStateFlow<Bitmap?>(null)
        private set

    fun resetCaptcha() {
        captchaImg.value = null
    }

    private fun onGetValidateCaptcha() {
        vmScope.launch(ioDispatcher) {
            networkRepo.getValidateCaptcha("/v6/account/captchaImage?t=${System.currentTimeMillis() / 1000}&w=270&h=113")
                .collect { result ->
                    val response = result.getOrNull()
                    if (response != null) {
                        val bitmap = response.body()?.use { body ->
                            BitmapFactory.decodeStream(body.byteStream())
                        }
                        captchaImg.value = bitmap
                    } else {
                        toastText.value = result.exceptionOrNull()?.message ?: "response is null"
                        result.exceptionOrNull()?.printStackTrace()
                    }
                }
        }
    }

    var postFinished = MutableStateFlow(false)
    fun onPostCreateFeed() {
        if (!_isSubmitting.compareAndSet(false, true)) return
        val payload = HashMap(replyAndFeedData)
        submitJob = vmScope.launch(ioDispatcher) {
            try {
                networkRepo.postCreateFeed(payload)
                    .collect { result ->
                        val response = result.getOrNull()
                        if (response != null) {
                            if (response.data?.id != null) {
                                postFinished.value = true
                            } else {
                                toastText.value = response.message
                                if (NetworkRepo.isCaptchaError(response.error, response.messageStatus)) {
                                    onGetValidateCaptcha()
                                }
                            }
                        } else {
                            toastText.value = result.exceptionOrNull()?.message ?: "response is null"
                            result.exceptionOrNull()?.printStackTrace()
                        }
                    }
            } finally {
                _isSubmitting.value = false
            }
        }
    }

    var size = 0
    var last: String? = null
    fun updateRecentEmoji(data: String) {
        viewModelScope.launch(Dispatchers.IO) {
            if (recentEmojiRepo.checkEmoji(data)) {
                recentEmojiRepo.updateEmoji(data)
            } else {
                if (size == 27)
                    last?.let {
                        recentEmojiRepo.updateEmoji(it, data)
                    }
                else
                    recentEmojiRepo.insertEmoji(StringEntity(data))
            }
        }
    }

    fun deleteAll() {
        viewModelScope.launch(Dispatchers.IO) {
            recentEmojiRepo.deleteAll()
        }
    }

    var uploadImage = MutableStateFlow<OSSUploadPrepareResponse.Data?>(null)
        private set

    fun resetUpload() {
        uploadImage.value = null
    }

    fun onPostOSSUploadPrepare(imageList: List<OSSUploadPrepareModel>) {
        val ossUploadPrepareData = hashMapOf(
            "uploadBucket" to "image",
            "uploadDir" to "feed",
            "is_anonymous" to "0",
            "uploadFileList" to SHARED_GSON.toJson(imageList),
            "toUid" to ""
        )
        viewModelScope.launch(Dispatchers.IO) {
            networkRepo.postOSSUploadPrepare(ossUploadPrepareData)
                .collect { result ->
                    val data = result.getOrNull()
                    if (data != null) {
                        if (data.message != null) {
                            toastText.value = data.message
                        } else if (data.data != null) {
                            uploadImage.value = data.data
                        }
                    } else {
                        toastText.value = result.exceptionOrNull()?.message ?: "response is null"
                        result.exceptionOrNull()?.printStackTrace()
                    }
                }
        }
    }

    companion object {
        private val SHARED_GSON = Gson()
    }

}