package com.rooms.ui.zap.viewHolder

import androidx.databinding.ViewDataBinding
import com.rooms.network.data.zap.Profile
import com.rooms.network.data.zap.RecommendedProfileList
import com.rooms.ui.zap.adapter.OnFeedItemClickListener
import com.rooms.ui.zap.adapter.OnItemClickListener

abstract class RecommendationBaseViewHolder(viewDataBinding: ViewDataBinding) :
    BaseViewHolder(viewDataBinding) {


    abstract fun setOnRecommendationClickListener(
        followProfileClickListener: OnFeedItemClickListener<Profile>?,
        removeRecommendationClicklistener: OnItemClickListener<Profile>?,
        onRecommendedUserProfileClickListener: OnItemClickListener<Profile>?,
        setSeeAllRecommendationClickListener: OnItemClickListener<Any>?,
    )
    abstract fun updateRecommendedProfileFollowState(recommendedProfileList: RecommendedProfileList)
    abstract fun removeRecommendedItem(recommendedProfileList: RecommendedProfileList)

}