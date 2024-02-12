package com.rooms.ui.profile.search.adapter

import android.view.View
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.ItemRecommendedProfileBinding
import com.example.rooms_ui.databinding.ItemViewallBannerBinding
import com.rooms.network.data.clubdetail.FollowState
import com.rooms.network.data.profile.Profile
import com.rooms.network.data.search.FollowRecommendationProfile
import com.rooms.ui.zap.ZapEventTrackerHelper
import com.rooms.ui.zap.adapter.OnItemClickListener

class RecommendedProfileViewHolder(val dataBinding: ItemRecommendedProfileBinding) : RecyclerView.ViewHolder(dataBinding.root) {

    fun bind(
        data: Any,
        onProfileItemClickListener: OnItemClickListener<Profile>?,
        recommendedProfileActionListener: RecommendedProfileActionListener?,
    ) {
        if (data is FollowRecommendationProfile) {

            dataBinding.userName.text = data.name
            dataBinding.desc.text = data.subText
            Glide.with(itemView.context).load(data.thumbnailUrl)
                .circleCrop()
                .placeholder(R.drawable.background_rounded_circle_filled_grey)
                .into(dataBinding.userImage)
            itemView.setOnClickListener {
                onProfileItemClickListener?.onItemClick(
                    it,
                    bindingAdapterPosition,
                    Profile(data._id, data.profileId, data.username, data.name, data.thumbnailUrl)
                )
            }

            val context = itemView.context
            dataBinding.followBtn.visibility = View.VISIBLE
            dataBinding.followBtn.setOnClickListener {

                ZapEventTrackerHelper(context).trackClickFollow(
                    page_type = "search_page",
                    referrer_page_type =  "", referrer_zap_id = "", viewing_profile_id = data._id,
                    viewing_profile_name = data.name, viewing_profile_follow_state = "",
                    my_profile_follow_state = data.myFollowState,
                    isFollow = data.myFollowState == FollowState.NOT_FOLLOWING.state
                )

                if (data.myFollowState == FollowState.NOT_FOLLOWING.state) {
                    recommendedProfileActionListener?.followProfile(data.profileId, true)
                    if (data.private) {
                        data.myFollowState = FollowState.REQUESTED.state
                        dataBinding.followBtn.text = context.getText(R.string.requested)
                        dataBinding.followBtn.setTextColor(context.resources.getColor(R.color.turnipGreyMedium))
                    } else {
                        data.myFollowState = FollowState.FOLLOWING.state
                        dataBinding.followBtn.text = context.getText(R.string.following)
                        dataBinding.followBtn.setTextColor(context.resources.getColor(R.color.turnipWhite))
                    }
                } else {
                    data.myFollowState = FollowState.NOT_FOLLOWING.state
                    recommendedProfileActionListener?.followProfile(data.profileId, false)
                    dataBinding.followBtn.text = context.getText(R.string.follow)
                    dataBinding.followBtn.setTextColor(context.resources.getColor(R.color.turnipWhite))
                }
            }
            dataBinding.shimmerViewPlaceholder.visibility = View.GONE
            dataBinding.shimmerLayout.hideShimmer()
        } else {
            dataBinding.shimmerViewPlaceholder.visibility = View.VISIBLE
            dataBinding.shimmerLayout.startShimmer()
        }
    }
}

class ResultBannerViewHolder(val dataBinding: ItemViewallBannerBinding) : RecyclerView.ViewHolder(dataBinding.root) {

    fun bind(
        showViewAll: Boolean,
        recommendedProfileActionListener: RecommendedProfileActionListener?,
        bannerData: String
    ) {
        if (showViewAll) {
            dataBinding.viewAllTv.visibility = View.VISIBLE
            dataBinding.viewAllTv.setOnClickListener {
                recommendedProfileActionListener?.openViewAllSearches()
            }
        } else {
            dataBinding.viewAllTv.visibility = View.GONE
        }
        dataBinding.searchHeader.text = bannerData
    }
}