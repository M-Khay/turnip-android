package com.rooms_ui.impl

import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.rooms_ui.service.RoomService

class TurnipRoomAPIImpl : TurnipRoomAPI {

    override fun launchService(context: Context?) {
        context?.let {
            if (Build.VERSION.SDK_INT>=Build.VERSION_CODES.O) {
                context.startForegroundService(Intent(context,RoomService::class.java))
            } else {
                context.startService(Intent(context,RoomService::class.java))
            }
        }
    }

    override fun stopService(context: Context) {
        TODO("Not yet implemented")
    }
}