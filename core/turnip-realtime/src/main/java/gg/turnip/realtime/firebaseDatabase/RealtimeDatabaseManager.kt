package gg.turnip.realtime.firebaseDatabase

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.LiveData
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.Query
import com.google.firebase.database.ValueEventListener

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

    private fun getRoomToObserve(roomID: String) : Query {
        return FirebaseDatabase.getInstance().reference.child("channels").child(roomID).orderByChild("score")
    }

    companion object {
        const val TAG = "RealtimeDatabaseManager"
    }

}