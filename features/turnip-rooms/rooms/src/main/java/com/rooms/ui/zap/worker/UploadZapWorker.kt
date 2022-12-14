package com.rooms.ui.zap.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.net.toUri
import androidx.lifecycle.*
import androidx.work.*
import com.example.rooms_ui.R
import com.rooms.network.data.zap.*
import com.rooms.network.data.zap.upload.NewProgressRequestBody
import com.rooms.network.remote.ApiClient
import com.rooms.ui.zap.ZapEventTrackerHelper
import com.rooms.ui.zap.adapter.ZapType
import com.rooms.util.RoomMediaUtil
import com.rooms.worker.FileDownloadWorker
import gg.turnip.streamer.network.remote.ResponseHandler
import kotlinx.coroutines.*
import java.io.File


const val FETCH_URL_WEIGHTAGE = 10
const val POST_ZAP_WEIGHTAGE = 10

class UploadZapWorker(
    val appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params), LifecycleOwner {

    companion object {
        const val TAG = "UploadZapWorker"
        const val ARG_PROGRESS = "zap_upload_progress"
        const val POSTED_ZAP_ID = "posted_zap_id"
        const val FILE_URI = "file_uri"
        const val ARG_WORK_TYPE = "work_type"
        const val CLUB_ID = "club_id"
        const val PARENT_ZAP_ID = "parent_zap_id"
        const val CONTENT_TYPE = "content_type"
        const val POST_ZAP_BACK = "post_zap_back"
    }

    private var finalWorkUpdate: Data? = null
    var clubId: String? = null
    var parentZapId: String? = null
    var workType: String? = null
    var contentType: String? = null
    var fileUri: String? = null
    var zapId: String? = null

    private lateinit var repository: ApiClient
    private val scope = CoroutineScope(coroutineContext)
    private val notificationManager = appContext.getSystemService(NotificationManager::class.java)
    private var zapEventTrackerHelper: ZapEventTrackerHelper? = null

    var retryAttempts = 2

    val getUploadUrlForzap: LiveData<ZapImageUploadUrlResponse>
        get() = _getUploadUrlForzap
    private val _getUploadUrlForzap =
        MutableLiveData<ZapImageUploadUrlResponse>()
    private lateinit var lifecycleRegistry: LifecycleRegistry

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
        clubId = inputData.getString("club_id")
        fileUri = inputData.getString("image_uri")
        parentZapId = inputData.getString(PARENT_ZAP_ID)
        workType = inputData.getString(ARG_WORK_TYPE)
        contentType = inputData.getString(CONTENT_TYPE)
        notificationBuilder.setContentTitle("Uploading Zap")
        val notification = notificationBuilder.build()
        val foregroundInfo = ForegroundInfo(FileDownloadWorker.NOTIFICATION_ID, notification)
        setForeground(foregroundInfo)

        return getUploadUrlForZap(
            appContext,
            ZapBackUploadUrlRequest(
                RoomMediaUtil.getFileMimeType(fileUri?.toUri(), appContext),
                RoomMediaUtil.getFileSize(fileUri?.toUri(), appContext),
                "zap",
                clubId!!
            )
        )
    }


    suspend fun getUploadUrlForZap(
        context: Context,
        zapBackUploadRequest: ZapBackUploadUrlRequest?
    ): Result {
        try {
            postUploadStatus(0)
            zapBackUploadRequest?.let {
                val response = ResponseHandler(
                    repository.getUploadUrlForZapBack(zapBackUploadRequest)
                ).handleResponse(context)?.data

                if (response == null) {
                    if (retryAttempts > 0 && isStopped.not()) {
                        retryAttempts--
                        return getUploadUrlForZap(context, zapBackUploadRequest)
                    } else {
                        return getFailureResultData()
                    }
                } else {
                    postUploadStatus(FETCH_URL_WEIGHTAGE)
                }

                if (isStopped) {
                    return getFailureResultData()
                }

                val postResponse : Result = if (workType == POST_ZAP_BACK) {
                    postZapBack(
                        PostZapBackRequest(
                            PostZapBackRequestBody(
                                contentType ?: "",
                                response.uploadUrl?.split("?")?.get(0),
                                response.uploadUrlThumbnail?.split("?")?.get(0),
                                parentZapId = parentZapId
                            )
                        ), appContext
                    )
                } else {
                    postNewZap(
                        PostNewZapRequest(
                            PostNewZapRequestBody(
                                contentType ?: "",
                                fileUrl = response.uploadUrl?.split("?")?.get(0),
                                fileThumbnailUrl = response.uploadUrlThumbnail?.split("?")
                                    ?.get(0)
                            )
                        ), appContext
                    )
                }

                if (isStopped || postResponse == getFailureResultData()) {
                    return getFailureResultData()
                }

                return uploadImage(
                    response.uploadUrl ?: "",
                    File(RoomMediaUtil.getFilePath(Uri.parse(fileUri), appContext)!!),
                    appContext
                )

            }
        } catch (e: Exception) {
            Log.d(TAG, "${e.message}")
        }
        return getFailureResultData()
    }

    private suspend fun postZapBack(postZapBackRequest: PostZapBackRequest, context: Context) : Result{
        val zapBackResponse = ResponseHandler(
            repository.postZapBack(
                postZapBackRequest
            )
        ).handleResponse(context)
        if (zapBackResponse is PostZapBackResponse) {
            val zapBackDetails = zapBackResponse.data as ZapBackDetails
            zapEventTrackerHelper?.trackPostNewZap(
                zapBackDetails._id,
                ZapType.ZAPBACK.toString(), zapBackDetails.parentZapId
            )
            zapId = zapBackDetails._id
            postUploadStatus(POST_ZAP_WEIGHTAGE + FETCH_URL_WEIGHTAGE)
            return Result.success()
        } else {
            return if (retryAttempts > 0) {
                retryAttempts--
                postZapBack(postZapBackRequest,context)
            } else {
                getFailureResultData()
            }
        }

    }

    private suspend fun postNewZap(postNewZapRequest: PostNewZapRequest, context: Context) : Result {
        val postZapResponse = ResponseHandler(
            repository.postNewZap(
                postNewZapRequest
            )
        ).handleResponse(context)
        if (postZapResponse is PostNewZapResponse) {
            zapEventTrackerHelper?.trackPostNewZap(postZapResponse.data._id, ZapType.ORIGINAL.toString(), null)
            zapId = postZapResponse.data._id
            postUploadStatus(POST_ZAP_WEIGHTAGE + FETCH_URL_WEIGHTAGE)
            return Result.success()
        } else {
            return if (retryAttempts > 0) {
                retryAttempts--
                postNewZap(postNewZapRequest,context)
            } else {
                getFailureResultData()
            }
        }

    }

    private fun getFailureResultData() = Result.failure(workDataOf(ARG_PROGRESS to 0, FILE_URI to fileUri))

    suspend fun postUploadStatus(completion: Int) {
        finalWorkUpdate = workDataOf(ARG_PROGRESS to completion, POSTED_ZAP_ID to zapId)
        finalWorkUpdate?.let {
            setProgress(it)
        }
    }

    suspend fun uploadImage(uploadUrl: String, imageFile: File, context: Context) : Result {
        var success = true
         repository.uploadImage(
            uploadUrl,
            NewProgressRequestBody(
                imageFile,
                RoomMediaUtil.getFileMimeType(fileUri?.toUri(), appContext),
                object : NewProgressRequestBody.UploadCallbacks {
                    override fun onProgressUpdate(percentage: Int) {
                        Log.d(TAG, "onProgressUpdate: $percentage")
                        scope.launch {
                            withContext(Dispatchers.Main) {
                                postUploadStatus(percentage)
                            }
                        }
                    }

                    override fun onError() {
                        success = false
                    }

                    override fun onFinish() {
                        success = false
                    }

                })
        )
        return if (success) Result.success(workDataOf( POSTED_ZAP_ID to zapId)) else getFailureResultData()
    }

    fun getRequestBodyForZapUpload(
        context: Context,
        imageUri: Uri?,
        reason: String,
        clubId: String
    ): ZapBackUploadUrlRequest? {
        try {
            imageUri?.let {

                return ZapBackUploadUrlRequest(
                    RoomMediaUtil.getFileMimeType(
                        fileUri?.toUri(),
                        appContext
                    ), RoomMediaUtil.getFileSize(fileUri?.toUri(), appContext), reason, clubId
                )
            }
        } catch (e: Exception) {
            gg.turnip.streamer.utils.Log.e(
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