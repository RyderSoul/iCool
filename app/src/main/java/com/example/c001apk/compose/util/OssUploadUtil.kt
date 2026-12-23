package com.example.c001apk.compose.util

import android.content.Context
import android.net.Uri
import android.util.Base64
import android.util.Log
import com.alibaba.sdk.android.oss.ClientConfiguration
import com.alibaba.sdk.android.oss.ClientException
import com.alibaba.sdk.android.oss.OSSClient
import com.alibaba.sdk.android.oss.ServiceException
import com.alibaba.sdk.android.oss.callback.OSSCompletedCallback
import com.alibaba.sdk.android.oss.common.OSSLog
import com.alibaba.sdk.android.oss.common.auth.OSSStsTokenCredentialProvider
import com.alibaba.sdk.android.oss.internal.OSSAsyncTask
import com.alibaba.sdk.android.oss.model.ObjectMetadata
import com.alibaba.sdk.android.oss.model.PutObjectRequest
import com.alibaba.sdk.android.oss.model.PutObjectResult
import com.example.c001apk.compose.logic.model.OSSUploadPrepareResponse
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger

/**
 * Created by bggRGjQaUbCoE on 2024/5/7
 */
object OssUploadUtil {

    internal fun dispatchBatchUploads(
        totalCount: Int,
        onAllSuccess: (Int) -> Unit,
        onFailureOnce: () -> Unit,
        onDispatchError: (Throwable) -> Unit = {},
        startTask: (index: Int, onTaskSuccess: () -> Unit, onTaskFailure: () -> Unit) -> (() -> Unit)?,
    ) {
        if (totalCount <= 0) {
            onFailureOnce()
            return
        }
        val completedCount = AtomicInteger(0)
        val hasFailed = AtomicBoolean(false)
        val notifyFailureOnce: () -> Unit = {
            if (hasFailed.compareAndSet(false, true)) {
                onFailureOnce()
            }
        }
        val cancelHandles = ArrayList<() -> Unit>(totalCount)
        try {
            for (index in 0 until totalCount) {
                if (hasFailed.get()) return
                val cancelHandle = startTask(
                    index,
                    {
                        if (!hasFailed.get() && completedCount.incrementAndGet() == totalCount) {
                            onAllSuccess(totalCount - 1)
                        }
                    },
                    {
                        notifyFailureOnce()
                    },
                )
                if (cancelHandle != null) {
                    cancelHandles.add(cancelHandle)
                }
            }
        } catch (e: CancellationException) {
            cancelHandles.forEach { runCatching { it() } }
            throw e
        } catch (e: Throwable) {
            cancelHandles.forEach { runCatching { it() } }
            notifyFailureOnce()
            onDispatchError(e)
        }
    }

