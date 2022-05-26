package com.rooms.network.data.roomsettings

import androidx.annotation.Keep

@Keep
data class RoomImageUploadUrlRequest(val mimeType : String, val size : Long, val reason : String,val roomId:String)
