package com.rooms.zapApi

import com.google.android.gms.tasks.OnSuccessListener
import com.google.firebase.dynamiclinks.PendingDynamicLinkData
import com.rooms.ui.zap.home.HomeAllZapListFragment

class TurnipZapApiImpl: TurnipZapApi {
    override fun getFirebaseDynamicLickSuccessListener(): OnSuccessListener<PendingDynamicLinkData> {
        return  HomeAllZapListFragment.dynamicLinkSuccessListener
    }
}