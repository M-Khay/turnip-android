package com.rooms.ui.profile.search.adapter

import android.view.View
import androidx.recyclerview.widget.RecyclerView
import com.rooms.network.data.profile.Profile
import com.rooms.ui.zap.adapter.OnItemClickListener

abstract class SearchProfileBaseViewHolder(itemView: View) :
    RecyclerView.ViewHolder(itemView) {

    abstract fun bind(
        data: Profile,
        onProfileItemClickListener: OnItemClickListener<Profile>?,
        onRemoveProfileClickListener: OnItemClickListener<Profile>?
    )
}