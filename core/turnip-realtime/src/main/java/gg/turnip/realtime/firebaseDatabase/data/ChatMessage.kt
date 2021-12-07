package gg.turnip.realtime.firebaseDatabase.data;

import androidx.annotation.Keep

@Keep
data class ChatMessage(val message: String, val sender: Int, val serverTimestamp: Long, val clientTimestamp: Long)