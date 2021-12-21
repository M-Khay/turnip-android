package com.rooms.firebaseDatabase.data

import androidx.annotation.Keep

@Keep
data class RoomChatMessage(
    val message: String = "",
    val sender: String = "",
    val serverTimestamp: Long = 0,
    val clientTimestamp: Long = 0,
    val profilePic: String = "",
    val pushKey: String = "",
    val deleted: Boolean = false,
    val senderId: String = ""
)