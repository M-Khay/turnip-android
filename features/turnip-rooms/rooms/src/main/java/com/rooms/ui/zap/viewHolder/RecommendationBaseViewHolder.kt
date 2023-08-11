package com.rooms.ui.zap.viewHolder

import androidx.databinding.ViewDataBinding
import com.rooms.network.data.zap.Profile
import com.rooms.ui.zap.adapter.OnItemClickListener

abstract class RecommendationBaseViewHolder(viewDataBinding: ViewDataBinding) :
    BaseViewHolder(viewDataBinding) {
    abstract fun setOnRecommendationClickListener(
        followProfileClickListener: OnItemClickListener<Profile>?,
        removeRecommendationClicklistener: OnItemClickListener<Profile>?
    )

}