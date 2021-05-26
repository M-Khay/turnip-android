package gg.turnip.in_app_notification

import androidx.fragment.app.Fragment

interface InAppNotificationApi {
    fun getInAppHeaderNotificationFragment():Fragment
    fun getInAppFloatingNotificationFragment():Fragment
    fun showInAppHeaderNotification(icon :Int, text1: String, text2: String)
    fun hideInAppHeaderNotification()
    fun updateInAppHeaderNotification()
    fun showInAppFloatingNotification()
    fun updateInAppFloatingNotification()
    fun hideInAppFloatingNotification()
}