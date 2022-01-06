package gg.turnip.streamer.ui.login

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
import gg.turnip.auth.helper.activity.SignInActivity
import gg.turnip.streamer.R

open class SignUpDialogFragment() : BottomSheetDialogFragment() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.BottomSheetDialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_bottom_sheet_sign_in_streamer,container,false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<RelativeLayout>(R.id.google_sign_in).setOnClickListener { initiateGoogleLogin() }
        view.findViewById<RelativeLayout>(R.id.fb_sign_in).setOnClickListener { initiateFBLogin() }
        val linkTextView = view.findViewById<TextView>(R.id.textView6)

        linkTextView.movementMethod = LinkMovementMethod.getInstance();
        linkTextView.setLinkTextColor(resources.getColor(R.color.colorAccent))
        stripUnderlines(linkTextView)
    }

    private fun initiateFBLogin() {
        launchSignIn(SignInActivity.FB_SIGN_IN)
    }

    private fun initiateGoogleLogin() {
        launchSignIn(SignInActivity.GOOGLE_SIGN_IN)
    }

    private fun launchSignIn(type : String) {
        val intent = Intent(requireContext(), SignInActivity::class.java)
        intent.putExtra("type",type)
        requireActivity().startActivityForResult(intent, SignInActivity.RC_SIGN_IN)
        dismissAllowingStateLoss()
    }

    companion object {
        fun newInstance(): SignUpDialogFragment {
            return SignUpDialogFragment()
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