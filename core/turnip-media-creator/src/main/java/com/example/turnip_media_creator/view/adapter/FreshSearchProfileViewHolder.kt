package com.example.turnip_media_creator.view.adapter

import android.view.View
import com.bumptech.glide.Glide
import com.example.turnip_media_creator.network.data.Profile
import com.example.turnip_media_creator.view.OnItemClickListener
import kotlinx.android.synthetic.main.search_profile_for_tag_list_item.view.*

class FreshSearchProfileViewHolder(
    val itemView: View
) : SearchProfileBaseViewHolder(itemView) {
    override fun bind(
        data: Profile, onProfileItemClickListener: OnItemClickListener<Profile>?,
        onRemoveProfileClickListener: OnItemClickListener<Profile>?
    ) {
        itemView.profileName.text = data.name
        itemView.profileHandle.text = "@${data.username}"
        Glide.with(itemView.context).load(data.thumbnailUrl)
            .circleCrop()
            .into(itemView.profileIcon)
        itemView.setOnClickListener {
            onProfileItemClickListener?.onItemClick(it, bindingAdapterPosition, data)
        }

    }
}