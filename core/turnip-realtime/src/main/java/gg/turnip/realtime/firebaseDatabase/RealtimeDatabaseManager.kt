package gg.turnip.realtime.firebaseDatabase

import android.util.Log
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import gg.turnip.realtime.firebaseDatabase.data.*

class RealtimeDatabaseManager {

    fun unsubscribeToAudioRoomChild(
        channelKey: String?,
        memberCount: Int,
        userId: String,
        childEventListener: ChildEventListener
    ) {
        channelKey?.let {
            Log.d(TAG, "unsubscribeToAudioRoom: $channelKey")
            getRoomChildToObserve(it).limitToFirst(memberCount).removeEventListener(childEventListener)
            FirebaseDatabase.getInstance().reference.child("channels").child(channelKey)
                .child("members").equalTo(null,userId).removeEventListener(childEventListener)
        }
    }

    fun subscribeToAudioRoomChild(
        channelKey: String?,
        memberCount: Int,
        userId: String,
        childEventListener: ChildEventListener
    ) {
        channelKey?.let {
            getRoomChildToObserve(channelKey).limitToFirst(memberCount).addChildEventListener(childEventListener)
            FirebaseDatabase.getInstance().reference.child("channels").child(channelKey)
                .child("members").equalTo(null,userId).addChildEventListener(childEventListener)
            Log.d(TAG, "subscribeToAudioRoom: $channelKey")
        }
    }

    fun unsubscribeToWatchParty(channelKey: String?, valueEventListener: ValueEventListener) {
        channelKey?.let {
            getWatchPartyToObserve(it).removeEventListener(valueEventListener)
        }
    }

    fun subscribeToWatchParty(channelKey: String?, valueEventListener: ValueEventListener) {
        channelKey?.let {
            getWatchPartyToObserve(channelKey).addValueEventListener(valueEventListener)
        }
    }

    fun subscribeToRoomChat(
        channelKey: String?,
        clubKey: String?,
        itemCount: Int,
        childEventListener: ChildEventListener
    ) {
        if (channelKey != null && clubKey != null) {
            Log.d(TAG, "subscribeToRoomChat: $channelKey $clubKey")
            getRoomChatToObserve(channelKey, clubKey).ref.child("message").limitToLast(itemCount)
                .addChildEventListener(childEventListener)
        }
    }


    fun subscribeToRoomFiles(
        roomKey: String?,
        clubKey: String?,
        childEventListener: ChildEventListener
    ) {
        if (roomKey != null && clubKey != null) {
            Log.d(TAG, "subscribeToRoomChat: $roomKey $clubKey")
            getRoomFileChatDataToObserve(roomKey, clubKey)
                .addChildEventListener(childEventListener)
        }
    }
    fun subscribeToRoomImages(
        roomKey: String?,
        clubKey: String?,
        childEventListener: OnCompleteListener<DataSnapshot>
    ) {
        if (roomKey != null && clubKey != null) {
            Log.d(TAG, "subscribeToRoomChat: $roomKey $clubKey")
            getRoomImageChatDataToObserve(roomKey, clubKey)
                .get().addOnCompleteListener(childEventListener)
        }
    }

    fun unsubscribeToRoomFiles(
        roomKey: String?,
        clubKey: String?,
        childEventListener: ChildEventListener
    ) {
        if (roomKey != null && clubKey != null) {
            Log.d(TAG, "unsubscribeToRoomChat: $roomKey $clubKey")
            getRoomFileChatDataToObserve(roomKey, clubKey)
                .removeEventListener(childEventListener)
        }
    }

    fun unsubscribeToRoomImages(
        roomKey: String?,
        clubKey: String?,
        childEventListener: ChildEventListener
    ) {
        if (roomKey != null && clubKey != null) {
            Log.d(TAG, "unsubscribeToRoomChat: $roomKey $clubKey")
            getRoomImageChatDataToObserve(roomKey, clubKey)
                .removeEventListener(childEventListener)
        }
    }


