package com.rooms.service.event

import androidx.annotation.Keep

@Keep
data class RoomEvent(val channelKey: String?, val isJoined : Boolean, val  userConfigUpdate : Boolean, val speakerOn : Boolean, val micOn : Boolean, val remoteAudioOn : Boolean,
                     val channelName : String, val channelThumbnail : String, val userAudioState : Map<Int,Boolean>, val userAudioVolume: Map<Int, Int>) {
    override fun toString() = "channel : $channelKey isJoined : $isJoined userConfigUpdate $userConfigUpdate speakerOn $speakerOn micOn $micOn channelName : $channelName"
}