package com.rooms.network.data.watchparty

import androidx.annotation.Keep

@Keep
data class WatchPartyPlayerInfo(
    val status : String,
    val seek : Long,
    val updateTimeStamp : Long
)

@Keep
enum class PlayerStatus(status: String) {
    PLAYING("playing"),
    PAUSED("paused")
}