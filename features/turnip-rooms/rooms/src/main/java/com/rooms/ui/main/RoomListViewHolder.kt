package com.rooms.ui.main

import android.view.View
import androidx.recyclerview.widget.RecyclerView

abstract class BaseViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    abstract fun bind(data: Any?)
}

data class RoomSelected(val _id: String, val channel_name : String, val token : String, val uid : String)

class MyRoomsViewHolder(
    itemView: View,
    val itemSelectedListener: (roomSelected: RoomSelected) -> Unit
) : BaseViewHolder(itemView) {
    override fun bind(data: Any?) {
//        val data = data as MyRooms
//        (itemView.widget_image as ImageView).background =
//            itemView.resources.getDrawable(widget.image)
        itemView.setOnClickListener {
            data?.let {
                val roomData = data as MyRooms
                itemSelectedListener(RoomSelected(roomData._id,roomData.agoraChannel,roomData.token, roomData.userId))
            }
        }
    }
}

class OtherRoomsViewHolder(
    itemView: View,
    val itemSelectedListener: (roomSelected: RoomSelected) -> Unit
) : BaseViewHolder(itemView) {
    override fun bind(data: Any?) {
        itemView.setOnClickListener {
            data?.let {
                val roomData = data as MyRooms
                itemSelectedListener(
                    RoomSelected(
                        roomData._id,
                        roomData.agoraChannel,
                        roomData.token,
                        roomData.userId
                    )
                )
            }
        }
    }
}

class RoomsHeadViewHolder(
    itemView: View
) : BaseViewHolder(itemView) {
    override fun bind(data: Any?) {
        itemView.setOnClickListener {
//            itemSelectedListener(RoomSelected(data._id))
        }
    }
}