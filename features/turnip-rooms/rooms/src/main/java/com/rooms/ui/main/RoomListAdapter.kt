package com.rooms.ui.main

import android.content.Context
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.HeaderViewListAdapter
import androidx.annotation.Keep
import androidx.recyclerview.widget.RecyclerView
import com.example.rooms_ui.R
import gg.turnip.streamer.ui.streamSetup.streamView.OverlayBannerType
import gg.turnip.streamer.ui.streamSetup.streamView.bottomSheet.container.infobar.*

class RoomListAdapter (
    val context: Context,
    private val roomList: List<RoomsListWithType>,
    private val roomSelectionListener: RoomSelectionListener
) :
    RecyclerView.Adapter<BaseViewHolder>() {
    interface RoomSelectionListener {
        fun onRoomSelected(roomSelected: RoomSelected?)
    }

    override fun getItemCount(): Int {
        return roomList.size
    }


    override fun getItemViewType(position: Int): Int {
        return  roomList[position].roomType.value

    }

    override fun onBindViewHolder(holder: BaseViewHolder, position: Int) {
        holder.bind(roomList[position].data)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder {

        var holder: BaseViewHolder? = null
        when (viewType) {
            RoomType.MY_ROOMS.value -> holder = MyRoomsViewHolder(
                LayoutInflater.from(context).inflate(R.layout.fragment_room_list_my_room_item, parent, false)) {
                roomSelectionListener.onRoomSelected(it)
            }
            RoomType.OTHER_ROOMS.value-> holder = OtherRoomsViewHolder(
                LayoutInflater.from(context).inflate(
                    R.layout.fragment_room_list_other_room_item,
                    parent,
                    false
                )
            ) {
                roomSelectionListener.onRoomSelected(it)
            }
           RoomType.HEADER.value-> holder = RoomsHeadViewHolder(
                LayoutInflater.from(context).inflate(
                    R.layout.fragment_room_list_header_item,
                    parent,
                    false
                )
            )
            RoomType.FOOTER.value-> holder = RoomsFooterViewHolder(
                LayoutInflater.from(context).inflate(
                    R.layout.fragment_room_list_footer_item,
                    parent,
                    false
                )
            )
        }
        return holder!!
    }


}

@Keep
data class RoomsListWithType(val roomType: RoomType, val data: Any?)

@Keep
enum class RoomType(val value : Int) {
    MY_ROOMS(0),
    OTHER_ROOMS(1),
    HEADER(2),
    FOOTER(3)
}
