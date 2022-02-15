package gg.turnip.realtime.firebaseDatabase

import android.util.Log
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import gg.turnip.realtime.firebaseDatabase.data.ChatMessage
import gg.turnip.realtime.firebaseDatabase.data.ReadOffsetChat
import gg.turnip.realtime.firebaseDatabase.data.WatchPartyPlayerInfo

class RealtimeDatabaseManager {

    fun unsubscribeToAudioRoomChild(channelKey: String?, childEventListener: ChildEventListener) {
        channelKey?.let {
            Log.d(TAG, "unsubscribeToAudioRoom: $channelKey")
            getRoomChildToObserve(it).removeEventListener(childEventListener)
        }
    }

    fun subscribeToAudioRoomChild(channelKey: String?, childEventListener: ChildEventListener) {
        channelKey?.let {
            getRoomChildToObserve(channelKey).
            addChildEventListener(childEventListener)
            Log.d(TAG, "subscribeToAudioRoom: $channelKey")
        }
    }

    fun unsubscribeToAudioRoom(channelKey: String?, valueEventListener : ValueEventListener) {
        channelKey?.let {
            Log.d(TAG, "unsubscribeToAudioRoom: $channelKey")
            getRoomToObserve(it).removeEventListener(valueEventListener)
        }
    }

    fun subscribeToAudioRoom(channelKey: String?, valueEventListener : ValueEventListener) {
        channelKey?.let {
            getRoomToObserve(channelKey).
            addValueEventListener(valueEventListener)
            Log.d(TAG, "subscribeToAudioRoom: $channelKey")
        }
    }

    fun unsubscribeToWatchParty(channelKey: String?, valueEventListener : ValueEventListener) {
        channelKey?.let {
            getWatchPartyToObserve(it).removeEventListener(valueEventListener)
        }
    }

    fun subscribeToWatchParty(channelKey: String?, valueEventListener : ValueEventListener) {
        channelKey?.let {
            getWatchPartyToObserve(channelKey).addValueEventListener(valueEventListener)
        }
    }

    fun subscribeToRoomChat(channelKey: String?,clubKey : String?, childEventListener: ChildEventListener ) {
        if (channelKey != null && clubKey != null) {
            Log.d(TAG, "subscribeToRoomChat: $channelKey $clubKey")
            getRoomChatToObserve(channelKey,clubKey).ref.child("message").limitToLast(500)
                .addChildEventListener(childEventListener)
        }
    }



    fun subscribeToChatSlowMode(channelKey: String?,clubKey : String?, valueEventListener: ValueEventListener ) {
        if (channelKey != null && clubKey != null) {
            Log.d(TAG, "subscribeToRoomSlowMode: $channelKey $clubKey")
            getChatSlowModeObserver(clubKey,channelKey).addValueEventListener(valueEventListener)
        }
    }

    fun unsubscribeToChatSlowMode(channelKey: String?,clubKey : String?, valueEventListener: ValueEventListener ) {
        if (channelKey != null && clubKey != null) {
            Log.d(TAG, "subscribeToRoomSlowMode: $channelKey $clubKey")
            getChatSlowModeObserver(channelKey,clubKey).removeEventListener(valueEventListener)
        }
    }



    fun unsubscribeToRoomChat(channelKey: String?,clubKey : String?, childEventListener : ChildEventListener) {
        if (channelKey != null && clubKey != null) {
            Log.d(TAG, "unSubscribeToRoomChat: $channelKey $clubKey")
            getRoomChatToObserve(channelKey,clubKey).ref.child("message").removeEventListener(childEventListener)
        }
    }

    private fun getRoomChildToObserve(roomID: String) : Query {
        return FirebaseDatabase.getInstance().reference.child("channels").child(roomID).child("members").orderByChild("score")
    }

    private fun getRoomToObserve(roomID: String) : Query {
        return FirebaseDatabase.getInstance().reference.child("channels").child(roomID).orderByChild("score")
    }

    private fun getWatchPartyToObserve(roomID: String) : Query {
        return FirebaseDatabase.getInstance().reference.child("channels").child(roomID).child("watchParty")
    }


    private fun getChatSlowModeObserver(clubId: String, roomID: String) : Query {
        return FirebaseDatabase.getInstance().reference.child("room-chat-meta").child(clubId).child(roomID).child("slowModeChatInterval")
    }

    fun authenticate(token : String) {
        FirebaseAuth.getInstance().signInWithCustomToken(token).addOnCompleteListener {
           if (it.isSuccessful) {
               // Sign in success, update UI with the signed-in user's information
               Log.d(TAG, "signInWithCustomToken:success");
           } else {
               Log.w(TAG, "signInWithCustomToken:failure", it.exception);
           }
        }
    }

    fun updatePlayerInfo(roomID: String,info: WatchPartyPlayerInfo) {
        Log.d(TAG, "updatePlayerInfo: $info")
        getWatchPartyToObserve(roomID).ref.child("playerInfo").setValue(info
        ) { error, ref -> Log.d(TAG, "onComplete: $error") }
    }

    private fun getRoomChatToObserve(roomID: String, clubKey: String) : Query {
        return FirebaseDatabase.getInstance().reference.child("room-chat").child(clubKey).child(roomID)
    }

    fun sendMessage(roomID: String?, clubId: String?, message: ChatMessage) {
        if (roomID != null && clubId != null) {
            val messageRef = getRoomChatToObserve(roomID,clubId).ref
            val ref = messageRef.child("message").ref.push()
            message.pushKey= ref.key
            Log.d(TAG, "sendMessage: $roomID $clubId $message")
            ref.setValue(message) {
                    error, reference -> Log.d(TAG, "chat onComplete: $reference $error ")
            }
            FirebaseDatabase.getInstance().reference.child("room-chat-meta").child(clubId).child(roomID).child("counter").setValue(ServerValue.increment(1))
        }
    }

    fun deleteChatMessageNode(roomID: String?, clubId: String?, pushKey: String) {
        if (roomID != null && clubId != null) {
            getRoomChatToObserve(roomID,clubId).ref.child("message").child(pushKey).child("deleted").setValue(true) {
                    error, reference -> Log.d(TAG, " deleteChatMessageNode: $reference $error ")
            }
        }

    }

    fun setReadOffsetForRoom(userId: String,roomID: String, clubId: String? , readOffsetChat: ReadOffsetChat) {
        Log.d(TAG, "setReadOffsetForRoom: $userId $roomID $clubId : $readOffsetChat")
        if (clubId != null) {
            FirebaseDatabase.getInstance().reference.child("room-offset").child(userId).child(clubId).child(roomID)
                .setValue(readOffsetChat){
                        error, reference ->
                }
        }
    }

    fun getCurrentChatCount(channelKey: String?, clubId: String?, onCompleteListener: OnCompleteListener<DataSnapshot?>){
        if (channelKey != null && clubId != null) {
            FirebaseDatabase.getInstance().reference.child("room-chat-meta").child(clubId).child(channelKey)
                .child("counter").get().addOnCompleteListener(onCompleteListener)
        }
    }

    companion object {
        const val TAG = "RealtimeDatabaseManager"
    }

}