package com.rooms.network.data.pusher

import androidx.annotation.Keep
import com.rooms.network.data.roomdetails.RoomMemberInfo

@Keep
data class RoomPusherEvent(val eventType : String,val id : String,val timestamp : Long, val payload : RoomEventMetadata?)

@Keep
data class RoomEventMetadata(val _id :String?,val name : String, val memberCount : Int,val audienceCount : Int,val publisher :Boolean?,
                             val publisherCount : Int,val members : List<RoomMemberInfo>?, val score : Int?, val clubScore : Int?, val clubId : String?, val role : String?,val toast: String)
