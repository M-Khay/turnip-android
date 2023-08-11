package com.rooms.ui.zap.viewHolder

import androidx.databinding.ViewDataBinding
import androidx.databinding.library.baseAdapters.BR
import com.rooms.network.data.zap.BaseFeedObject
import com.rooms.network.data.zap.Profile
import com.rooms.ui.zap.adapter.OnItemClickListener
import com.rooms.ui.zap.widgets.TurnipRecommendedProfileInFeedView

class RecommendedProfileViewHolder(viewDataBinding: ViewDataBinding) :
    RecommendationBaseViewHolder(viewDataBinding) {

    val binding : ViewDataBinding  = viewDataBinding
    override fun setOnRecommendationClickListener(
        followProfileClickListener: OnItemClickListener<Profile>?,
        removeRecommendationClickListener: OnItemClickListener<Profile>?
    ) {
        (binding.root as TurnipRecommendedProfileInFeedView).setClickListenerOnRecommendedProfiles(
            followProfileClickListener,removeRecommendationClickListener
        )

    }

    override fun bind(data: BaseFeedObject, position: Int) {
        binding.setVariable(BR.recommendedProfileList, data)
    }

    override fun closeAllOpenFloatingViews() {

    }

}