    suspend fun ossUpload(
        context: Context,
        responseData: OSSUploadPrepareResponse.Data,
        uriList: List<Uri>,
        typeList: List<String>,
        md5List: List<ByteArray?>,
        iOnSuccess: (Int) -> Unit,
        iOnFailure: () -> Unit,
        closeDialog: () -> Unit,
    ) {
        val hasFailed = AtomicBoolean(false)
        val notifyFailureOnce: () -> Unit = {
            if (hasFailed.compareAndSet(false, true)) {
                iOnFailure()
            }
        }
        try {
            val totalCount = minOf(uriList.size, responseData.fileInfo.size, typeList.size, md5List.size)
            if (totalCount <= 0 || md5List.take(totalCount).any { it == null }) {
                withContext(Dispatchers.Main) {
                    closeDialog()
                }
                notifyFailureOnce()
                return
            }

            val accessKeyId = responseData.uploadPrepareInfo.accessKeyId
            val accessKeySecret = responseData.uploadPrepareInfo.accessKeySecret
            val securityToken = responseData.uploadPrepareInfo.securityToken

            val endPoint = responseData.uploadPrepareInfo.endPoint.replace("https://", "")
            val bucket = responseData.uploadPrepareInfo.bucket
            val callbackUrl = responseData.uploadPrepareInfo.callbackUrl

            val conf = ClientConfiguration()
            conf.connectionTimeout = 5 * 60 * 1000
            conf.socketTimeout = 5 * 60 * 1000
            conf.maxConcurrentRequest = 5
            conf.maxErrorRetry = 2
            if (com.example.c001apk.compose.BuildConfig.DEBUG) {
                OSSLog.enableLog()
            }
            val credentialProvider = OSSStsTokenCredentialProvider(
                accessKeyId,
                accessKeySecret,
                securityToken
            )
            val oss = OSSClient(context.applicationContext, endPoint, credentialProvider, conf)

            var dispatchFailure: Throwable? = null
            dispatchBatchUploads(
                totalCount = totalCount,
                onAllSuccess = iOnSuccess,
                onFailureOnce = notifyFailureOnce,
                onDispatchError = { dispatchFailure = it },
            ) { index, onTaskSuccess, onTaskFailure ->
                val uri = uriList[index]
                val fileInfo = responseData.fileInfo[index]
                val mimeType = typeList[index]
                val md5Bytes = md5List[index]!!
                val put = PutObjectRequest(
                    bucket,
                    fileInfo.uploadFileName,
                    uri
                )
                val metadata = ObjectMetadata()
                metadata.contentType = mimeType
                metadata.contentMD5 = Base64.encodeToString(md5Bytes, Base64.DEFAULT).trim()
                metadata.setHeader(
                    "x-oss-callback",
                    "eyJjYWxsYmFja0JvZHlUeXBlIjoiYXBwbGljYXRpb25cL2pzb24iLCJjYWxsYmFja0hvc3QiOiJhcGkuY29vbGFway5jb20iLCJjYWxsYmFja1VybCI6Imh0dHBzOlwvXC9hcGkuY29vbGFway5jb21cL3Y2XC9jYWxsYmFja1wvbW9iaWxlT3NzVXBsb2FkU3VjY2Vzc0NhbGxiYWNrP2NoZWNrQXJ0aWNsZUNvdmVyUmVzb2x1dGlvbj0wJnZlcnNpb25Db2RlPTIxMDIwMzEiLCJjYWxsYmFja0JvZHkiOiJ7XCJidWNrZXRcIjoke2J1Y2tldH0sXCJvYmplY3RcIjoke29iamVjdH0sXCJoYXNQcm9jZXNzXCI6JHt4OnZhcjF9fSJ9"
                )
                metadata.setHeader("x-oss-callback-var", "eyJ4OnZhcjEiOiJmYWxzZSJ9")
                put.metadata = metadata
                put.callbackParam = object : HashMap<String, String>() {
                    init {
                        put("callbackUrl", callbackUrl)
                        put("callbackHost", Uri.parse(callbackUrl).host ?: "developer.coolapk.com")
                        put("callbackBodyType", "application/json")
                        put("callbackBody", "filename=${fileInfo.name}")
                    }
                }
                val task: OSSAsyncTask<PutObjectResult>? = oss.asyncPutObject(
                    put,
                    OSSCallBack(
                        iOnSuccess = onTaskSuccess,
                        iOnFailure = onTaskFailure,
                    )
                )
                task?.let { { it.cancel() } }
            }
            dispatchFailure?.let { e ->
                withContext(Dispatchers.Main) {
                    closeDialog()
                    e.message?.let { context.makeToast(it) }
                }
                e.printStackTrace()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            notifyFailureOnce()
            withContext(Dispatchers.Main) {
                closeDialog()
                e.message?.let { context.makeToast(it) }
            }
            e.printStackTrace()
        }
    }

    class OSSCallBack(
        private val iOnSuccess: () -> Unit,
        private val iOnFailure: () -> Unit,
    ) : OSSCompletedCallback<PutObjectRequest?, PutObjectResult?> {
        override fun onSuccess(
            request: PutObjectRequest?,
            result: PutObjectResult?
        ) {
            iOnSuccess()
        }

        override fun onFailure(
            request: PutObjectRequest?,
            clientException: ClientException?,
            serviceException: ServiceException?
        ) {
            iOnFailure()
            // Request exception
            if (clientException != null) {
                // Local exception, such as a network exception
                Log.i("OSSUpload", "uploadFailed: clientException: ${clientException.message}")
                clientException.printStackTrace()
            }
            if (serviceException != null) {
                // Service exception
                Log.i("OSSUpload", "OSSUpload: serviceException: ${serviceException.message}")
                Log.i("OSSUpload", "ErrorCode=" + serviceException.errorCode)
                Log.i("OSSUpload", "RequestId=" + serviceException.requestId)
                Log.i("OSSUpload", "HostId=" + serviceException.hostId)
                Log.i("OSSUpload", "RawMessage=" + serviceException.rawMessage)
            }
        }
    }
}