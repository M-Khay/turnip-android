package gg.turnip.realtime

import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.database.ChildEventListener
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.ValueEventListener
import gg.turnip.realtime.firebaseDatabase.RealtimeDatabaseManager
import gg.turnip.realtime.firebaseDatabase.data.*
import gg.turnip.realtime.pusher.PusherListener
import gg.turnip.realtime.pusher.PusherManager

class TurnipRealTimeApiImpl : TurnipRealTimeApi {

    var pusherManager: PusherManager? = null
    private val firebaseDatabaseManager = RealtimeDatabaseManager()

    override fun connect() {
        if (pusherManager == null) {
            pusherManager = PusherManager()
        }
    }

    private fun getChannelType(channelName: String): ChannelType =
        when (channelName) {
            ChannelType.YOUTUBE.channelName -> ChannelType.YOUTUBE
            else -> ChannelType.DEFAULT
        }

    private fun getEventType(eventName: String): EventType = when (eventName) {
        EventType.CHAT.eventName -> EventType.CHAT
        EventType.DONATION.eventName -> EventType.DONATION
        EventType.SUBSCRIPTION.eventName -> EventType.SUBSCRIPTION
        EventType.STATS.eventName -> EventType.STATS
        EventType.RECONNECT.eventName -> EventType.RECONNECT
        else -> EventType.DEFAULT
    }

    override fun subscribe(subscribe: Subscribe, eventListener: TurnipRealTimeEventListener) {
        pusherManager?.subscribe(
            subscribe.channelId,
            subscribe.eventList,
            object : PusherListener {
                override fun onEvent(channelName: String, eventName: String, data: String) {
                    eventListener.onEvent(
                        getChannelType(channelName),
                        getEventType(eventName),
                        data
                    )
                }
            })
    }

    override fun unSubscribe(channelId: String) {
        pusherManager?.unSubscribe(channelId)
    }

    override fun connectIfNotConnected() {
        pusherManager?.reconnectIfNotConnected()
    }

    override fun subscribeToAudioRoomChild(
        channelKey: String?,
        memberCount: Int,
        userId: String,
        childEventListener: ChildEventListener
    ) {
        firebaseDatabaseManager.subscribeToAudioRoomChild(channelKey,memberCount, userId,childEventListener)
    }

    override fun unsubscribeToAudioRoomChild(
        channelKey: String?,
        memberCount: Int,
        userId: String,
        childEventListener: ChildEventListener
    ) {
        firebaseDatabaseManager.unsubscribeToAudioRoomChild(channelKey,memberCount, userId, childEventListener)
    }

    override fun subscribeToWatchParty(key: String?, valueEventListener: ValueEventListener) {
        firebaseDatabaseManager.subscribeToWatchParty(key, valueEventListener)
    }

    override fun unsubscribeToWatchParty(key: String?, valueEventListener: ValueEventListener) {
        firebaseDatabaseManager.unsubscribeToWatchParty(key, valueEventListener)
    }

    override fun loginWithFirebaseApp(firebaseToken: String) {
        firebaseDatabaseManager.authenticate(firebaseToken)
    }

    override fun updatePlayerInfo(roomID: String, info: WatchPartyPlayerInfo) {
        firebaseDatabaseManager.updatePlayerInfo(roomID, info)
    }

    override fun subscribeToRoomChat(
        channelKey: String?,
        clubKey: String?,
        itemCount: Int,
        childEventListener: ChildEventListener
    ) {
        firebaseDatabaseManager.subscribeToRoomChat(channelKey, clubKey,itemCount, childEventListener)
    }

    override fun subscribeToRoomFiles(
        roomKey: String?,
        clubKey: String?,
        childEventListener: ChildEventListener
    ) {
        firebaseDatabaseManager.subscribeToRoomFiles(roomKey, clubKey, childEventListener)
    }

    override fun subscribeToRoomImage(
        roomKey: String?,
        clubKey: String?,
        childEventListener: OnCompleteListener<DataSnapshot>
    ) {
        firebaseDatabaseManager.subscribeToRoomImages(roomKey, clubKey, childEventListener)
    }

    override fun unsubscribeToRoomFiles(
        roomKey: String?,
        clubKey: String?,
        childEventListener: ChildEventListener
    ) {
        firebaseDatabaseManager.unsubscribeToRoomFiles(roomKey, clubKey, childEventListener)
    }

