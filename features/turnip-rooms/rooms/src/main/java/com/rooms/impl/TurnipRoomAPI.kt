package com.rooms.impl

import android.content.Context

interface TurnipRoomAPI {
    fun launchService(context: Context?)
    fun stopService(context: Context)
}