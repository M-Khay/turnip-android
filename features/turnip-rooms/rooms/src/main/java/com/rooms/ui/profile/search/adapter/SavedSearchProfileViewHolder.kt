package com.rooms.ui.profile.search.adapter

import android.view.View
import com.bumptech.glide.Glide
import com.example.rooms_ui.R
import com.rooms.network.data.profile.Profile
import com.rooms.ui.zap.adapter.OnItemClickListener
import kotlinx.android.synthetic.main.saved_search_profile_list_item_view.view.*

class SavedSearchProfileViewHolder(val itemView: View) : SearchProfileBaseViewHolder(itemView) {
    override fun bind(
        data: Any, onProfileItemClickListener: OnItemClickListener<Profile>?,
        onRemoveProfileClickListener: OnItemClickListener<Profile>?
    ) {
        if (data is Profile) {
            itemView.profileName.text = data.name
            itemView.profileHandle.text = data.username
            Glide.with(itemView.context).load(data.thumbnailUrl)
                .circleCrop()
                .placeholder(R.drawable.background_rounded_circle_filled_grey)
                .into(itemView.profileIcon)
            itemView.setOnClickListener {
                onProfileItemClickListener?.onItemClick(it, bindingAdapterPosition, data)
            }
            itemView.removeProfile.setOnClickListener {
                onRemoveProfileClickListener?.onItemClick(
                    it,
                    bindingAdapterPosition,
                    data
                )
            }
        }
        }

}