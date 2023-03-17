package gg.turnip.android.ui.onBoarding.followrecommendation.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import gg.turnip.android.network.data.onboarding.RecommendedProfileResponse
import gg.turnip.android.ui.onBoarding.followrecommendation.adapter.viewHolder.FollowUserBaseViewHolder
import gg.turnip.android.ui.onBoarding.followrecommendation.adapter.viewHolder.FollowUserViewHolderFactory

class FollowUserRecommendationAdapter(val userProfileList: RecommendedProfileResponse) :
    RecyclerView.Adapter<FollowUserBaseViewHolder>() {
    val FOLLOW_PROFILE_SHOWN_COUNT = 6
    val MAX_ITEM_SHOWN_IN_RECOMMENDATION = 7

    enum class FollowUserRecommendationType(val value: Int) {
        SINGLE(0),
        ACCUMULATED(1)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FollowUserBaseViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return FollowUserViewHolderFactory.createViewHolder(inflater, parent, viewType)
    }

    override fun onBindViewHolder(holder: FollowUserBaseViewHolder, position: Int) {
        holder.bind(userProfileList.profiles[position])
    }

    override fun getItemCount(): Int {
        return MAX_ITEM_SHOWN_IN_RECOMMENDATION
    }

    override fun getItemViewType(position: Int): Int {
        return if (position < FOLLOW_PROFILE_SHOWN_COUNT) {
            FollowUserRecommendationType.SINGLE.value
        } else {
            FollowUserRecommendationType.ACCUMULATED.value
        }
    }

}