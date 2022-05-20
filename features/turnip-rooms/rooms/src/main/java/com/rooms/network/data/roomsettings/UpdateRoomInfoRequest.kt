package com.rooms.network.data.roomsettings

import androidx.annotation.Keep

@Keep
data class UpdateRoomInfoRequest(val data : UpdateRoomRequestBody)

@Keep
data class UpdateRoomRequestBody(val type : String, val name : String, val thumbnailUrl : String?, val privilegedChat: Boolean)