package gg.turnip.chat.util

import android.content.Context
import android.util.DisplayMetrics
import android.widget.TextView
import androidx.core.content.ContentProviderCompat.requireContext
import gg.turnip.chat.ui.R
import gg.turnip.chat.ui.data.RoomChatMessage

object MessageCommonUtil {

    fun getUserDisplayName(context: Context, role : String, firstName : String, textView: TextView)  {
//        val text =  when (role) {
//            "owner" -> context.resources.getString(
//                R.string.room_details_host_name,
//                firstName
//            )
//            "admin" -> context.resources.getString(
//                R.string.room_details_admin_name,
//                firstName
//            )
//            else -> firstName
//        }
        textView.text = firstName
        //textView.setCompoundDrawablesWithIntrinsicBounds(0,0, if(role == "admin") R.drawable.ic_room_admin else 0,0)

    }


    fun dpFormat(context : Context, dp: Int): Int {
        val displayMetrics = context.resources.displayMetrics
        return Math.round(dp * (displayMetrics.xdpi / DisplayMetrics.DENSITY_DEFAULT))
    }

    @JvmStatic
    fun isPreviousMessageMine(prevMessage : RoomChatMessage? ,  message: RoomChatMessage):Boolean{
        return prevMessage?.senderId == message.senderId
    }

}