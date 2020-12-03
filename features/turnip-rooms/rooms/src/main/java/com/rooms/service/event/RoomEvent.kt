package com.rooms.service.event

data class RoomEvent(val channelKey: String?, val isJoined : Boolean,val  userCountUpdate : Boolean,val speakerOn : Boolean, val micOn : Boolean,
                        val channelName : String, val channelThumbnail : String, val userAudioState : Map<Int,Boolean>, val userAudioVolume: Map<Int, Int>) {
    override fun toString() = "channel : $channelKey isJoined : $isJoined userCountUpdate $userCountUpdate speakerOn $speakerOn micOn $micOn channelName : $channelName"
}