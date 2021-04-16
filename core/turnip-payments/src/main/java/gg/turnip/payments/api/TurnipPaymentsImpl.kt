package gg.turnip.payments.api

import android.content.Context
import android.content.Intent
import gg.turnip.payments.activity.AMOUNT
import gg.turnip.payments.activity.API_KEY
import gg.turnip.payments.activity.ORDER_ID
import gg.turnip.payments.activity.TurnipPaymentsActivity

class TurnipPaymentsImpl : TurnipPaymentsApi {

    override fun initiatePayments(context: Context, orderId: String, amount : Int, razorPayApiKey: String) {
        val intent = Intent(context,TurnipPaymentsActivity::class.java)
        intent.putExtra(ORDER_ID, orderId)
        intent.putExtra(AMOUNT,amount)
        intent.putExtra(API_KEY,razorPayApiKey)
        context.startActivity(intent)
    }

}