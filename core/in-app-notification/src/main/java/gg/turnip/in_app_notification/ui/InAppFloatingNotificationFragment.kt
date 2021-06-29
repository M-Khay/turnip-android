package gg.turnip.in_app_notification.ui

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import gg.turnip.in_app_notification.R
import kotlinx.android.synthetic.main.fragment_in_app_floating_notification.*

class InAppFloatingNotificationFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_in_app_floating_notification, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        hideFloatNotificationView()
    }

    companion object {

        @JvmStatic
        fun newInstance() =
            InAppFloatingNotificationFragment()
    }

    fun hideFloatNotificationView() {
        floating_notification_container?.visibility = View.GONE

    }

    fun showFloatingNotificationView() {
        floating_notification_container?.visibility = View.VISIBLE
    }

    fun showFloatingNotificationView(timeInMilli: Long) {
        floating_notification_container?.visibility = View.VISIBLE
        Handler(Looper.getMainLooper()).postDelayed({
            floating_notification_container?.visibility = View.GONE
        }, 5000)
    }


    fun setupFloatingNotificationView(view: View?) {
        floating_notification_container?.addView(view)
    }
}