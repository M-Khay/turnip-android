package com.rooms.network.data.roomdetails

import androidx.annotation.Keep

@Keep
data class RoomStatsResponse( val data : RoomStats)

@Keep
data class RoomStats(val peakUserCount : String, val totalVisitors : String, val totalVisits : String, val totalChats : String)