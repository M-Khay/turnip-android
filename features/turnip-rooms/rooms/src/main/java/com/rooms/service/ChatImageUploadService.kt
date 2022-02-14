package com.rooms.service

import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.rooms.network.data.roomChat.ChatImageUploadRequest
import com.rooms.network.data.roomChat.ChatImageUploadUrlResponse
import com.rooms.network.remote.ApiClient
import com.rooms.network.remote.ApiConstant
import com.rooms.service.event.ChatImageUploadEvent
import com.rooms.service.event.RoomRxBus
import com.rooms.util.ImageUtil
import gg.turnip.chat.ui.data.RoomChatMessage
import gg.turnip.crash_reporting.TurnipCrashReportingApi
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.realtime.TurnipRealTimeApi
import gg.turnip.realtime.firebaseDatabase.data.ChatMessage
import gg.turnip.realtime.firebaseDatabase.data.ChatMessageType
import gg.turnip.realtime.firebaseDatabase.data.ImageChatMessageData
import gg.turnip.realtime.firebaseDatabase.data.ObjectProperties
import gg.turnip.streamer.network.remote.ResponseHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.io.File
import kotlin.coroutines.CoroutineContext

class ChatImageUploadService : LifecycleService() {
    data class ImageUploadObject(
        val objectKey: String?,
        val pushKey: String?,
        val clubId: String?,
        val roomID: String?,
        val selectedImage: Uri?,
        val roomChatMessage: RoomChatMessage?,
        var chatImageUploadUrlResponse: ChatImageUploadUrlResponse?
    )

    private val requestMap = mutableMapOf<Int, ImageUploadObject>()
    private val job = Job()
    private lateinit var repository: ApiClient
    private val scope = CoroutineScope(coroutineContext)
    private val coroutineContext: CoroutineContext get() = Job() + Dispatchers.Default

//    var chatImageUploadUrlResponse: ChatImageUploadUrlResponse? = null

    val getUploadUrlResponse: LiveData<ChatImageUploadUrlResponse>
        get() = _getUploadUrlResponse
    private val _getUploadUrlResponse =
        MutableLiveData<ChatImageUploadUrlResponse>()

    val uploadImageResponse: LiveData<Int>
        get() = _uploadImageResponse
    private val _uploadImageResponse = MutableLiveData<Int>()


    companion object {
        const val OBJECT_KEY = "object_key"
        const val PUSH_KEY = "push_key"
        const val SELECTED_IMAGE_URI = "selected_image_uri"
        const val ROOM_ID = "room_id"
        const val CLUB_ID = "club_id"
        const val ROOM_CHAT_MESSAGE = "room_chat_message"
    }

