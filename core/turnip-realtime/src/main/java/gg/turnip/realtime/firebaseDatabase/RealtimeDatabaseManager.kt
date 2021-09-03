package gg.turnip.realtime.firebaseDatabase

import android.content.Context
import android.util.Log
import android.widget.Toast
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class RealtimeDatabaseManager {

    fun unsubscribeToAudioRoom(context : Context,channelKey: String?, valueEventListener : ValueEventListener) {
        Toast.makeText( context,"unSubscribed to $channelKey", Toast.LENGTH_SHORT).show()
        channelKey?.let {
            Log.d(TAG, "unsubscribeToAudioRoom: $channelKey")
            getRoomToObserve(it).removeEventListener(valueEventListener)
        }
    }

    fun subscribeToAudioRoom(context: Context,channelKey: String?, valueEventListener : ValueEventListener) {
        Toast.makeText( context,"subscribed to $channelKey", Toast.LENGTH_SHORT).show()
        channelKey?.let {
            getRoomToObserve(channelKey).
            addValueEventListener(valueEventListener)
            Log.d(TAG, "subscribeToAudioRoom: $channelKey")
        }
    }

    private fun getRoomToObserve(roomID: String) : DatabaseReference {
        return FirebaseDatabase.getInstance().reference.child("channels").child(roomID)
    }

    companion object {
        const val TAG = "RealtimeDatabaseManager"
    }

}