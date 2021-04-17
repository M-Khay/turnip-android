package gg.turnip.payments.api

import android.content.Context
import android.content.Intent
import gg.turnip.payments.activity.*

class TurnipPaymentsImpl : TurnipPaymentsApi {

    override fun initiatePayments(
        context: Context,
        orderId: String,
        amount: Int,
        razorPayApiKey: String,
        email: String?
    ) {
        val intent = Intent(context,TurnipPaymentsActivity::class.java)
        intent.putExtra(ORDER_ID, orderId)
        intent.putExtra(AMOUNT,amount)
        intent.putExtra(API_KEY,razorPayApiKey)
        intent.putExtra(EMAIL,email)
        context.startActivity(intent)
    }

}