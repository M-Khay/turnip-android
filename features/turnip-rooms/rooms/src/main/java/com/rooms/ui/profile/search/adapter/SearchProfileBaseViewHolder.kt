package com.rooms.ui.profile.search.adapter

import android.view.View
import androidx.databinding.ViewDataBinding
import androidx.recyclerview.widget.RecyclerView
import com.rooms.network.data.profile.Profile

abstract class SearchProfileBaseViewHolder(itemView: View) :
    RecyclerView.ViewHolder(itemView) {

    abstract fun bind(data: Profile)
}