package com.rooms.network.data.editroom

import androidx.annotation.Keep
import com.rooms.network.data.roomdetails.RoomDetails

@Keep
data class UpdateHostNote(val data : HostNoteData)

@Keep
data class HostNoteData(val hostNote :String, val type : String = "Room")