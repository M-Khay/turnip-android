package com.rooms.network.remote.data

import androidx.annotation.Keep
import com.rooms.network.data.roomdetails.RoomType

@Keep
data class CreateNewRoomRequest(val data: CreateNewRoom)

@Keep
data class CreateNewRoom(
    val type: String,
    val name: String,
    val thumbnailType: String,
    val thumbnailUrl: String,
    val clubId: String?,
    val roomType: String,
    val privilegedChat:Boolean
)