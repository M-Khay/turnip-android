package com.rooms.service

import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.media.ThumbnailUtils
import android.net.Uri
import android.provider.MediaStore
import android.util.Log
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.anggrayudi.storage.file.mimeType
import com.rooms.network.data.roomChat.ChatImageUploadRequest
import com.rooms.network.data.roomChat.ChatImageUploadUrlResponse
import com.rooms.network.remote.ApiClient
import com.rooms.network.remote.ApiConstant
import com.rooms.service.event.ChatImageUploadEvent
import com.rooms.service.event.RoomRxBus
import com.rooms.util.RoomMediaUtil
import gg.turnip.chat.ui.data.RoomChatMessage
import gg.turnip.crash_reporting.TurnipCrashReportingApi
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.realtime.TurnipRealTimeApi
import gg.turnip.realtime.firebaseDatabase.data.*
import gg.turnip.streamer.network.remote.ResponseHandler
import kotlinx.coroutines.*
import java.io.File
import kotlin.coroutines.CoroutineContext

class ChatFileUploadService : LifecycleService() {
    enum class UploadFileType {
        IMAGE,
        FILE,
        VIDEO_FILE
    }

    data class FileUploadObject(
        val objectKey: String?,
        val pushKey: String?,
        val clubId: String?,
        val roomID: String?,
        val selectedFileUri: Uri?,
        val filePath: String? = null,
        val roomChatMessage: RoomChatMessage?,
        var chatImageUploadUrlResponse: ChatImageUploadUrlResponse?,
        val uploadFileType: UploadFileType,
        val caption:String?
    )

    private val requestMap = mutableMapOf<Int, FileUploadObject>()
    private val job = Job()
    private lateinit var repository: ApiClient
    private val scope = CoroutineScope(coroutineContext)
    private val coroutineContext: CoroutineContext get() = Job() + Dispatchers.Default

    val getUploadUrlResponse: LiveData<ChatImageUploadUrlResponse>
        get() = _getUploadUrlResponse
    private val _getUploadUrlResponse =
        MutableLiveData<ChatImageUploadUrlResponse>()

    val getUploadImageUrlResponse: LiveData<ChatImageUploadUrlResponse>
        get() = _getUploadImageUrlResponse
    private val _getUploadImageUrlResponse =
        MutableLiveData<ChatImageUploadUrlResponse>()

    private val getUploadFileUrlResponse: LiveData<ChatImageUploadUrlResponse>
        get() = _getUploadFileUrlResponse
    private val _getUploadFileUrlResponse =
        MutableLiveData<ChatImageUploadUrlResponse>()

    val uploadImageResponse: LiveData<Int>
        get() = _uploadImageResponse
    private val _uploadImageResponse = MutableLiveData<Int>()

    val uploadFileResponse: LiveData<Int>
        get() = _uploadFileResponse
    private val _uploadFileResponse = MutableLiveData<Int>()

    val uploadVideoFileResponse: LiveData<Int>
        get() = _uploadVideoFileResponse
    private val _uploadVideoFileResponse = MutableLiveData<Int>()


    companion object {
        const val OBJECT_KEY = "object_key"
        const val PUSH_KEY = "push_key"
        const val SELECTED_IMAGE_URI = "selected_image_uri"
        const val SELECTED_FILE_PATH = "file_path"
        const val ROOM_ID = "room_id"
        const val CLUB_ID = "club_id"
        const val ROOM_CHAT_MESSAGE = "room_chat_message"
        const val CAPTION = "caption"

    }

    enum class Action {
        UPLOAD_SINGLE_IMAGE,
        UPLOAD_MULTIPLE_IMAGE,
        RETRY_UPLOAD_SINGLE_IMAGE,
        UPLOAD_FILE,
        RETRY_UPLOAD_FILE,
        UPLOAD_VIDEO_FILE,
        RETRY_UPLOAD_VIDEO_FILE

    }

