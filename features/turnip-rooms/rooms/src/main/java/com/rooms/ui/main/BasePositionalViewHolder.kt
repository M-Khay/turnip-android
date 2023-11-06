package com.rooms.ui.main

import android.view.View
import androidx.recyclerview.widget.RecyclerView

abstract class BasePositionalViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    abstract fun bind(data: Any?, position : Int)
}