package com.rooms.firebaseDatabase.data

import androidx.annotation.Keep
import com.rooms.network.data.roomdetails.RoomMemberInfo

@Keep
data class RoomInfoResponse(
    val clubId: String = "",
    val hasAudience: Boolean = false,
    val members: HashMap<String, RoomMemberInfo>? = hashMapOf(),
    val roomId: String = ""
)
