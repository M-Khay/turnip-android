package com.rooms.ui.room.chat

import android.app.Application
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import com.google.firebase.database.*
import com.google.firebase.database.ChildEventListener
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.rooms.network.remote.ApiClient
import com.rooms.service.ChatFileUploadService
import com.rooms.util.RoomMediaUtil
import gg.turnip.chat.ui.data.RoomChatMessage
import gg.turnip.chat.ui.data.UserReaction
import gg.turnip.chat.ui.data.UserReactionValue
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.realtime.TurnipRealTimeApi
import gg.turnip.realtime.firebaseDatabase.data.*
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Log
import gg.turnip.streamer.utils.Prefs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlin.coroutines.CoroutineContext

const val CHAT_LMQ_COUNT = 500
const val RMQ_FETCH_SIZE = 50

class ChatDetailsFragmentViewModel(val context: Application) : AndroidViewModel(context) {

    private val repository = ApiClient(context)
    private val coroutineContext: CoroutineContext get() = Job() + Dispatchers.Default
    private val scope = CoroutineScope(coroutineContext)

    //LMQ
    val roomChatFirebaseData: MutableList<RoomChatMessage> = mutableListOf()

    val chatSlowModeValue: MutableLiveData<Boolean> = MutableLiveData()
    val privilegedChatModeValue: MutableLiveData<Boolean> = MutableLiveData()
    val postingLinksAllowed: MutableLiveData<Boolean> = MutableLiveData()

    val chatSettingsValue: MutableLiveData<RoomChatSettings> = MutableLiveData()


    private var lastSentMessage: RoomChatMessage? = null

    private var sameChatTimeOut: Int = 0
    private var slowModeTimeOut: Int = 0

    private var isSlowModeTimeOver = true

    private val messages: MutableList<RoomChatMessage> = mutableListOf()

    private var roomId: String? = null
    private var clubId: String? = null

    private var chatInputViewState: RoomChatFragment.ChatInputState =
        RoomChatFragment.ChatInputState.INITIALIZED

    private val chatSettingsListener: ValueEventListener = object : ValueEventListener {
        override fun onDataChange(snapshot: DataSnapshot) {

            val value = snapshot.getValue(RoomChatSettings::class.java)
            chatSettingsValue.value = value
            chatSlowModeValue.value =
                chatSettingsValue.value?.slowModeChatInterval?.equals(0)?.not() ?: false
            privilegedChatModeValue.value = chatSettingsValue.value?.privilegedChat ?: false
            postingLinksAllowed.value = chatSettingsValue.value?.linksAllowed ?: true

            Log.d(TAG, "ChatModerationForLink Event Listener onChildChanged:  $snapshot")
        }

        override fun onCancelled(error: DatabaseError) {
            Log.e(
                TAG,
                "ChatModerationForLink  Event Listener  Can't listen to query $error",
                error.toException()
            )
        }

    }

    private val roomChatChildListener: ChildEventListener = object : ChildEventListener {
        override fun onChildAdded(snapshot: DataSnapshot, previousChildName: String?) {
            val data = snapshot.getValue(RoomChatMessage::class.java)
            if (data != null && messages.find { it.pushKey == data.pushKey } == null)
                if ((data.status == "success" || data.status.isNullOrEmpty() || data.senderId == Prefs.getString(
                        Constants.USER_ID
                    )) && !data.deleted
                ) {
                    data.roomId = roomId
                    data.clubId = clubId
                    messages.add(data)
                    Log.d(TAG, "onChildAdded:  $data")
                    chatEventListener?.onChatAdded(data)
                }
            if (data?.reactions != null) {
                fetchUserReactions(data)
            }
        }

        override fun onChildChanged(snapshot: DataSnapshot, previousChildName: String?) {
            val data = snapshot.getValue(RoomChatMessage::class.java)
            data?.let { message ->
                Log.d(TAG, "onChildChanged: $message")
                if (data.status == "success" || data.status.isNullOrEmpty() || data.senderId == Prefs.getString(
                        Constants.USER_ID
                    )
                ) {
                    message.roomId = roomId
                    message.clubId = clubId
                    val index = messages.indexOfFirst { it.pushKey == message.pushKey }
                    if (index == -1) {
                        messages.add(data)
                    } else {
                        messages[index] = message
                    }
                    if (data?.reactions != null) {
                        fetchUserReactions(data)
                    }
                    chatEventListener?.onChatUpdated(message)
                }
                if (data.deleted) {
                    val index = messages.indexOfFirst { it.pushKey == message.pushKey }
                    if (index != -1)
                        messages.removeAt(index)
                      chatEventListener?.onChatDeleted(message)
                }
            }
        }

        override fun onChildRemoved(snapshot: DataSnapshot) {
            val data = snapshot.getValue(RoomChatMessage::class.java)
            Log.d(TAG, "onChildRemoved:  $data")
            messages.find { it.pushKey == data?.pushKey }?.let {
                messages.remove(it)

//                if (data?.type == ChatMessageType.IMAGE.value) {
//                    chatEventListener?.onChatDeleted(it)
//                }
            }
        }

        override fun onChildMoved(snapshot: DataSnapshot, previousChildName: String?) {
            val data = snapshot.getValue(Any::class.java)
            Log.d(TAG, "onChildMoved:  $data")
        }

        override fun onCancelled(error: DatabaseError) {
            Log.e(TAG, "Can't listen to query $error", error.toException())
        }
    }
    var chatEventListener : RoomChatFragment.RoomChatListener? = null