    override fun unsubscribeToRoomImage(
        roomKey: String?,
        clubKey: String?,
        childEventListener: ChildEventListener
    ) {
        firebaseDatabaseManager.unsubscribeToRoomImages(roomKey, clubKey, childEventListener)
    }


    override fun subscribeToChatSlowMode(
        channelKey: String?,
        clubKey: String?,
        eventListener: ValueEventListener
    ) {
        firebaseDatabaseManager.subscribeToChatSlowMode(channelKey, clubKey, eventListener)
    }


    override fun subscribeToPrivilegedChatMode(
        channelKey: String?,
        clubKey: String?,
        eventListener: ValueEventListener
    ) {
        firebaseDatabaseManager.subscribeToPrivilegedChatMode(channelKey, clubKey, eventListener)
    }


    override fun subscribeToChatSettings(
        roomID: String?,
        clubKey: String?,
        eventListener: ValueEventListener
    ) {
        firebaseDatabaseManager.subscribeToChatSettings(roomID, clubKey, eventListener)
    }


    override fun unsubscribeToChatSlowMode(
        channelKey: String?,
        clubKey: String?,
        childEventListener: ValueEventListener
    ) {
        firebaseDatabaseManager.unsubscribeToChatSlowMode(channelKey, clubKey, childEventListener)
    }

    override fun unsubscribeToPrivilegedChatMode(
        channelKey: String?,
        clubKey: String?,
        childEventListener: ValueEventListener
    ) {
        firebaseDatabaseManager.unsubscribeToPrivilegedChatMode(
            channelKey,
            clubKey,
            childEventListener
        )
    }

    override fun unsubscribeToChatSettings(
        channelKey: String?,
        clubKey: String?,
        childEventListener: ValueEventListener
    ) {
        firebaseDatabaseManager.unsubscribeToChatSettings(channelKey, clubKey, childEventListener)
    }

    override fun unsubscribeToRoomChat(
        channelKey: String?,
        clubKey: String?,
        childEventListener: ChildEventListener
    ) {
        firebaseDatabaseManager.unsubscribeToRoomChat(channelKey, clubKey, childEventListener)
    }

    override fun sendMessage(roomID: String?, clubId: String?, roomChatMessage: ChatMessage) : Pair<String?, String?>? {
        return firebaseDatabaseManager.sendMessage(roomID, clubId, roomChatMessage)
    }


    override fun sendImageMessage(
        roomID: String?,
        clubId: String?,
        roomChatMessage: ChatMessage,
        imageChatMessageData: ImageChatMessageData
    ): Pair<String?, String?>? {
        return firebaseDatabaseManager.sendImageMessage(
            roomID,
            clubId,
            roomChatMessage,
            imageChatMessageData
        )
    }

    override fun sendFileMessage(
        roomID: String?,
        clubId: String?,
        roomChatMessage: ChatMessage,
        fileChatMessageData: FileChatMessageData
    ): Pair<String?, String?>? {
        return firebaseDatabaseManager.sendFileMessage(
            roomID,
            clubId,
            roomChatMessage,
            fileChatMessageData
        )

    }
    override fun sendVideoFileMessage(
        roomID: String?,
        clubId: String?,
        roomChatMessage: ChatMessage,
        videoChatMessageData: VideoChatMessageData
    ): Pair<String?, String?>? {
        return firebaseDatabaseManager.sendVideoFileMessage(
            roomID,
            clubId,
            roomChatMessage,
            videoChatMessageData
        )

    }

    override fun sendUserReaction(
        roomID: String?,
        clubId: String?,
        pushKey: String,
        userId: String,
        userReaction: UserReaction
    ) {

        firebaseDatabaseManager.sendUserReaction(roomID, clubId,pushKey,userId, userReaction = userReaction)

    }

    override fun unsendUserReaction(
        roomID: String?,
        clubId: String?,
        pushKey: String,
        userId: String
    ) {
        firebaseDatabaseManager.unsendUserReaction(roomID, clubId,pushKey,userId)
    }

    override fun updateImageMessageData(
        roomID: String?,
        clubId: String?,
        roomChatMessage: ChatMessage,
        imageChatMessageData: ImageChatMessageData
    ) {
        firebaseDatabaseManager.updateImageMessageData(
            roomID,
            clubId,
            roomChatMessage.pushKey!!,
            roomChatMessage.objectKey!!,
            roomChatMessage,
            imageChatMessageData
        )
    }

