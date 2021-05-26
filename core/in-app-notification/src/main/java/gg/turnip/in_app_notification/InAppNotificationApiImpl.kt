package gg.turnip.in_app_notification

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

    override fun showInAppHeaderNotification(icon:Int,text1: String, text2:String) {
       inAppHeaderNotificationFragment.showHeader(icon,text1,text2)
    }

    override fun hideInAppHeaderNotification() {
        inAppHeaderNotificationFragment.hideHeader()
    }

    override fun updateInAppHeaderNotification() {

    }

    override fun showInAppFloatingNotification() {
       inAppFloatingNotificationFragment.showHeader()
    }

    override fun hideInAppFloatingNotification() {
        inAppFloatingNotificationFragment.hideHeader()
    }

    override fun updateInAppFloatingNotification() {
    }
}