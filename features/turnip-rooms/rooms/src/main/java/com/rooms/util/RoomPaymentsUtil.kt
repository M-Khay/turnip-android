package com.rooms.util

import android.content.Context
import gg.turnip.payments.api.TurnipPaymentsApi
import gg.turnip.platform.TurnipPlatformApiImpl

object RoomPaymentsUtil {

    private val paymentsApi  =  TurnipPlatformApiImpl.getApp().getAPI(TurnipPaymentsApi::class.java)

    fun initiatePayments(context: Context, orderId: String, amount: Int, razorPayApiKey: String) {
        paymentsApi?.initiatePayments(context,orderId,amount,razorPayApiKey)
    }

}