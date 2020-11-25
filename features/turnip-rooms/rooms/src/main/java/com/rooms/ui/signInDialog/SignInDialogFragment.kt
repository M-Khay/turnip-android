package com.rooms.ui.signInDialog

import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.ImageView
import android.widget.RelativeLayout
import android.widget.TextView
import com.example.rooms_ui.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import gg.turnip.auth.helper.activity.SignInActivity

open class SignInDialogFragment : BottomSheetDialogFragment() {

    fun newInstance(): SignInDialogFragment {
        return SignInDialogFragment()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        dialog?.window?.setBackgroundDrawable( ColorDrawable(Color.TRANSPARENT))
        return inflater.inflate(R.layout.fragment_bottom_sheet_dialog,container,false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<RelativeLayout>(R.id.google_sign_in).setOnClickListener { initiateGoogleLogin() }
        view.findViewById<RelativeLayout>(R.id.fb_sign_in).setOnClickListener { initiateFBLogin() }
        view.findViewById<ImageView>(R.id.close_button).setOnClickListener { dismissAllowingStateLoss() }

    }

    private fun initiateFBLogin() {
        launchSignIn(SignInActivity.FB_SIGN_IN)
    }

    private fun initiateGoogleLogin() {
        launchSignIn(SignInActivity.GOOGLE_SIGN_IN)
    }

    private fun launchSignIn(type : String) {
        val intent = Intent(requireContext(),SignInActivity::class.java)
        intent.putExtra("type",type)
        requireActivity().startActivityForResult(intent,SignInActivity.RC_SIGN_IN)
        dismissAllowingStateLoss()
    }

    companion object {
        fun newInstance(): SignInDialogFragment {
            return SignInDialogFragment()
        }
    }
}