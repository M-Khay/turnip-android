package gg.turnip.payments.api

import android.content.Context
import android.content.Intent
import gg.turnip.payments.activity.AMOUNT
import gg.turnip.payments.activity.ORDER_ID
import gg.turnip.payments.activity.TurnipPaymentsActivity

class TurnipPaymentsImpl : TurnipPaymentsApi {

    override fun initiatePayments(context: Context, orderId: String, amount : Int) {
        val intent = Intent(context,TurnipPaymentsActivity::class.java)
        intent.putExtra(ORDER_ID, orderId)
        intent.putExtra(AMOUNT,amount)
        context.startActivity(intent)
    }

}