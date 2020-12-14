package com.rooms.network.data.pusher

import com.rooms.network.data.roomdetails.RoomMemberInfo

data class RoomPusherEvent(val eventType : String,val id : String,val timestamp : Long, val payload : RoomEventMetadata?)

data class RoomEventMetadata(val _id :String,val name : String, val memberCount : Int,val audienceCount : Int, val publisherCount : Int,val members : List<RoomMemberInfo>?)

