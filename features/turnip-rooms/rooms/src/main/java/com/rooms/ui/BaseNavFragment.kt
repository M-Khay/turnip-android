package com.rooms.ui

import android.os.Bundle
import android.text.Spanned
import android.util.Log
import android.view.View
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.rooms_ui.R
import com.rooms.ui.coachmark.SimpleTextCoachmark
import com.rooms.util.AudioRoomCommonUtils
import com.skydoves.balloon.balloon


open class BaseNavFragment(contentLayoutId: Int) : Fragment(contentLayoutId) {

    var pageViewTimeStamp : Long? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val callback: OnBackPressedCallback =
            object : OnBackPressedCallback(true /* enabled by default */) {
                override fun handleOnBackPressed() {
                    onBackPressed()
                }
            }
        requireActivity().onBackPressedDispatcher.addCallback(this.viewLifecycleOwner, callback)
    }

    protected fun onBackPressed() {
        try {
            if (!findNavController().popBackStack()) {
                // Call finish() on your Activity
                requireActivity().finish()
            }
        } catch (e : Exception) {
            Log.e("BaseNavFragment", "onBackPressed: ", )
        }
    }

    /**
     * shows simple text-coachmark
     * pass either a spanned string or simple text
     */
    fun showSimpleTextCoachmark(textSpanned: Spanned?, textString : String?, viewToShowBottomOf: View) {
        if (isVisible) {
            val coachmark by balloon<SimpleTextCoachmark>()
            coachmark?.getContentView()?.findViewById<TextView>(R.id.simple_text_tv)?.let {
                it.text = textSpanned ?: textString
            }
            coachmark?.showAlignBottom(viewToShowBottomOf,0,
                AudioRoomCommonUtils.dpToPixel(8, requireContext())
            )
        }
    }

    fun launchManageSubscription() {
        findNavController().navigate(R.id.proSubscriptionDetailsFragment)
    }

}