    fun subscribeToChatSlowMode(
        channelKey: String?,
        clubKey: String?,
        valueEventListener: ValueEventListener
    ) {
        if (channelKey != null && clubKey != null) {
            Log.d(TAG, "subscribeToRoomSlowMode: $channelKey $clubKey")
            getChatSlowModeObserver(clubKey, channelKey).addValueEventListener(valueEventListener)
        }
    }

    fun subscribeToPrivilegedChatMode(
        channelKey: String?,
        clubKey: String?,
        valueEventListener: ValueEventListener
    ) {
        if (channelKey != null && clubKey != null) {
            Log.d(TAG, "subscribeToRoomSlowMode: $channelKey $clubKey")
            getPrivilegedChatObserver(clubKey, channelKey).addValueEventListener(valueEventListener)
        }
    }


    fun subscribeToChatSettings(
        channelKey: String?,
        clubKey: String?,
        valueEventListener: ValueEventListener
    ) {
        if (channelKey != null && clubKey != null) {
            Log.d(TAG, "subscribeToRoomSlowMode: $channelKey $clubKey")
            getChatSettingsObserver(clubKey, channelKey).addValueEventListener(valueEventListener)
        }
    }

    fun unsubscribeToChatSlowMode(
        channelKey: String?,
        clubKey: String?,
        valueEventListener: ValueEventListener
    ) {
        if (channelKey != null && clubKey != null) {
            Log.d(TAG, "subscribeToRoomSlowMode: $channelKey $clubKey")
            getChatSlowModeObserver(channelKey, clubKey).removeEventListener(valueEventListener)
        }
    }

    fun unsubscribeToPrivilegedChatMode(
        channelKey: String?,
        clubKey: String?,
        valueEventListener: ValueEventListener
    ) {
        if (channelKey != null && clubKey != null) {
            Log.d(TAG, "subscribeToRoomSlowMode: $channelKey $clubKey")
            getPrivilegedChatObserver(channelKey, clubKey).removeEventListener(valueEventListener)
        }
    }

    fun unsubscribeToChatSettings(
        channelKey: String?,
        clubKey: String?,
        valueEventListener: ValueEventListener
    ) {
        if (channelKey != null && clubKey != null) {
            Log.d(TAG, "subscribeToRoomSlowMode: $channelKey $clubKey")
            getChatSettingsObserver(channelKey, clubKey).removeEventListener(valueEventListener)
        }
    }


    fun unsubscribeToRoomChat(
        channelKey: String?,
        clubKey: String?,
        childEventListener: ChildEventListener
    ) {
        if (channelKey != null && clubKey != null) {
            Log.d(TAG, "unSubscribeToRoomChat: $channelKey $clubKey")
            getRoomChatToObserve(channelKey, clubKey).ref.child("message")
                .removeEventListener(childEventListener)
        }
    }

    private fun getRoomChildToObserve(channelKey: String): Query {
        return FirebaseDatabase.getInstance().reference.child("channels").child(channelKey)
            .child("members").orderByChild("score")
    }

    private fun getRoomToObserve(channelKey: String): Query {
        return FirebaseDatabase.getInstance().reference.child("channels").child(channelKey)
            .orderByChild("score")
    }

    private fun getWatchPartyToObserve(channelKey: String): Query {
        return FirebaseDatabase.getInstance().reference.child("channels").child(channelKey)
            .child("watchParty")
    }

    private fun getChatSlowModeObserver(clubId: String, roomID: String): Query {
        return FirebaseDatabase.getInstance().reference.child("room-chat-meta").child(clubId)
            .child(roomID).child("slowModeChatInterval")
    }

    private fun getPrivilegedChatObserver(clubId: String, roomID: String): Query {
        return FirebaseDatabase.getInstance().reference.child("room-chat-meta").child(clubId)
            .child(roomID).child("privilegedChat")
    }

    private fun getChatSettingsObserver(clubId: String, roomID: String): Query {
        return FirebaseDatabase.getInstance().reference.child("room-chat-meta").child(clubId)
            .child(roomID).child("settings")
    }

    fun authenticate(token: String) {
        FirebaseAuth.getInstance().signInWithCustomToken(token).addOnCompleteListener {
            if (it.isSuccessful) {
                // Sign in success, update UI with the signed-in user's information
                Log.d(TAG, "signInWithCustomToken:success")
            } else {
                Log.w(TAG, "signInWithCustomToken:failure", it.exception)
            }
        }
    }

