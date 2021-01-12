package com.rooms.impl

import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.lifecycle.MutableLiveData
import com.google.android.gms.tasks.OnSuccessListener
import com.google.firebase.dynamiclinks.PendingDynamicLinkData
import com.rooms.appState.AppEventListener
import com.rooms.appState.UserStateManager
import com.rooms.service.RoomService
import com.rooms.ui.main.RoomsListFragment
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.impl.StreamerApiImpl
import java.util.*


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

    override fun getFirebaseDynamicLickSuccessListener(): OnSuccessListener<PendingDynamicLinkData> {
        return RoomsListFragment.dynamicLinkSuccessListener
    }



    override fun onLoginStateChanged() {
        UserStateManager.onLoginStateChanged()
    }

}