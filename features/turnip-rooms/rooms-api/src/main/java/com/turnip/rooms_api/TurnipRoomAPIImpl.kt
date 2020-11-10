package com.turnip.rooms_api;

import android.content.Context
import android.widget.Toast

class TurnipRoomAPIImpl : TurnipRoomAPI {

    override fun launchService(context: Context) {
        Toast.makeText(context,"Launch Room Service",Toast.LENGTH_SHORT).show();
    }

}