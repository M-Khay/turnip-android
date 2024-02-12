package com.rooms.ui.profile.search.adapter

import com.bumptech.glide.Glide
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.SavedSearchProfileListItemViewBinding
import com.rooms.network.data.profile.Profile
import com.rooms.ui.zap.adapter.OnItemClickListener

class SavedSearchProfileViewHolder(val dataBinding: SavedSearchProfileListItemViewBinding) : SearchProfileBaseViewHolder(dataBinding.root) {
    override fun bind(
        data: Any, onProfileItemClickListener: OnItemClickListener<Profile>?,
        onRemoveProfileClickListener: OnItemClickListener<Profile>?
    ) {
        if (data is Profile) {
            dataBinding.profileName.text = data.name
            dataBinding.profileHandle.text = data.username
            Glide.with(dataBinding.root.context).load(data.thumbnailUrl)
                .circleCrop()
                .placeholder(R.drawable.background_rounded_circle_filled_grey)
                .into(dataBinding.profileIcon)
            itemView.setOnClickListener {
                onProfileItemClickListener?.onItemClick(it, bindingAdapterPosition, data)
            }
            dataBinding.removeProfile.setOnClickListener {
                onRemoveProfileClickListener?.onItemClick(
                    it,
                    bindingAdapterPosition,
                    data
                )
            }
        }
        }

}