    fun updatePlayerInfo(roomID: String, info: WatchPartyPlayerInfo) {
        Log.d(TAG, "updatePlayerInfo: $info")
        getWatchPartyToObserve(roomID).ref.child("playerInfo").setValue(
            info
        ) { error, ref -> Log.d(TAG, "onComplete: $error") }
    }

    private fun getRoomChatToObserve(roomID: String, clubKey: String): Query {
        return FirebaseDatabase.getInstance().reference.child("room-chat").child(clubKey)
            .child(roomID)
    }

    private fun getRoomImageChatDataToObserve(roomID: String, clubKey: String): Query {
        return FirebaseDatabase.getInstance().reference.child("room-chat-data").child("images")
            .child(clubKey).child(roomID)
    }

    private fun getRoomVideoChatDataToObserve(roomID: String, clubKey: String): Query {
        return FirebaseDatabase.getInstance().reference.child("room-chat-data").child("images")
            .child(clubKey).child(roomID)
    }

    private fun getRoomFileChatDataToObserve(roomID: String, clubKey: String): Query {
        return FirebaseDatabase.getInstance().reference.child("room-chat-data").child("files")
            .child(clubKey).child(roomID)
    }


    private fun getUserReactionToObserver(roomID: String,clubId: String):Query{
        return FirebaseDatabase.getInstance().reference.child("room-chat-data").child("reaction")
            .child(clubId).child(roomID)
    }


    fun sendMessage(
        roomID: String?,
        clubId: String?,
        message: ChatMessage
    ): Pair<String?, String?>? {
        if (roomID != null && clubId != null) {
            val messageRef = getRoomChatToObserve(roomID, clubId).ref
            val ref = messageRef.child("message").ref.push()
            message.pushKey = ref.key
            Log.d(TAG, "sendMessage: $roomID $clubId $message")
            ref.setValue(message) { error, reference ->
                Log.d(TAG, "chat onComplete: $reference $error ")
            }
            FirebaseDatabase.getInstance().reference.child("room-chat-meta").child(clubId)
                .child(roomID).child("counter").setValue(ServerValue.increment(1))
            return Pair(message.pushKey, message.objectKey)
        }
        return null
    }

    fun sendImageMessage(
        roomID: String?,
        clubId: String?,
        message: ChatMessage,
        imageChatMessageData: ImageChatMessageData
    ): Pair<String?, String?>? {
        if (roomID != null && clubId != null) {
            val messageDataRef = getRoomImageChatDataToObserve(roomID, clubId).ref
            val ref = messageDataRef.push()
            message.objectKey = ref.key
            Log.d(TAG, "sendMessage: $roomID $clubId $message")
            ref.setValue(imageChatMessageData) { error, reference ->
                Log.d(TAG, "chat onComplete: $reference $error ")
            }

            val messageRef = getRoomChatToObserve(roomID, clubId).ref
            val ref2 = messageRef.child("message").ref.push()
            message.pushKey = ref2.key
            Log.d(TAG, "sendMessage: $roomID $clubId $message")
            ref2.setValue(message) { error, reference ->
                Log.d(TAG, "chat onComplete: $reference $error ")
            }
            val imageMessageDataRef = getRoomImageChatDataToObserve(roomID, clubId).ref
            imageMessageDataRef.child(message.objectKey!!).child("pushKey").setValue(message.pushKey)

            return Pair(message.pushKey, message.objectKey)
        }
        return null
    }

