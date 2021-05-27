package gg.turnip.in_app_notification

import android.view.View
import androidx.fragment.app.Fragment

interface InAppNotificationApi {
    fun getInAppHeaderNotificationFragment():Fragment
    fun getInAppFloatingNotificationFragment():Fragment

    fun setupInAppHeaderNotification(view: View?)
    fun showInAppHeaderNotification()
    fun hideInAppHeaderNotification()
    fun updateInAppHeaderNotification()

    fun showInAppFloatingNotification()
    fun updateInAppFloatingNotification()
    fun hideInAppFloatingNotification()
}