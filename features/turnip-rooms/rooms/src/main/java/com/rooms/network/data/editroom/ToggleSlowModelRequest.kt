package com.rooms.network.data.editroom

import androidx.annotation.Keep

@Keep
data class ToggleSlowModelRequest(val data: SlowMode)

@Keep
data class SlowMode(  val slowMode : Boolean,val type : String = "Room")