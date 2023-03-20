package gg.turnip.android.ui.onBoarding.followrecommendation.adapter.viewHolder

import android.view.View
import androidx.databinding.ViewDataBinding
import gg.turnip.android.databinding.FollowUserListViewItemBinding
import gg.turnip.android.ui.onBoarding.followrecommendation.adapter.data.FollowUserData
import gg.turnip.android.ui.onBoarding.followrecommendation.adapter.data.RecommendedUserBaseData

class FollowUserViewHolder(private val viewDataBinding: ViewDataBinding) :
    FollowUserBaseViewHolder(viewDataBinding) {

    init {
        clickableViewMap[ClickableViewHolderMap.FOLLOW.value] = viewDataBinding.root
    }

    override fun bind(data: RecommendedUserBaseData) {
        (viewDataBinding as FollowUserListViewItemBinding).recommendedProfile =
            data as FollowUserData
        viewDataBinding.followButton.isChecked = data.isSelected
        viewDataBinding.followingSticker.visibility =
            if (data.isSelected) View.VISIBLE else View.GONE
    }
}