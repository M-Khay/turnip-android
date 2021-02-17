package com.rooms.impl

import android.content.Context
import com.google.android.gms.tasks.OnSuccessListener
import com.google.firebase.dynamiclinks.PendingDynamicLinkData

interface TurnipRoomAPI {
    fun launchService(context: Context?)
    fun stopService(context: Context)
    fun getFirebaseDynamicLickSuccessListener(): OnSuccessListener<PendingDynamicLinkData>
    fun onLoginStateChanged()
}