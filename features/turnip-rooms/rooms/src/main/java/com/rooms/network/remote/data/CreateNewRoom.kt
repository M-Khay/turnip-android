package com.rooms.network.remote.data

data class CreateNewRoomRequest(val data: CreateNewRoom)

data class CreateNewRoom(
    val type: String,
    val name: String,
    val thumbnailType: String,
    val thumbnailUrl: String,
    val clubId : String?
)