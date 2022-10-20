package com.rooms.ui.zap.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.media.ThumbnailUtils
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.lifecycle.*
import androidx.work.*
import com.example.rooms_ui.R
import com.rooms.network.data.zap.*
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
    private val apiClient = ApiClient(appContext)
    private val job = Job()
    private lateinit var repository: ApiClient
    private val scope = CoroutineScope(mCoroutineContext)
    private val mCoroutineContext: CoroutineContext get() = Job() + Dispatchers.Default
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
                        ZapBackUploadUrlRequest("video/mp4", 5242880, "zap", clubId!!)
                    )
                }
            }
            "image" -> {
                result = scope.async {
                    getUploadUrlForzap(
                        appContext,
                        ZapBackUploadUrlRequest("image/jpeg", 5242880, "zap", clubId!!)
                    )
                }

            }
        }


        result.await()
        delay(2000)
//        finalWorkUpdate?.let {
        return Result.success()
//        }
//        return Result.failure()
    }


    suspend fun getUploadUrlForzap(
        context: Context,
        zapBackUploadRequest: ZapBackUploadUrlRequest?
    ) {
        try {
            zapBackUploadRequest?.let {
                val response = ResponseHandler(
                    repository.getUploadUrlForZapBack(zapBackUploadRequest)
                ).handleResponse(context)
                response?.let {
                    Log.d("uploadZapWorker", it.toString())
                    val bitmap = fileUri
                    var thumbnailBitmapFile: File? = null
                    when (contentType) {
                        "video" -> {
                            val highResThumbnailBitmapFile =
                                ThumbnailUtils.createVideoThumbnail(
                                    fileUri!!,
                                    MediaStore.Video.Thumbnails.MINI_KIND
                                )

                            thumbnailBitmapFile = RoomMediaUtil.bitmapToFile(
                                highResThumbnailBitmapFile!!,
                                "${it.data?.requestId}",
                                appContext
                            )
                            imageUploadResult = scope.async {
                                uploadImage(
                                    it.data?.uploadUrl ?: "",
                                    File(bitmap),
                                    appContext
                                )
                            }
//                             thumbnailBitmapFile =
//                                RoomMediaUtil.scaleBitmap(Uri.parse(highResThumbnailBitmapFile!!), 1024 * 8, appContext)
                        }
                        "image" -> {
                            thumbnailBitmapFile =
                                RoomMediaUtil.scaleBitmap(Uri.parse(bitmap!!), 1024 * 8, appContext)
                            imageUploadResult = scope.async {
                                uploadImage(
                                    it.data?.uploadUrl ?: "",
                                    File(
                                        RoomMediaUtil.getFilePath(
                                            Uri.parse(bitmap!!),
                                            appContext
                                        )
                                    ),
                                    appContext
                                )
                            }
                        }
                    }

                    val thumbnailUploadResult = scope.async {
                        thumbnailBitmapFile?.let { it1 ->
                            scope.launch {
                                uploadThumbnailImage(
                                    it.data?.uploadUrlThumbnail ?: "",
                                    it1,
                                    appContext
                                )
                            }
                        }
                    }



                    imageUploadResult.await()
                    thumbnailUploadResult.await()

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

            }
        } catch (e: Exception) {
            Log.d("Exclusive", "${e.message}")
        }
        Log.d("uploadZapWorker", "getuploadUrl fun retunring")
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

        finalWorkUpdate = workDataOf(ARG_PROGRESS to 100, POSTED_ZAP_ID to data.data._id)
        finalWorkUpdate?.let {
            setProgress(it)
        }
//        }
//        delay(1000)
    }

    private suspend fun postNewZap(postNewZapRequest: PostNewZapRequest, context: Context) {
        val postZapResponse = ResponseHandler(
            repository.postNewZap(
                postNewZapRequest
            )
        ).handleResponse(context)
        val data = postZapResponse as PostNewZapResponse
        zapEventTrackerHelper?.trackPostNewZap(data.data._id, ZapType.ORIGINAL.toString(),null)

        finalWorkUpdate =
            workDataOf(ARG_PROGRESS to 100, POSTED_ZAP_ID to data.data._id)
        finalWorkUpdate?.let {
            setProgress(it)
        }
//        setProgress(lastUpdate)
//        delay(1000)
//        setProgress(lastUpdate)

    }

    suspend fun uploadThumbnailImage(
        uploadUrl: String,
        imageFile: File,
        context: Context
    ) {
        val data = ResponseHandler(
            repository.uploadImageChat(
                uploadUrl,
                imageFile
            )
        ).handleResponse(context)
    }

    suspend fun uploadImage(uploadUrl: String, imageFile: File, context: Context) {
        ResponseHandler(
            repository.uploadImageChat(
                uploadUrl,
                imageFile
            )
        ).handleResponse(context)
    }

    fun getRequestBodyForZapUpload(
        context: Context,
        imageUri: Uri?,
        reason: String,
        clubId: String
    ): ZapBackUploadUrlRequest? {
        try {
            imageUri?.let {
                val mimeType = context.contentResolver.getType(imageUri)
                val size = context.contentResolver.query(imageUri, null, null, null, null)
                    ?.use { cursor ->
                        val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                        cursor.moveToFirst()
                        cursor.getLong(sizeIndex)
                    }
                return ZapBackUploadUrlRequest(mimeType ?: "", 5000000, reason, clubId)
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