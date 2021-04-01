package com.rooms.util

import android.content.Context
import com.example.rooms_ui.R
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

    fun isAdminOrOwner(role: String): Boolean {
        return role == "admin" || role == "owner"
    }

    fun hasChangeClubRolePermission(permissions : List<String>) : Boolean {
        return permissions.firstOrNull { it == "changeRole_club" } != null
    }

    fun isAdmin(role: String): Boolean {
        return role == "admin"
    }

    fun getRoomDisplayName(context: Context, role : String, firstName : String) : String {
        return when (role) {
            "owner" -> context.resources.getString(
                R.string.room_details_host_name,
                firstName
            )
            "admin" -> context.resources.getString(
                R.string.room_details_admin_name,
                firstName
            )
            else -> firstName
        }
    }
}