    fun sendFileMessage(
        roomID: String?,
        clubId: String?,
        message: ChatMessage,
        fileChatMessageData: FileChatMessageData
    ): Pair<String?, String?>? {
        if (roomID != null && clubId != null) {
            val messageDataRef = getRoomFileChatDataToObserve(roomID, clubId).ref
            val ref1 = messageDataRef.push()
            message.objectKey = ref1.key
            Log.d(TAG, "sendMessage: $roomID $clubId $message")
            ref1.setValue(fileChatMessageData) { error, reference ->
                Log.d(TAG, "chat onComplete: $reference $error ")
            }
            val messageRef = getRoomChatToObserve(roomID, clubId).ref
            val ref2 = messageRef.child("message").ref.push()
            message.pushKey = ref2.key
            Log.d(TAG, "sendMessage: $roomID $clubId $message")
            ref2.setValue(message) { error, reference ->
                Log.d(TAG, "chat onComplete: $reference $error ")
            }
            val fileMessageDataRef = getRoomFileChatDataToObserve(roomID, clubId).ref
            fileMessageDataRef.child(message.objectKey!!).child("pushKey").setValue(message.pushKey)
            FirebaseDatabase.getInstance().reference.child("room-chat-meta").child(clubId)
                .child(roomID).child("counter").setValue(ServerValue.increment(1))
            return Pair(message.pushKey, message.objectKey)
        }
        return null
    }

    fun sendVideoFileMessage(
        roomID: String?,
        clubId: String?,
        message: ChatMessage,
        videoChatMessageData: VideoChatMessageData
    ): Pair<String?, String?>? {
        if (roomID != null && clubId != null) {
            val messageDataRef = getRoomVideoChatDataToObserve(roomID, clubId).ref
            val ref1 = messageDataRef.push()
            message.objectKey = ref1.key
            Log.d(TAG, "sendVideoMessage: $roomID $clubId $message")
            ref1.setValue(videoChatMessageData) { error, reference ->
                Log.d(TAG, "chat onComplete: $reference $error ")
            }
            val messageRef = getRoomChatToObserve(roomID, clubId).ref
            val ref2 = messageRef.child("message").ref.push()
            message.pushKey = ref2.key
            Log.d(TAG, "sendChatMessage: $roomID $clubId $message")
            ref2.setValue(message) { error, reference ->
                Log.d(TAG, "chat onComplete: $reference $error ")
            }
            val fileMessageDataRef = getRoomVideoChatDataToObserve(roomID, clubId).ref
            fileMessageDataRef.child(message.objectKey!!).child("pushKey").setValue(message.pushKey)
            FirebaseDatabase.getInstance().reference.child("room-chat-meta").child(clubId)
                .child(roomID).child("counter").setValue(ServerValue.increment(1))
            return Pair(message.pushKey, message.objectKey)
        }
        return null
    }


    // TODO : start sending reactionID and it will become generic
    //  for all reactions in future. Replace "U+2764" with actual reaction id pass
    fun sendUserReaction(
        roomID: String?,
        clubId: String?, pushKey: String,
        userId: String,
        userReaction: UserReaction
    ) {

        if (roomID != null && clubId != null) {

            getUserReactionToObserver(roomID,clubId).ref.child(pushKey).child(userId).setValue(userReaction){error,reference->
                Log.d(TAG, "SentReaction: $reference $error ")
            }
            getRoomChatToObserve(roomID, clubId).ref.child("message").child(pushKey).child("reactions").child(":turnip_heart:").setValue(ServerValue.increment(1))
        }
    }

    // TODO : start sending reactionID and it will become generic
    //  for all reactions in future. Replace "U+2764" with actual reaction id pass
    fun unsendUserReaction(
        roomID: String?,
        clubId: String?, pushKey: String,
        userId: String,
    ) {

        if (roomID != null && clubId != null) {
            getUserReactionToObserver(roomID,clubId).ref.child(pushKey).child(userId).child("userReaction").child(":turnip_heart:").removeValue{error,reference->
                Log.d(TAG, "SentReaction: $reference $error ")
            }
            getRoomChatToObserve(roomID, clubId).ref.child("message").child(pushKey).child("reactions").child(":turnip_heart:").setValue(ServerValue.increment(-1))
        }
    }

    fun getImageMessageData(
        roomID: String?,
        clubId: String?,
        objectKey: String?,
        valueEventListener: ValueEventListener
    ) {
        if (roomID != null && clubId != null && objectKey != null) {
            FirebaseDatabase.getInstance().reference.child("room-chat-data").child("images")
                .child(clubId).child(roomID).child(objectKey)
                .addValueEventListener(valueEventListener)
        }
    }

