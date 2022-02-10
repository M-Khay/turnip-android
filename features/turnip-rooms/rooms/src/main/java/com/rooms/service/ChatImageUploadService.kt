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
import com.esafirm.imagepicker.model.Image
import com.rooms.network.data.roomChat.ChatImageUploadRequest
import com.rooms.network.data.roomChat.ChatImageUploadUrlResponse
import com.rooms.network.remote.ApiClient
import com.rooms.network.remote.ApiConstant
import com.rooms.service.event.ChatImageUploadEvent
import com.rooms.service.event.RoomEvent
import com.rooms.service.event.RoomRxBus
import com.rooms.ui.settings.RoomSettingsFragment
import com.rooms.util.ImageUtil
import gg.turnip.chat.ui.data.RoomChatMessage
import gg.turnip.crash_reporting.TurnipCrashReportingApi
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.realtime.TurnipRealTimeApi
import gg.turnip.realtime.firebaseDatabase.data.ChatMessage
import gg.turnip.realtime.firebaseDatabase.data.ChatMessageType
import gg.turnip.realtime.firebaseDatabase.data.ImageChatMessageData
import gg.turnip.realtime.firebaseDatabase.data.ImageProperties
import gg.turnip.streamer.network.remote.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import okhttp3.ResponseBody
import java.io.File
import kotlin.coroutines.CoroutineContext

class ChatImageUploadService : LifecycleService() {
    private val job = Job()
    private lateinit var repository: ApiClient
    private val scope = CoroutineScope(coroutineContext)
    private val coroutineContext: CoroutineContext get() = Job() + Dispatchers.Default

    var chatImageUploadUrlResponse: ChatImageUploadUrlResponse? = null

    val getUploadUrlResponse: LiveData<StatefulResult<ChatImageUploadUrlResponse>>
        get() = _getUploadUrlResponse
    private val _getUploadUrlResponse =
        MutableLiveData<StatefulResult<ChatImageUploadUrlResponse>>()

    val uploadImageResponse: LiveData<StatefulResult<ResponseBody>>
        get() = _uploadImageResponse
    private val _uploadImageResponse = MutableLiveData<StatefulResult<ResponseBody>>()


