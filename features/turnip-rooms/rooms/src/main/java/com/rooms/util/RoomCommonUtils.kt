package com.rooms.util

import com.rooms.network.data.roomList.Room
import com.rooms.service.event.RoomEvent
import com.rooms.service.event.RoomRxBus

object RoomCommonUtils {

    fun getCurrentlyJoinedChannel(): String {
        val roomEvent = RoomRxBus.getLatestValue()
        if (roomEvent != null && roomEvent is RoomEvent && roomEvent.isJoined) {
            return roomEvent.channelKey ?: ""
        }
        return ""
    }

    // check if user has already joined any other channel currently
    fun isInAnotherRoom(channel: String): Boolean {
        val roomEvent = RoomRxBus.getLatestValue()
        if (roomEvent != null && roomEvent is RoomEvent) {
            return roomEvent.channelKey != channel && roomEvent.isJoined
        }
        return false
    }

    fun sortRoomListWithScore(roomList : List<Room>?): List<Room>? {
        roomList?.let { list ->
            val mutableList : List<Room> = mutableListOf()
            mutableList.plus(list)
            return  mutableList.sortedBy { it.score }
        }
        return  roomList
    }

    fun hasEditClubPermissions(permissions : List<String>) : Boolean {
        return permissions.firstOrNull { it == "edit_club" } != null
    }
}