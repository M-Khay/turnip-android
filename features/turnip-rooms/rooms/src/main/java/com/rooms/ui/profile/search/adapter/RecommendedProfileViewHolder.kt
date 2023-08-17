package com.rooms.ui.profile.search.adapter

import android.view.View
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.rooms_ui.R
import com.rooms.network.data.clubdetail.FollowState
import com.rooms.network.data.profile.Profile
import com.rooms.network.data.search.FollowRecommendationProfile
import com.rooms.ui.zap.ZapEventTrackerHelper
import com.rooms.ui.zap.adapter.OnItemClickListener
import kotlinx.android.synthetic.main.item_recommended_profile.view.*
import kotlinx.android.synthetic.main.item_viewall_banner.view.*

class RecommendedProfileViewHolder(val itemView: View) : RecyclerView.ViewHolder(itemView) {

    fun bind(
        data: Any,
        onProfileItemClickListener: OnItemClickListener<Profile>?,
        recommendedProfileActionListener: RecommendedProfileActionListener?,
    ) {
        if (data is FollowRecommendationProfile) {

            itemView.user_name.text = data.name
            itemView.desc.text = data.subText
            Glide.with(itemView.context).load(data.thumbnailUrl)
                .circleCrop()
                .placeholder(R.drawable.background_rounded_circle_filled_grey)
                .into(itemView.user_image)
            itemView.setOnClickListener {
                onProfileItemClickListener?.onItemClick(
                    it,
                    bindingAdapterPosition,
                    Profile(data._id, data.profileId, data.username, data.name, data.thumbnailUrl)
                )
            }

            val context = itemView.context
            itemView.follow_btn.visibility = View.VISIBLE
            itemView.follow_btn.setOnClickListener {
                if (data.myFollowState == FollowState.NOT_FOLLOWING.state) {
                    recommendedProfileActionListener?.followProfile(data.profileId, true)
                    if (data.private) {
                        data.myFollowState = FollowState.REQUESTED.state
                        itemView.follow_btn.text = context.getText(R.string.requested)
                        itemView.follow_btn.setTextColor(context.resources.getColor(R.color.turnipGreyMedium))
                    } else {
                        data.myFollowState = FollowState.FOLLOWING.state
                        itemView.follow_btn.text = context.getText(R.string.following)
                        itemView.follow_btn.setTextColor(context.resources.getColor(R.color.turnipWhite))
                    }
                } else {
                    data.myFollowState = FollowState.NOT_FOLLOWING.state
                    recommendedProfileActionListener?.followProfile(data.profileId, false)
                    itemView.follow_btn.text = context.getText(R.string.follow)
                    itemView.follow_btn.setTextColor(context.resources.getColor(R.color.turnipWhite))
                }

                ZapEventTrackerHelper(context).trackClickFollow(
                    page_type = "all_follow_requests_page",
                    referrer_page_type =  "", referrer_zap_id = "", viewing_profile_id = data._id,
                    viewing_profile_name = data.name, viewing_profile_follow_state = "",
                    my_profile_follow_state = data.myFollowState,
                    isFollow = data.myFollowState == FollowState.NOT_FOLLOWING.state
                )
            }
            itemView.shimmer_view_placeholder.visibility = View.GONE
            itemView.shimmer_layout.hideShimmer()
        } else {
            itemView.shimmer_view_placeholder.visibility = View.VISIBLE
            itemView.shimmer_layout.startShimmer()
        }
    }
}

class ResultBannerViewHolder(val itemView: View) : RecyclerView.ViewHolder(itemView) {

    fun bind(
        showViewAll: Boolean,
        recommendedProfileActionListener: RecommendedProfileActionListener?,
        bannerData: String
    ) {
        if (showViewAll) {
            itemView.view_all_tv.visibility = View.VISIBLE
            itemView.view_all_tv.setOnClickListener {
                recommendedProfileActionListener?.openViewAllSearches()
            }
        } else {
            itemView.view_all_tv.visibility = View.GONE
        }
        itemView.searchHeader.text = bannerData
    }
}