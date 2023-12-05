package com.rooms.ui.zap.viewHolder

import androidx.databinding.ViewDataBinding
import androidx.databinding.library.baseAdapters.BR
import com.rooms.network.data.zap.BaseFeedObject
import com.rooms.network.data.zap.Profile
import com.rooms.network.data.zap.RecommendedProfileList
import com.rooms.network.data.zap.ZapFeedChainItem
import com.rooms.ui.zap.adapter.OnFeedItemClickListener
import com.rooms.ui.zap.adapter.OnItemClickListener
import com.rooms.ui.zap.adapter.ZapViewClickableIdentifiers
import com.rooms.ui.zap.widgets.TurnipRecommendedProfileInFeedView
import kotlinx.android.synthetic.main.turnip_recommended_profile_in_feed_view.view.*

class RecommendedProfileViewHolder(viewDataBinding: ViewDataBinding) :
    RecommendationBaseViewHolder(viewDataBinding) {

    val binding : ViewDataBinding  = viewDataBinding
    val rootView = binding.root as TurnipRecommendedProfileInFeedView
    init {
    }
    override fun setOnRecommendationClickListener(
        followProfileClickListener: OnFeedItemClickListener<Profile>?,
        removeRecommendationClickListener: OnItemClickListener<Profile>?,
        onRecommendedUserProfileClickListener: OnItemClickListener<Profile>?,
        onSeeAllRecommendationClickListener: OnItemClickListener<Any>?
    ) {
        (binding.root as TurnipRecommendedProfileInFeedView).setClickListenerOnRecommendedProfiles(
            followProfileClickListener,removeRecommendationClickListener,onRecommendedUserProfileClickListener,
            onSeeAllRecommendationClickListener
        )

    }

    override fun updateRecommendedProfileFollowState(recommendedProfileList: RecommendedProfileList) {
        (binding.root as TurnipRecommendedProfileInFeedView).updateRecommendedProfileFollowState(recommendedProfileList)
    }

    override fun removeRecommendedItem(recommendedProfileList: RecommendedProfileList) {
        (binding.root as TurnipRecommendedProfileInFeedView).removeRecommendedItem(recommendedProfileList)

    }

    override fun bind(data: ZapFeedChainItem, position: Int) {
        rootView.feedPosition = position
        if (data.metaData is RecommendedProfileList) {
            binding.setVariable(BR.recommendedProfileList, data.metaData)
        } else {
            binding.setVariable(BR.recommendedProfileList, RecommendedProfileList())
        }
    }

    override fun closeAllOpenFloatingViews() {

    }


}