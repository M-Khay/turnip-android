package com.rooms.ui.signInDialog

import android.content.Intent
import android.os.Bundle
import android.text.method.LinkMovementMethod
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RelativeLayout
import android.widget.TextView
import com.example.rooms_ui.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import gg.turnip.auth.helper.activity.SignInActivity
import kotlinx.android.synthetic.main.dialog_bottom_sheet_sign_in.*
import android.text.TextPaint

import android.text.style.URLSpan

import android.text.Spannable
import android.text.SpannableString







open class SignInDialogFragment : BottomSheetDialogFragment() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, gg.turnip.streamer.R.style.BottomSheetDialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_bottom_sheet_sign_in,container,false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<RelativeLayout>(R.id.google_sign_in).setOnClickListener { initiateGoogleLogin() }
        view.findViewById<RelativeLayout>(R.id.fb_sign_in).setOnClickListener { initiateFBLogin() }
        val isLoggingIn = arguments?.getBoolean(IS_LOGGING_IN,false)
        showSignupView()
        if(isLoggingIn == true){
            showSignInView()
        }
        show_signup.setOnClickListener {
            showSignupView()
        }
        show_login.setOnClickListener {
            showSignInView()
        }

        val linkTextView = view.findViewById<TextView>(R.id.textView6)

        linkTextView.movementMethod = LinkMovementMethod.getInstance();
        linkTextView.setLinkTextColor(resources.getColor(R.color.colorAccent))
        stripUnderlines(linkTextView)
//
//        val s = Html.fromHtml(linkTextView.text.toString()) as Spannable
//        for (u in s.getSpans(0, s.length, URLSpan::class.java)) {
//            s.setSpan(object : UnderlineSpan() {
//                override fun updateDrawState(tp: TextPaint) {
//                    tp.isUnderlineText = false
//                }
//            }, s.getSpanStart(u), s.getSpanEnd(u), 0)
//        }
//        linkTextView.text = s
    }

    private fun showSignInView() {
        fb_sign_in_tv.text = resources.getString(R.string.login_with_facebook)
        google_sign_in_tv.text = resources.getString(R.string.login_with_gmail)
        textView4.text =  resources.getString(R.string.login_to_claim_club)
        textView5.text =  resources.getString(R.string.login_to_claim_club_sub_heading)
        show_signup.visibility = View.VISIBLE
        show_login.visibility = View.GONE
    }

    private fun showSignupView() {
        fb_sign_in_tv.text = resources.getString(R.string.signup_with_facebook)
        google_sign_in_tv.text = resources.getString(R.string.signup_with_gmail)
        textView4.text =  resources.getString(R.string.signup_to_claim_club)
        textView5.text =  resources.getString(R.string.signup_to_claim_club_sub_heading)
        show_signup.visibility = View.GONE
        show_login.visibility = View.VISIBLE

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
        val IS_LOGGING_IN = "is_logging_in"
        fun newInstance(isLoggingIn: Boolean): SignInDialogFragment {
            return SignInDialogFragment().apply {
                arguments = Bundle().apply {
                    putBoolean(IS_LOGGING_IN,isLoggingIn)
                }
            }
        }
    }

    private fun stripUnderlines(textView: TextView) {
        val s: Spannable = SpannableString(textView.text)
        var spans = s.getSpans(0, s.length, URLSpan::class.java)
        for (span in spans) {
            val start = s.getSpanStart(span)
            val end = s.getSpanEnd(span)
            s.removeSpan(span)
            val  newSpan = URLSpanNoUnderline(span.url)
            s.setSpan(newSpan, start, end, 0)
        }
        textView.text = s
    }

    private class URLSpanNoUnderline(url: String?) : URLSpan(url) {
        override fun updateDrawState(ds: TextPaint) {
            super.updateDrawState(ds)
            ds.isUnderlineText = false
        }
    }

}