    override fun onCreate() {
        super.onCreate()
        repository = ApiClient(application.applicationContext)
        wireObserver()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        val result = Service.START_STICKY
        when (intent?.action) {
            Action.RETRY_UPLOAD_SINGLE_IMAGE.name -> {

                var objectKey: String? = null
                var pushKey: String? = null
                var clubId: String? = null
                var roomId: String? = null
                var caption: String? = null
                var selectedImage: Uri? = null
                var roomChatMessage: RoomChatMessage? = null
                var thumbnailBitmap: Bitmap? = null

                objectKey = intent.getStringExtra(OBJECT_KEY)
                pushKey = intent.getStringExtra(PUSH_KEY)
                selectedImage = intent.getParcelableExtra(SELECTED_IMAGE_URI)
                clubId = intent.getStringExtra(CLUB_ID)
                roomId = intent.getStringExtra(ROOM_ID)
                caption = intent.getStringExtra(CAPTION)
                roomChatMessage = intent.getSerializableExtra(ROOM_CHAT_MESSAGE) as RoomChatMessage

                requestMap[startId] = FileUploadObject(
                    objectKey,
                    pushKey,
                    clubId,
                    roomId,
                    selectedImage,
                    null,
                    roomChatMessage,
                    null,
                    UploadFileType.IMAGE,
                    caption
                )

                val requestObject = requestMap[startId]
                updateImageMessageStatus(
                    startId, requestObject?.roomID, requestObject?.clubId,
                    requestObject?.roomChatMessage!!,
                    ImageChatMessageData(),
                    MessageStatus.SENDING.value
                )
                getImageUploadUrl(
                    startId,
                    RoomMediaUtil.getRequestBodyForChatImageUpload(
                        baseContext,
                        selectedImage!!,
                        "chatUpload",
                        roomId ?: "",
                        clubId ?: ""
                    )!!, baseContext
                )
            }
            Action.UPLOAD_SINGLE_IMAGE.name -> {
                var objectKey: String? = null
                var pushKey: String? = null
                var clubId: String? = null
                var roomId: String? = null
                var caption: String? = null
                var selectedImage: Uri? = null
                var roomChatMessage: RoomChatMessage? = null
                var thumbnailBitmap: Bitmap? = null

                objectKey = intent.getStringExtra(OBJECT_KEY)
                pushKey = intent.getStringExtra(PUSH_KEY)
                selectedImage = intent.getParcelableExtra(SELECTED_IMAGE_URI)
                clubId = intent.getStringExtra(CLUB_ID)
                roomId = intent.getStringExtra(ROOM_ID)
                roomChatMessage = intent.getSerializableExtra(ROOM_CHAT_MESSAGE) as RoomChatMessage
                caption = intent.getStringExtra(CAPTION)

                requestMap[startId] = FileUploadObject(
                    objectKey,
                    pushKey,
                    clubId,
                    roomId,
                    selectedImage,
                    null,
                    roomChatMessage,
                    null,
                    UploadFileType.IMAGE,
                    caption
                )

                getImageUploadUrl(
                    startId,
                    RoomMediaUtil.getRequestBodyForChatImageUpload(
                        baseContext,
                        selectedImage!!,
                        "chatUpload",
                        roomId ?: "",
                        clubId ?: ""
                    )!!, baseContext
                )
            }
            Action.UPLOAD_FILE.name -> {
                var objectKey: String? = null
                var pushKey: String? = null
                var clubId: String? = null
                var roomId: String? = null
                var caption: String? = null
                var selectedImage: Uri? = null
                var roomChatMessage: RoomChatMessage? = null
                var filePath: String? = null
                var thumbnailBitmap: Bitmap? = null

                objectKey = intent.getStringExtra(OBJECT_KEY)
                pushKey = intent.getStringExtra(PUSH_KEY)
                selectedImage = intent.getParcelableExtra(SELECTED_IMAGE_URI)
                clubId = intent.getStringExtra(CLUB_ID)
                roomId = intent.getStringExtra(ROOM_ID)
                caption = intent.getStringExtra(CAPTION)

                roomChatMessage = intent.getSerializableExtra(ROOM_CHAT_MESSAGE) as RoomChatMessage
                filePath = intent.getStringExtra(SELECTED_FILE_PATH)

                requestMap[startId] = FileUploadObject(
                    objectKey,
                    pushKey,
                    clubId,
                    roomId,
                    selectedImage,
                    filePath,
                    roomChatMessage,
                    null,
                    UploadFileType.FILE,
                    caption
                )

                getUploadUrl(
                    startId,
                    RoomMediaUtil.getRequestBodyForChatFileUpload(
                        baseContext,
                        filePath!!,
                        "chatUpload",
                        roomId ?: "",
                        clubId ?: ""
                    )!!, baseContext
                )
            }
            Action.RETRY_UPLOAD_FILE.name -> {
                var objectKey: String? = null
                var pushKey: String? = null
                var clubId: String? = null
                var roomId: String? = null
                var caption: String? = null
                var selectedImage: Uri? = null
                var roomChatMessage: RoomChatMessage? = null
                var filePath: String? = null
                var thumbnailBitmap: Bitmap? = null

                objectKey = intent.getStringExtra(OBJECT_KEY)
                pushKey = intent.getStringExtra(PUSH_KEY)
                selectedImage = intent.getParcelableExtra(SELECTED_IMAGE_URI)
                clubId = intent.getStringExtra(CLUB_ID)
                roomId = intent.getStringExtra(ROOM_ID)
                caption = intent.getStringExtra(CAPTION)

                roomChatMessage = intent.getSerializableExtra(ROOM_CHAT_MESSAGE) as RoomChatMessage
                filePath = intent.getStringExtra(SELECTED_FILE_PATH)

                requestMap[startId] = FileUploadObject(
                    objectKey,
                    pushKey,
                    clubId,
                    roomId,
                    selectedImage,
                    filePath,
                    roomChatMessage,
                    null,
                    UploadFileType.FILE,
                    caption
                )

                val requestObject = requestMap[startId]
                updateFileMessageStatus(
                    startId, requestObject?.roomID, requestObject?.clubId,
                    requestObject?.roomChatMessage!!,
                    FileChatMessageData(
                        "",
                        "",
                        ""
                    ),
                    MessageStatus.SENDING.value
                )
                getUploadUrlForFile(
                    startId,
                    RoomMediaUtil.getRequestBodyForChatFileUpload(
                        baseContext,
                        filePath!!,
                        "chatUpload",
                        roomId ?: "",
                        clubId ?: ""
                    )!!, baseContext
                )
            }
            Action.UPLOAD_VIDEO_FILE.name -> {
                var objectKey: String? = null
                var pushKey: String? = null
                var clubId: String? = null
                var roomId: String? = null
                var caption: String? = null
                var selectedImage: Uri? = null
                var roomChatMessage: RoomChatMessage? = null
                var filePath: String? = null
                var thumbnailBitmap: Bitmap? = null

                objectKey = intent.getStringExtra(OBJECT_KEY)
                pushKey = intent.getStringExtra(PUSH_KEY)
                selectedImage = intent.getParcelableExtra(SELECTED_IMAGE_URI)
                clubId = intent.getStringExtra(CLUB_ID)
                roomId = intent.getStringExtra(ROOM_ID)
                caption = intent.getStringExtra(CAPTION)
                roomChatMessage = intent.getSerializableExtra(ROOM_CHAT_MESSAGE) as RoomChatMessage
                filePath = intent.getStringExtra(SELECTED_FILE_PATH)

                requestMap[startId] = FileUploadObject(
                    objectKey,
                    pushKey,
                    clubId,
                    roomId,
                    selectedImage,
                    filePath,
                    roomChatMessage,
                    null,
                    UploadFileType.VIDEO_FILE,
                    caption
                )

                getUploadUrl(
                    startId,
                    RoomMediaUtil.getRequestBodyForChatFileUpload(
                        baseContext,
                        filePath!!,
                        "chatUpload",
                        roomId ?: "",
                        clubId ?: ""
                    )!!, baseContext
                )
            }

            Action.RETRY_UPLOAD_VIDEO_FILE.name -> {
                var objectKey: String? = null
                var pushKey: String? = null
                var clubId: String? = null
                var roomId: String? = null
                var caption: String? = null
                var selectedImage: Uri? = null
                var roomChatMessage: RoomChatMessage? = null
                var filePath: String? = null
                var thumbnailBitmap: Bitmap? = null

                objectKey = intent.getStringExtra(OBJECT_KEY)
                pushKey = intent.getStringExtra(PUSH_KEY)
                selectedImage = intent.getParcelableExtra(SELECTED_IMAGE_URI)
                clubId = intent.getStringExtra(CLUB_ID)
                roomId = intent.getStringExtra(ROOM_ID)
                caption = intent.getStringExtra(CAPTION)

                roomChatMessage = intent.getSerializableExtra(ROOM_CHAT_MESSAGE) as RoomChatMessage
                filePath = intent.getStringExtra(SELECTED_FILE_PATH)

                requestMap[startId] = FileUploadObject(
                    objectKey,
                    pushKey,
                    clubId,
                    roomId,
                    selectedImage,
                    filePath,
                    roomChatMessage,
                    null,
                    UploadFileType.VIDEO_FILE,
                    caption
                )
                val requestObject = requestMap[startId]
                updateVideoFileMessageStatus(
                    startId, requestObject?.roomID, requestObject?.clubId,
                    requestObject?.roomChatMessage!!,
                    VideoChatMessageData(
                        "",
                        "",
                        ""
                    ),
                    MessageStatus.SENDING.value
                )
                getUploadUrl(
                    startId,
                    RoomMediaUtil.getRequestBodyForChatFileUpload(
                        baseContext,
                        filePath!!,
                        "chatUpload",
                        roomId ?: "",
                        clubId ?: ""
                    )!!, baseContext
                )
            }


        }
        return result
    }