    enum class Action {
        UPLOAD_SINGLE_IMAGE,
        UPLOAD_MULTIPLE_IMAGE,
        RETRY_UPLOAD_SINGLE_IMAGE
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
            Action.RETRY_UPLOAD_SINGLE_IMAGE.name->{

                var objectKey: String? = null
                var pushKey: String? = null
                var clubId: String? = null
                var roomId: String? = null
                var selectedImage: Uri? = null
                var roomChatMessage: RoomChatMessage? = null
                var thumbnailBitmap: Bitmap? = null

                objectKey = intent.getStringExtra(OBJECT_KEY)
                pushKey = intent.getStringExtra(PUSH_KEY)
                selectedImage = intent.getParcelableExtra(SELECTED_IMAGE_URI)
                clubId = intent.getStringExtra(CLUB_ID)
                roomId = intent.getStringExtra(ROOM_ID)
                roomChatMessage = intent.getSerializableExtra(ROOM_CHAT_MESSAGE) as RoomChatMessage

                requestMap[startId] = ImageUploadObject(
                    objectKey,
                    pushKey,
                    clubId,
                    roomId,
                    selectedImage,
                    roomChatMessage,
                    null
                )

                val requestObject = requestMap[startId]
                updateImageMessageStatus(
                    startId, requestObject?.roomID, requestObject?.clubId,
                    requestObject?.roomChatMessage!!,
                    ImageChatMessageData(
                        "",
                        "",
                        ""
                    ),
                    "sending"
                )
                getUploadUrl(
                    startId,
                    ImageUtil.getRequestBodyForChatImageUpload(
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
                var selectedImage: Uri? = null
                var roomChatMessage: RoomChatMessage? = null
                var thumbnailBitmap: Bitmap? = null

                objectKey = intent.getStringExtra(OBJECT_KEY)
                pushKey = intent.getStringExtra(PUSH_KEY)
                selectedImage = intent.getParcelableExtra(SELECTED_IMAGE_URI)
                clubId = intent.getStringExtra(CLUB_ID)
                roomId = intent.getStringExtra(ROOM_ID)
                roomChatMessage = intent.getSerializableExtra(ROOM_CHAT_MESSAGE) as RoomChatMessage

                requestMap[startId] = ImageUploadObject(
                    objectKey,
                    pushKey,
                    clubId,
                    roomId,
                    selectedImage,
                    roomChatMessage,
                    null
                )

                getUploadUrl(
                    startId,
                    ImageUtil.getRequestBodyForChatImageUpload(
                        baseContext,
                        selectedImage!!,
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
        getUploadUrlResponse.observe(this, {
//            when (it) {
//                is Success<ChatImageUploadUrlResponse> -> {
            Log.d("ImageUpload", it.data.toString())
//            chatImageUploadUrlResponse = it
            val request = requestMap[it.data?.requestId]
            request?.chatImageUploadUrlResponse = it
            val bitmap = requestMap[it.data?.requestId]?.roomChatMessage?.objectProperties?.localUri

            val thumbnailBitmapFile =
                ImageUtil.scaleBitmap(Uri.parse(bitmap!!), 1024 * 8, baseContext)

            thumbnailBitmapFile?.let { it1 ->
                uploadThumbnailImage(
                    1, it.data?.uploadUrlThumbnail ?: "",
                    it1,
                    baseContext
                )
            }
            uploadImage(
                it.data?.requestId!!,
                it.data?.uploadUrl ?: "",
                File(ImageUtil.getFilePath(Uri.parse(bitmap!!), baseContext)),
                baseContext
            )
//                }
//                is Failed -> {
//                    Log.d(RoomSettingsFragment.TAG, "error api failed")
//                    updateFailedImageMessageData( 1, roomId, clubId ?: "",
//                        roomChatMessage!!,
//                        ImageChatMessageData(
//                            "",
//                            chatImageUploadUrlResponse?.data?.uploadUrl ?: "",
//                            chatImageUploadUrlResponse?.data?.uploadUrlThumbnail ?: ""
//                        )
//                    )

//                }
//            }
        })

        uploadImageResponse.observe(this, {
//            when (it) {
//                is Success<Int> -> {
            Log.d("ImageUpload", "$it")
            val requestObject = requestMap[it]

            updateImageMessageData(
                it,
                requestObject?.roomID, requestObject?.clubId ?: "",
                requestObject?.roomChatMessage!!,
                ImageChatMessageData(
                    "",
                    requestObject?.chatImageUploadUrlResponse?.data?.uploadUrl ?: "",
                    requestObject?.chatImageUploadUrlResponse?.data?.uploadUrlThumbnail ?: ""
                )
            )

            RoomRxBus.publish(
                ChatImageUploadEvent(requestObject?.roomChatMessage!!, true)
            )
//                }
//                is Failed -> {
//                    updateFailedImageMessageData(1,  roomId, clubId ?: "",
//                        roomChatMessage!!,
//                        ImageChatMessageData(
//                            "",
//                            chatImageUploadUrlResponse?.data?.uploadUrl ?: "",
//                            chatImageUploadUrlResponse?.data?.uploadUrlThumbnail ?: ""
//                        )
//                    )
//                    Log.d(RoomSettingsFragment.TAG, "error api failed")
//                }
//            }
        })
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
                        repository.getUploadUrl(chatImageUploadRequest)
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

    fun uploadThumbnailImage(requestId: Int, uploadUrl: String, imageFile: File, context: Context) {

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
        roomChatMessage.pushKey = requestObject?.pushKey
        val resolution = ImageUtil.getImageResolution(requestObject?.selectedImage, baseContext)

        roomChatMessage.objectProperties =
            ObjectProperties(
                resolution.first,
                resolution.second,
                requestObject?.selectedImage.toString()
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
                    objectProperties = roomChatMessage.objectProperties
                ),
                imageChatMessageData
            )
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
        roomChatMessage.pushKey = requestObject?.pushKey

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
                    status = "failed",
                    objectProperties = roomChatMessage.objectProperties
                ),
                imageChatMessageData
            )
    }

    fun updateImageMessageStatus(
        requestId: Int,
        roomID: String?,
        clubId: String?,
        roomChatMessage: RoomChatMessage,
        imageChatMessageData: ImageChatMessageData,
        status:String
    ) {

        val requestObject = requestMap[requestId]

        roomChatMessage.objectKey = requestObject?.objectKey
        roomChatMessage.pushKey = requestObject?.pushKey
//        val resolution = ImageUtil.getImageResolution(selectedImage?.uri,baseContext)
//        roomChatMessage.imageProperties = ImageProperties(resolution.first,resolution.second,selectedImage?.path)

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
                    objectProperties = roomChatMessage.objectProperties
                ),
                imageChatMessageData
            )
    }


}