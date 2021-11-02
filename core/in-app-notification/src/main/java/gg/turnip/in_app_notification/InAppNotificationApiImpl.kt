package gg.turnip.in_app_notification

import android.view.View
import androidx.fragment.app.Fragment
import gg.turnip.in_app_notification.ui.InAppFloatingNotificationFragment
import gg.turnip.in_app_notification.ui.InAppHeaderNotificationFragment

class InAppNotificationApiImpl:InAppNotificationApi {

    private val inAppFloatingNotificationFragment = lazy {  InAppFloatingNotificationFragment() }
    private val inAppHeaderNotificationFragment = lazy {  InAppHeaderNotificationFragment() }

    override fun getInAppHeaderNotificationFragment(): Fragment {
        return inAppHeaderNotificationFragment.value
    }

    override fun getInAppFloatingNotificationFragment():Fragment {
        return inAppFloatingNotificationFragment.value
    }

    override fun setupInAppHeaderNotification(view: View?) {
       inAppHeaderNotificationFragment.value.setupHeaderView(view)
    }

    override fun showInAppHeaderNotification() {
       inAppHeaderNotificationFragment.value.showHeader()
    }

    override fun hideInAppHeaderNotification() {
        inAppHeaderNotificationFragment.value.hideHeader()
    }


    override fun updateInAppHeaderNotification() {

    }

    override fun setupInAppFloatingNotification(view: View?) {
        inAppFloatingNotificationFragment.value.setupFloatingNotificationView(view)
    }

    override fun showInAppFloatingNotification() {
       inAppFloatingNotificationFragment.value.showFloatingNotificationView()
    }

    override fun showInAppFloatingNotification(timeInMilli: Long) {
        inAppFloatingNotificationFragment.value.showFloatingNotificationView(timeInMilli = timeInMilli)
    }

    override fun hideInAppFloatingNotification() {
        inAppFloatingNotificationFragment.value.hideFloatNotificationView()
    }

    override fun updateInAppFloatingNotification() {
    }
}