package gg.turnip.chat.util

import android.content.Context
import android.widget.TextView
import gg.turnip.chat.ui.R

object MessageCommonUtil {

    fun getRoomDisplayName(context: Context, role : String, firstName : String, textView: TextView)  {
        val text =  when (role) {
            "owner" -> context.resources.getString(
                R.string.room_details_host_name,
                firstName
            )
            "admin" -> context.resources.getString(
                R.string.room_details_admin_name,
                firstName
            )
            else -> firstName
        }
        textView.text = text
        textView.setCompoundDrawablesWithIntrinsicBounds(0,0, if(role == "admin") R.drawable.ic_room_admin else 0,0)

    }
}