package com.rooms.ui.zap.invite

import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import gg.turnip.streamer.utils.Log

class MyBroadCastReveicer : BroadcastReceiver(){
    override fun onReceive(context: Context?, intent: Intent?) {
        val clickedComponent : ComponentName? = intent?.getParcelableExtra(Intent.EXTRA_CHOSEN_COMPONENT);
        Log.d("SharedApp"," ${clickedComponent?.packageName}")
    }

}