    fun getFileMessageData(
        roomID: String?,
        clubId: String?,
        objectKey: String?,
        valueEventListener: ValueEventListener
    ) {
        if (roomID != null && clubId != null && objectKey != null) {
            FirebaseDatabase.getInstance().reference.child("room-chat-data").child("files")
                .child(clubId).child(roomID).child(objectKey)
                .addValueEventListener(valueEventListener)
        }
    }

    fun getVideoFileMessageData(
        roomID: String?,
        clubId: String?,
        objectKey: String?,
        valueEventListener: ValueEventListener
    ) {
        if (roomID != null && clubId != null && objectKey != null) {
            val snapshot =
                FirebaseDatabase.getInstance().reference.child("room-chat-data").child("images")
                    .child(clubId).child(roomID).child(objectKey)
                    .addValueEventListener(valueEventListener)
        }
    }

    fun getChatMessage(
        roomID: String?,
        clubId: String?,
        pushKey: String?,
        onCompleteListener: OnCompleteListener<DataSnapshot?>
    ) {
        if (roomID != null && clubId != null && pushKey != null) {
            getRoomChatToObserve(roomID, clubId).ref.child("message").child(pushKey).get()
                .addOnCompleteListener(onCompleteListener)
        }
    }

    fun deleteChatMessageNode(
        roomID: String?,
        clubId: String?,
        pushKey: String,
        objectKey: String?
    ) {
        if (roomID != null && clubId != null) {
            getRoomChatToObserve(roomID, clubId).ref.child("message").child(pushKey)
                .child("deleted").setValue(true) { error, reference ->
                    Log.d(TAG, " deleteChatMessageNode: $reference $error ")
                }
            objectKey?.let {
                getRoomFileChatDataToObserve(roomID, clubId).ref.child(objectKey).child("deleted")
                    .setValue(true)
                getRoomImageChatDataToObserve(roomID, clubId).ref.child(objectKey).child("deleted")
                    .setValue(true)
            }
        }
    }

    fun updateImageMessageData(
        roomID: String?,
        clubId: String?,
        pushKey: String,
        objectKey: String,
        roomChatMesage: ChatMessage,
        roomImageChatMessageData: ImageChatMessageData
    ) {
        if (roomID != null && clubId != null) {
            deleteChatMessageNode(roomID,clubId,pushKey,null)
            //getRoomChatToObserve(roomID, clubId).ref.child("message").child(pushKey).removeValue()
            getRoomImageChatDataToObserve(roomID, clubId).ref.child(objectKey).removeValue()
            sendImageMessage(roomID, clubId, roomChatMesage, roomImageChatMessageData)
        }

    }

    fun updateFileMessageData(
        roomID: String?,
        clubId: String?,
        pushKey: String,
        objectKey: String,
        roomChatMesage: ChatMessage,
        fileChatMessageData: FileChatMessageData
    ) {
        if (roomID != null && clubId != null) {
            deleteChatMessageNode(roomID,clubId,pushKey,null)
            //getRoomChatToObserve(roomID, clubId).ref.child("message").child(pushKey).removeValue()
            getRoomFileChatDataToObserve(roomID, clubId).ref.child(objectKey).removeValue()
            sendFileMessage(roomID, clubId, roomChatMesage, fileChatMessageData)
        }

    }

    fun updateVideoFileMessageData(
        roomID: String?,
        clubId: String?,
        pushKey: String,
        objectKey: String,
        roomChatMessage: ChatMessage,
        videoChatMessageData: VideoChatMessageData
    ) {
        if (roomID != null && clubId != null) {
            deleteChatMessageNode(roomID,clubId,pushKey,null)
            //getRoomChatToObserve(roomID, clubId).ref.child("message").child(pushKey).removeValue()
            getRoomVideoChatDataToObserve(roomID, clubId).ref.child(objectKey).removeValue()
            sendVideoFileMessage(roomID, clubId, roomChatMessage, videoChatMessageData)
        }

    }

