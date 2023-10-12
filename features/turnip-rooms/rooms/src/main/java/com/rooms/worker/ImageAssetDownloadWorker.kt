package com.rooms.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.media.MediaScannerConnection
import android.os.Build
import android.os.Environment
import android.util.Log
import android.webkit.MimeTypeMap
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.example.rooms_ui.R
import com.example.turnip_media_creator.view.AssetUtil
import com.rooms.network.remote.ApiClient
import gg.turnip.streamer.network.remote.DownloadResponseHandler
import gg.turnip.streamer.network.remote.ResponseHandler
import kotlinx.coroutines.*
import okhttp3.ResponseBody
import java.io.File
import java.io.FileOutputStream

class ImageAssetDownloadWorker(
    val appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    private val notificationManager = appContext.getSystemService(NotificationManager::class.java)
    private val scope = CoroutineScope(coroutineContext)
    var result : Deferred<Unit?> ? = null

    var url : String? = null
    var tag : String? = null

    val overlayFile = AssetUtil.getZapOverlayDirectory(applicationContext)


    private val notificationBuilder = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_image_upload_icon)
        .setContentTitle("Downloading overlays")

    private val apiClient = ApiClient(appContext)


    override suspend fun doWork(): Result {
        Log.d(TAG, "Start job")
        createNotificationChannel()
        url = inputData.getString("url")
        tag = inputData.getString("tag")

        notificationBuilder.setContentTitle("Downloading Overlay")
        val notification = notificationBuilder.build()
        val foregroundInfo = ForegroundInfo(NOTIFICATION_ID, notification)
        setForeground(foregroundInfo)
        result = scope.async {
            downloadAndSaveImage(url ?: "",tag)
        }
        return Result.success()
    }


    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationChannel = notificationManager?.getNotificationChannel(CHANNEL_ID)
            if (notificationChannel == null) {
                notificationManager?.createNotificationChannel(
                    NotificationChannel(
                        CHANNEL_ID, TAG, NotificationManager.IMPORTANCE_LOW
                    )
                )
            }
        }
    }

    companion object {

        const val TAG = "AssetDownloadWorker"
        const val NOTIFICATION_ID = 41
        const val CHANNEL_ID = "Job progress"
        const val ARG_PROGRESS = "Progress"
        const val ARG_WORK_TYPE = "work_type"
    }

    suspend fun downloadAndSaveImage(fileUrl: String, tag: String?) {
        fileUrl.let {
            try {
                Log.d(TAG, "download overlay")
                val extension = MimeTypeMap.getFileExtensionFromUrl(it)
                Log.d("WorkerProgress", "Sent 50")

                DownloadResponseHandler(apiClient.downloadFile(it.split("?")[0])).handleResponse(
                    appContext
                )?.let {
                    saveImageToDevice(it, extension,tag)

                }
            } catch (e: java.lang.Exception) {
                Log.d("Exception ", "${e.printStackTrace()}")
            }
        }
    }

    suspend fun saveImageToDevice(body: ResponseBody, extension: String, tag: String?) {
        val outputFile = File(
            overlayFile, "${tag}.${extension}"
        )

        if (outputFile.parentFile.exists().not()) {
            outputFile.parentFile.mkdirs()
        }
        Log.d(TAG, "${outputFile.absoluteFile}")

        val inputStream = body.byteStream()
        val fileOut = FileOutputStream(outputFile)
        fileOut.use { output ->
            val buffer = ByteArray(4 * 1024)
            var read: Int
            while (inputStream.read(buffer).also { read = it } != -1) {
                output.write(buffer, 0, read)
            }
            output.flush()
        }

        setProgress(workDataOf(ARG_WORK_TYPE to "image",ARG_PROGRESS to 100))


        MediaScannerConnection.scanFile(
            appContext, arrayOf(outputFile.canonicalPath.toString()),
            Array(1) { "image/*" }, null
        )
    }


}