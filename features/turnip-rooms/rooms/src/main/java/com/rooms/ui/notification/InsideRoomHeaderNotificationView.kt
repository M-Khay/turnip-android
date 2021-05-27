package com.rooms.ui.notification

import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.navigation.NavController
import com.example.rooms_ui.R
import com.rooms.network.data.roomList.Room
import com.rooms.service.RoomService
import com.rooms.service.event.RoomEvent

class InsideRoomHeaderNotificationView(
    val context: Context,
    mRoom: Room?,
    val navController: NavController
) {
    var mView: View? = null
    var room:Room? = mRoom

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
        mView?.setOnClickListener {
            it.visibility = View.GONE
            room?.let {
//                when (navController.currentDestination?.id) {

                val intent =
                    Intent(context, Class.forName("gg.turnip.android.ui.home.HomeActivity"))
                intent.putExtra(RoomService.ROOM_ID, room?._id)
                intent.putExtra(RoomService.THUMBNAIL, room?.thumbnailUrl)
                intent.putExtra(RoomService.CHANNEL_NAME, room?.name)
                intent.putExtra(RoomService.CHANNEL_KEY, room?.agoraChannel)
//                        return PendingIntent.getActivity(baseContext, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT)
                context.startActivity(intent)
//                    R.id.roomsListFragment -> {
//                        val action =
//                            RoomsListFragmentDirections.actionRoomsListFragmentToRoomDetailsContainerFragment(
//                                room._id,
//                                room.name,
//                                room.token,
//                                room.agoraChannel,
//                                room.thumbnailUrl,
//                                false
//                            )
//                        navController.navigate(action)
//                    }
//                    R.id.clubDetailsFragment -> {
//                        val action =
//                            ClubDetailsFragmentDirections.actionClubDetailsFragmentToRoomDetailsContainerFragment(
//                                room._id,
//                                room.name,
//                                room.token,
//                                room.agoraChannel,
//                                room.thumbnailUrl,
//                                false
//                            )
//                        navController.navigate(action)
//                    }
//                    R.id.streamGameStartFragment -> {
//
//
//                    }
//
//                }

            }
        }
    }

}