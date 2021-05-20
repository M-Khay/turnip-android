package gg.turnip.payments.activity

import android.app.Activity
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.razorpay.Checkout
import com.razorpay.PaymentResultListener
import org.json.JSONObject

const val ORDER_ID = "order_id"
const val AMOUNT = "amount"
const val API_KEY = "api_key"
const val EMAIL = "email"

class TurnipPaymentsActivity : AppCompatActivity(), PaymentResultListener {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Checkout.preload(applicationContext)

        initPayment()
    }

    private fun initPayment() {
        val orderId: String? = intent.getStringExtra(ORDER_ID)
        val amount : Int = intent.getIntExtra(AMOUNT,0)
        val apiKey : String = intent.getStringExtra(API_KEY) ?: ""
        val email = intent.getStringExtra(EMAIL)
        orderId?.let {
            startPayment(it,amount.toString(),apiKey,email)
        }
    }

    private fun startPayment(orderId: String, amount: String, apiKey: String, email: String?) {
        val checkout = Checkout()
        checkout.setKeyID(apiKey)
        try {
            val options = JSONObject()
            options.put("name", "Turnip ")
            options.put("description", "Buy entry to room")
            //You can omit the image option to fetch the image from dashboard
            options.put("image", "https://s3.amazonaws.com/rzp-mobile/images/rzp.png")
            options.put("theme.color", "#3399cc")
            options.put("currency", "INR")
            options.put("order_id", orderId)
            options.put("amount", amount)//pass amount in currency subunits
            val retryObj = JSONObject()
            retryObj.put("enabled", true)
            retryObj.put("max_count", 2)
            options.put("retry", retryObj)
            val prefill = JSONObject()
            email?.let {
                prefill.put("email", it)

            }
            //prefill.put("contact", "9876543210")
            options.put("prefill", prefill)
            checkout.open(this, options)
        } catch (e: Exception) {
            Toast.makeText(applicationContext, "Error in payment: " + e.localizedMessage, Toast.LENGTH_LONG).show()
            e.printStackTrace()
        }
    }

    override fun onPaymentSuccess(p0: String?) {
        Toast.makeText(baseContext,"Payment Successful",Toast.LENGTH_SHORT).show()
        setResult(Activity.RESULT_OK)
        finish()
    }

    override fun onPaymentError(p0: Int, p1: String?) {
        Toast.makeText(baseContext,"Payment Failed",Toast.LENGTH_SHORT).show()
        setResult(Activity.RESULT_CANCELED)
        finish()
    }

    companion object {
        const val TAG = "TurnipPaymentsActivity"
    }

}