    override fun updateFileMessageData(
        roomID: String?,
        clubId: String?,
        roomChatMessage: ChatMessage,
        fileChatMessageData: FileChatMessageData
    ) {
        firebaseDatabaseManager.updateFileMessageData(
            roomID,
            clubId,
            roomChatMessage.pushKey!!,
            roomChatMessage.objectKey!!,
            roomChatMessage,
            fileChatMessageData
        )

    }

    override fun updateVideoFileMessageData(
        roomID: String?,
        clubId: String?,
        roomChatMessage: ChatMessage,
        videoChatMessageData: VideoChatMessageData
    ) {
        firebaseDatabaseManager.updateVideoFileMessageData(
            roomID,
            clubId,
            roomChatMessage.pushKey!!,
            roomChatMessage.objectKey!!,
            roomChatMessage,
            videoChatMessageData
        )
    }

    override fun updateImageMessageStatus(
        roomID: String?,
        clubId: String?,
        roomChatMessage: ChatMessage,
        imageChatMessageData: ImageChatMessageData
    ) {
        firebaseDatabaseManager.updateImageMessageStatus(
            roomID,
            clubId,
            roomChatMessage.pushKey!!,
            roomChatMessage.objectKey!!,
            roomChatMessage,
            imageChatMessageData
        )
    }

    override fun updateFileMessageStatus(
        roomID: String?,
        clubId: String?,
        roomChatMessage: ChatMessage,
        fileChatMessageData: FileChatMessageData
    ) {
        firebaseDatabaseManager.updateFileMessageStatus(
            roomID,
            clubId,
            roomChatMessage.pushKey!!,
            roomChatMessage.objectKey!!,
            roomChatMessage,
            fileChatMessageData
        )
    }

    override fun updateVideoFileMessageStatus(
        roomID: String?,
        clubId: String?,
        roomChatMessage: ChatMessage,
        videoChatMessageData: VideoChatMessageData
    ) {
        firebaseDatabaseManager.updateVideoFileMessageStatus(
            roomID,
            clubId,
            roomChatMessage.pushKey!!,
            roomChatMessage.objectKey!!,
            roomChatMessage,
            videoChatMessageData
        )
    }

    override fun getImageMessageData(
        roomID: String?,
        clubId: String?,
        objectKey: String?,
        valueEventListener: ValueEventListener
    ) {
        firebaseDatabaseManager.getImageMessageData(roomID, clubId, objectKey, valueEventListener)
    }

    override fun getFileMessageData(
        roomID: String?,
        clubId: String?,
        objectKey: String?,
        valueEventListener: ValueEventListener
    ) {
        firebaseDatabaseManager.getFileMessageData(roomID, clubId, objectKey, valueEventListener)
    }

    override fun getVideoFileMessageData(
        roomID: String?,
        clubId: String?,
        objectKey: String?,
        valueEventListener: ValueEventListener
    ) {
        firebaseDatabaseManager.getVideoFileMessageData(roomID, clubId, objectKey, valueEventListener)
    }

    override fun getChatMessage(
        roomID: String?,
        clubId: String?,
        pushKey: String?,
        onCompleteListener: OnCompleteListener<DataSnapshot?>
    ) {
        firebaseDatabaseManager.getChatMessage(roomID, clubId, pushKey, onCompleteListener)
    }

    override fun setReadOffsetForRoom(
        userId: String,
        roomID: String,
        clubId: String?,
        readOffsetChat: ReadOffsetChat
    ) {
        firebaseDatabaseManager.setReadOffsetForRoom(userId, roomID, clubId, readOffsetChat)
    }

    override fun deleteChatMessageNode(
        roomID: String?,
        clubId: String?,
        pushKey: String,
        objectKey: String?
    ) {
        firebaseDatabaseManager.deleteChatMessageNode(roomID, clubId, pushKey, objectKey)
    }

    override fun getCurrentChatCount(
        channelKey: String?,
        clubId: String?,
        onCompleteListener: OnCompleteListener<DataSnapshot?>
    ) {
        return firebaseDatabaseManager.getCurrentChatCount(channelKey, clubId, onCompleteListener)
    }

    override fun subscribeToPolls(
        roomID: String?,
        clubId: String?,
        pollsListener: ChildEventListener
    ) {
        firebaseDatabaseManager.subscribeToPolls(roomID, clubId, pollsListener)
    }

