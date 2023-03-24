package gg.turnip.android.ui.onBoarding.followrecommendation.adapter.viewHolder

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import gg.turnip.android.R
import gg.turnip.android.ui.onBoarding.followrecommendation.adapter.FollowUserRecommendationAdapter
import gg.turnip.android.ui.onBoarding.followrecommendation.adapter.FollowUserRecommendationAdapter.FollowUserRecommendationType.ACCUMULATED
import gg.turnip.android.ui.onBoarding.followrecommendation.adapter.FollowUserRecommendationAdapter.FollowUserRecommendationType.SINGLE
import java.util.zip.Inflater

object FollowUserViewHolderFactory {

    fun createViewHolder(
        inflater: LayoutInflater,
        parent: ViewGroup,
        viewType: Int
    ): FollowUserBaseViewHolder {
        return when(viewType){
            SINGLE.value->{
                FollowUserViewHolder(DataBindingUtil.inflate(inflater, R.layout.follow_user_list_view_item,parent,false))
            }
            ACCUMULATED.value->{
                ShowMoreUserViewHolder(DataBindingUtil.inflate(inflater, R.layout.show_more_user_list_view_item,parent,false))
            }
            else->{
                FollowUserViewHolder(DataBindingUtil.inflate(inflater, R.layout.follow_user_list_view_item,parent,false))
            }
        }
    }
}