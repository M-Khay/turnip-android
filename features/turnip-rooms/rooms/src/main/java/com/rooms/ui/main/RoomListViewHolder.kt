package com.rooms.ui.main

import android.view.View
import androidx.recyclerview.widget.RecyclerView

abstract class BaseViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    abstract fun bind(data: Any?)
}

data class RoomSelected(val _id: String)

class MyRoomsViewHolder(
    itemView: View,
    val itemSelectedListener: (roomSelected: RoomSelected) -> Unit
) : BaseViewHolder(itemView) {
    override fun bind(data: Any?) {
//        val data = data as MyRooms
//        (itemView.widget_image as ImageView).background =
//            itemView.resources.getDrawable(widget.image)
        itemView.setOnClickListener {
//            itemSelectedListener(RoomSelected(data._id))
        }
    }
}

class OtherRoomsViewHolder(
    itemView: View,
    val itemSelectedListener: (roomSelected: RoomSelected) -> Unit
) : BaseViewHolder(itemView) {
    override fun bind(data: Any?) {
//        val data = data as OtherRooms
        itemView.setOnClickListener {
//            itemSelectedListener(RoomSelected(data._id))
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