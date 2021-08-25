package gg.turnip.payments.api

import android.content.Intent
import androidx.fragment.app.Fragment
import gg.turnip.payments.activity.*

class TurnipPaymentsImpl : TurnipPaymentsApi {

    override fun initiatePayments(
        fragment: Fragment,
        orderId: String,
        amount: Int,
        razorPayApiKey: String,
        email: String?,
        requestCode: Int
    ) {
        val intent = Intent(fragment.requireContext(),TurnipPaymentsActivity::class.java)
        intent.putExtra(ORDER_ID, orderId)
        intent.putExtra(AMOUNT,amount)
        intent.putExtra(API_KEY,razorPayApiKey)
        intent.putExtra(EMAIL,email)
        fragment.startActivityForResult(intent,requestCode)
//        context.startActivity(intent)
    }

}