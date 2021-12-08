package com.rooms.service.event

data class RoomServiceEvent(val data: String, val eventType :RoomServiceEventType)


enum class RoomServiceEventType {
    USER_VOLUME_CHANGED,
}

data class UserVolumeUpdate(val uid: String,val agoraId: Int, val newVolume: Int)
