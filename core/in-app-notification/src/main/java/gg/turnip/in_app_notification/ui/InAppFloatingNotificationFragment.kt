package gg.turnip.in_app_notification.ui

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.fragment.app.Fragment
import gg.turnip.in_app_notification.R

class InAppFloatingNotificationFragment : Fragment() {

    lateinit var floatingNotificationContainer : FrameLayout

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_in_app_floating_notification, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        floatingNotificationContainer = view.findViewById(R.id.floating_notification_container)
        hideFloatNotificationView()
    }

    companion object {

        @JvmStatic
        fun newInstance() =
            InAppFloatingNotificationFragment()
    }

    fun hideFloatNotificationView() {
        floatingNotificationContainer?.visibility = View.GONE

    }

    fun showFloatingNotificationView() {
        floatingNotificationContainer?.visibility = View.VISIBLE
    }

    fun showFloatingNotificationView(timeInMilli: Long) {
        floatingNotificationContainer?.visibility = View.VISIBLE
        Handler(Looper.getMainLooper()).postDelayed({
            floatingNotificationContainer?.visibility = View.GONE
        }, 5000)
    }


    fun setupFloatingNotificationView(view: View?) {
        floatingNotificationContainer.addView(view)
    }
}