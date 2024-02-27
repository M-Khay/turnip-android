package gg.turnip.android.ui.onBoarding.followrecommendation.adapter.viewHolder

import gg.turnip.android.databinding.ShowMoreUserListViewItemBinding
import gg.turnip.android.ui.onBoarding.followrecommendation.adapter.data.RecommendedUserBaseData
import gg.turnip.android.ui.onBoarding.followrecommendation.adapter.data.ShowMoreUserData

class ShowMoreUserViewHolder(private val viewDataBinding: ShowMoreUserListViewItemBinding) : FollowUserBaseViewHolder(viewDataBinding){
    init {
        clickableViewMap[ClickableViewHolderMap.SHOW_MORE.value] = viewDataBinding.root
    }
    override fun bind(data: RecommendedUserBaseData) {
        viewDataBinding.recommendedProfile = data as ShowMoreUserData
        //viewDataBinding.setVariable(BR.recommendedProfile ,data as ShowMoreUserData)
    }
}