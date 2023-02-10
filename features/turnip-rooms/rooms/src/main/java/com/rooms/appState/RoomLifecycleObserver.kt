package com.rooms.appState

import android.content.Context
import android.util.Log
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.rooms.service.job.RoomJobManager

class RoomLifecycleObserver(val context: Context) : DefaultLifecycleObserver {
    companion object {
         val TAG = RoomLifecycleObserver.javaClass.canonicalName
    }
    override fun onResume(owner: LifecycleOwner) {
        super.onCreate(owner)
        Log.d(TAG, "emitRoomHeartBeat started")
        RoomJobManager.emitRoomHeartBeat(context)
    }

    override fun onStop(owner: LifecycleOwner) {
        super.onStop(owner)
        Log.d(TAG, "emitRoomHeartBeat cancelled")
        RoomJobManager.closeAllJobs()
    }
}