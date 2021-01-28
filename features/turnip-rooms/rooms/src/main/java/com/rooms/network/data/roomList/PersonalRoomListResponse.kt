package com.rooms.network.data.roomList

import androidx.annotation.Keep

@Keep
data class PersonalRoomListResponse(val data: PersonalRoomsList)

@Keep
data class PersonalRoomsList(
    val type: String,
    val rooms: List<Room>
)
