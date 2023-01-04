package com.rooms.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.os.Environment
import android.util.Log
import android.webkit.MimeTypeMap
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.WorkerParameters
import com.example.rooms_ui.R
import com.rooms.database.TurnipRoomDatabaseClient
import com.rooms.network.remote.ApiClient
import gg.turnip.streamer.network.remote.ResponseHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import okhttp3.ResponseBody
import java.io.File
import java.io.FileOutputStream
import java.lang.Long

class ZapReactionDownloadWorker(
    val appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    private val notificationManager = appContext.getSystemService(NotificationManager::class.java)
    private val scope = CoroutineScope(coroutineContext)
    var result : Deferred<Unit?>? = null

    var id : String? = null
    var url : String? = null
    var tag : String? = null


    val filePath =
        Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM + File.separator + "Turnip Zap Reactions")
            .toString()
    val savedFiles =
        Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS )
            .toString()

    private val notificationBuilder = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_image_upload_icon)
        .setContentTitle("Downloading assets...")

    private val apiClient = ApiClient(appContext)


    override suspend fun doWork(): Result {
        Log.d(TAG, "Start job")
        createNotificationChannel()
        id = inputData.getString("id")
        url = inputData.getString("url")
        tag = inputData.getString("tag")

        val notification = notificationBuilder.build()
        val foregroundInfo = ForegroundInfo(NOTIFICATION_ID, notification)
        setForeground(foregroundInfo)

        result = scope.async {
            downloadAndSaveFile(url!!,tag!!)
        }
        result?.await()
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


    suspend fun downloadAndSaveFile(fileUrl: String, fileName: String) {
        fileUrl.let {
            try {
                Log.d(TAG, "download reaction")
                val extension = MimeTypeMap.getFileExtensionFromUrl(it)
                ResponseHandler(apiClient.downloadFile(it.split("?")[0])).handleResponse(
                    appContext
                )?.let {
                    saveFileToDevice(it, extension, fileName.split(".")[0])
                }
            } catch (e: java.lang.Exception) {
                Log.d("Exception ", "${e.printStackTrace()}")
            }
        }
    }

    fun saveFileToDevice(body: ResponseBody, extension: String, fileName: String) {

        val outputFile = File(
            savedFiles, "$fileName-"+  Long.toHexString(System.currentTimeMillis())+ ".${extension}"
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
        scope.launch {
            TurnipRoomDatabaseClient.instance.zapReactionsDao().updateReactionDownloadState(id!!)
        }
        Log.d(TAG, "saveFileToDevice: success")
    }


    companion object {
        const val TAG = "ZapReactionWorker"
        const val NOTIFICATION_ID = 42
        const val CHANNEL_ID = "Job progress"
    }
}