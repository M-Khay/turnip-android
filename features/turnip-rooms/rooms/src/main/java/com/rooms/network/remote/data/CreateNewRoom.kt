package com.rooms.network.remote.data

import androidx.annotation.Keep

@Keep
data class CreateNewRoomRequest(val data: CreateNewRoom)

@Keep
data class CreateNewRoom(
    val type: String,
    val name: String,
    val thumbnailType: String,
    val thumbnailUrl: String,
    val clubId: String?
)