    fun updateImageMessageStatus(
        roomID: String?,
        clubId: String?,
        pushKey: String,
        objectKey: String,
        chatMessage: ChatMessage,
        roomImageChatMessageData: ImageChatMessageData
    ) {
        if (roomID != null && clubId != null) {
            getRoomChatToObserve(roomID, clubId).ref.child("message").child(pushKey).child("status")
                .setValue(chatMessage.status)
        }

    }

    fun updateFileMessageStatus(
        roomID: String?,
        clubId: String?,
        pushKey: String,
        objectKey: String,
        chatMessage: ChatMessage,
        fileChatMessageData: FileChatMessageData
    ) {
        if (roomID != null && clubId != null) {
            getRoomChatToObserve(roomID, clubId).ref.child("message").child(pushKey).child("status")
                .setValue(chatMessage.status)
        }

    }

    fun updateVideoFileMessageStatus(
        roomID: String?,
        clubId: String?,
        pushKey: String,
        objectKey: String,
        chatMessage: ChatMessage,
        videoChatMessageData: VideoChatMessageData
    ) {
        if (roomID != null && clubId != null) {
            getRoomChatToObserve(roomID, clubId).ref.child("message").child(pushKey).child("status")
                .setValue(chatMessage.status)
        }

    }

    fun updateFailedImageMessageStatus(
        roomID: String?,
        clubId: String?,
        pushKey: String,
        objectKey: String,
        roomChatMesage: ChatMessage,
        roomImageChatMessageData: ImageChatMessageData
    ) {
        if (roomID != null && clubId != null) {

            getRoomChatToObserve(roomID, clubId).ref.child("message").child(pushKey)
                .setValue(roomChatMesage) { error, reference ->
                    Log.d(TAG, " updatedMessageStatus: $reference $error ")

                }

        }

    }

    fun setReadOffsetForRoom(
        userId: String,
        roomID: String,
        clubId: String?,
        readOffsetChat: ReadOffsetChat
    ) {
        Log.d(TAG, "setReadOffsetForRoom: $userId $roomID $clubId : $readOffsetChat")
        if (clubId != null) {
            FirebaseDatabase.getInstance().reference.child("room-offset").child(userId)
                .child(clubId).child(roomID)
                .setValue(readOffsetChat) { error, reference ->
                }
        }
    }

    fun getCurrentChatCount(
        channelKey: String?,
        clubId: String?,
        onCompleteListener: OnCompleteListener<DataSnapshot?>
    ) {
        if (channelKey != null && clubId != null) {
            FirebaseDatabase.getInstance().reference.child("room-chat-meta").child(clubId)
                .child(channelKey)
                .child("counter").get().addOnCompleteListener(onCompleteListener)
        }
    }

    fun subscribeToPolls(roomID: String?, clubId: String?, pollsListener: ChildEventListener) {
        getPollsPathForRoom(roomID, clubId)?.orderByChild("state")?.equalTo("Created")
            ?.addChildEventListener(pollsListener)
    }

    fun subscribeToAllPolls(roomID: String?, clubId: String?, pollsListener: ChildEventListener) {
        getPollsPathForRoom(roomID, clubId)?.limitToLast(10)?.addChildEventListener(pollsListener)
    }

    fun unSubscribeToPolls(roomID: String?, clubId: String?, pollsListener: ChildEventListener) {
        getPollsPathForRoom(roomID, clubId)?.removeEventListener(pollsListener)
    }

    fun unSubscribeToAllPolls(roomID: String?, clubId: String?, pollsListener: ChildEventListener) {
        getPollsPathForRoom(roomID, clubId)?.limitToLast(10)?.removeEventListener(pollsListener)
    }

    private fun getPollsPathForRoom(roomID: String?, clubId: String?): Query? {
        if (roomID != null && clubId != null) {
            return FirebaseDatabase.getInstance().reference.child("room-chat-data").child("polls")
                .child("club").child(clubId).child(roomID)
        }
        return null
    }

    private fun getZapPath(clubId: String?, zapId: String?): Query? {
        if (clubId != null && zapId != null) {
            return FirebaseDatabase.getInstance().reference.child("zaps")
                .child(clubId).child(zapId)
        }
        return null
    }

