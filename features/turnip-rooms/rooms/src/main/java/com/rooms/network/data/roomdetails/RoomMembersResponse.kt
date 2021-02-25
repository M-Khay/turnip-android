package com.rooms.network.data.roomdetails

import androidx.annotation.Keep

@Keep
data class RoomMembersResponse(val data : RoomMembersList)

@Keep
data class RoomMembersList(val type : String, val members : List<RoomMemberInfo>)

