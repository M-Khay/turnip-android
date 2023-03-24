package gg.turnip.android.ui.onBoarding.followrecommendation.adapter.viewHolder

import androidx.databinding.ViewDataBinding
import gg.turnip.android.BR
import gg.turnip.android.ui.onBoarding.followrecommendation.adapter.data.RecommendedUserBaseData
import gg.turnip.android.ui.onBoarding.followrecommendation.adapter.data.ShowMoreUserData

class ShowMoreUserViewHolder(private val viewDataBinding: ViewDataBinding) : FollowUserBaseViewHolder(viewDataBinding){

    init {
        clickableViewMap[ClickableViewHolderMap.SHOW_MORE.value] = viewDataBinding.root
    }
    override fun bind(data: RecommendedUserBaseData) {

        viewDataBinding.setVariable(BR.recommendedProfile ,data as ShowMoreUserData)
    }
}