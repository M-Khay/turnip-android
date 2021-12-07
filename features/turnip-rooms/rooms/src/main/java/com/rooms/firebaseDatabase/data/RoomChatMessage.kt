package com.rooms.firebaseDatabase.data

import androidx.annotation.Keep

@Keep
data class RoomChatMessage(val message: String, val sender: String, val serverTimestamp: Long, val clientTimestamp: Long)