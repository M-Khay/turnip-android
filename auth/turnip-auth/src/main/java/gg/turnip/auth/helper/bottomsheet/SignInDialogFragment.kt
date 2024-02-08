package gg.turnip.auth.helper.bottomsheet

import android.content.Intent
import android.os.Bundle
import android.text.Spannable
import android.text.SpannableString
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.URLSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RelativeLayout
import android.widget.TextView
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding
import gg.turnip.auth.R
import gg.turnip.auth.databinding.DialogBottomSheetSignInBinding
import gg.turnip.auth.helper.activity.SignInActivity

open class SignInDialogFragment : BottomSheetDialogFragment() {

    private val mBinding by viewBinding(DialogBottomSheetSignInBinding::bind)

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return mBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<RelativeLayout>(R.id.google_sign_in)
            .setOnClickListener { initiateGoogleLogin() }
        view.findViewById<RelativeLayout>(R.id.fb_sign_in).setOnClickListener { initiateFBLogin() }
        val isLoggingIn = arguments?.getBoolean(IS_LOGGING_IN, false)
        showSignupView()
        if (isLoggingIn == true) {
            showSignInView()
        }
        mBinding.showSignup.setOnClickListener {
            showSignupView()
        }
        mBinding.showLogin.setOnClickListener {
            showSignInView()
        }

        val linkTextView = view.findViewById<TextView>(R.id.textView5)

        linkTextView.movementMethod = LinkMovementMethod.getInstance();
        linkTextView.setLinkTextColor(resources.getColor(R.color.turnipWhite))
        stripUnderlines(linkTextView)

    }

    private fun showSignInView() {
        with(mBinding) {
            fbSignInTv.text = resources.getString(R.string.login_with_facebook)
            googleSignInTv.text = resources.getString(R.string.login_with_gmail)
            textView4.text = resources.getString(R.string.login_to_continue)
            showSignup.visibility = View.VISIBLE
            showLogin.visibility = View.GONE
        }
    }

    private fun showSignupView() {
        with(mBinding) {
            fbSignInTv.text = resources.getString(R.string.signup_with_facebook)
            googleSignInTv.text = resources.getString(R.string.signup_with_gmail)
            textView4.text = resources.getString(R.string.signup_to_continue)
            showSignup.visibility = View.GONE
            showLogin.visibility = View.VISIBLE
        }

    }

    private fun initiateFBLogin() {
        launchSignIn(SignInActivity.FB_SIGN_IN)
    }

    private fun initiateGoogleLogin() {
        launchSignIn(SignInActivity.GOOGLE_SIGN_IN)
    }

    private fun launchSignIn(type: String) {
        val intent = Intent(requireContext(), SignInActivity::class.java)
        intent.putExtra("type", type)
        requireActivity().startActivityForResult(intent, SignInActivity.RC_SIGN_IN)
        dismissAllowingStateLoss()
    }

    companion object {
        val IS_LOGGING_IN = "is_logging_in"
        fun newInstance(isLoggingIn: Boolean): SignInDialogFragment {
            return SignInDialogFragment().apply {
                arguments = Bundle().apply {
                    putBoolean(IS_LOGGING_IN, isLoggingIn)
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
            val newSpan = URLSpanNoUnderline(span.url)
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