    private fun wireObserver() {
        getUploadUrlResponse.observe(this) {
            val request = requestMap[it.data?.requestId]
            when (request?.uploadFileType) {
                UploadFileType.VIDEO_FILE -> {
                    request?.chatImageUploadUrlResponse = it
                    val videoFile =
                        requestMap[it.data?.requestId]?.roomChatMessage?.objectProperties?.localUri
//                    try {
                    scope.launch {
                        val uploadThumbnail = scope.async {
                            val highResThumbnailBitmapFile =
                                ThumbnailUtils.createVideoThumbnail(
                                    videoFile!!,
                                    MediaStore.Video.Thumbnails.MINI_KIND
                                )


                            val bitmapFile = RoomMediaUtil.bitmapToFile(
                                highResThumbnailBitmapFile!!,
                                "${it.data?.requestId}",
                                baseContext
                            )

                            bitmapFile?.let { it1 ->
                                uploadThumbnailImage(
                                    1, it.data?.uploadUrlThumbnailHighRes ?: "",
                                    it1,
                                    baseContext
                                )
                            }
//                            Log.d("UploadThumbnail","HighResThumbnail")
//                            val thumbnailBitmapFile =
//                                RoomMediaUtil.scaleBitmap(
//                                    bitmapFile?.toUri()!!,
//                                    1024 * 8,
//                                    baseContext
//                                )
//
//                            thumbnailBitmapFile?.let { it1 ->
//                                uploadThumbnailImage(
//                                    1, it.data?.uploadUrlThumbnail ?: "",
//                                    it1,
//                                    baseContext
//                                )
//                            }
                            Log.d("UploadThumbnail","LowResThumbnail")

                        }


                        uploadThumbnail.await()

//                    } catch (oome: OutOfMemoryError) {
//                        Log.d("ChatImageUploadService", "Out of memory exception")
//
//                    } catch (e: Exception) {
//                        Log.d("ChatImageUploadService", e.localizedMessage)
//                    }
                        Log.d("UploadThumbnail","Uploading file")

                        uploadVideoFile(
                            it.data?.requestId!!,
                            it.data?.uploadUrl ?: "",
                            File(request?.filePath),
                            baseContext
                        )
                    }


                }
                UploadFileType.FILE -> {
                    Log.d("ImageUpload", it.data.toString())
                    val request = requestMap[it.data?.requestId]
                    request?.chatImageUploadUrlResponse = it
                    uploadFile(
                        it.data?.requestId!!,
                        it.data?.uploadUrl ?: "",
                        File(request?.filePath),
                        baseContext
                    )
                }
            }


        }

        getUploadImageUrlResponse.observe(this) {
            Log.d("ImageUpload", it.data.toString())
            val request = requestMap[it.data?.requestId]
            request?.chatImageUploadUrlResponse = it
            val bitmap = requestMap[it.data?.requestId]?.roomChatMessage?.objectProperties?.localUri

            try {
                val thumbnailBitmapFile =
                    RoomMediaUtil.scaleBitmap(Uri.parse(bitmap!!), 1024 * 8, baseContext)

                thumbnailBitmapFile?.let { it1 ->
                    scope.launch {
                        uploadThumbnailImage(
                            1, it.data?.uploadUrlThumbnail ?: "",
                            it1,
                            baseContext
                        )
                    }
                }
            } catch (oome: OutOfMemoryError) {
                Log.d("ChatImageUploadService", "Out of memory exception")

            } catch (e: Exception) {
                Log.d("ChatImageUploadService", e.localizedMessage)
            }
            uploadImage(
                it.data?.requestId!!,
                it.data?.uploadUrl ?: "",
                File(RoomMediaUtil.getFilePath(Uri.parse(bitmap!!), baseContext)),
                baseContext
            )
        }
        getUploadFileUrlResponse.observe(this) {
            Log.d("ImageUpload", it.data.toString())
            val request = requestMap[it.data?.requestId]
            request?.chatImageUploadUrlResponse = it
            uploadFile(
                it.data?.requestId!!,
                it.data?.uploadUrl ?: "",
                File(request?.filePath),
                baseContext
            )
        }

        uploadImageResponse.observe(this) {
            Log.d("ImageUpload", "$it")
            val requestObject = requestMap[it]

            updateImageMessageData(
                it,
                requestObject?.roomID, requestObject?.clubId ?: "",
                requestObject?.roomChatMessage!!,
                ImageChatMessageData(
                    requestObject.caption,
                    requestObject?.chatImageUploadUrlResponse?.data?.uploadUrl?.split("?")?.get(0)
                        ?: "",
                    requestObject?.chatImageUploadUrlResponse?.data?.uploadUrlThumbnail?.split("?")
                        ?.get(0) ?: "",
                    requestObject.roomChatMessage.deleted,
                    requestObject.roomChatMessage.profilePic,
                    requestObject.roomChatMessage.sender,
                    requestObject.roomChatMessage.senderId,
                    requestObject.roomChatMessage.serverTimestamp
                )
            )

            RoomRxBus.publish(
                ChatImageUploadEvent(requestObject?.roomChatMessage!!, true)
            )
        }
        uploadFileResponse.observe(this) {
            Log.d("ImageUpload", "$it")
            val requestObject = requestMap[it]
            val uploadedFile = File(requestObject?.filePath)

            updateFileMessageData(
                it,
                requestObject?.roomID, requestObject?.clubId ?: "",
                requestObject?.roomChatMessage!!,
                FileChatMessageData(
                    uploadedFile.name,
                    uploadedFile.length().toString(),
                    uploadedFile.mimeType ?: "",
                    requestObject?.chatImageUploadUrlResponse?.data?.uploadUrl?.split("?")?.get(0)
                        ?: "",
                    requestObject?.chatImageUploadUrlResponse?.data?.uploadUrlThumbnail?.split("?")
                        ?.get(0) ?: "",
                    requestObject.roomChatMessage.deleted,
                    requestObject.roomChatMessage.profilePic,
                    requestObject.roomChatMessage.sender,
                    requestObject.roomChatMessage.senderId,
                    requestObject.roomChatMessage.serverTimestamp
                )
            )

            RoomRxBus.publish(
                ChatImageUploadEvent(requestObject?.roomChatMessage!!, true)
            )
        }
        uploadVideoFileResponse.observe(this) {
            Log.d("ImageUpload", "$it")
            val requestObject = requestMap[it]
            val uploadedFile = File(requestObject?.filePath)

            updateVideoFileMessageData(
                it,
                requestObject?.roomID, requestObject?.clubId ?: "",
                requestObject?.roomChatMessage!!,
                VideoChatMessageData(
                    requestObject.caption,
                    uploadedFile.name,
                    uploadedFile.length().toString(),
                    uploadedFile.mimeType ?: "",
                    requestObject?.chatImageUploadUrlResponse?.data?.uploadUrl?.split("?")?.get(0)
                        ?: "",
                    RoomMediaUtil.getVideoDuration(baseContext, requestObject.selectedFileUri!!)!!,
                    requestObject?.chatImageUploadUrlResponse?.data?.uploadUrlThumbnail?.split("?")
                        ?.get(0) ?: "",
                    requestObject?.chatImageUploadUrlResponse?.data?.uploadUrlThumbnailHighRes?.split("?")
                        ?.get(0) ?: "",
                    requestObject.roomChatMessage.deleted,
                    requestObject.roomChatMessage.profilePic,
                    requestObject.roomChatMessage.sender,
                    requestObject.roomChatMessage.senderId,
                    requestObject.roomChatMessage.serverTimestamp


                )
            )

            RoomRxBus.publish(
                ChatImageUploadEvent(requestObject?.roomChatMessage!!, true)
            )
        }
    }

