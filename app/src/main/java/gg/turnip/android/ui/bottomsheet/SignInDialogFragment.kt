package gg.turnip.android.ui.bottomsheet

import android.app.Activity
import android.app.Dialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.View
import android.view.Window
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import gg.turnip.android.R
import gg.turnip.android.ui.onBoarding.UserOnBoardingActivity
import gg.turnip.auth.helper.activity.SignInActivity
import gg.turnip.auth.helper.activity.SignInActivity.Companion.CREATE_ACCOUNT_IF_NOT_EXIST

class SignInDialogFragment(val activity: Activity) {

    val dialog = Dialog(activity)
    fun showDialog(showPhoneNumberOption:Boolean = true) {
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.setCancelable(true)
        dialog.setContentView(R.layout.sign_in_dialog_fragment)
        val googleSignInView = dialog.findViewById(R.id.google_sign_in) as RelativeLayout
        val facebookSignInView = dialog.findViewById(R.id.facebook_sign_in) as RelativeLayout
        val phoneNumberSignInView = dialog.findViewById(R.id.phone_number_sign_in) as RelativeLayout
        if(showPhoneNumberOption.not()){
            phoneNumberSignInView.visibility = View.GONE
        }
        val cancel = dialog.findViewById(R.id.cancel) as TextView
        cancel.setOnClickListener {
            dialog.dismiss()
        }

        googleSignInView.setOnClickListener {
            initiateGoogleLogin()
        }

        facebookSignInView.setOnClickListener {
            initiateFBLogin()
        }

        phoneNumberSignInView.setOnClickListener {
            launchSignInWithPhoneActivity()
        }

        dialog.show()
    }


    private fun initiateFBLogin() {
        launchSignIn(SignInActivity.FB_SIGN_IN,false)
    }

    private fun initiateGoogleLogin() {
        launchSignIn(SignInActivity.GOOGLE_SIGN_IN,false)
    }

    private fun launchSignIn(type: String, createAccountIfDosentExist : Boolean) {
        val intent = Intent(activity, SignInActivity::class.java)
        intent.putExtra("type", type)
        intent.putExtra(CREATE_ACCOUNT_IF_NOT_EXIST, createAccountIfDosentExist)
        activity.startActivityForResult(intent, SignInActivity.RC_SIGN_IN)
        dialog.dismiss()
    }

    private fun launchSignInWithPhoneActivity(){
        activity.startActivity(Intent(activity, UserOnBoardingActivity.newInstance(true)::class.java))
        activity.finish()
    }

}