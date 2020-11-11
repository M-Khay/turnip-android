package com.rooms_ui.impl

import android.content.Context

interface TurnipRoomAPI {
    fun launchService(context: Context?)
    fun stopService(context: Context)
}