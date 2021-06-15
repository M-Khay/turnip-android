package gg.turnip.payments.api

import android.app.Activity
import android.content.Context
import androidx.fragment.app.Fragment

interface TurnipPaymentsApi {
    fun initiatePayments(
        fragment: Fragment,
        orderId: String,
        amount: Int,
        razorPayApiKey: String,
        email: String?,
        requestCode: Int
    )
}