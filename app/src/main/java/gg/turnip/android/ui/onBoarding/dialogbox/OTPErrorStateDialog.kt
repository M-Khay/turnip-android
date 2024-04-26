package gg.turnip.android.ui.onBoarding.dialogbox

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.View
import android.view.Window
import android.widget.ImageView
import android.widget.TextView
import com.rooms.ui.views.listeners.TurnipSingleClickListener
import gg.turnip.android.R
import gg.turnip.android.network.data.onboarding.OTPErrorResponseCode
import gg.turnip.android.util.AnalyticsConstants
import gg.turnip.android.util.MainAppModuleEventTracker

class OTPErrorStateDialog(val context: Context) {


    interface OTPErrorBoxPositiveButtonListener {
        fun onOkayButtonClicked()
    }

    fun showDialog(phoneNumber:String, otpErrorResponseCode: OTPErrorResponseCode,otpErrorBoxPositiveButtonListener: OTPErrorBoxPositiveButtonListener? = null) {
        val dialog = Dialog(context)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.setCancelable(false)
        dialog.setContentView(R.layout.otp_error_state_dialog_fragment)
        val errorTitle = dialog.findViewById(R.id.otp_error_text) as TextView
        val errorImage = dialog.findViewById(R.id.otp_error_image) as ImageView
        val errorTitleText = getErrorTitle(phoneNumber,otpErrorResponseCode)
        val errorTitleImageId = getErrorImage(otpErrorResponseCode)
        errorImage.setImageResource(errorTitleImageId)
        errorTitle.text = errorTitleText
        val cta = dialog.findViewById(R.id.otp_error_cta) as TextView
        cta.setOnClickListener(object : TurnipSingleClickListener() {
            override fun performClick(v: View?) {
                otpErrorBoxPositiveButtonListener?.onOkayButtonClicked()
                dialog.dismiss()
            }

        })
        dialog.show()
    }

    private fun getErrorTitle(phoneNumber:String,otpErrorResponseCode: OTPErrorResponseCode): String {
        when (otpErrorResponseCode) {
            OTPErrorResponseCode.OTP_NOT_GENERATED -> {
                trackViewErrorMessage( OTPErrorResponseCode.OTP_NOT_GENERATED.name,context.getString(R.string.otp_trouble_sending_sms, phoneNumber))
                
                return context.getString(R.string.otp_trouble_sending_sms, phoneNumber)
            }
            OTPErrorResponseCode.OTP_VERIFICATION_LIMIT_REACHED -> {
                trackViewErrorMessage( OTPErrorResponseCode.OTP_VERIFICATION_LIMIT_REACHED.name,context.getString(R.string.otp_maxium_attempt_reached))
                return context.getString(R.string.otp_maxium_attempt_reached)
            }
            OTPErrorResponseCode.OTP_GENERATION_LIMIT_REACHED -> {
                trackViewErrorMessage( OTPErrorResponseCode.OTP_GENERATION_LIMIT_REACHED.name,context.getString(R.string.otp_maximum_request_reached))
                return context.getString(R.string.otp_maximum_request_reached)
            }

            else -> {}
        }
        return context.getString(R.string.otp_trouble_sending_sms, phoneNumber)
    }

    private fun getErrorImage(otpErrorResponseCode: OTPErrorResponseCode): Int {

        when (otpErrorResponseCode) {
            OTPErrorResponseCode.OTP_NOT_GENERATED -> {
                return R.drawable.otp_trouble_sending_sms_background_image
            }
            OTPErrorResponseCode.OTP_VERIFICATION_LIMIT_REACHED -> {
                return R.drawable.otp_maximum_attemp_reached_background_image
            }
            OTPErrorResponseCode.OTP_GENERATION_LIMIT_REACHED -> {
                return R.drawable.otp_maximum_request_reached_background_image
            }

            else -> {}
        }
        return R.drawable.otp_trouble_sending_sms_background_image

    }
    
    fun trackViewErrorMessage(errorType:String, errorMessage:String) {
        val eventName = AnalyticsConstants.TRACK_VIEW_ERROR_MESSAGE_TOAST
        val extraProperties = mutableMapOf<String, String>().apply {
            put("error_type", errorType)
            put("error_message", errorMessage)
        }
        MainAppModuleEventTracker(context).trackViewEvent(
            eventName,
            extraProperties
        )
    }
}