    fun getUploadUrl(
        reqeustId: Int,
        chatImageUploadRequest: ChatImageUploadRequest,
        context: Context
    ) {
        try {
            scope.launch {
                try {
                    val response = ResponseHandler(
                        repository.getChatFileUploadUrl(chatImageUploadRequest)
                    ).handleResponse(context)
                    if (response != null) {
                        response?.data?.requestId = reqeustId
                        _getUploadUrlResponse.postValue(response!!)
                    } else {
                        val requestObject = requestMap[reqeustId]
                        updateFailedImageMessageData(
                            reqeustId, requestObject?.roomID, requestObject?.clubId,
                            requestObject?.roomChatMessage!!,
                            ImageChatMessageData(
                                "",
                                "",
                                ""
                            )
                        )
                    }

                } catch (e: Exception) {
                    val requestObject = requestMap[reqeustId]
                    updateFailedImageMessageData(
                        reqeustId, requestObject?.roomID, requestObject?.clubId,
                        requestObject?.roomChatMessage!!,
                        ImageChatMessageData(
                            "",
                            "",
                            ""
                        )
                    )
                    Log.d("Exclusive", "${e.message}")
                }
            }
        } catch (e: Exception) {
            Log.d("Exception", "${e.message}")
        }
    }


    fun getImageUploadUrl(
        reqeustId: Int,
        chatImageUploadRequest: ChatImageUploadRequest,
        context: Context
    ) {
        try {
            scope.launch {
                try {
                    val response = ResponseHandler(
                        repository.getChatFileUploadUrl(chatImageUploadRequest)
                    ).handleResponse(context)
                    if (response != null) {
                        response?.data?.requestId = reqeustId
                        _getUploadImageUrlResponse.postValue(response!!)
                    } else {
                        val requestObject = requestMap[reqeustId]
                        updateFailedImageMessageData(
                            reqeustId, requestObject?.roomID, requestObject?.clubId,
                            requestObject?.roomChatMessage!!,
                            ImageChatMessageData(
                                "",
                                "",
                                ""
                            )
                        )
                    }

                } catch (e: Exception) {
                    val requestObject = requestMap[reqeustId]
                    updateFailedImageMessageData(
                        reqeustId, requestObject?.roomID, requestObject?.clubId,
                        requestObject?.roomChatMessage!!,
                        ImageChatMessageData(
                            "",
                            "",
                            ""
                        )
                    )
                    Log.d("Exclusive", "${e.message}")
                }
            }
        } catch (e: Exception) {
            Log.d("Exception", "${e.message}")
        }
    }

