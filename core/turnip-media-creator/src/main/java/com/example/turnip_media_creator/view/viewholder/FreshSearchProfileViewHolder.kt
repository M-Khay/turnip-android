package com.example.turnip_media_creator.view.viewholder

import android.view.View
import android.widget.ImageView
import android.widget.TextView
import com.bumptech.glide.Glide
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.data.Profile
import com.example.turnip_media_creator.view.OnItemClickListener

class FreshSearchProfileViewHolder(
    val itemView: View
) : SearchProfileBaseViewHolder(itemView) {
    override fun bind(
        data: Profile, onProfileItemClickListener: OnItemClickListener<Profile>?,
        onRemoveProfileClickListener: OnItemClickListener<Profile>?
    ) {
        itemView.findViewById<TextView>(R.id.profileName).text = data.name
        Glide.with(itemView.context).load(data.thumbnailUrl)
            .circleCrop()
            .into(itemView.findViewById<ImageView>(R.id.profileIcon))
        itemView.setOnClickListener {
            onProfileItemClickListener?.onItemClick(it, bindingAdapterPosition, data)
        }
    }
}