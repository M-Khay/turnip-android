package gg.turnip.android.ui.onBoarding.followrecommendation.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.rooms.ui.zap.adapter.OnItemClickListener
import gg.turnip.android.ui.onBoarding.followrecommendation.FollowUserRecommendationViewModel.Companion.FOLLOW_PROFILE_SHOWN_COUNT
import gg.turnip.android.ui.onBoarding.followrecommendation.FollowUserRecommendationViewModel.Companion.MAX_ITEM_SHOWN_IN_RECOMMENDATION
import gg.turnip.android.ui.onBoarding.followrecommendation.adapter.data.FollowUserData
import gg.turnip.android.ui.onBoarding.followrecommendation.adapter.data.RecommendedUserBaseData
import gg.turnip.android.ui.onBoarding.followrecommendation.adapter.data.ShowMoreUserData
import gg.turnip.android.ui.onBoarding.followrecommendation.adapter.viewHolder.FollowUserBaseViewHolder
import gg.turnip.android.ui.onBoarding.followrecommendation.adapter.viewHolder.FollowUserViewHolder
import gg.turnip.android.ui.onBoarding.followrecommendation.adapter.viewHolder.FollowUserViewHolderFactory
import gg.turnip.android.ui.onBoarding.followrecommendation.adapter.viewHolder.ShowMoreUserViewHolder

class FollowUserRecommendationAdapter() :
    RecyclerView.Adapter<FollowUserBaseViewHolder>() {
    enum class ListStyle {
        EXPANDED,
        CONTRACTED
    }

    val recommendedUserList = mutableListOf<RecommendedUserBaseData>()
    private var showMoreUserClickListener: OnItemClickListener<RecommendedUserBaseData>? = null
    private var followUserClickListener: OnItemClickListener<FollowUserData>? = null

    private var listStyle = ListStyle.CONTRACTED

    enum class FollowUserRecommendationType(val value: Int) {
        SINGLE(0),
        ACCUMULATED(1)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FollowUserBaseViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val viewHolder = FollowUserViewHolderFactory.createViewHolder(inflater, parent, viewType)
        val views = viewHolder.clickableViewMap

        for ((identifier, value) in views) {
            if (value is View) {
                setClickListenerForViewItem(value, viewHolder, identifier)
            }

        }
        return viewHolder
    }

    private fun setClickListenerForViewItem(
        value: View,
        viewHolder: FollowUserBaseViewHolder,
        identifier: String
    ) {

        value.setOnClickListener { view ->
            val position = viewHolder.adapterPosition
            if (identifier == FollowUserBaseViewHolder.ClickableViewHolderMap.SHOW_MORE.value
                && showMoreUserClickListener != null
            ) {
                showMoreUserClickListener?.onItemClick(view, position, getItem(position))
            }


            if (identifier == FollowUserBaseViewHolder.ClickableViewHolderMap.FOLLOW.value
                && followUserClickListener != null
            ) {
                followUserClickListener?.onItemClick(
                    view,
                    position,
                    getItem(position) as FollowUserData
                )
            }

        }
    }

    override fun onBindViewHolder(holder: FollowUserBaseViewHolder, position: Int) {
        val data = recommendedUserList[position]
        if (holder is FollowUserViewHolder && data is FollowUserData) {
            holder.bind(data)
        }

        if (holder is ShowMoreUserViewHolder && data is ShowMoreUserData) {
            holder.bind(data)
        }

    }

    override fun getItemCount(): Int {
        if (recommendedUserList.size == 0) {
            return 0
        }
        if (recommendedUserList.size > MAX_ITEM_SHOWN_IN_RECOMMENDATION) {
            return recommendedUserList.size
        }
        return MAX_ITEM_SHOWN_IN_RECOMMENDATION
    }

    override fun getItemViewType(position: Int): Int {
        if (listStyle == ListStyle.CONTRACTED) {
            /*return if (recommendedUserList.size > MAX_ITEM_SHOWN_IN_RECOMMENDATION) {
                FollowUserRecommendationType.SINGLE.value
            } else*/
            return if (position < FOLLOW_PROFILE_SHOWN_COUNT) {
                FollowUserRecommendationType.SINGLE.value
            } else {
                FollowUserRecommendationType.ACCUMULATED.value
            }
        } else if (listStyle == ListStyle.EXPANDED) {
            return FollowUserRecommendationType.SINGLE.value

        }
        return FollowUserRecommendationType.SINGLE.value

    }

    private fun getItem(position: Int): RecommendedUserBaseData {
        return recommendedUserList.elementAt(position)
    }

    fun setContractedRecommendedUserList(recommendedUserList: List<RecommendedUserBaseData>) {
        if (this.recommendedUserList.isNullOrEmpty()) {
            listStyle = ListStyle.CONTRACTED
            this.recommendedUserList.addAll(recommendedUserList)
            notifyDataSetChanged()
        }
    }

    fun setExpandedRecommendedUserList(recommendedUserList: List<RecommendedUserBaseData>) {
        this.recommendedUserList.removeAt(FOLLOW_PROFILE_SHOWN_COUNT)
        recommendedUserList.forEachIndexed { index, item ->
            if (index >= FOLLOW_PROFILE_SHOWN_COUNT) {
                this.recommendedUserList.add(item)
            }
        }
        listStyle = ListStyle.EXPANDED
        notifyDataSetChanged()
    }

    fun updateFollowUserState(recommendedUser: RecommendedUserBaseData) {
        val index = this.recommendedUserList.indexOf(recommendedUser)
        if (index > -1) {
            this.recommendedUserList.remove(recommendedUser)
            this.recommendedUserList.add(index, recommendedUser)
            notifyItemChanged(index)
        }
    }

    fun setShowMoreUserClickListener(showMoreUserClickListener: OnItemClickListener<RecommendedUserBaseData>) {
        this.showMoreUserClickListener = showMoreUserClickListener
    }

    fun setFollowUserClickListener(followUserClickListener: OnItemClickListener<FollowUserData>) {
        this.followUserClickListener = followUserClickListener
    }

    fun getFollowedCount(): Int {
        return recommendedUserList.count { it is FollowUserData && it.isSelected }
    }

}