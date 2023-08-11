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
import kotlinx.android.synthetic.main.item_follow_member.view.*
import kotlinx.android.synthetic.main.item_follow_member.view.follow_btn
import kotlinx.android.synthetic.main.item_recommended_profile.view.*
import kotlinx.android.synthetic.main.recommended_profile_in_feed_list_item.view.*

class RecommendedProfileListInFeedAdapter(
) : RecyclerView.Adapter<BaseViewHolder>() {
    private var profileList: MutableList<Profile> = emptyList<Profile>().toMutableList()
    private var ctaClickListener: OnItemClickListener<Profile>? = null
    private var removeProfileClickListener: OnItemClickListener<Profile>? = null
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

    fun setCTAClickListener(ctaClickListener: OnItemClickListener<Profile>?) {
        this.ctaClickListener = ctaClickListener

    }

    fun setRemoveRecommendationClickListener(removeProfileClickListener: OnItemClickListener<Profile>?) {
        this.removeProfileClickListener = removeProfileClickListener
    }

    fun setRecommendedProfileList(profileList: MutableList<Profile>){
        this.profileList = profileList
        notifyDataSetChanged()
    }

    class RecommendedProfileViewHolder(
        val view: View,
        val context: Context,
        private val ctaClickListener: OnItemClickListener<Profile>?,
        private val removeRecommendationClickListener: OnItemClickListener<Profile>?
    ) : BaseViewHolder(view) {

        override fun bind(data: Any?) {
            val profile = data as Profile
            view.userName.text = profile.name
            view.userUniversity.text = profile.institute.shortForm
            Glide.with(context).load(profile.thumbnailUrl)
                .transform(CenterCrop(), RoundedCorners(96))
                .into(view.userImage)
            view.ctaButton.setOnClickListener {
                ctaClickListener?.onItemClick(it, 0, data)
            }
            view.removeRecommendation.setOnClickListener {
                removeRecommendationClickListener?.onItemClick(it, 0, data)
            }
        }

    }
}