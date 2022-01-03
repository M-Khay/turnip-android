package com.rooms.firebaseDatabase.data

import androidx.annotation.Keep
import gg.turnip.realtime.firebaseDatabase.data.WatchPartyPlayerInfo

@Keep
data class WatchPartyResponse( val url : String = "", val title : String = "",
                               val platform : String = "", val thumbnailUrl : String = "",
                               val type : String = "", val active : Boolean = false,
                               val startTime : String = "", val roomId: String = "",
                                val playerInfo: WatchPartyPlayerInfo? = null)