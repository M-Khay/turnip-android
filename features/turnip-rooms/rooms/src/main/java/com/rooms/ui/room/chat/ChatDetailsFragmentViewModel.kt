package com.rooms.ui.room.chat

import android.app.Application
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.google.firebase.database.ChildEventListener
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.rooms.service.ChatImageUploadService
import com.rooms.util.ImageUtil
import gg.turnip.chat.ui.data.RoomChatMessage
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.realtime.TurnipRealTimeApi
import gg.turnip.realtime.firebaseDatabase.data.*
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Log
import gg.turnip.streamer.utils.Prefs

class ChatDetailsFragmentViewModel(val context: Application) : AndroidViewModel(context) {

    val roomChatFirebaseData: MutableLiveData<MutableList<RoomChatMessage>> = MutableLiveData()

    private val messages: MutableList<RoomChatMessage> = mutableListOf()


    private val roomChatChildListener: ChildEventListener = object : ChildEventListener {

        override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {
            val data = snapshot.getValue(RoomChatMessage::class.java)
            if (data != null && messages.find { it.pushKey == data.pushKey } == null)
                if (data.status == "success" || data.status.isNullOrEmpty() || data.senderId == Prefs.getString(Constants.USER_ID)) {
                    messages.add(data)
                    roomChatFirebaseData.postValue(messages)
                    Log.d(TAG, "onChildAdded:  $data")
                }
        }

        override fun onChildChanged(snapshot: DataSnapshot, previousChildName: String?) {
            val data = snapshot.getValue(RoomChatMessage::class.java)
            data?.let { message ->
                if (data.status == "success" || data.status.isNullOrEmpty() || data.senderId == Prefs.getString(
                        Constants.USER_ID
                    )
                ) {

                    val index = messages.indexOfFirst { it.pushKey == message.pushKey }
                    if (index == -1) {
                        messages.add(data)
                    } else {
                        messages[index] = message
                    }
                }
            }
            roomChatFirebaseData.postValue(messages)
        }

        override fun onChildRemoved(snapshot: DataSnapshot) {
            val data = snapshot.getValue(RoomChatMessage::class.java)
            Log.d(TAG, "onChildRemoved:  $data")
            val deletedMessage = messages.find { it.pushKey == data?.pushKey }
            messages.remove(deletedMessage)
            roomChatFirebaseData.postValue(messages)
        }

        override fun onChildMoved(snapshot: DataSnapshot, previousChildName: String?) {
            val data = snapshot.getValue(Any::class.java)
            Log.d(TAG, "onChildMoved:  $data")
        }

        override fun onCancelled(error: DatabaseError) {
            Log.e(TAG, "Can't listen to query $error", error.toException())
        }
    }

    fun subscribeToFirebaseDB(channelKey: String?, clubId: String?) {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
            ?.subscribeToRoomChat(channelKey, clubId, roomChatChildListener)
    }

    fun unSubscribeToFirebaseDB(channelKey: String?, clubId: String?) {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
            ?.unsubscribeToRoomChat(channelKey, clubId, roomChatChildListener)
    }

