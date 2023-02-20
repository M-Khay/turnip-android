package com.rooms.zapApi

import com.google.android.gms.tasks.OnSuccessListener
import com.google.firebase.dynamiclinks.PendingDynamicLinkData

interface TurnipZapApi {
    fun getFirebaseDynamicLickSuccessListener(): OnSuccessListener<PendingDynamicLinkData>

}