    fun getUploadUrlForFile(
        reqeustId: Int,
        chatImageUploadRequest: ChatImageUploadRequest,
        context: Context
    ) {
        try {
            scope.launch {
                try {
                    val response = ResponseHandler(
                        repository.getChatFileUploadUrl(chatImageUploadRequest)
                    ).handleResponse(context)
                    if (response != null) {
                        response?.data?.requestId = reqeustId
                        _getUploadFileUrlResponse.postValue(response!!)
                    } else {
                        val requestObject = requestMap[reqeustId]
                        updateFailedFileMessageData(
                            reqeustId, requestObject?.roomID, requestObject?.clubId,
                            requestObject?.roomChatMessage!!,
                            FileChatMessageData(
                                "",
                                "",
                                ""
                            )
                        )
                    }

                } catch (e: Exception) {
                    val requestObject = requestMap[reqeustId]

                    updateFailedFileMessageData(
                        reqeustId, requestObject?.roomID, requestObject?.clubId,
                        requestObject?.roomChatMessage!!,
                        FileChatMessageData(
                            "",
                            "",
                            ""
                        )
                    )
                    Log.d("Exclusive", "${e.message}")
                }
            }
        } catch (e: Exception) {
            Log.d("Exception", "${e.message}")
        }
    }


    fun uploadImage(requestId: Int, uploadUrl: String, imageFile: File, context: Context) {

        scope.launch(ApiConstant.context) {
            try {
                val data = ResponseHandler(
                    repository.uploadImageChat(
                        uploadUrl,
                        imageFile
                    )
                ).handleResponse(context)
                Log.d("requestID", "$requestId")
                if (data != null) {
                    _uploadImageResponse.postValue(requestId)
                } else {
                    val requestObject = requestMap[requestId]

                    updateFailedImageMessageData(
                        requestId, requestObject?.roomID, requestObject?.clubId,
                        requestObject?.roomChatMessage!!,
                        ImageChatMessageData(
                            "",
                            "",
                            ""
                        )
                    )

                }

            } catch (e: java.lang.Exception) {
                val requestObject = requestMap[requestId]

                updateFailedImageMessageData(
                    requestId, requestObject?.roomID, requestObject?.clubId,
                    requestObject?.roomChatMessage!!,
                    ImageChatMessageData(
                        "",
                        "",
                        ""
                    )
                )
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
            }

        }
    }

