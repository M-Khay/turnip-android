package com.rooms.util

import android.app.Activity
import android.content.Context
import androidx.fragment.app.Fragment
import gg.turnip.payments.api.TurnipPaymentsApi
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Prefs

object RoomPaymentsUtil {

    private val paymentsApi  =  TurnipPlatformApiImpl.getApp().getAPI(TurnipPaymentsApi::class.java)

    fun initiatePayments(fragment: Fragment, orderId: String, amount: Int, razorPayApiKey: String, requestCode: Int) {
        val email = Prefs.getString(Constants.EMAIL)
        paymentsApi?.initiatePayments(fragment,orderId,amount,razorPayApiKey, email, requestCode)
    }

}