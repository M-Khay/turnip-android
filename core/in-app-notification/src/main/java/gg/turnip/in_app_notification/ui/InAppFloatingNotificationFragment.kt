package gg.turnip.in_app_notification.ui

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import gg.turnip.in_app_notification.R
import kotlinx.android.synthetic.main.fragment_in_app_floating_notification.notification_item_view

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
        hideHeader()
    }

    companion object {

        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            InAppFloatingNotificationFragment().apply {
                arguments = Bundle().apply {
                }
            }
    }

    fun hideHeader(){
        notification_item_view.visibility = View.GONE

    }

    fun showHeader(){
        notification_item_view.visibility = View.VISIBLE
    }
}