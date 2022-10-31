package com.rooms.appState

import android.util.Log
import com.rooms.appState.RoomObjectPool.cacheRoomInfo
import com.rooms.network.data.roomdetails.RoomInfo

object RoomObjectPool {
    private val TAG: String = RoomObjectPool::class.java.name

    private var roomInfo: RoomInfo? = null

    @Synchronized
    fun cacheRoomInfo(roomInfo: RoomInfo) {
        Log.d(TAG, "cache RoomInfo: $roomInfo")
        this.roomInfo = roomInfo
    }

    fun getRoomInfo(): RoomInfo? = roomInfo

    fun clearRoomInfo() {
        this.roomInfo = null
    }
}

fun RoomInfo.cache() {
    cacheRoomInfo(this)
}