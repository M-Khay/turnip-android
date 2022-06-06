package com.rooms.ui.inAppNotification

import android.content.Context
import android.view.View
import android.widget.TextView
import com.example.rooms_ui.R

class SuccessFloatingNotificationView(val context: Context, val text : String){
    var mView: View? = null

    fun getView(): View? {
        mView = View.inflate(context, R.layout.login_success_floating_notification_view, null)
        mView?.findViewById<TextView>(R.id.donation_notification_text)?.text = text
        return mView
    }

}