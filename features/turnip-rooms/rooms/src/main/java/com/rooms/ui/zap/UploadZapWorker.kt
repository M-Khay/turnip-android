package com.rooms.ui.zap

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.lifecycle.*
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.rooms_ui.R
import com.rooms.network.data.zap.*
import com.rooms.network.remote.ApiClient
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
        const val NOTIFICATION_ID = 89
        const val CHANNEL_ID = "Zap post progress"
        const val ARG_PROGRESS = "progress"
        const val ARG_WORK_TYPE = "work_type"
        private const val DELAY_DURATION = 100L // ms
    }

    var clubId: String? = null
    var parentZapId: String? = null
    var workType: String? = null
    var imageUri: String? = null
    private val apiClient = ApiClient(appContext)
    private val job = Job()
    private lateinit var repository: ApiClient
    private val scope = CoroutineScope(mCoroutineContext)
    private val mCoroutineContext: CoroutineContext get() = Job() + Dispatchers.Default
    private val notificationManager = appContext.getSystemService(NotificationManager::class.java)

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

        clubId = inputData.getString("club_id")
        imageUri = inputData.getString("image_uri")
        parentZapId = inputData.getString("parent_zap_id")
        workType = inputData.getString(ARG_WORK_TYPE)
        notificationBuilder.setContentTitle("Downloading Image")
        val notification = notificationBuilder.build()
        val foregroundInfo = ForegroundInfo(FileDownloadWorker.NOTIFICATION_ID, notification)
        setForeground(foregroundInfo)


        val result = scope.async {
            getUploadUrlForzap(
                appContext,
                ZapBackUploadUrlRequest("image/jpeg", 50000, "zap", clubId!!)
            )
        }

        result.await()
        Log.d("uploadZapWorker", "uploadZapWorker returned")
        return Result.success()
    }


    suspend fun getUploadUrlForzap(
        context: Context,
        zapBackUploadRequest: ZapBackUploadUrlRequest?
    ) {
//        scope.launch {
        try {
            zapBackUploadRequest?.let {
                val response = ResponseHandler(
                    repository.getUploadUrlForZapBack(zapBackUploadRequest)
                ).handleResponse(context)
                response?.let {
                    Log.d("uploadZapWorker", it.toString())
                    val bitmap = imageUri
                    val thumbnailBitmapFile =
                        RoomMediaUtil.scaleBitmap(Uri.parse(bitmap!!), 1024 * 8, appContext)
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

                    val imageUploadResult = scope.async {
                        uploadImage(
                            it.data?.uploadUrl ?: "",
                            File(RoomMediaUtil.getFilePath(Uri.parse(bitmap!!), appContext)),
                            appContext
                        )
                    }

                    imageUploadResult.await()
                    thumbnailUploadResult.await()

                    when (workType) {
                        "post_zap_back" -> {
                            postZapBack(
                                PostZapBackRequest(
                                    PostZapBackRequestBody(
                                        "image",
                                        clubId,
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
                                        clubId = clubId,
                                        imageUrl = it.data?.uploadUrl?.split("?")?.get(0),
                                        imageThumbnailUrl = it.data?.uploadUrlThumbnail?.split("?")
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
        val data = ResponseHandler(
            repository.postZapBack(
                postZapBackRequest
            )
        ).handleResponse(context)
        Log.d("uploadZapWorker", "PostZap Back fun returned")
        Log.d("uploadZapWorker", "${data.toString()}")
        val lastUpdate = workDataOf(ARG_PROGRESS to 100)

        setProgress(lastUpdate)
        delay(1000)
    }

    private suspend fun postNewZap(postNewZapRequest: PostNewZapRequest, context: Context) {
        val data = ResponseHandler(
            repository.postNewZap(
                postNewZapRequest
            )
        ).handleResponse(context)
        Log.d("uploadZapWorker", "PostZap Back fun returned")
        Log.d("uploadZapWorker", "${data.toString()}")
        val lastUpdate = workDataOf(ARG_PROGRESS to 100)

        setProgress(lastUpdate)
        delay(1000)
        setProgress(lastUpdate)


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
        val data = ResponseHandler(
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