    private fun fetchUserReactions(data: RoomChatMessage) {
        val userId = Prefs.getString(Constants.USER_ID, "") ?: ""
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
            ?.getUserReactionOnMessage(roomId, clubId, data.pushKey, userId) { task ->
                val userReactions =
                    task.result?.getValue(gg.turnip.chat.ui.data.UserReaction::class.java)

                Log.d(TAG, "USerReaction$userReactions")
                val message = messages.first { it.pushKey == data.pushKey }
                message.userReaction = userReactions?.userReaction
                // debug and check if this object was updated as required inside messages list. Otherwise update it in messages list and publish updates
                // 2nd options to update that message object
                val index = messages.indexOfFirst { it.pushKey == message.pushKey }
                if (index != -1) {
                    messages[index] = message
                }
        chatEventListener?.onChatUpdated(message)
            }
//        roomChatFirebaseData.(messages)

//            message.userReaction.
        // enter it into the message and publish the update for the list view
    }

     fun getAllUserReactionsForMessage(data: RoomChatMessage) {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
            ?.getAllReactionsOnMessage(roomId, clubId, data.pushKey) { task ->
//                val allUserReaction = task.result?.getValue(AllUserReaction::class.java)
//                Log.d(TAG, "AllUserReaction $allUserReaction")
                val typeIndicator: GenericTypeIndicator<HashMap<String, UserReaction>> =
                    object : GenericTypeIndicator<HashMap<String, UserReaction>>() {}
//                val typeIndicator : GenericTypeIndicator<HashMap<String, UserReaction>>
                val allUserReaction  = task.result?.getValue(typeIndicator)

//                val allUserReaction : List<AllUserReaction>?= null
//                var result : Any? = null
//                (task.result?.value as HashMap<,*>).values.forEach {
////                    PusherEventListener.gson.fromJson<DonationEntity>(data, DonationEntity::class.java)
//                    Gson().fromJson<UserReaction>(it.toString(),UserReaction::class.java)
//                    result = it
//                }
//                result

                Log.d("JustTesting","$allUserReaction")

//                val data  = task.result?.value as HashMap<String, UserReationTopLevel>
//                Log.d("JustTesting","${data.values}")
//
                var result : UserReactionValue?= null
                allUserReaction?.values?.forEach {
                    it.userReaction?.values?.forEach {
                        result = it
                    }
                }

                result

//                val result = mutableListOf<UserReaction>()
//                var result2 : UserReaction?= null
//                data.values.forEach {
////                    it.userReaction?.forEach {
//                        Log.d("JustTesting",it.toString())
////                    }
//                }


//            message.userReaction.
                // enter it into the message and publish the update for the list view
            }


    }


    fun subscribeToFirebaseDB(
        channelKey: String?,
        clubId: String?,
        chatListener: RoomChatFragment.RoomChatListener
    ) {
        chatEventListener = chatListener
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
            ?.subscribeToRoomChat(channelKey, clubId, CHAT_LMQ_COUNT,roomChatChildListener)
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
            ?.subscribeToChatSettings(channelKey, clubId, chatSettingsListener)

        this.roomId = channelKey
        this.clubId = clubId
    }


