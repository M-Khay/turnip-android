package com.rooms.ui.room.chat

import android.app.Application
import android.content.Context
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.core.net.toFile
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.google.firebase.database.ChildEventListener
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.rooms.network.data.roomChat.ChatImageUploadRequest
import com.rooms.network.data.roomChat.ChatImageUploadUrlResponse
import com.rooms.network.remote.ApiClient
import com.rooms.network.remote.data.GoogleAuthParam
import gg.turnip.chat.ui.data.RoomChatMessage
import gg.turnip.crash_reporting.TurnipCrashReportingApi
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.realtime.TurnipRealTimeApi
import gg.turnip.realtime.firebaseDatabase.data.ChatMessage
import gg.turnip.realtime.firebaseDatabase.data.ChatMessageType
import gg.turnip.realtime.firebaseDatabase.data.ImageChatMessageData
import gg.turnip.realtime.firebaseDatabase.data.ReadOffsetChat
import gg.turnip.streamer.network.remote.ApiConstant
import gg.turnip.streamer.network.remote.ResponseHandler
import gg.turnip.streamer.network.remote.StatefulResponseHandler
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.utils.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import okhttp3.ResponseBody
import java.io.File
import kotlin.coroutines.CoroutineContext

class ChatDetailsFragmentViewModel (val context: Application) : AndroidViewModel(context) {

    private val repository = ApiClient(context)
    private val coroutineContext: CoroutineContext get() = Job() + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)

    val getUploadUrlResponse: LiveData<StatefulResult<ChatImageUploadUrlResponse>>
        get() = _getUploadUrlResponse
    private val _getUploadUrlResponse = MutableLiveData<StatefulResult<ChatImageUploadUrlResponse>>()

    val uploadImageResponse: LiveData<StatefulResult<ResponseBody>>
        get() = _uploadImageResponse
    private val _uploadImageResponse = MutableLiveData<StatefulResult<ResponseBody>>()

    val roomChatFirebaseData: MutableLiveData<MutableList<RoomChatMessage>> = MutableLiveData()

    private val messages : MutableList<RoomChatMessage> = mutableListOf()

    private val roomChatChildListener: ChildEventListener = object : ChildEventListener {

        override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {
            val data = snapshot.getValue(RoomChatMessage::class.java)
            if (data != null && messages.find { it.pushKey == data.pushKey } == null)
                messages.add(data)
                roomChatFirebaseData.postValue(messages)
                Log.d(TAG, "onChildAdded:  $data")
        }

        override fun onChildChanged(snapshot: DataSnapshot, previousChildName: String?) {
            val data = snapshot.getValue(RoomChatMessage::class.java)
            data?.let { message ->
                val index = messages.indexOfFirst { it.pushKey == message.pushKey }
                messages[index] = message
            }
            roomChatFirebaseData.postValue(messages)
        }

        override fun onChildRemoved(snapshot: DataSnapshot) {
            val data = snapshot.getValue(RoomChatMessage::class.java)
            Log.d(TAG, "onChildRemoved:  $data")
            messages.remove(data)
            roomChatFirebaseData.postValue(messages)
        }

        override fun onChildMoved(snapshot: DataSnapshot, previousChildName: String?) {
            val data = snapshot.getValue(Any::class.java)
            Log.d(TAG, "onChildMoved:  $data")        }

        override fun onCancelled(error: DatabaseError) {
            Log.e(TAG, "Can't listen to query $error", error.toException())
        }
    }

    fun subscribeToFirebaseDB(channelKey: String?, clubId :String?) {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)?.subscribeToRoomChat(channelKey,clubId,roomChatChildListener)
    }

    fun unSubscribeToFirebaseDB(channelKey: String?, clubId :String?) {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)?.unsubscribeToRoomChat(channelKey,clubId,roomChatChildListener)
    }

    fun sendMessage(roomID: String?, clubId :String?,roomChatMessage: RoomChatMessage) {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)?.sendMessage(roomID,clubId,
            ChatMessage("",roomChatMessage.message,roomChatMessage.sender,roomChatMessage.serverTimestamp,roomChatMessage.clientTimestamp,roomChatMessage.profilePic,false,roomChatMessage.senderId,type = ChatMessageType.CHAT.value)
        )
    }
    fun sendImageMessage(roomID: String?, clubId :String?,roomChatMessage: RoomChatMessage, imageChatMessageData: ImageChatMessageData) {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)?.sendImageMessage(roomID,clubId,
            ChatMessage("",roomChatMessage.message,roomChatMessage.sender,roomChatMessage.serverTimestamp,roomChatMessage.clientTimestamp,roomChatMessage.profilePic,false,roomChatMessage.senderId,type = ChatMessageType.IMAGE.value),
            imageChatMessageData
        )
    }

    fun setRoomOffset(userId: String,roomID: String, clubId: String? , readOffsetChat: ReadOffsetChat) {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)?.setReadOffsetForRoom(userId, roomID, clubId, readOffsetChat)
    }

    fun deleteMessage(roomID: String?, clubId: String?, pushKey: String) {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)?.deleteChatMessageNode(roomID, clubId, pushKey)
    }

    fun getPushKeyForItem(pos: Int): String {
        if (messages.size > pos && pos >= 0) {
            return messages[pos].pushKey
        }
        return  ""
    }


    fun getUploadUrl(chatImageUploadRequest: ChatImageUploadRequest, context: Context){
        scope.launch {
            StatefulResponseHandler(_getUploadUrlResponse) {
                repository.getUploadUrl(chatImageUploadRequest)
            }.handleResponse(context)
        }
    }


    fun uploadImage(uploadUrl:String, imageFile: File) {

        scope.launch(ApiConstant.context) {
            try {
                    StatefulResponseHandler(_uploadImageResponse) {
                        repository.uploadImageChat(
                            uploadUrl,
                            imageFile
                        )
                    }.handleResponse(context)
            }catch (e: java.lang.Exception) {
                TurnipPlatformApiImpl.getApp().getAPI(TurnipCrashReportingApi::class.java)
            }
        }
    }

    companion object {
        const val TAG = "ChatDetailsFragmentViewModel"
    }
}