    fun getPollResponseForUser(
        pollId: String,
        clubId: String,
        roomID: String,
        userId: String,
        completeListener: OnCompleteListener<DataSnapshot>
    ) {
        FirebaseDatabase.getInstance().reference.child("room-chat-data").child("polls")
            .child("user").child(userId).child(clubId).child(roomID).child(pollId).get()
            .addOnCompleteListener(completeListener)
    }

    fun getPollDetails(
        pollId: String,
        clubId: String,
        roomId: String,
        completionListener: OnCompleteListener<DataSnapshot>
    ) {
        getPollsPathForRoom(roomId, clubId)?.ref?.child(pollId)?.get()
            ?.addOnCompleteListener(completionListener)
    }


    fun getZapBackCount(
        clubId: String,
        zapId: String,
        completionListener: OnCompleteListener<DataSnapshot>
    ) {
        getZapPath(clubId, zapId)?.ref?.get()?.addOnCompleteListener(completionListener)
    }

    fun getAllReactionsOnZap(
        clubId: String,
        zapId: String,
        completionListener: OnCompleteListener<DataSnapshot>
    ) {
        getZapPath(clubId, zapId)?.ref?.get()?.addOnCompleteListener(completionListener)
    }

    fun getAllReactionsOnMessage(roomID: String?, clubId: String?, pushKey: String, completionListener: OnCompleteListener<DataSnapshot>) {

        if(roomID!=null && clubId!=null){

        getUserReactionToObserver(roomID,clubId).ref.child(pushKey).get().addOnCompleteListener(completionListener)
        }
    }

    fun getUserReactionOnMessage(roomID: String?, clubId: String?, pushKey: String, userId: String, completionListener: OnCompleteListener<DataSnapshot>) {

        if(roomID!=null && clubId!=null) {
            getUserReactionToObserver(roomID, clubId).ref.child(pushKey).child(userId).get().addOnCompleteListener(completionListener)
        }
    }

    fun subscribeRoomToMemberCount(channelKey: String?, memberCountListener: ValueEventListener) {
        channelKey?.let {
            FirebaseDatabase.getInstance().reference.child("channels").child(it).child("totalUserCount").addValueEventListener(memberCountListener)
        }
    }

    fun unSubscribeRoomToMemberCount(channelKey: String?, memberCountListener: ValueEventListener) {
        channelKey?.let {
            FirebaseDatabase.getInstance().reference.child("channels").child(it).child("totalUserCount").removeEventListener(memberCountListener)
        }
    }

    fun getRaisedHandMembers(roomId: String, listener: OnCompleteListener<DataSnapshot>) {
        FirebaseDatabase.getInstance().reference.child("channels").child(roomId)
            .child("members")
            .orderByChild("handRaised").
            ref.get().addOnCompleteListener(listener)
    }

    fun fetchMessagesBeforePushKey(
        channelKey: String,
        clubKey: String,
        loadSize: Int,
        pushKey: String?,
        completionListener: ValueEventListener
    ) {
        FirebaseDatabase.getInstance().reference.child("room-chat").child(clubKey)
            .child(channelKey).ref.child("message").endBefore(null,pushKey).limitToLast(loadSize).addValueEventListener(completionListener)
    }

    fun fetchMessageFromPushKey(
        channelKey: String,
        clubKey: String,
        pushKey: String,
        childEventListener: OnCompleteListener<DataSnapshot>
    ) {
        FirebaseDatabase.getInstance().reference.child("room-chat").child(clubKey)
            .child(channelKey).child("message").child(pushKey)
            .get().addOnCompleteListener(childEventListener)
    }

    fun subscribeNotificationsCount(
        profileId: String,
        userId: String,
        listener: ValueEventListener
    ) {
        FirebaseDatabase.getInstance().reference.child("notifications").child(userId).child(profileId).child("count").addValueEventListener(listener)
    }

    fun unSubscribeNotificationCount(profileId: String,
                                     userId: String,
                                     listener: ValueEventListener) {
        FirebaseDatabase.getInstance().reference.child("notifications").child(userId).child(profileId).child("count").removeEventListener(listener)
    }

    companion object {
        const val TAG = "RealtimeDatabaseManager"
    }

}