    fun sendMessage(roomID: String?, clubId: String?, roomChatMessage: RoomChatMessage) {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)?.sendMessage(
            roomID, clubId,
            ChatMessage(
                "",
                roomChatMessage.message,
                roomChatMessage.sender,
                roomChatMessage.serverTimestamp,
                roomChatMessage.clientTimestamp,
                roomChatMessage.profilePic,
                false,
                roomChatMessage.senderId,
                type = ChatMessageType.CHAT.value
            )
        )
    }

    fun sendImageMessage(
        roomID: String?,
        clubId: String?,
        roomChatMessage: RoomChatMessage,
        imageChatMessageData: ImageChatMessageData,
        selectedImage: Uri
    ) {
        roomChatMessage.roomId = roomID
        roomChatMessage.clubId = clubId
        val resolution = ImageUtil.getImageResolution(selectedImage,context)
        roomChatMessage.imageProperties = ImageProperties(resolution.first,resolution.second,selectedImage.toString())

        var imageMessageKeys: Pair<String?, String?>? = null

        imageMessageKeys =
            TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)?.sendImageMessage(
                roomID, clubId,
                ChatMessage(
                    "",
                    roomChatMessage.message,
                    roomChatMessage.sender,
                    roomChatMessage.serverTimestamp,
                    roomChatMessage.clientTimestamp,
                    roomChatMessage.profilePic,
                    false,
                    roomChatMessage.senderId,
                    type = ChatMessageType.IMAGE.value,
                    status = "sending",
                    imageProperties = roomChatMessage.imageProperties
                ),
                imageChatMessageData
            )
        startImageUploadService(roomID, clubId, selectedImage, roomChatMessage,imageMessageKeys?.first!!,imageMessageKeys?.second!!,ChatImageUploadService.Action.UPLOAD_SINGLE_IMAGE)
    }

    fun retrySendingImageMessage( roomID: String?,
                                  clubId: String?,
                                  roomChatMessage: RoomChatMessage,
                                  imageChatMessageData: ImageChatMessageData,
                                  selectedImage: Uri
    ) {
        roomChatMessage.roomId = roomID
        roomChatMessage.clubId = clubId
        val resolution = ImageUtil.getImageResolution(selectedImage, context)
        roomChatMessage.imageProperties =
            ImageProperties(resolution.first, resolution.second, selectedImage.toString())
        startImageUploadService(roomID, clubId, selectedImage, roomChatMessage,roomChatMessage.pushKey!!,roomChatMessage.objectKey!!,
            ChatImageUploadService.Action.RETRY_UPLOAD_SINGLE_IMAGE
        )

    }

        private fun startImageUploadService(
        roomId: String?,
        clubId: String?,
        selectedImage: Uri,
        roomChatMessage: RoomChatMessage,
        pushKey: String,
        objectKey:String,
        action: ChatImageUploadService.Action){
        val uploadImageData = Bundle()
        uploadImageData.putString(ChatImageUploadService.PUSH_KEY, pushKey)
        uploadImageData.putString(ChatImageUploadService.OBJECT_KEY, objectKey)
        uploadImageData.putParcelable(ChatImageUploadService.SELECTED_IMAGE_URI, selectedImage)
        uploadImageData.putString(ChatImageUploadService.CLUB_ID, clubId ?: "")
        uploadImageData.putString(ChatImageUploadService.ROOM_ID, roomId ?: "")
        uploadImageData.putSerializable(ChatImageUploadService.ROOM_CHAT_MESSAGE, roomChatMessage)

        context.startService(Intent(context, ChatImageUploadService::class.java).apply {
            this.action = action.name
        }.putExtras(uploadImageData))
    }

//    fun updateImageMessageData(
//        roomID: String?,
//        clubId: String?,
//        roomChatMessage: RoomChatMessage,
//        imageChatMessageData: ImageChatMessageData
//    ) {
//        roomChatMessage.objectKey = imageMessageKeys?.second
//        roomChatMessage.pushKey = imageMessageKeys?.first
//
//        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
//            ?.updateImageMessageData(
//                roomID, clubId,
//                ChatMessage(
//                    imageMessageKeys?.first,
//                    roomChatMessage.message,
//                    roomChatMessage.sender,
//                    roomChatMessage.serverTimestamp,
//                    roomChatMessage.clientTimestamp,
//                    roomChatMessage.profilePic,
//                    false,
//                    roomChatMessage.senderId,
//                    type = ChatMessageType.IMAGE.value,
//                    imageMessageKeys?.second
//                ),
//                imageChatMessageData
//            )
//    }


    fun setRoomOffset(
        userId: String,
        roomID: String,
        clubId: String?,
        readOffsetChat: ReadOffsetChat
    ) {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
            ?.setReadOffsetForRoom(userId, roomID, clubId, readOffsetChat)
    }

    fun deleteMessage(roomID: String?, clubId: String?, pushKey: String) {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
            ?.deleteChatMessageNode(roomID, clubId, pushKey)
    }

    fun getPushKeyForItem(pos: Int): String? {
        if (messages.size > pos && pos >= 0) {
            return messages[pos].pushKey
        }
        return ""
    }

    companion object {
        const val TAG = "ChatDetailsFragmentViewModel"
    }
}