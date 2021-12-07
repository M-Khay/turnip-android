package gg.turnip.realtime.firebaseDatabase

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.LiveData
import com.google.firebase.database.*
import gg.turnip.realtime.firebaseDatabase.data.ChatMessage

class RealtimeDatabaseManager {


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
            getWatchPartyToObserve(channelKey)
                .addValueEventListener(valueEventListener)
        }
    }

    fun subscribeToRoomChat(channelKey: String?,clubKey : String?, childEventListener: ChildEventListener ) {
        if (channelKey != null && clubKey != null) {
            getRoomChatToObserve(channelKey,clubKey)
                .addChildEventListener(childEventListener)
        }
    }

    fun unsubscribeToRoomChat(channelKey: String?,clubKey : String?, childEventListener : ChildEventListener) {
        if (channelKey != null && clubKey != null) {
            getRoomChatToObserve(channelKey,clubKey).removeEventListener(childEventListener)
        }
    }

    private fun getRoomToObserve(roomID: String) : Query {
        return FirebaseDatabase.getInstance().reference.child("channels").child(roomID).orderByChild("score")
    }

    private fun getWatchPartyToObserve(roomID: String) : Query {
        return FirebaseDatabase.getInstance().reference.child("channels").child(roomID).child("watchParty")
    }

    private fun getRoomChatToObserve(roomID: String, clubKey: String) : Query {
        return FirebaseDatabase.getInstance().reference.child("room-chat").child(clubKey).child(roomID).child("message")
    }

    fun sendMessage(channelKey: String?, clubId: String?, roomChatMessage: ChatMessage) {

    }

    companion object {
        const val TAG = "RealtimeDatabaseManager"
    }

}