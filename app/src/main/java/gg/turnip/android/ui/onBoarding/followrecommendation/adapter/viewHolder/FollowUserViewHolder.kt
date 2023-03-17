package gg.turnip.android.ui.onBoarding.followrecommendation.adapter.viewHolder

import androidx.databinding.ViewDataBinding
import gg.turnip.android.databinding.FollowUserListViewItemBinding
import gg.turnip.android.network.data.onboarding.RecommendedProfileResponseBody

class FollowUserViewHolder(val viewDataBinding: ViewDataBinding) : FollowUserBaseViewHolder(viewDataBinding)  {

    init {

    }
    override fun bind(data: RecommendedProfileResponseBody) {
        (viewDataBinding as FollowUserListViewItemBinding).recommendedProfile = data
    }
}