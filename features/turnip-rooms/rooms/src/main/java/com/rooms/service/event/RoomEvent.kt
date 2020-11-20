package com.rooms.service.event

data class RoomEvent(val channelName: String?, val memberCount : Int, val isJoined : Boolean)