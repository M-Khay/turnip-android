package com.example.turnip_media_creator.view.viewholder

import android.view.View
import androidx.recyclerview.widget.RecyclerView
import com.example.turnip_media_creator.data.Profile
import com.example.turnip_media_creator.view.OnItemClickListener

abstract class SearchProfileBaseViewHolder(itemView: View) :
    RecyclerView.ViewHolder(itemView) {

    abstract fun bind(
        data: Profile,
        onProfileItemClickListener: OnItemClickListener<Profile>?,
        onRemoveProfileClickListener: OnItemClickListener<Profile>?
    )
}