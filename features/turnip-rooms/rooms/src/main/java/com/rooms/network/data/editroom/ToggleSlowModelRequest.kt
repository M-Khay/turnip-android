package com.rooms.network.data.editroom

data class ToggleSlowModelRequest(val data: SlowMode)

data class SlowMode(  val slowMode : Boolean,val type : String = "Room")