package com.rooms.network.data.editroom

import androidx.annotation.Keep
import com.rooms.network.data.roomdetails.RoomDetails


@Keep
data class EditRoomInfoRequest(val data : AddOrEditRoomInfo)

@Keep
data class AddOrEditRoomInfo(val type: String,val name :String,val details: RoomDetails)