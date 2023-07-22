package gg.turnip.realtime

import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.database.ChildEventListener
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.ValueEventListener
import gg.turnip.realtime.firebaseDatabase.data.*

interface TurnipRealTimeApi {
    fun connect()
    fun subscribe(subscribe: Subscribe, eventListener: TurnipRealTimeEventListener)
    fun unSubscribe(channelId: String);
    fun connectIfNotConnected()

    //firebase database
    fun subscribeToAudioRoomChild(
        channelKey: String?,
        memberCount: Int,
        userId: String,
        childEventListener: ChildEventListener
    )
    fun unsubscribeToAudioRoomChild(channelKey: String?,
                                    memberCount: Int,
                                    userId: String,
                                    childEventListener: ChildEventListener)

    fun subscribeToWatchParty(key: String?, valueEventListener: ValueEventListener)
    fun unsubscribeToWatchParty(key: String?, valueEventListener: ValueEventListener)
    fun loginWithFirebaseApp(firebaseToken: String)
    fun updatePlayerInfo(roomID: String, info: WatchPartyPlayerInfo)

    fun subscribeToRoomChat(
        channelKey: String?,
        clubKey: String?,
        itemCount: Int,
        childEventListener: ChildEventListener
    )

    fun unsubscribeToRoomChat(
        channelKey: String?,
        clubKey: String?,
        childEventListener: ChildEventListener
    )

    fun subscribeToRoomFiles(
        roomKey: String?,
        clubKey: String?,
        childEventListener: ChildEventListener
    )

    fun subscribeToRoomImage(
        roomKey: String?,
        clubKey: String?,
        childEventListener: OnCompleteListener<DataSnapshot>
    )


    fun unsubscribeToRoomFiles(
        roomKey: String?,
        clubKey: String?,
        childEventListener: ChildEventListener
    )

    fun unsubscribeToRoomImage(
        roomKey: String?,
        clubKey: String?,
        childEventListener: ChildEventListener
    )

    fun subscribeToChatSlowMode(
        channelKey: String?,
        clubKey: String?,
        eventListener: ValueEventListener
    )
    fun subscribeToPrivilegedChatMode(
        channelKey: String?,
        clubKey: String?,
        eventListener: ValueEventListener
    )

    fun subscribeToChatSettings(
        roomID: String?,
        clubKey: String?,
        eventListener: ValueEventListener
    )

    fun unsubscribeToChatSlowMode(
        channelKey: String?,
        clubKey: String?,
        childEventListener: ValueEventListener
    )

    fun unsubscribeToPrivilegedChatMode(
        channelKey: String?,
        clubKey: String?,
        childEventListener: ValueEventListener
    )

     fun unsubscribeToChatSettings(
        channelKey: String?,
        clubKey: String?,
        childEventListener: ValueEventListener
    )

    fun sendMessage(roomID: String?, clubId: String?, roomChatMessage: ChatMessage) : Pair<String?, String?>?

    fun sendImageMessage(
        roomID: String?,
        clubId: String?,
        roomChatMessage: ChatMessage,
        imageChatMessageData: ImageChatMessageData
    ): Pair<String?, String?>?

    fun sendFileMessage(
        roomID: String?,
        clubId: String?,
        roomChatMessage: ChatMessage,
        fileChatMessageData: FileChatMessageData
    ): Pair<String?, String?>?

    fun sendVideoFileMessage(
        roomID: String?,
        clubId: String?,
        roomChatMessage: ChatMessage,
        fileChatMessageData: VideoChatMessageData
    ): Pair<String?, String?>?


    fun updateImageMessageData(
        roomID: String?,
        clubId: String?,
        roomChatMessage: ChatMessage,
        imageChatMessageData: ImageChatMessageData
    )

    fun updateFileMessageData(
        roomID: String?,
        clubId: String?,
        roomChatMessage: ChatMessage,
        fileChatMessageData: FileChatMessageData
    )


    fun updateVideoFileMessageData(
        roomID: String?,
        clubId: String?,
        roomChatMessage: ChatMessage,
        fileChatMessageData: VideoChatMessageData
    )

    fun updateImageMessageStatus(
        roomID: String?,
        clubId: String?,
        roomChatMessage: ChatMessage,
        imageChatMessageData: ImageChatMessageData
    )

    fun updateFileMessageStatus(
        roomID: String?,
        clubId: String?,
        roomChatMessage: ChatMessage,
        fileChatMessageData: FileChatMessageData
    )

    fun updateVideoFileMessageStatus(
        roomID: String?,
        clubId: String?,
        roomChatMessage: ChatMessage,
        videoChatMessageData: VideoChatMessageData
    )


    fun getImageMessageData(
        roomID: String?,
        clubId: String?,
        objectKey: String?,
        valueEventListener: ValueEventListener
    )


