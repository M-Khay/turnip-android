package com.rooms.ui.profile.search.adapter

import android.view.View
import androidx.databinding.ViewDataBinding
import com.bumptech.glide.Glide
import com.rooms.network.data.profile.Profile
import kotlinx.android.synthetic.main.search_profile_list_item_view.view.*

class SearchProfileViewHolder(val itemView: View) : SearchProfileBaseViewHolder(itemView) {

    override fun bind(data: Profile) {
        itemView.profileName.text = data.name
        itemView.profileHandle.text = data.username
        Glide.with(itemView.context).load(data.thumbnailUrl)
            .circleCrop()
            .into(itemView.profileIcon)
    }
}