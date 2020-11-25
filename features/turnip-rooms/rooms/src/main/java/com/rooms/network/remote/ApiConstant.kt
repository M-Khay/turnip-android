package com.rooms.network.remote

import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.Dispatchers


object ApiConstant {

    //endpoints
    const val ROOMS_LIST = "api/v1/rooms"
    const val INVITE_DETAILS = "api/v1/invites/{inviteCode}"
    const val JOIN_ROOM = "api/v1/rooms/join/{inviteCode}"

    const val ROOM_DETAILS = "api/v1/rooms/{roomId}"


    val context = Dispatchers.IO + CoroutineExceptionHandler { _, t ->
        t.printStackTrace()
    }

}
