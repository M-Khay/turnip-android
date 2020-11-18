package com.rooms.network.remote

import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.Dispatchers


object ApiConstant {

    //endpoints
    const val ROOMS_LIST = "api/v1/rooms"

    const val ROOM_DETAILS = "api/v1/rooms/{roomId}"


    val context = Dispatchers.IO + CoroutineExceptionHandler { _, t ->
        t.printStackTrace()
    }

}
