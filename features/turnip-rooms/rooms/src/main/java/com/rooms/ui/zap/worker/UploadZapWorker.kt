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
import kotlin.coroutines.CoroutineContext


class UploadZapWorker(
    val appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params), LifecycleOwner {

    companion object {
        const val TAG = "UploadZapWorker"
        const val ARG_PROGRESS = "zap_upload_progress"
        const val POSTED_ZAP_ID = "posted_zap_id"
        const val ARG_WORK_TYPE = "work_type"
        const val CLUB_ID = "club_id"
        const val PARENT_ZAP_ID = "parent_zap_id"
        const val FILE_URI = "file_uri"
        const val CONTENT_TYPE = "content_type"
    }

    private var finalWorkUpdate: Data? = null

    private lateinit var imageUploadResult: Deferred<Unit>
    private lateinit var result: Deferred<Unit>
    var clubId: String? = null
    var parentZapId: String? = null
    var workType: String? = null
    var contentType: String? = null
    var fileUri: String? = null
    private lateinit var repository: ApiClient
    private val scope = CoroutineScope(coroutineContext)
    private val notificationManager = appContext.getSystemService(NotificationManager::class.java)
    private var zapEventTrackerHelper : ZapEventTrackerHelper? = null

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
        when (contentType) {
            "video" -> {
                result = scope.async {
                    getUploadUrlForzap(
                        appContext,
                        ZapBackUploadUrlRequest(RoomMediaUtil.getFileMimeType(fileUri?.toUri(),appContext), RoomMediaUtil.getFileSize(fileUri?.toUri(),appContext), "zap", clubId!!)
                    )
                }
            }
            "image" -> {
                result = scope.async {
                    getUploadUrlForzap(
                        appContext,
                        ZapBackUploadUrlRequest(RoomMediaUtil.getFileMimeType(fileUri?.toUri(),appContext), RoomMediaUtil.getFileSize(fileUri?.toUri(),appContext), "zap", clubId!!)
                    )
                }

            }
        }
        result.await()
        delay(4000)
        return Result.success()
    }


    suspend fun getUploadUrlForzap(
        context: Context,
        zapBackUploadRequest: ZapBackUploadUrlRequest?
    ) {
        try {
            postUploadStatus(0,null)
            zapBackUploadRequest?.let {
                val response = ResponseHandler(
                    repository.getUploadUrlForZapBack(zapBackUploadRequest)
                ).handleResponse(context)
                response?.let {
                    postUploadStatus(5,null)
                    Log.d(TAG, it.toString())
                    when (contentType) {
                        "video" -> {
                            imageUploadResult = scope.async {
                                uploadImage(
                                    it.data?.uploadUrl ?: "",
                                    File(fileUri),
                                    appContext
                                )
                            }
                        }
                        "image" -> {
                            imageUploadResult = scope.async {
                                uploadImage(
                                    it.data?.uploadUrl ?: "",
                                    File(
                                        RoomMediaUtil.getFilePath(
                                            Uri.parse(fileUri!!),
                                            appContext
                                        )
                                    ),
                                    appContext
                                )
                            }
                        }
                    }

                    when (workType) {
                        "post_zap_back" -> {
                            postZapBack(
                                PostZapBackRequest(
                                    PostZapBackRequestBody(
                                        contentType ?: "",
                                        it.data?.uploadUrl?.split("?")?.get(0),
                                        it.data?.uploadUrlThumbnail?.split("?")?.get(0),
                                        parentZapId = parentZapId
                                    )
                                ), appContext
                            )
                        }
                        "post_zap" -> {
                            postNewZap(
                                PostNewZapRequest(
                                    PostNewZapRequestBody(
                                        contentType ?: "",
                                        fileUrl = it.data?.uploadUrl?.split("?")?.get(0),
                                        fileThumbnailUrl = it.data?.uploadUrlThumbnail?.split("?")
                                            ?.get(0)
                                    )
                                ), appContext
                            )
                        }
                    }
                }


                coroutineContext.job.invokeOnCompletion {
                    Log.d(TAG, "getUploadUrlForzap: invokeOnCompletion $it")
                    if (it is CancellationException) {
                        scope.cancel( cause = it, message = "Cancelled by user action")
                    }
                }

            }
        } catch (e: Exception) {
            Log.d(TAG, "${e.message}")
        }
        Log.d(TAG, "getuploadUrl fun retunring")
    }

    private suspend fun postZapBack(postZapBackRequest: PostZapBackRequest, context: Context) {
        val zapBackResponse = ResponseHandler(
            repository.postZapBack(
                postZapBackRequest
            )
        ).handleResponse(context)
        val data = zapBackResponse as PostZapBackResponse
        val zapBackDetails = data.data as ZapBackDetails
        zapEventTrackerHelper?.trackPostNewZap(zapBackDetails._id,
            ZapType.ZAPBACK.toString(),zapBackDetails.parentZapId)
        postUploadStatus(100,data.data._id)
    }

    suspend fun postUploadStatus(completion : Int, id : String?) {
        finalWorkUpdate = workDataOf(ARG_PROGRESS to completion, POSTED_ZAP_ID to id)
        finalWorkUpdate?.let {
            setProgress(it)
        }
    }

    private suspend fun postNewZap(postNewZapRequest: PostNewZapRequest, context: Context) {
        val postZapResponse = ResponseHandler(
            repository.postNewZap(
                postNewZapRequest
            )
        ).handleResponse(context)
        val data = postZapResponse as PostNewZapResponse
        zapEventTrackerHelper?.trackPostNewZap(data.data._id, ZapType.ORIGINAL.toString(),null)

        postUploadStatus(100,data.data._id)

    }

    suspend fun uploadImage(uploadUrl: String, imageFile: File, context: Context) {

        repository.uploadImage(
            uploadUrl,
            NewProgressRequestBody(imageFile,RoomMediaUtil.getFileMimeType(fileUri?.toUri(),appContext),object : NewProgressRequestBody.UploadCallbacks {
                override fun onProgressUpdate(percentage: Int) {
                    Log.d(TAG, "onProgressUpdate: $percentage")
                    scope.launch {
                        withContext(Dispatchers.Main) {
                            postUploadStatus(percentage, null)
                        }
                    }
                }

                override fun onError() {
                    TODO("Not yet implemented")
                }

                override fun onFinish() {
                    TODO("Not yet implemented")
                }

            })
        )
    }

    fun getRequestBodyForZapUpload(
        context: Context,
        imageUri: Uri?,
        reason: String,
        clubId: String
    ): ZapBackUploadUrlRequest? {
        try {
            imageUri?.let {

                return ZapBackUploadUrlRequest(RoomMediaUtil.getFileMimeType(fileUri?.toUri(),appContext), RoomMediaUtil.getFileSize(fileUri?.toUri(),appContext), reason, clubId)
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