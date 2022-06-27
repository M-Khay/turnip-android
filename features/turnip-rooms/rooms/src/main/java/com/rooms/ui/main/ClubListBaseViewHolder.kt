package com.rooms.ui.main

import android.view.View
import androidx.recyclerview.widget.RecyclerView

    abstract class ClubListBaseViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        abstract fun bind(data: Any?,position: Int)
    }

