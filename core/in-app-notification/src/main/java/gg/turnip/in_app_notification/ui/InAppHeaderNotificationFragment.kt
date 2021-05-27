package gg.turnip.in_app_notification.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import gg.turnip.in_app_notification.R
import kotlinx.android.synthetic.main.fragment_in_app_header_notification.*

class InAppHeaderNotificationFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_in_app_header_notification, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        hideHeader()
    }

    companion object {
        @JvmStatic
        fun newInstance() =
            InAppHeaderNotificationFragment()
    }

    fun hideHeader() {
        header_notification_container.visibility = View.GONE
    }

    fun showHeader() {
        header_notification_container.visibility = View.VISIBLE
    }

    fun setupHeaderView(view: View?) {
        header_notification_container.addView(view)
    }

    fun showHeader(icon: Int, text1: String, text2: String) {
        header_notification_container.visibility = View.VISIBLE
//        notification_icon_iv.setImageResource(icon)
//        notification_text_1.text = text1
//        notification_text_2.text = text2


    }
}