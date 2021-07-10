package com.rooms.ui.inAppNotification

import android.content.Context
import android.view.View
import com.example.rooms_ui.R

class LoginSuccessFloatingNotificationView(val context: Context){
    var mView: View? = null

    fun getView(): View? {
        mView = View.inflate(context, R.layout.login_success_floating_notification_view, null)
        return mView
    }

}