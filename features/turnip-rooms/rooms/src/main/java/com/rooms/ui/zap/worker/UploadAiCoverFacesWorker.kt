package com.rooms.ui.zap.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.ForegroundInfo
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.anggrayudi.storage.file.mimeType
import com.example.rooms_ui.R
import com.example.turnip_media_creator.data.AICoverZapInfo
import com.example.turnip_media_creator.data.FaceUploadData
import com.google.gson.Gson
import com.rooms.network.data.zap.PostAiZapRequest
import com.rooms.network.data.zap.PostAiZapRequestBody
import com.rooms.network.data.zap.PostNewZapResponse
import com.rooms.network.data.zap.ZapBackUploadUrlRequest
import com.rooms.network.data.zap.ZapDetails
import com.rooms.network.data.zap.ZapImageUploadUrlResponse
import com.rooms.network.data.zap.upload.NewProgressRequestBody
import com.rooms.network.remote.ApiClient
import com.rooms.ui.zap.ZapEventTrackerHelper
import com.rooms.util.RoomMediaUtil.bitmapToFile
import com.rooms.util.RoomMediaUtil.bitmapToFileLocal
import com.rooms.worker.FileDownloadWorker
import gg.turnip.streamer.network.remote.ResponseHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.net.URI

class UploadAiCoverFacesWorker(
    val appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params), LifecycleOwner {

    companion object {
        const val TAG = "UploadAiCoverWorker"
        const val ARG_PROGRESS = "zap_upload_progress"
        const val POSTED_ZAP_ID = "posted_zap_id"
        const val CLUB_ID = "club_id"
    }

    var startTimestamp: Long? = null

    private var finalWorkUpdate: Data? = null

    private lateinit var repository: ApiClient
    private val scope = CoroutineScope(coroutineContext)
    private val notificationManager = appContext.getSystemService(NotificationManager::class.java)
    private var zapEventTrackerHelper: ZapEventTrackerHelper? = null

    var retryAttempts = 2
    private lateinit var lifecycleRegistry: LifecycleRegistry

    private var aiCoverInfo : AICoverZapInfo? = null
    private var clubId : String? = null
    var zapId: String? = null
    var parentZapId: String? = null


    override fun getLifecycle(): Lifecycle {
        return lifecycleRegistry
    }

    private val notificationBuilder =
        NotificationCompat.Builder(applicationContext, FileDownloadWorker.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_image_upload_icon)
            .setContentTitle("Uploading Zap")

    override suspend fun doWork(): Result {

        createNotificationChannel()
        repository = ApiClient(appContext.applicationContext)
        zapEventTrackerHelper = ZapEventTrackerHelper(appContext)
        notificationBuilder.setContentTitle("Uploading AI Cover")
        aiCoverInfo = Gson().fromJson(inputData.getString(UploadZapWorker.ATTRIBUTES), AICoverZapInfo::class.java)
        clubId = inputData.getString(CLUB_ID)
        parentZapId = inputData.getString(UploadZapWorker.PARENT_ZAP_ID)
        val notification = notificationBuilder.build()
        val foregroundInfo = ForegroundInfo(FileDownloadWorker.NOTIFICATION_ID, notification)
        setForeground(foregroundInfo)

        startTimestamp = System.currentTimeMillis()
        return uploadAllFaces(
            appContext
        )
    }

    val images : MutableMap<Int,Pair<Int,String>> = mutableMapOf()


    private suspend fun uploadAllFaces(
        context: Context
    ): Result {
        aiCoverInfo?.selectedFacePairs?.forEach { pair ->
            postUploadStatus(20)
            if (pair.first.url.isNotEmpty()) {
                images[pair.first.index] = Pair(pair.first.index,pair.first.url)
            } else {
                val file = File(pair.second)
                val response = repository.getUploadUrlForZapBack(getRequestBodyForFaceUpload(file)!!).body()
                if (response is ZapImageUploadUrlResponse) {
                    uploadImage(response.data?.uploadUrl!!,file ,pair.first.index)
                }
            }
        }
        Log.d(TAG, "uploadAllFaces: delayPre")
        onImageUploadFinished()
        return Result.success(workDataOf(ARG_PROGRESS to 80, UploadZapWorker.POSTED_ZAP_ID to zapId))
    }

    private suspend fun postAIZap(
        postAiZap: PostAiZapRequestBody,
        context: Context
    ): Result {
        Log.d(TAG, "postAIZap: ")
        val response = ResponseHandler(
            repository.postAIZap(
                postAiZap
            )
        ).handleResponse(context)
        return onResponseReceived(response)
    }

    private suspend fun onResponseReceived(response: PostNewZapResponse?): Result {
        val responseData = response?.data
        if (responseData  is ZapDetails) {
            zapId = responseData._id
            aiCoverInfo?.selectedFacePairs?.forEach {
                val file = File(it.second)
                if (file.exists()) {
                    file.delete()
                }
            }
            startTimestamp?.let {
                zapEventTrackerHelper?.trackPostNewZap(zapId ?: "", it, parentZapId,aiCoverInfo?.coverId,aiCoverInfo?.coverType,null,null, responseData.analytics)
            }
            return Result.success()
        } else {
            return if (retryAttempts > 0) {
                retryAttempts--
                uploadAllFaces(appContext)
            } else {
                getFailureResultData()
            }
        }
    }

    private fun getFailureResultData() =
        Result.failure(workDataOf(ARG_PROGRESS to 0))

    suspend fun postUploadStatus(value : Int) {
        finalWorkUpdate = workDataOf(ARG_PROGRESS to value, UploadZapWorker.POSTED_ZAP_ID to zapId)
        finalWorkUpdate?.let {
            setProgress(it)
        }
    }

    suspend fun uploadImage(
        uploadUrl: String,
        file: File,
        index: Int
    ): Result {
        Log.d(TAG, "uploadImage: ")
        var success = true
        repository.uploadImage(
            uploadUrl,
            NewProgressRequestBody(
                file,
                "image/jpeg",
                object : NewProgressRequestBody.UploadCallbacks {
                    override fun onProgressUpdate(percentage: Int) {
                        Log.d(TAG, "onProgressUpdate: $percentage")
                        if (images.get(index) == null) {
                            images.put(index,Pair(index, uploadUrl.split("?").get(0)))
                            scope.launch {
                                withContext(Dispatchers.Main) {
                                    postUploadStatus((60 * images.size/aiCoverInfo!!.selectedFacePairs.size))
                                }
                            }
                        }

                    }

                    override fun onError() {
                        success = false
                    }

                    override fun onFinish() {
                    }

                }, true)
        )
        return if (success) Result.success(workDataOf(POSTED_ZAP_ID to zapId)) else getFailureResultData()
    }

    private suspend fun onImageUploadFinished() {
        if (images.size == aiCoverInfo?.selectedFacePairs?.size) {
            val faceList : MutableList<FaceUploadData> = mutableListOf()
            aiCoverInfo?.selectedFacePairs?.forEach {
                it.first.url = images[it.first.index]!!.second
                faceList.add(it.first)
            }
            postAIZap(PostAiZapRequestBody(PostAiZapRequest(coverId = aiCoverInfo!!.coverId, faceList = faceList,
                parentZapId = parentZapId, type = if (parentZapId.isNullOrEmpty()) "zap" else "zapBack", coverType = aiCoverInfo!!.coverType)),appContext)
        }
    }

    private fun getRequestBodyForFaceUpload(
        file: File?
    ): ZapBackUploadUrlRequest? {
        try {
            return ZapBackUploadUrlRequest(
                file!!.mimeType ?: "image/jpeg", file.length(), "profileFace", clubId ?: ""
            )
        } catch (e: Exception) {
            Log.e(
                "ImageUtil",
                "getRequestBodyForUpload: ${e.localizedMessage}",
                e
            )
        }
        return null
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationChannel = notificationManager?.getNotificationChannel(
                FileDownloadWorker.CHANNEL_ID
            )
            if (notificationChannel == null) {
                notificationManager?.createNotificationChannel(
                    NotificationChannel(
                        FileDownloadWorker.CHANNEL_ID,
                        FileDownloadWorker.TAG,
                        NotificationManager.IMPORTANCE_LOW
                    )
                )
            }
        }
    }

}