    fun uploadFile(requestId: Int, uploadUrl: String, imageFile: File, context: Context) {

        scope.launch(ApiConstant.context) {
            try {
                val data = ResponseHandler(
                    repository.uploadImageChat(
                        uploadUrl,
                        imageFile
                    )
                ).handleResponse(context)
                Log.d("requestID", "$requestId")
                if (data != null) {
                    _uploadFileResponse.postValue(requestId)
                } else {
                    val requestObject = requestMap[requestId]

                    updateFailedFileMessageData(
                        requestId, requestObject?.roomID, requestObject?.clubId,
                        requestObject?.roomChatMessage!!,
                        FileChatMessageData(
                            "",
                            "",
                            "",

                            )
                    )

                }

            } catch (e: java.lang.Exception) {
                val requestObject = requestMap[requestId]

                updateFailedFileMessageData(
                    requestId, requestObject?.roomID, requestObject?.clubId,
                    requestObject?.roomChatMessage!!,
                    FileChatMessageData(
                        "",
                        "",
                        ""
                    )
                )
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
            }

        }
    }


    fun uploadVideoFile(requestId: Int, uploadUrl: String, imageFile: File, context: Context) {

        scope.launch(ApiConstant.context) {
            try {
                val data = ResponseHandler(
                    repository.uploadImageChat(
                        uploadUrl,
                        imageFile
                    )
                ).handleResponse(context)
                Log.d("requestID", "$requestId")
                if (data != null) {
                    _uploadVideoFileResponse.postValue(requestId)
                } else {
                    val requestObject = requestMap[requestId]
                    updateFailedVideoFileMessageData(
                        requestId, requestObject?.roomID, requestObject?.clubId,
                        requestObject?.roomChatMessage!!,
                        VideoChatMessageData(
                            "",
                            "",
                            "",
                        )
                    )

                }

            } catch (e: java.lang.Exception) {
                val requestObject = requestMap[requestId]

                updateFailedVideoFileMessageData(
                    requestId, requestObject?.roomID, requestObject?.clubId,
                    requestObject?.roomChatMessage!!,
                    VideoChatMessageData(
                        "",
                        "",
                        ""
                    )
                )
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
            }

        }
    }

    suspend fun uploadThumbnailImage(
        requestId: Int,
        uploadUrl: String,
        imageFile: File,
        context: Context
    ) {

        scope.launch(ApiConstant.context) {
            try {
                val data = ResponseHandler(
                    repository.uploadImageChat(
                        uploadUrl,
                        imageFile
                    )
                ).handleResponse(context)
                Log.d("requestID", "$requestId")


            } catch (e: java.lang.Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
            }

        }
    }

    fun updateImageMessageData(
        requestId: Int,
        roomID: String?,
        clubId: String?,
        roomChatMessage: RoomChatMessage,
        imageChatMessageData: ImageChatMessageData
    ) {
        val requestObject = requestMap[requestId]
        roomChatMessage.objectKey = requestObject?.objectKey
        roomChatMessage.pushKey = requestObject?.pushKey ?: ""
        val resolution =
            RoomMediaUtil.getImageResolution(requestObject?.selectedFileUri, baseContext)
        roomChatMessage.objectProperties =
            ObjectProperties(
                resolution.first,
                resolution.second,
                requestObject?.selectedFileUri.toString()
            )

        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
            ?.updateImageMessageData(
                roomID, clubId,
                ChatMessage(
                    requestObject?.pushKey,
                    roomChatMessage.message,
                    roomChatMessage.sender,
                    roomChatMessage.serverTimestamp,
                    roomChatMessage.clientTimestamp,
                    roomChatMessage.profilePic,
                    false,
                    roomChatMessage.senderId,
                    type = ChatMessageType.IMAGE.value,
                    requestObject?.objectKey,
                    status = "success",
                    objectProperties = roomChatMessage.objectProperties,
                    role = roomChatMessage.role

                ),
                imageChatMessageData
            )
        stopSelf(requestId)
    }

