package com.rooms.ui.zap.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.rooms_ui.R
import com.rooms.network.data.zap.Profile
import com.rooms.ui.main.BaseViewHolder
import kotlinx.android.synthetic.main.recommended_profile_in_feed_list_item.view.*

class RecommendedProfileListInFeedAdapter(
    private var profileList: MutableList<Profile>,
    private val ctaClickListener: OnItemClickListener<Profile>?,
    private val removeProfileClickListener: OnItemClickListener<Profile>?
) : RecyclerView.Adapter<BaseViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder {
        val itemView = LayoutInflater.from(parent.context)
            .inflate(R.layout.recommended_profile_in_feed_list_item, parent, false)
        return RecommendedProfileViewHolder(
            itemView,
            parent.context,
            ctaClickListener,
            removeProfileClickListener
        )
    }

    override fun getItemCount(): Int {
        return profileList.size

    }

    override fun onBindViewHolder(holder: BaseViewHolder, position: Int) {
        holder.bind(profileList[position])
    }

    class RecommendedProfileViewHolder(
        val view: View,
        val context: Context,
        private val ctaClickListener: OnItemClickListener<Profile>?,
        private val removeProfileClickListener: OnItemClickListener<Profile>?
    ) : BaseViewHolder(view) {

        override fun bind(data: Any?) {
            val profile = data as Profile
            view.userName.text = profile.name
            view.userUniversity.text = profile.institute.shortForm
            Glide.with(context).load(profile.thumbnailUrl)
                .transform(CenterCrop(), RoundedCorners(96))
                .into(view.userImage)
        }

    }
}