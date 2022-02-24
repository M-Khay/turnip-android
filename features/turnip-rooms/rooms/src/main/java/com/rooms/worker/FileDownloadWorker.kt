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
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.rooms.network.remote.ApiClient
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.realtime.TurnipRealTimeApi
import gg.turnip.realtime.firebaseDatabase.data.ChatMessageType
import gg.turnip.realtime.firebaseDatabase.data.ImageChatMessageData
import gg.turnip.streamer.network.remote.ResponseHandler
import kotlinx.coroutines.*
import okhttp3.ResponseBody
import java.io.File
import java.io.FileOutputStream

class FileDownloadWorker(
    val appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    private val notificationManager = appContext.getSystemService(NotificationManager::class.java)
    private val scope = CoroutineScope(coroutineContext)
    var result : Deferred<Unit?> ? = null

    val overlayFile =
        Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM + File.separator + "Turnip Images")
            .toString()

    private val notificationBuilder = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_image_upload_icon)
        .setContentTitle("Downloading image")

    private val apiClient = ApiClient(appContext)


    override suspend fun doWork(): Result {
        Log.d(TAG, "Start job")
        createNotificationChannel()
        val notification = notificationBuilder.build()
        val foregroundInfo = ForegroundInfo(NOTIFICATION_ID, notification)
        setForeground(foregroundInfo)
        val roomId = inputData.getString("room_id")
        val clubId = inputData.getString("club_id")
        val objectKey = inputData.getString("object_key")
        val type = inputData.getString("chat_message_type")
        when (type) {
            ChatMessageType.IMAGE.value -> {
                result = scope.async {
                    TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
                        ?.getImageMessageData(
                            roomId,
                            clubId,
                            objectKey,
                            imageDataValueEventListener
                        )
                }
            }
            ChatMessageType.FILE.value -> {

            }
            else -> {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
                    ?.getImageMessageData(
                        roomId,
                        clubId,
                        objectKey,
                        imageDataValueEventListener
                    )
            }

        }
        Log.d(TAG, "Finish job")
        delay(1000)
        result?.await()
        return Result.success()
    }

    private val imageDataValueEventListener: ValueEventListener = object : ValueEventListener {
        override fun onDataChange(snapshot: DataSnapshot) {
            try {
                val data: ImageChatMessageData? =
                    snapshot.getValue(ImageChatMessageData::class.java)
                Log.d(TAG, "${data.toString()}")
                result = scope.async {
                    downloadFile(data?.imageUrl ?: "")
                }
            } catch (e: Exception) {

            }
        }

        override fun onCancelled(error: DatabaseError) {
        }
    }

    private suspend fun showProgress(progress: Int) {
        val notification = notificationBuilder
            .setProgress(100, progress, false)
            .build()
        val foregroundInfo = ForegroundInfo(NOTIFICATION_ID, notification)
        setForeground(foregroundInfo)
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

        const val TAG = "ForegroundWorker"
        const val NOTIFICATION_ID = 42
        const val CHANNEL_ID = "Job progress"
        const val ARG_PROGRESS = "Progress"
        private const val DELAY_DURATION = 100L // ms
    }

    suspend fun downloadFile(fileUrl: String) {
        fileUrl.let {
            try {
                Log.d(TAG, "download overlay")
                val extension = MimeTypeMap.getFileExtensionFromUrl(it)
                val lastUpdate = workDataOf(ARG_PROGRESS to 100)

                setProgress(workDataOf(ARG_PROGRESS to 50))
                Log.d("WorkerProgress", "Sent 50")

                ResponseHandler(apiClient.downloadFile(it.split("?")?.get(0))).handleResponse(
                    appContext
                )?.let {
                    saveFileToDevice(it, extension)
                    setProgress(workDataOf(ARG_PROGRESS to 100))
                    Log.d("WorkerProgress", "Sent 100x")

                }
            } catch (e: java.lang.Exception) {
                Log.d("Exception ", "${e.printStackTrace()}")
            }
        }
    }

    private fun saveFileToDevice(body: ResponseBody, extension: String) {
        val outputFile = File(
            overlayFile, "Turnip-Image-" +
                    java.lang.Long.toHexString(System.currentTimeMillis()) + ".${extension}"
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


        MediaScannerConnection.scanFile(
            appContext, arrayOf(outputFile.canonicalPath.toString()),
            Array<String>(1) { "image/*" }, null
        )
    }

}