    fun updateFileMessageData(
        requestId: Int,
        roomID: String?,
        clubId: String?,
        roomChatMessage: RoomChatMessage,
        fileChatMessageData: FileChatMessageData
    ) {
        val requestObject = requestMap[requestId]
        roomChatMessage.objectKey = requestObject?.objectKey
        roomChatMessage.pushKey = requestObject?.pushKey ?: ""

//        val resolution = ImageUtil.getImageResolution(requestObject?.selectedImage, baseContext)
        roomChatMessage.objectProperties =
            ObjectProperties(
                0,
                0,
                requestObject?.filePath.toString()
            )

        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
            ?.updateFileMessageData(
                roomID, clubId,
                ChatMessage(
                    requestObject?.pushKey,
                    roomChatMessage.message,
                    roomChatMessage.sender,
                    roomChatMessage.serverTimestamp,
                    roomChatMessage.clientTimestamp,
                    roomChatMessage.profilePic,
                    false,
                    roomChatMessage.senderId,
                    type = ChatMessageType.FILE.value,
                    requestObject?.objectKey,
                    status = "success",
                    objectProperties = roomChatMessage.objectProperties,
                    role = roomChatMessage.role

                ),
                fileChatMessageData
            )
        stopSelf(requestId)
    }

    fun updateVideoFileMessageData(
        requestId: Int,
        roomID: String?,
        clubId: String?,
        roomChatMessage: RoomChatMessage,
        videoChatMessageData: VideoChatMessageData
    ) {
        val requestObject = requestMap[requestId]
        roomChatMessage.objectKey = requestObject?.objectKey
        roomChatMessage.pushKey = requestObject?.pushKey ?: ""
//        val resolution = ImageUtil.getImageResolution(requestObject?.selectedImage, baseContext)
//        val thumbnailBitmapFile =
//            ThumbnailUtils.createVideoThumbnail(
//                roomChatMessage.objectProperties?.localUri!!,
//                MediaStore.Video.Thumbnails.MINI_KIND
//            )
//
//        val bitmapFile = RoomMediaUtil.bitmapToFile(thumbnailBitmapFile!!, "${requestId}", baseContext)
        val videoResolution =
            RoomMediaUtil.getVideoResolution(baseContext, requestObject?.selectedFileUri!!)
        roomChatMessage.objectProperties =
            ObjectProperties(
                videoResolution?.first ?: 0,
                videoResolution?.second ?: 0,
                requestObject?.filePath.toString()
            )

        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
            ?.updateVideoFileMessageData(
                roomID, clubId,
                ChatMessage(
                    requestObject?.pushKey,
                    roomChatMessage.message,
                    roomChatMessage.sender,
                    roomChatMessage.serverTimestamp,
                    roomChatMessage.clientTimestamp,
                    roomChatMessage.profilePic,
                    false,
                    roomChatMessage.senderId,
                    type = ChatMessageType.VIDEO.value,
                    requestObject?.objectKey,
                    status = "success",
                    objectProperties = roomChatMessage.objectProperties,
                    role = roomChatMessage.role

                ),
                videoChatMessageData
            )
        stopSelf(requestId)
    }

    fun updateFailedImageMessageData(
        requestId: Int,
        roomID: String?,
        clubId: String?,
        roomChatMessage: RoomChatMessage,
        imageChatMessageData: ImageChatMessageData
    ) {
        val requestObject = requestMap[requestId]
        roomChatMessage.objectKey = requestObject?.objectKey
        roomChatMessage.pushKey = requestObject?.pushKey ?: ""
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
            ?.updateImageMessageStatus(
                roomID, clubId,
                ChatMessage(
                    requestObject?.pushKey,
                    roomChatMessage.message,
                    roomChatMessage.sender,
                    roomChatMessage.serverTimestamp,
                    roomChatMessage.clientTimestamp,
                    roomChatMessage.profilePic,
                    false,
                    roomChatMessage.senderId,
                    type = ChatMessageType.IMAGE.value,
                    requestObject?.objectKey,
                    status = MessageStatus.FAILED.value,
                    objectProperties = roomChatMessage.objectProperties,
                    role = roomChatMessage.role

                ),
                imageChatMessageData
            )
        stopSelf(requestId)
    }

