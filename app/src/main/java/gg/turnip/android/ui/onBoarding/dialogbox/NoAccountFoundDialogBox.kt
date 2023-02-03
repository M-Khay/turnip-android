package gg.turnip.android.ui.onBoarding.dialogbox

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Window
import android.widget.ImageView
import android.widget.TextView
import gg.turnip.android.R
import gg.turnip.android.network.data.onboarding.OTPErrorResponseCode

class NoAccountFoundDialogBox(val context: Context) {


    interface NoAccountFoundPositiveButtonListener {
        fun onOkayButtonClicked()
    }


    fun showDialog( noAccountFoundPositiveButtonListener: NoAccountFoundPositiveButtonListener? = null) {
        val dialog = Dialog(context)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.setCancelable(true)
        dialog.setContentView(R.layout.no_account_found_dialog_fragment)
        val cta = dialog.findViewById(R.id.otp_error_cta) as TextView
        cta.setOnClickListener {
            noAccountFoundPositiveButtonListener?.onOkayButtonClicked()
            dialog.dismiss()
        }
        dialog.show()
    }


}
