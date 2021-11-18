package gg.turnip.realtime.firebaseDatabase

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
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

    private fun getRoomToObserve(roomID: String) : Query {
        return FirebaseDatabase.getInstance().reference.child("channels").child(roomID).orderByChild("score")
    }

    private fun getWatchPartyToObserve(roomID: String) : Query {
        return FirebaseDatabase.getInstance().reference.child("channels").child(roomID).child("watchParty")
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

    fun updateName(roomID: String, member: Int) {
        Log.d(TAG, "updateName: $roomID $member")
        FirebaseDatabase.getInstance().reference.child("channels").child(roomID)
            .child("members").child(member.toString()).child("firstName").setValue("Testing")
    }

    companion object {
        const val TAG = "RealtimeDatabaseManager"
    }

}