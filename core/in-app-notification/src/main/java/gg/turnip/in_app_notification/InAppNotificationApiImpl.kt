package gg.turnip.in_app_notification

import android.view.View
import androidx.fragment.app.Fragment
import gg.turnip.in_app_notification.ui.InAppFloatingNotificationFragment
import gg.turnip.in_app_notification.ui.InAppHeaderNotificationFragment

class InAppNotificationApiImpl:InAppNotificationApi {

    val inAppFloatingNotificationFragment = InAppFloatingNotificationFragment()
    val inAppHeaderNotificationFragment = InAppHeaderNotificationFragment()

    override fun getInAppHeaderNotificationFragment(): Fragment {
        return inAppHeaderNotificationFragment
    }

    override fun getInAppFloatingNotificationFragment():Fragment {
        return inAppFloatingNotificationFragment
    }

    override fun setupInAppHeaderNotification(view: View?) {
       inAppHeaderNotificationFragment.setupHeaderView(view)
    }

    override fun showInAppHeaderNotification() {
       inAppHeaderNotificationFragment.showHeader()
    }

    override fun hideInAppHeaderNotification() {
        inAppHeaderNotificationFragment.hideHeader()
    }


    override fun updateInAppHeaderNotification() {

    }

    override fun setupInAppFloatingNotification(view: View?) {
        inAppFloatingNotificationFragment.setupFloatingNotificationView(view)
    }

    override fun showInAppFloatingNotification() {
       inAppFloatingNotificationFragment.showFloatingNotificationView()
    }

    override fun showInAppFloatingNotification(timeInMilli: Long) {
        inAppFloatingNotificationFragment.showFloatingNotificationView(timeInMilli = timeInMilli)
    }

    override fun hideInAppFloatingNotification() {
        inAppFloatingNotificationFragment.hideFloatNotificationView()
    }

    override fun updateInAppFloatingNotification() {
    }
}