    //no condition {Ended}
    override fun subscribeToAllPolls(
        roomID: String?,
        clubId: String?,
        pollsListener: ChildEventListener
    ) {
        firebaseDatabaseManager.subscribeToAllPolls(roomID, clubId, pollsListener)
    }

    override fun unSubscribeToPolls(
        roomID: String?,
        clubId: String?,
        pollsListener: ChildEventListener
    ) {
        firebaseDatabaseManager.unSubscribeToPolls(roomID, clubId, pollsListener)
    }

    override fun unSubscribeToAllPolls(
        roomID: String?,
        clubId: String?,
        pollsListener: ChildEventListener
    ) {
        firebaseDatabaseManager.unSubscribeToAllPolls(roomID, clubId, pollsListener)
    }

    override fun getPollResponseForUser(
        pollId: String,
        clubId: String,
        roomID: String,
        userId: String,
        completeListener: OnCompleteListener<DataSnapshot>
    ) {
        firebaseDatabaseManager.getPollResponseForUser(
            pollId,
            clubId,
            roomID,
            userId,
            completeListener
        )
    }

    override fun getPollDetails(
        pollId: String,
        clubId: String,
        roomId: String,
        completionListener: OnCompleteListener<DataSnapshot>
    ) {
        firebaseDatabaseManager.getPollDetails(pollId, clubId, roomId, completionListener)
    }

    override fun getZapBackCounts(
        clubId: String,
        zapId: String,
        completionListener: OnCompleteListener<DataSnapshot>
    ) {
        firebaseDatabaseManager.getZapBackCount( clubId, zapId, completionListener)
    }

    override fun getAllReactionsOnZap(
        clubId: String,
        zapId: String,
        completionListener: OnCompleteListener<DataSnapshot>
    ) {
        firebaseDatabaseManager.getAllReactionsOnZap(clubId,zapId,completionListener)

    }
    override fun getAllReactionsOnMessage(roomID: String?, clubId: String?, pushKey: String ,completionListener: OnCompleteListener<DataSnapshot>) {
        firebaseDatabaseManager.getAllReactionsOnMessage(roomID,clubId,pushKey,completionListener)

    }

    override fun getUserReactionOnMessage(roomID: String?, clubId: String?, pushKey: String,userId: String,  completionListener: OnCompleteListener<DataSnapshot>) {
        firebaseDatabaseManager.getUserReactionOnMessage(
            roomID,
            clubId,
            pushKey,
            userId,
            completionListener
        )
    }
    override fun subscribeRoomToMemberCount(
        channelKey: String?,
        memberCountListener: ValueEventListener
    ) {
        firebaseDatabaseManager.subscribeRoomToMemberCount(channelKey,memberCountListener)
    }

    override fun unSubscribeRoomToMemberCount(
        channelKey: String?,
        memberCountListener: ValueEventListener
    ) {
        firebaseDatabaseManager.unSubscribeRoomToMemberCount(channelKey,memberCountListener)
    }

    override fun getRaisedHandMembers(roomId: String,limit : Int, listener: OnCompleteListener<DataSnapshot>) {
        firebaseDatabaseManager.getRaisedHandMembers(roomId,listener)
    }

    override fun fetchMessagesBeforePushKey(
        channelKey: String,
        clubKey: String,
        loadSize: Int,
        pushKey: String?,
        completionListener: ValueEventListener
    ) {
        firebaseDatabaseManager.fetchMessagesBeforePushKey(channelKey, clubKey, loadSize, pushKey, completionListener)
    }

    override fun fetchMessageFromPushKey(
        channelKey: String,
        clubKey: String,
        pushKey: String,
        childEventListener: OnCompleteListener<DataSnapshot>
    ) {
        firebaseDatabaseManager.fetchMessageFromPushKey(channelKey,clubKey, pushKey, childEventListener)
    }

    override fun subscribeNotificationsCount(
        profileId: String,
        userId: String,
        listener: ValueEventListener
    ) {
        firebaseDatabaseManager.subscribeNotificationsCount(profileId,userId,listener)
    }

    override fun unSubscribeNotificationsCount(
        profileId: String,
        userId: String,
        listener: ValueEventListener
    ) {
        firebaseDatabaseManager.unSubscribeNotificationCount(profileId,userId,listener)
    }
}