    private var objectKey: String? = null
    private var pushKey: String? = null
    private var clubId: String? = null
    private var roomId: String? = null
    private var selectedImage: Uri? = null
    private var roomChatMessage: RoomChatMessage? = null
    var thumbnailBitmap : Bitmap? = null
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
        UPLOAD_MULTIPLE_IMAGE
    }

    override fun onCreate() {
        super.onCreate()
        repository = ApiClient(application.applicationContext)
        wireObserver()
    }

    private fun wireObserver() {
        getUploadUrlResponse.observe(this, {
            when (it) {
                is Success<ChatImageUploadUrlResponse> -> {
                    Log.d("ImageUpload", it.data.toString())
                    chatImageUploadUrlResponse = it.data

                   val thumbnailBitmapFile =  ImageUtil.scaleBitmap(selectedImage!!,1024*8,baseContext)

                    thumbnailBitmapFile?.let { it1 ->
                        uploadThumbnailImage(1,it.data.data?.uploadUrlThumbnail?:"",
                            it1,
                            baseContext
                        )
                    }
                    uploadImage(0,
                        it.data.data?.uploadUrl ?: "",
                        File(ImageUtil.getFilePath(selectedImage!!,baseContext)),
                        baseContext
                    )
                }
                is Failed -> {
                    Log.d(RoomSettingsFragment.TAG, "error api failed")
                    updateFailedImageMessageData( roomId, clubId ?: "",
                        roomChatMessage!!,
                        ImageChatMessageData(
                            "",
                            chatImageUploadUrlResponse?.data?.uploadUrl ?: "",
                            chatImageUploadUrlResponse?.data?.uploadUrlThumbnail ?: ""
                        )
                    )

                }
            }
        })

        uploadImageResponse.observe(this, {
            when (it) {
                is Success<ResponseBody> -> {
                    Log.d("ImageUpload", it.data.toString())
                    updateImageMessageData(
                        roomId, clubId ?: "",
                        roomChatMessage!!,
                        ImageChatMessageData(
                            "",
                            chatImageUploadUrlResponse?.data?.uploadUrl ?: "",
                            chatImageUploadUrlResponse?.data?.uploadUrlThumbnail ?: ""
                        )
                    )
                    RoomRxBus.publish(
                        ChatImageUploadEvent(roomChatMessage!!,true)
                    )
                }
                is Failed -> {
                    updateFailedImageMessageData( roomId, clubId ?: "",
                        roomChatMessage!!,
                        ImageChatMessageData(
                            "",
                            chatImageUploadUrlResponse?.data?.uploadUrl ?: "",
                            chatImageUploadUrlResponse?.data?.uploadUrlThumbnail ?: ""
                        )
                    )
                    Log.d(RoomSettingsFragment.TAG, "error api failed")
                }
            }
        })
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        val result = Service.START_STICKY
        when (intent?.action) {
            Action.UPLOAD_SINGLE_IMAGE.name -> {
                objectKey = intent.getStringExtra(OBJECT_KEY)
                pushKey = intent.getStringExtra(PUSH_KEY)
                selectedImage = intent.getParcelableExtra(SELECTED_IMAGE_URI)
                clubId = intent.getStringExtra(CLUB_ID)
                roomId = intent.getStringExtra(ROOM_ID)
                roomChatMessage = intent.getSerializableExtra(ROOM_CHAT_MESSAGE) as RoomChatMessage
                getUploadUrl(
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

    fun getUploadUrl(chatImageUploadRequest: ChatImageUploadRequest, context: Context) {
        try {
            scope.launch {
                try {
                    StatefulResponseHandler(_getUploadUrlResponse) {
                        repository.getUploadUrl(chatImageUploadRequest)
                    }.handleResponse(context)
                }catch (e: Exception){
                    updateFailedImageMessageData( roomId, clubId ?: "",
                        roomChatMessage!!,
                        ImageChatMessageData(
                            "",
                            chatImageUploadUrlResponse?.data?.uploadUrl ?: "",
                            chatImageUploadUrlResponse?.data?.uploadUrlThumbnail ?: ""
                        )
                    )
                    Log.d("Exclusive", "${e.message}")
                }
            }
        }catch (e: Exception){
            Log.d("Exception", "${e.message}")
        }
    }


    fun uploadImage(requestId: Int, uploadUrl: String, imageFile: File, context: Context) {

        scope.launch(ApiConstant.context) {
            try {
                StatefulResponseHandler(_uploadImageResponse) {
                    repository.uploadImageChat(
                        uploadUrl,
                        imageFile
                    )
                }.handleResponse(context)
                Log.d("requestID", "$requestId")

            } catch (e: java.lang.Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
            }

        }
    }

    fun uploadThumbnailImage(requestId: Int, uploadUrl: String, imageFile: File, context: Context) {

        scope.launch(ApiConstant.context) {
            try {
                ResponseHandler(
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
        roomID: String?,
        clubId: String?,
        roomChatMessage: RoomChatMessage,
        imageChatMessageData: ImageChatMessageData
    ) {
        roomChatMessage.objectKey = objectKey
        roomChatMessage.pushKey = pushKey

        val resolution = ImageUtil.getImageResolution(selectedImage,baseContext)
        roomChatMessage.imageProperties = ImageProperties(resolution.first,resolution.second,selectedImage.toString())

        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
            ?.updateImageMessageData(
                roomID, clubId,
                ChatMessage(
                    pushKey,
                    roomChatMessage.message,
                    roomChatMessage.sender,
                    roomChatMessage.serverTimestamp,
                    roomChatMessage.clientTimestamp,
                    roomChatMessage.profilePic,
                    false,
                    roomChatMessage.senderId,
                    type = ChatMessageType.IMAGE.value,
                    objectKey,
                    status="success",
                    imageProperties = roomChatMessage.imageProperties
                ),
                imageChatMessageData
            )
    }

    fun updateFailedImageMessageData(
        roomID: String?,
        clubId: String?,
        roomChatMessage: RoomChatMessage,
        imageChatMessageData: ImageChatMessageData
    ) {
        roomChatMessage.objectKey = objectKey
        roomChatMessage.pushKey = pushKey

//        val resolution = ImageUtil.getImageResolution(selectedImage?.uri,baseContext)
//        roomChatMessage.imageProperties = ImageProperties(resolution.first,resolution.second,selectedImage?.path)

        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
            ?.updateImageMessageData(
                roomID, clubId,
                ChatMessage(
                    pushKey,
                    roomChatMessage.message,
                    roomChatMessage.sender,
                    roomChatMessage.serverTimestamp,
                    roomChatMessage.clientTimestamp,
                    roomChatMessage.profilePic,
                    false,
                    roomChatMessage.senderId,
                    type = ChatMessageType.IMAGE.value,
                    objectKey,
                    status="failed",
                    imageProperties = roomChatMessage.imageProperties
                ),
                imageChatMessageData
            )
    }

}