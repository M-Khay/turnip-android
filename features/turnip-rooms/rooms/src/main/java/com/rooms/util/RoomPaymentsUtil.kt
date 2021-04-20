package com.rooms.util

import android.content.Context
import gg.turnip.payments.api.TurnipPaymentsApi
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Prefs

object RoomPaymentsUtil {

    private val paymentsApi  =  TurnipPlatformApiImpl.getApp().getAPI(TurnipPaymentsApi::class.java)

    fun initiatePayments(context: Context, orderId: String, amount: Int, razorPayApiKey: String) {
        val email = Prefs.getString(Constants.EMAIL)
        paymentsApi?.initiatePayments(context,orderId,amount,razorPayApiKey, email)
    }

}