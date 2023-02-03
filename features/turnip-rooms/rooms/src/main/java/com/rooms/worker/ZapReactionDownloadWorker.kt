package com.rooms.worker

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.WorkerParameters
import com.example.rooms_ui.R
import com.example.turnip_media_creator.view.AssetUtil.stickersPath
import com.rooms.database.TurnipRoomDatabaseClient
import com.rooms.network.remote.ApiClient
import gg.turnip.streamer.network.remote.ResponseHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream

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
            downloadAndSaveFile(url!!)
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


    suspend fun downloadAndSaveFile(fileUrl: String) {
        fileUrl.let {
            try {
                ResponseHandler(apiClient.downloadFile(it.split("?")[0])).handleResponse(
                    appContext
                )?.let {
                    saveFile(it.bytes())
                }
            } catch (e: java.lang.Exception) {
                Log.d("Exception ", "${e.printStackTrace()}")
            }
        }
    }

    private fun saveFile(input: ByteArray) {
        val fileName = "$tag.json"
//        val outputStream = if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
//            val directory = applicationContext.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
//            val file = File(directory, fileName)
//            FileOutputStream(file)
//        } else {
//            val resolver = appContext.contentResolver
//            val contentValues = ContentValues().apply {
//                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
//                put(MediaStore.MediaColumns.MIME_TYPE, "application/json")
//                put(MediaStore.MediaColumns.RELATIVE_PATH, applicationContext.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)!!.path)
//            }
//            resolver.insert(MediaStore.Downloads.INTERNAL_CONTENT_URI, contentValues)?.let {
//                resolver.openOutputStream(it)
//            }
//        }
//        outputStream?.use { stream ->
//            stream.write(input)
//        }
        val file = File(appContext.filesDir, fileName)
        appContext.openFileOutput(file.name, Context.MODE_PRIVATE).use {
            it.write(input)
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