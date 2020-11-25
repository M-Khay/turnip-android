package com.rooms.service.event

data class RoomEvent(val channelName: String?, val isJoined : Boolean,val  userCountUpdate : Boolean,val speakerOn : Boolean, val micOn : Boolean) {
    override fun toString() = "channel : $channelName isJoined : $isJoined userCountUpdate $userCountUpdate speakerOn $speakerOn micOn $micOn"
}