    fun getChatMessage(
        roomID: String?,
        clubId: String?,
        pushKey: String?,
        onCompleteListener: OnCompleteListener<DataSnapshot?>
    )

    fun getFileMessageData(
        roomID: String?,
        clubId: String?,
        objectKey: String?,
        valueEventListener: ValueEventListener
    )


    fun getVideoFileMessageData(
        roomID: String?,
        clubId: String?,
        objectKey: String?,
        valueEventListener: ValueEventListener
    )

    fun setReadOffsetForRoom(
        userId: String,
        roomID: String,
        clubId: String?,
        readOffsetChat: ReadOffsetChat
    )

    fun deleteChatMessageNode(roomID: String?, clubId: String?, pushKey: String, objectKey: String?)

    fun sendUserReaction(roomID: String?, clubId: String?, pushKey: String,userId: String, userReaction: UserReaction)

    fun unsendUserReaction(roomID: String?, clubId: String?, pushKey: String,userId: String)

    fun getUserReactionOnMessage(roomID: String?, clubId: String?, pushKey: String,userId: String, completionListener: OnCompleteListener<DataSnapshot>)

    fun getAllReactionsOnMessage(roomID: String?, clubId: String?, pushKey: String, completionListener: OnCompleteListener<DataSnapshot>)

    fun getCurrentChatCount(channelKey: String?, clubId: String?, onCompleteListener: OnCompleteListener<DataSnapshot?>)

    fun subscribeToPolls(roomID: String?, clubId: String?, pollsListener: ChildEventListener)

    fun subscribeToAllPolls(roomID: String?, clubId: String?, pollsListener: ChildEventListener)

    fun unSubscribeToPolls(roomID: String?, clubId: String?, pollsListener: ChildEventListener)

    fun unSubscribeToAllPolls(roomID: String?, clubId: String?, pollsListener: ChildEventListener)

    fun getPollResponseForUser(pollId : String,clubId: String,roomID: String, userId: String, completeListener: OnCompleteListener<DataSnapshot>)

    fun getPollDetails(pollId: String, clubId: String, roomId: String, completionListener: OnCompleteListener<DataSnapshot>)

    fun getZapBackCounts( clubId: String, zapId: String, completionListener: OnCompleteListener<DataSnapshot>)
    fun getAllReactionsOnZap( clubId: String, zapId: String, completionListener: OnCompleteListener<DataSnapshot>)

    fun subscribeRoomToMemberCount(channelKey: String?, memberCountListener: ValueEventListener)
    fun unSubscribeRoomToMemberCount(channelKey: String?, memberCountListener: ValueEventListener)

    fun getRaisedHandMembers(roomId: String, limit : Int, listener : OnCompleteListener<DataSnapshot>)

    fun fetchMessagesBeforePushKey(
        channelKey: String,
        clubKey: String,
        loadSize: Int,
        pushKey: String?,
        completionListener: ValueEventListener
    )

    fun fetchMessageFromPushKey(
        channelKey: String,
        clubKey: String,
        pushKey: String,
        childEventListener: OnCompleteListener<DataSnapshot>
    )

    fun subscribeNotificationsCount(profileId : String, userId : String, listener : ValueEventListener)
    fun unSubscribeNotificationsCount(profileId : String, userId : String, listener : ValueEventListener)
}

interface TurnipRealTimeEventListener {
    fun onEvent(channelType: ChannelType, eventType: EventType, data: String)
}

data class Subscribe(val channelId: String, val eventList: List<EventType>)

enum class EventType(val eventName: String) {
    DEFAULT("default_event"),
    CHAT("chat"),
    DONATION("donation"),
    SUBSCRIPTION("subscription"),
    STATS("stats"),
    RECONNECT("force_reconnect"),
    JOIN_ROOM("room.join"),
    LEAVE_ROOM("room.leave"),
    EMPTY_ROOM("room.empty"),
    KICK_ROOM("room.kick"),
    MUTE_ROOM("room.mute"),
    CLUB_ROLE_CHANGE("club.changeRole"),
    UPDATE_PUBLISHER("room.updatePublisher"),
    SWITCH_TO_HOST("room.switchToHost"),
    SWITCH_TO_AUDIENCE("room.switchToAudience"),
    ROOM_UPDATE_MEMBERS("room.memberListUpdate"),
    ROOM_UPDATE("room.update"),
    ROOM_TOGGLE_AUDIENCE("room.toggleAudience"),
    ROOM_TOGGLE_AUDIENCE_V2("room.toggleAudiencev2")
}

enum class ChannelType(val channelName: String) {
    DEFAULT("default"),
    YOUTUBE("youtube"),
    FACEBOOK("facebook"),
    CUSTOM("custom")
}