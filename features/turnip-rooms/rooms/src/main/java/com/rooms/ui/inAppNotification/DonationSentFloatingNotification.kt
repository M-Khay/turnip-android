package com.rooms.ui.inAppNotification

import android.content.Context
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import com.example.rooms_ui.R
import com.rooms.network.data.roomList.Room
import com.rooms.service.event.RoomEvent

class DonationSentFloatingNotification(
    val context: Context,
   val isSuccessful: Boolean
) {
    var mView: View? = null

    fun getView(): View? {
        mView = View.inflate(context, R.layout.donation_sent_floating_notification_view, null)
        inflateViewWithInfo(isSuccessful)
        return mView
    }

    private fun inflateViewWithInfo(isSuccessful: Boolean) {
        if(isSuccessful){
            mView?.findViewById<ConstraintLayout>(R.id.root_view)?.setBackgroundColor(context.resources.getColor(R.color.green_internal_notification_background))
            mView?.findViewById<TextView>(R.id.donation_notification_text)?.text= "Congrats! Payment successful"
        }else{
            mView?.findViewById<ConstraintLayout>(R.id.root_view)?.setBackgroundColor(context.resources.getColor(R.color.red_internal_notification_background))
            mView?.findViewById<TextView>(R.id.donation_notification_text)?.text= "Sorry! Payment failed. Try again."
        }

    }

}