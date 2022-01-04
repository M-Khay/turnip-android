package gg.turnip.realtime.firebaseDatabase.data;

import androidx.annotation.Keep

@Keep
data class ChatMessage(var pushKey : String?,val message: String, val sender: String, val serverTimestamp: Long, val clientTimestamp: Long, val profilePic : String, val deleted : Boolean = false, val senderId : String = "")