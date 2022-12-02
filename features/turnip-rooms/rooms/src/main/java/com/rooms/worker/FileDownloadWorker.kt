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
import com.rooms.database.ChatFilesSaved
import com.rooms.database.TurnipRoomDatabaseClient
import com.rooms.network.remote.ApiClient
import gg.turnip.chat.ui.data.DownloadState
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.realtime.TurnipRealTimeApi
import gg.turnip.realtime.firebaseDatabase.data.ChatMessageType
import gg.turnip.realtime.firebaseDatabase.data.FileChatMessageData
import gg.turnip.realtime.firebaseDatabase.data.ImageChatMessageData
import gg.turnip.realtime.firebaseDatabase.data.VideoChatMessageData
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

    var roomId : String? = null
    var clubId : String? = null
    var objectKey : String? = null
    var pushKey : String? = null
    var type : String? = null
    val overlayFile =
        Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM + File.separator + "Turnip Images")
            .toString()
    val savedFiles =
        Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS )
            .toString()

    private val notificationBuilder = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_image_upload_icon)
        .setContentTitle("Downloading image")

    private val apiClient = ApiClient(appContext)


    override suspend fun doWork(): Result {
        Log.d(TAG, "Start job")
        createNotificationChannel()
        roomId = inputData.getString("room_id")
         clubId = inputData.getString("club_id")
         objectKey = inputData.getString("object_key")
         pushKey = inputData.getString("push_key")
         type = inputData.getString("chat_message_type")
        when (type) {
            ChatMessageType.IMAGE.value -> {
                notificationBuilder.setContentTitle("Downloading Image")
                val notification = notificationBuilder.build()
                val foregroundInfo = ForegroundInfo(NOTIFICATION_ID, notification)
                setForeground(foregroundInfo)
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
                notificationBuilder.setContentTitle("Downloading File")
                val notification = notificationBuilder.build()

                val foregroundInfo = ForegroundInfo(NOTIFICATION_ID, notification)
                setForeground(foregroundInfo)
                val chatFilesSaved = ChatFilesSaved(pushKey?:"",roomId,DownloadState.DOWNLOADING.value,"")

                TurnipRoomDatabaseClient.instance.chatFilesSavedDao().insertNewMessage(chatFilesSaved)

                result = scope.async {
                    TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
                        ?.getFileMessageData(
                            roomId,
                            clubId,
                            objectKey,
                            fileDataValueEventListener
                        )
                }
            }
            ChatMessageType.VIDEO.value->{
                notificationBuilder.setContentTitle("Downloading File")
                val notification = notificationBuilder.build()

                val foregroundInfo = ForegroundInfo(NOTIFICATION_ID, notification)
                setForeground(foregroundInfo)
                val chatFilesSaved = ChatFilesSaved(pushKey?:"",roomId,DownloadState.DOWNLOADING.value,"")
                TurnipRoomDatabaseClient.instance.chatFilesSavedDao().insertNewMessage(chatFilesSaved)

                result = scope.async {
                    TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
                        ?.getVideoFileMessageData(
                            roomId,
                            clubId,
                            objectKey,
                            fileDataValueEventListener
                        )
                }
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
                    downloadAndSaveImage(data?.imageUrl ?: "")
                }
            } catch (e: Exception) {

            }
        }

        override fun onCancelled(error: DatabaseError) {
        }
    }

    private val fileDataValueEventListener: ValueEventListener = object : ValueEventListener {
        override fun onDataChange(snapshot: DataSnapshot) {
            try {
                val data: FileChatMessageData? =
                    snapshot.getValue(FileChatMessageData::class.java)
                Log.d(TAG, "${data.toString()}")
                result = scope.async {
                    val fileName = if(data?.fileName.isNullOrEmpty()){
                        "Turnip-File-" +
                                java.lang.Long.toHexString(System.currentTimeMillis())
                    }else{
                        data?.fileName?:""
                    }
                    downloadAndSaveFile(data?.fileUrl ?: "",fileName)
                }
            } catch (e: Exception) {
                Log.d(TAG, "${e.localizedMessage}")

            }
        }

        override fun onCancelled(error: DatabaseError) {
        }
    }

    private val videoFileDataValueEventListener: ValueEventListener = object : ValueEventListener {
        override fun onDataChange(snapshot: DataSnapshot) {
            try {
                val data: VideoChatMessageData? =
                    snapshot.getValue(VideoChatMessageData::class.java)
                Log.d(TAG, "${data.toString()}")
                result = scope.async {
                    val fileName = if(data?.fileName.isNullOrEmpty()){
                        "Turnip-File-" +
                                java.lang.Long.toHexString(System.currentTimeMillis())
                    }else{
                        data?.fileName?:""
                    }
                    downloadAndSaveFile(data?.fileUrl ?: "",fileName)
                }
            } catch (e: Exception) {
                Log.d(TAG, "${e.localizedMessage}")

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
        const val ARG_WORK_TYPE = "work_type"
        const val ARG_FILE_TYPE = "file_type"
        private const val DELAY_DURATION = 100L // ms
    }

    suspend fun downloadAndSaveImage(fileUrl: String) {
        fileUrl.let {
            try {
                Log.d(TAG, "download overlay")
                val extension = MimeTypeMap.getFileExtensionFromUrl(it)
                Log.d("WorkerProgress", "Sent 50")

                ResponseHandler(apiClient.downloadFile(it.split("?")?.get(0))).handleResponse(
                    appContext
                )?.let {
                    saveImageToDevice(it, extension)

                }
            } catch (e: java.lang.Exception) {
                Log.d("Exception ", "${e.printStackTrace()}")
            }
        }
    }

    suspend fun downloadAndSaveFile(fileUrl: String, fileName: String) {
        fileUrl.let {
            try {
                Log.d(TAG, "download overlay")
                val extension = MimeTypeMap.getFileExtensionFromUrl(it)
                ResponseHandler(apiClient.downloadFile(it.split("?")?.get(0))).handleResponse(
                    appContext
                )?.let {

                    saveFileToDevice(it, extension, fileName.split(".")[0])

                }
            } catch (e: java.lang.Exception) {
                Log.d("Exception ", "${e.printStackTrace()}")
            }
        }
    }

    suspend fun saveImageToDevice(body: ResponseBody, extension: String) {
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

        setProgress(workDataOf(ARG_WORK_TYPE to "image",ARG_PROGRESS to 100))


        MediaScannerConnection.scanFile(
            appContext, arrayOf(outputFile.canonicalPath.toString()),
            Array<String>(1) { "image/*" }, null
        )
    }
  suspend fun saveFileToDevice(body: ResponseBody, extension: String,fileName: String) {

        val outputFile = File(
            savedFiles, "$fileName-"+  java.lang.Long.toHexString(System.currentTimeMillis())+ ".${extension}"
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

      val chatFilesSaved = ChatFilesSaved(pushKey?:"",roomId,DownloadState.DOWNLOADED.value,outputFile.path.toString())

      setProgress(workDataOf(ARG_WORK_TYPE to "file",ARG_PROGRESS to 100, ARG_FILE_TYPE to extension))

      TurnipRoomDatabaseClient.instance.chatFilesSavedDao().insertNewMessage(chatFilesSaved)
        MediaScannerConnection.scanFile(
            appContext, arrayOf(outputFile.canonicalPath.toString()),
            Array<String>(1) { "image/*" }, null
        )
    }

}