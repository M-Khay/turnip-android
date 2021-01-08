package com.rooms.network.data.roomhome

import androidx.annotation.Keep
import com.rooms.network.data.roomList.Room

@Keep
data class RoomsHomeResponse(val data: RoomHomeResult)

@Keep
data class RoomHomeResult(
    val type: String,
    val personalRooms: PersonalRoom,
    val clubList: List<Club>,
    val roomList: List<Room>,
    val pusherChannels: List<String>

)

@Keep
data class PersonalRoom(val roomsCount: Int)


@Keep
data class ClubList(val data: List<Club>)

// TODO
// remove nullable type for clubImage after API's have been updated.
@Keep
data class Club(val _id : String,  val name: String, val roomsCount: Int, val turnipClub: Boolean,val thumbnailUrl: String?)

