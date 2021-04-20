package gg.turnip.payments.api

import android.content.Context

interface TurnipPaymentsApi {
    fun initiatePayments(
        context: Context,
        orderId: String,
        amount: Int,
        razorPayApiKey: String,
        email: String?
    )
}