    fun unSubscribeToFirebaseDB(channelKey: String?, clubId: String?) {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
            ?.unsubscribeToRoomChat(channelKey, clubId, roomChatChildListener)
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
            ?.unsubscribeToChatSettings(channelKey, clubId, chatSettingsListener)
    }

    fun sendMessage(roomID: String?, clubId: String?, roomChatMessage: RoomChatMessage) {
        saveLastSentMessage(roomChatMessage)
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
                role = roomChatMessage.role,
            )
        )
    }

    private fun saveLastSentMessage(roomChatMessage: RoomChatMessage) {
        lastSentMessage = roomChatMessage
    }

    fun isSameAsLastMessage(roomChatMessage: RoomChatMessage): Boolean {
        return if (System.currentTimeMillis()
                .minus(lastSentMessage?.clientTimestamp ?: 0L) < sameChatTimeOut
        )
            roomChatMessage.message == lastSentMessage?.message
        else false
    }

    fun timeLeftForSameLastMessage(): Long {
        return sameChatTimeOut - System.currentTimeMillis()
            .minus(lastSentMessage?.clientTimestamp ?: 0L)
    }

    // to check if slow mode timeout is over
    fun isAllowedToSendMessage(): Boolean {
        return slowModeTimeOut - System.currentTimeMillis()
            .minus(lastSentMessage?.clientTimestamp ?: 0L) < 0
    }

    fun timeLeftForSlowMode(): Long {
        return slowModeTimeOut - System.currentTimeMillis()
            .minus(lastSentMessage?.clientTimestamp ?: 0L)
    }

    fun setChatInputViewState(chatInputState: RoomChatFragment.ChatInputState) {
        chatInputViewState = chatInputState
    }

    fun getChatInputViewState(): RoomChatFragment.ChatInputState {
        return chatInputViewState
    }

    fun sendImageMessage(
        roomID: String?,
        clubId: String?,
        roomChatMessage: RoomChatMessage,
        imageChatMessageData: ImageChatMessageData,
        selectedImage: Uri?
    ) {
        Log.d(TAG, "sendImageMessage: $roomChatMessage $selectedImage $imageChatMessageData")
        selectedImage?.let {
            roomChatMessage.roomId = roomID
            roomChatMessage.clubId = clubId
            val resolution = RoomMediaUtil.getImageResolution(selectedImage, context)
            roomChatMessage.objectProperties =
                ObjectProperties(resolution.first, resolution.second, selectedImage.toString())

            var imageMessageKeys: Pair<String?, String?>? = null

            imageMessageKeys =
                TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
                    ?.sendImageMessage(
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
                            status = MessageStatus.SENDING.value,
                            objectProperties = roomChatMessage.objectProperties,
                            role = roomChatMessage.role
                        ),
                        imageChatMessageData
                    )
            startChatFileUploadService(
                roomID,
                clubId,
                selectedImage,
                roomChatMessage,
                imageMessageKeys?.first!!,
                imageMessageKeys.second!!,
                null,
                ChatFileUploadService.Action.UPLOAD_SINGLE_IMAGE
            )
        }
    }


    fun sendFileMessage(
        roomID: String?,
        clubId: String?,
        roomChatMessage: RoomChatMessage,
        fileChatMessageData: FileChatMessageData,
        selectedImage: Uri?,
        filePath: String?
    ) {
        selectedImage?.let {
            roomChatMessage.roomId = roomID
            roomChatMessage.clubId = clubId
//            val resolution = ImageUtil.getImageResolution(selectedImage, context)
            roomChatMessage.objectProperties =
                ObjectProperties(200, 100, filePath)

            var imageMessageKeys: Pair<String?, String?>? = null

            imageMessageKeys =
                TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
                    ?.sendFileMessage(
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
                            type = ChatMessageType.FILE.value,
                            status = MessageStatus.SENDING.value,
                            objectProperties = roomChatMessage.objectProperties,
                            role = roomChatMessage.role
                        ),
                        fileChatMessageData
                    )
            startChatFileUploadService(
                roomID,
                clubId,
                selectedImage,
                roomChatMessage,
                imageMessageKeys?.first!!,
                imageMessageKeys.second!!,
                filePath,
                ChatFileUploadService.Action.UPLOAD_FILE
            )
        }
    }

    fun sendVideoFileMessage(
        roomID: String?,
        clubId: String?,
        roomChatMessage: RoomChatMessage,
        videoChatMessageData: VideoChatMessageData,
        selectedImage: Uri?,
        filePath: String?
    ) {
        selectedImage?.let {
            roomChatMessage.roomId = roomID
            roomChatMessage.clubId = clubId
//            val resolution = ImageUtil.getImageResolution(selectedImage, context)
            roomChatMessage.objectProperties =
                ObjectProperties(200, 100, filePath)

            var imageMessageKeys: Pair<String?, String?>? = null

            imageMessageKeys =
                TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
                    ?.sendVideoFileMessage(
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
                            type = ChatMessageType.VIDEO.value,
                            status = MessageStatus.SENDING.value,
                            objectProperties = roomChatMessage.objectProperties,
                            role = roomChatMessage.role
                        ),
                        videoChatMessageData
                    )
            startChatFileUploadService(
                roomID,
                clubId,
                selectedImage,
                roomChatMessage,
                imageMessageKeys?.first!!,
                imageMessageKeys.second!!,
                filePath,
                ChatFileUploadService.Action.UPLOAD_VIDEO_FILE
            )
        }
    }


    fun retrySendingImageMessage(
        roomID: String?,
        clubId: String?,
        roomChatMessage: RoomChatMessage,
        imageChatMessageData: ImageChatMessageData,
        selectedImage: Uri?
    ) {
        selectedImage?.let {

            roomChatMessage.roomId = roomID
            roomChatMessage.clubId = clubId
            val resolution = RoomMediaUtil.getImageResolution(selectedImage, context)
            roomChatMessage.objectProperties =
                ObjectProperties(resolution.first, resolution.second, selectedImage.toString())
            startChatFileUploadService(
                roomID,
                clubId,
                selectedImage,
                roomChatMessage,
                roomChatMessage.pushKey,
                roomChatMessage.objectKey!!,
                null,
                ChatFileUploadService.Action.RETRY_UPLOAD_SINGLE_IMAGE
            )
        }

    }

    fun retrySendingFileMessage(
        roomID: String?,
        clubId: String?,
        roomChatMessage: RoomChatMessage,
        fileChatMessageData: FileChatMessageData,
        selectedImage: Uri?,
        filePath: String?
    ) {
        selectedImage?.let {

            roomChatMessage.roomId = roomID
            roomChatMessage.clubId = clubId
//            val resolution = ImageUtil.getImageResolution(selectedImage, context)
//            roomChatMessage.objectProperties =
//                ObjectProperties(resolution.first, resolution.second, selectedImage.toString())
            roomChatMessage.objectProperties =
                ObjectProperties(200, 100, filePath)
            startChatFileUploadService(
                roomID,
                clubId,
                selectedImage,
                roomChatMessage,
                roomChatMessage.pushKey!!,
                roomChatMessage.objectKey!!,
                filePath,
                ChatFileUploadService.Action.RETRY_UPLOAD_FILE
            )
        }

    }


    fun retrySendingVideoFileMessage(
        roomID: String?,
        clubId: String?,
        roomChatMessage: RoomChatMessage,
        videoChatMessageData: VideoChatMessageData,
        selectedImage: Uri?,
        filePath: String?
    ) {
        selectedImage?.let {

            roomChatMessage.roomId = roomID
            roomChatMessage.clubId = clubId
//            val resolution = ImageUtil.getImageResolution(selectedImage, context)
//            roomChatMessage.objectProperties =
//                ObjectProperties(resolution.first, resolution.second, selectedImage.toString())
            roomChatMessage.objectProperties =
                ObjectProperties(200, 100, filePath)
            startChatFileUploadService(
                roomID,
                clubId,
                selectedImage,
                roomChatMessage,
                roomChatMessage.pushKey,
                roomChatMessage.objectKey!!,
                filePath,
                ChatFileUploadService.Action.RETRY_UPLOAD_VIDEO_FILE
            )
        }

    }

    private fun startChatFileUploadService(
        roomId: String?,
        clubId: String?,
        selectedImage: Uri,
        roomChatMessage: RoomChatMessage,
        pushKey: String,
        objectKey: String,
        filePath: String?,
        action: ChatFileUploadService.Action
    ) {
        val uploadImageData = Bundle()
        uploadImageData.putString(ChatFileUploadService.PUSH_KEY, pushKey)
        uploadImageData.putString(ChatFileUploadService.OBJECT_KEY, objectKey)
        uploadImageData.putParcelable(ChatFileUploadService.SELECTED_IMAGE_URI, selectedImage)
        uploadImageData.putString(ChatFileUploadService.SELECTED_FILE_PATH, filePath ?: "")
        uploadImageData.putString(ChatFileUploadService.CLUB_ID, clubId ?: "")
        uploadImageData.putString(ChatFileUploadService.ROOM_ID, roomId ?: "")
        uploadImageData.putSerializable(ChatFileUploadService.ROOM_CHAT_MESSAGE, roomChatMessage)

        context.startService(Intent(context, ChatFileUploadService::class.java).apply {
            this.action = action.name
        }.putExtras(uploadImageData))
    }

    fun setSameChatTimeOut(value: Int) {
        sameChatTimeOut = value * 1000 // time in milliseconds.
    }

    fun setRoomOffset(
        userId: String,
        roomID: String,
        clubId: String?
    ) {
        if (messages.size > 0) {
            TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
                ?.getCurrentChatCount(
                    roomID, clubId
                ) {
                    if (it.isSuccessful) {
                        it.result?.getValue(Int::class.java)?.let { count ->
                            TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
                                ?.setReadOffsetForRoom(
                                    userId,
                                    roomID,
                                    clubId,
                                    ReadOffsetChat(messages.last().pushKey, count)
                                )
                        }
                    }
                }
        }
    }

    fun deleteMessage(roomID: String?, clubId: String?, pushKey: String, objectKey: String?) {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
            ?.deleteChatMessageNode(roomID, clubId, pushKey, objectKey)
    }

    // TODO pass reaction Id in this method and it will be generalized for all reactions.
    fun sendChatReactionLike(roomID: String?, clubId: String?, roomChatMessage: RoomChatMessage?) {
        roomChatMessage?.let {
            val userId = Prefs.getString(Constants.USER_ID, "") ?: ""
            TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
                ?.sendUserReaction(
                    roomID, clubId, roomChatMessage?.pushKey, userId, UserReaction(
                        hashMapOf(
                            "U+2764" to gg.turnip.realtime.firebaseDatabase.data.UserReactionValue(
                                "U+2764",
                                "Kush",
                                "user image"
                            )
                        )
                    )
                )
        }
    }

    // TODO pass reaction Id in this method and it will be generalized for all reactions.
    fun unsendChatReactionLike(
        roomID: String?,
        clubId: String?,
        roomChatMessage: RoomChatMessage?
    ) {
        roomChatMessage?.let {

            val userId = Prefs.getString(Constants.USER_ID, "") ?: ""

            TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
                ?.unsendUserReaction(roomID, clubId, roomChatMessage?.pushKey, userId)
        }
    }


    fun getPushKeyForItem(pos: Int): String? {
        if (messages.size > pos && pos >= 0) {
            return messages[pos].pushKey
        }
        return ""
    }

    fun setSlowModeValue(value: Int) {
        slowModeTimeOut = value
    }

    fun setIsSlowModeTimeOver(value: Boolean) {
        isSlowModeTimeOver = value
    }

    fun isSlowModeTimeOver() = isSlowModeTimeOver


    fun fetchOlderMessages(pushKey: String) {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)?.fetchMessagesBeforePushKey(roomId!!,clubId!!,
            RMQ_FETCH_SIZE,pushKey, object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                        if (snapshot.exists()) {
                            val list: MutableList<RoomChatMessage> = mutableListOf()
                            snapshot.children.forEach { child ->
                                child.getValue(RoomChatMessage::class.java)?.let {
                                    list.add(it)
                                }
                            }
                            if (list.size > 0) {
                                Log.d(TAG, "onDataChange: ${list}")
                                chatEventListener?.onOlderMessagesFetched(list)
                            }
                        }
                    }

                override fun onCancelled(error: DatabaseError) {
                }

            }
        )

    }


    companion object {
        const val TAG = "ChatDetailsFragmentViewModel"
    }

}