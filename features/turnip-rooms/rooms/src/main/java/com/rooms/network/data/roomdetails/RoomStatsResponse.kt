package com.rooms.network.data.roomdetails

import androidx.annotation.Keep

@Keep
data class RoomStatsResponse( val data : RoomStats)

@Keep
data class RoomStats(val peakUserCount : Int?, val totalVisitors : Int?, val totalVisits : Int?, val totalChats : Int?)