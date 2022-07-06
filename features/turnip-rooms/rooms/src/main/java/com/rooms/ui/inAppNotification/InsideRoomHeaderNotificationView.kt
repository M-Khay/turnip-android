package com.rooms.ui.inAppNotification

import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.navigation.NavController
import com.example.rooms_ui.R
import com.rooms.network.data.roomList.Room
import com.rooms.network.data.roomhome.RoomShortInfo
import com.rooms.network.data.roomhome.RoomsActivity
import com.rooms.service.RoomService
import com.rooms.service.event.RoomEvent

class InsideRoomHeaderNotificationView(
    val context: Context,
    mRoom: RoomShortInfo?,
    val clubId : String,
    val navController: NavController
) {
    var mView: View? = null
    var room: RoomShortInfo? = mRoom

    fun getView(roomEvent: RoomEvent): View? {
        mView = View.inflate(context, R.layout.inside_room_header_notification_view, null)
        inflateViewWithInfo(roomEvent)
        wireListeners()
        return mView
    }


    private fun inflateViewWithInfo(roomEvent: RoomEvent) {
        mView?.findViewById<ImageView>(R.id.notification_icon_iv)
            ?.setImageResource(if (roomEvent.micOn) R.drawable.ic_notification_unmute_mic else R.drawable.ic_notification_mute_mic)
        mView?.findViewById<TextView>(R.id.notification_text_1)?.text = roomEvent.channelName
        mView?.findViewById<TextView>(R.id.notification_text_2)?.text = "You are Inside"

    }

    private fun wireListeners() {
        mView?.setOnClickListener { view ->
            room?.let {
//                view.visibility = View.GONE
                val intent =
                    Intent(context, Class.forName("gg.turnip.android.ui.home.HomeActivity"))
                intent.putExtra(RoomService.ROOM_ID, room?._id)
                intent.putExtra(RoomService.CLUB_ID, clubId)
                intent.putExtra(RoomService.THUMBNAIL, room?.thumbnailUrl)
                intent.putExtra(RoomService.CHANNEL_NAME, room?.name)
                intent.putExtra(RoomService.CHANNEL_KEY, room?.agoraChannel)
                context.startActivity(intent)
            }
        }
    }

}