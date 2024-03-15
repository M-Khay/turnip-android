package gg.turnip.in_app_notification.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.fragment.app.Fragment
import gg.turnip.in_app_notification.R

class InAppHeaderNotificationFragment : Fragment() {

    var headerNotificationContainer : FrameLayout? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_in_app_header_notification, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        headerNotificationContainer = view.findViewById(R.id.header_notification_container)
        hideHeader()
    }

    companion object {
        @JvmStatic
        fun newInstance() =
            InAppHeaderNotificationFragment()
    }

    fun hideHeader() {
        headerNotificationContainer?.visibility = View.GONE
    }

    fun showHeader() {
        headerNotificationContainer?.visibility = View.VISIBLE
    }

    fun setupHeaderView(view: View?) {
        headerNotificationContainer?.let {
            it.removeAllViews()
            it.addView(view)
        }
    }

}