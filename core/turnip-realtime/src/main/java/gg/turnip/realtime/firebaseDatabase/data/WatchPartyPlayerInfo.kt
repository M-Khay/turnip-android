package gg.turnip.realtime.firebaseDatabase.data

import androidx.annotation.Keep

@Keep
data class WatchPartyPlayerInfo(
    val status : String,
    val seek : Long,
    val updateTimeStamp : Long
) {
    constructor() : this(PlayerStatus.PLAYING.status,0,0)
}

@Keep
enum class PlayerStatus(val status: String) {
    PLAYING("playing"),
    PAUSED("paused")
}