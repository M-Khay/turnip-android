package com.rooms.impl

import android.content.Context
import android.content.Intent
import android.os.Build
import com.google.android.gms.tasks.OnSuccessListener
import com.google.firebase.dynamiclinks.PendingDynamicLinkData
import com.rooms.appState.UserStateManager
import com.rooms.database.TurnipRoomDatabaseClient
import com.rooms.service.RoomService
import com.rooms.ui.main.RoomsListFragment
import com.rooms.util.AudioRoomCommonUtils
import gg.turnip.tunrip_rooms_api.RoomsApi
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch


class TurnipRoomAPIImpl : TurnipRoomAPI, RoomsApi {


    override fun launchService(context: Context?) {
        context?.let {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(Intent(context, RoomService::class.java))
            } else {
                context.startService(Intent(context, RoomService::class.java))
            }
        }
    }

    override fun stopService(context: Context) {
        TODO("Not yet implemented")
    }

    override fun getFirebaseDynamicLickSuccessListener(): OnSuccessListener<PendingDynamicLinkData> {
        return RoomsListFragment.dynamicLinkSuccessListener
    }

    override fun getBranchDynamicLickSuccessListener()=
        RoomsListFragment.branchDeepLinkSuccessListener



    override fun onLoginStateChanged() {
        UserStateManager.onLoginStateChanged()
    }

    override fun onUserLogout() {
        deleteDatabase()
    }

     fun deleteDatabase() {
        GlobalScope.launch {
            TurnipRoomDatabaseClient.instance.clearDatabase()
        }
    }

    override fun isCurrentlyInAnyRooms(): Boolean {
        AudioRoomCommonUtils.getCurrentJoinedRoomInfo()?.let {
            return true
        }
        return false
    }

}