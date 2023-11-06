package com.rooms.util

import androidx.fragment.app.Fragment
import gg.turnip.auth.util.Prefs
import gg.turnip.payments.api.TurnipPaymentsApi
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.utils.Constants

object RoomPaymentsUtil {

    private val paymentsApi  =  TurnipPlatformApiImpl.getApp().getAPI(TurnipPaymentsApi::class.java)

    fun initiatePayments(fragment: Fragment, orderId: String, amount: Int, razorPayApiKey: String, requestCode: Int) {
        val email = Prefs.getString(Constants.EMAIL)
        paymentsApi?.initiatePayments(fragment,orderId,amount,razorPayApiKey, email, requestCode)
    }

}