    fun updateFailedFileMessageData(
        requestId: Int,
        roomID: String?,
        clubId: String?,
        roomChatMessage: RoomChatMessage,
        fileChatMessageData: FileChatMessageData
    ) {
        val requestObject = requestMap[requestId]
        roomChatMessage.objectKey = requestObject?.objectKey
        roomChatMessage.pushKey = requestObject?.pushKey ?: ""
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
            ?.updateFileMessageStatus(
                roomID, clubId,
                ChatMessage(
                    requestObject?.pushKey,
                    roomChatMessage.message,
                    roomChatMessage.sender,
                    roomChatMessage.serverTimestamp,
                    roomChatMessage.clientTimestamp,
                    roomChatMessage.profilePic,
                    false,
                    roomChatMessage.senderId,
                    type = ChatMessageType.FILE.value,
                    requestObject?.objectKey,
                    status = MessageStatus.FAILED.value,
                    objectProperties = roomChatMessage.objectProperties,
                    role = roomChatMessage.role

                ),
                fileChatMessageData
            )
        stopSelf(requestId)
    }

    fun updateFailedVideoFileMessageData(
        requestId: Int,
        roomID: String?,
        clubId: String?,
        roomChatMessage: RoomChatMessage,
        videoChatMessageData: VideoChatMessageData
    ) {
        val requestObject = requestMap[requestId]
        roomChatMessage.objectKey = requestObject?.objectKey
        roomChatMessage.pushKey = requestObject?.pushKey ?: ""
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
            ?.updateVideoFileMessageStatus(
                roomID, clubId,
                ChatMessage(
                    requestObject?.pushKey,
                    roomChatMessage.message,
                    roomChatMessage.sender,
                    roomChatMessage.serverTimestamp,
                    roomChatMessage.clientTimestamp,
                    roomChatMessage.profilePic,
                    false,
                    roomChatMessage.senderId,
                    type = ChatMessageType.VIDEO.value,
                    requestObject?.objectKey,
                    status = MessageStatus.FAILED.value,
                    objectProperties = roomChatMessage.objectProperties,
                    role = roomChatMessage.role

                ),
                videoChatMessageData
            )
        stopSelf(requestId)
    }

    fun updateImageMessageStatus(
        requestId: Int,
        roomID: String?,
        clubId: String?,
        roomChatMessage: RoomChatMessage,
        imageChatMessageData: ImageChatMessageData,
        status: String
    ) {

        val requestObject = requestMap[requestId]
        roomChatMessage.objectKey = requestObject?.objectKey
        roomChatMessage.pushKey = requestObject?.pushKey ?: ""
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
            ?.updateImageMessageStatus(
                roomID, clubId,
                ChatMessage(
                    requestObject?.pushKey,
                    roomChatMessage.message,
                    roomChatMessage.sender,
                    roomChatMessage.serverTimestamp,
                    roomChatMessage.clientTimestamp,
                    roomChatMessage.profilePic,
                    false,
                    roomChatMessage.senderId,
                    type = ChatMessageType.IMAGE.value,
                    requestObject?.objectKey,
                    status = status,
                    objectProperties = roomChatMessage.objectProperties,
                    role = roomChatMessage.role
                ),
                imageChatMessageData
            )
    }

    fun updateFileMessageStatus(
        requestId: Int,
        roomID: String?,
        clubId: String?,
        roomChatMessage: RoomChatMessage,
        fileChatMessageData: FileChatMessageData,
        status: String
    ) {

        val requestObject = requestMap[requestId]
        roomChatMessage.objectKey = requestObject?.objectKey
        roomChatMessage.pushKey = requestObject?.pushKey ?: ""
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
            ?.updateFileMessageStatus(
                roomID, clubId,
                ChatMessage(
                    requestObject?.pushKey,
                    roomChatMessage.message,
                    roomChatMessage.sender,
                    roomChatMessage.serverTimestamp,
                    roomChatMessage.clientTimestamp,
                    roomChatMessage.profilePic,
                    false,
                    roomChatMessage.senderId,
                    type = ChatMessageType.VIDEO.value,
                    requestObject?.objectKey,
                    status = status,
                    objectProperties = roomChatMessage.objectProperties,
                    role = roomChatMessage.role

                ),
                fileChatMessageData
            )
    }

    fun updateVideoFileMessageStatus(
        requestId: Int,
        roomID: String?,
        clubId: String?,
        roomChatMessage: RoomChatMessage,
        videoChatMessageData: VideoChatMessageData,
        status: String
    ) {

        val requestObject = requestMap[requestId]
        roomChatMessage.objectKey = requestObject?.objectKey
        roomChatMessage.pushKey = requestObject?.pushKey ?: ""
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
            ?.updateVideoFileMessageStatus(
                roomID, clubId,
                ChatMessage(
                    requestObject?.pushKey,
                    roomChatMessage.message,
                    roomChatMessage.sender,
                    roomChatMessage.serverTimestamp,
                    roomChatMessage.clientTimestamp,
                    roomChatMessage.profilePic,
                    false,
                    roomChatMessage.senderId,
                    type = ChatMessageType.VIDEO.value,
                    requestObject?.objectKey,
                    status = status,
                    objectProperties = roomChatMessage.objectProperties,
                    role = roomChatMessage.role

                ),
                videoChatMessageData
            )
    }


}