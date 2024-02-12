package com.rooms.ui.profile.search.adapter

import android.view.View
import android.widget.ImageView
import android.widget.TextView
import com.bumptech.glide.Glide
import com.example.rooms_ui.R
import com.rooms.network.data.profile.Profile
import com.rooms.ui.zap.adapter.OnItemClickListener

class FreshSearchProfileViewHolder(
    val itemView: View
) : SearchProfileBaseViewHolder(itemView) {
    override fun bind(
        data: Any, onProfileItemClickListener: OnItemClickListener<Profile>?,
        onRemoveProfileClickListener: OnItemClickListener<Profile>?
    ) {
        if (data is Profile) {

            itemView.findViewById<TextView>(R.id.profileName).text = data.name
            itemView.findViewById<TextView>(R.id.profileHandle).text = data.username
            Glide.with(itemView.context).load(data.thumbnailUrl)
                .circleCrop()
                .placeholder(R.drawable.background_rounded_circle_filled_grey)
                .into(itemView.findViewById<ImageView>(R.id.profileIcon))
            itemView.setOnClickListener {
                onProfileItemClickListener?.onItemClick(it, bindingAdapterPosition, data)
            }

        }
    }
}