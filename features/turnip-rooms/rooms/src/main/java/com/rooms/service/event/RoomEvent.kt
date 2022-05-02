package com.rooms.service.event

import androidx.annotation.Keep
import androidx.annotation.NonNull

@Keep
data class RoomEvent(val channelKey: String?, val isJoined : Boolean, val  updateType : RoomUpdateType, val speakerOn : Boolean, val micOn : Boolean, val remoteAudioOn : Boolean,
                     val channelName : String, val channelThumbnail : String, val userAudioState : Map<Int,Boolean>,
                     val userAudioVolume: Map<Int, Int>, val usersAudioOutputVolume: Map<Int,Int>, val isPublisher : Boolean) {


    override fun toString() = "channel : $channelKey isJoined : $isJoined userConfigUpdate $updateType speakerOn $speakerOn micOn $micOn channelName : $channelName"
}

enum class RoomUpdateType {
    MUTE_STATUS_CHANGE,
    AUDIO_INFO_CHANGE,
    MEMBER_COUNT_CHANGE,
    AUDIO_SOURCE_CHANGE,
    LEAVE_CHANNEL,
    JOIN_CHANNEL,
    USER_VOLUME_CHANGE,
    REFRESH,
    ROLE_CHANGE
}
