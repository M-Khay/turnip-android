package com.rooms.ui.zap.viewHolder

import androidx.databinding.ViewDataBinding
import androidx.databinding.library.baseAdapters.BR
import com.rooms.network.data.zap.BaseFeedObject

class RecommendedProfileViewHolder(viewDataBinding: ViewDataBinding) :
    BaseViewHolder(viewDataBinding) {

    val binding : ViewDataBinding  = viewDataBinding
    override fun bind(data: BaseFeedObject, position: Int) {
        binding.setVariable(BR.recommendedProfileList, data)
    }

    override fun closeAllOpenFloatingViews() {

    }

}