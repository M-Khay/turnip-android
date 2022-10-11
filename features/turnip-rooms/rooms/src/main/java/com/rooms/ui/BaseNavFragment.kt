package com.rooms.ui

import android.os.Bundle
import android.text.Spanned
import android.view.View
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.rooms_ui.R
import com.rooms.network.data.zap.ZapDetails
import com.rooms.ui.coachmark.SimpleTextCoachmark
import com.rooms.util.AudioRoomCommonUtils
import com.rooms.util.Coachmark
import com.skydoves.balloon.balloon
import gg.turnip.analytics.AnalyticsApiImpl
import org.json.JSONObject


open class BaseNavFragment : Fragment() {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // TODO
        // @yashodhan, why are we calling super.onCreate() here inside onViewCreated().
        //super.onCreate(savedInstanceState)
        val callback: OnBackPressedCallback =
            object : OnBackPressedCallback(true /* enabled by default */) {
                override fun handleOnBackPressed() {
                    onBackPressed()
                }
            }
        requireActivity().onBackPressedDispatcher.addCallback(this.viewLifecycleOwner, callback)
    }

    protected fun onBackPressed() {
        if (!findNavController().popBackStack()) {
            // Call finish() on your Activity
            requireActivity().finish()
        }
    }

    /**
     * shows simple text-coachmark
     * pass either a spanned string or simple text
     */
    fun showSimpleTextCoachmark(textSpanned: Spanned?, textString : String?, viewToShowBottomOf: View) {
        if (isVisible) {
            val coachmark by balloon(SimpleTextCoachmark::class)
            coachmark?.getContentView()?.findViewById<TextView>(R.id.simple_text_tv)?.let {
                it.text = textSpanned ?: textString
            }
            coachmark?.showAlignBottom(viewToShowBottomOf,0,
                AudioRoomCommonUtils.dpToPixel(8, requireContext())
            )
        }
    }

    fun trackZapEvent(event: String,feedType: String, index : Int, data: ZapDetails) {
        val properties = JSONObject()
        properties.put("zap_id",data._id)
        properties.put("feed_type",feedType)
        properties.put("feed_rank",index)
        properties.put("current_zapback_count",data.zapBackCount ?: "0")
        properties.put("chain_length",if ((data.zapBackCount ?: 0) > 0) "1" else "0")
        properties.put("chain_position",if ((data.zapBackCount ?: 0) > 0) "0" else "1")
        properties.put("",data.reactions?.count?: 0)
        AnalyticsApiImpl.trackOnMixpanel(event,properties)
    }
}