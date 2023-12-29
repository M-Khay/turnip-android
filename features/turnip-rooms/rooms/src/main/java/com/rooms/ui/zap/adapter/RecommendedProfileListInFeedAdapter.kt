package com.rooms.ui.zap.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.rooms_ui.R
import com.rooms.network.data.clubdetail.FollowState
import com.rooms.network.data.zap.Profile
import com.rooms.network.data.zap.RecommendedProfileList
import com.rooms.ui.main.BasePositionalViewHolder
import com.rooms.ui.main.BaseViewHolder
import kotlinx.android.synthetic.main.grid_style_aggregated_profile_in_feed_list_item.view.*
import kotlinx.android.synthetic.main.grid_style_aggregated_profile_in_feed_list_item.view.userName
import kotlinx.android.synthetic.main.grid_style_recommended_profile_in_feed_list_item.view.*
import kotlinx.android.synthetic.main.grid_style_recommended_profile_in_feed_list_item.view.ctaButton
import kotlinx.android.synthetic.main.list_style_recommended_profile_in_feed_list_item.view.*

class RecommendedProfileListInFeedAdapter(
    val showAggregatedView: Boolean = false,
    val aggregateAfterIndex: Int = 6,
    var uiStyle: UIStyle,
    var feedPosition : Int
) : RecyclerView.Adapter<BasePositionalViewHolder>() {
    private var profileList: MutableList<Profile> = emptyList<Profile>().toMutableList()
    private var ctaClickListener: OnFeedItemClickListener<Profile>? = null
    private var removeProfileClickListener: OnItemClickListener<Profile>? = null
    private var onRecommendedUserProfileClickListener: OnItemClickListener<Profile>? = null
    private var onSeeAllRecommendationClickListener: OnItemClickListener<Any>? = null
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BasePositionalViewHolder {
        return when (viewType) {
            RecommendedProfileViewType.INDIVIDUAL_GRID_FIRST_CARD.value -> {
                val itemView = LayoutInflater.from(parent.context)
                    .inflate(
                        R.layout.grid_style_recommended_first_profile_in_feed_list_item,
                        parent,
                        false
                    )
                RecommendedProfileViewHolder(
                    itemView,
                    parent.context,
                    ctaClickListener,
                    removeProfileClickListener,
                    onRecommendedUserProfileClickListener,
                    feedPosition
                )
            }
            RecommendedProfileViewType.INDIVIDUAL_GRID.value -> {
                val itemView = LayoutInflater.from(parent.context)
                    .inflate(
                        R.layout.grid_style_recommended_profile_in_feed_list_item,
                        parent,
                        false
                    )
                RecommendedProfileViewHolder(
                    itemView,
                    parent.context,
                    ctaClickListener,
                    removeProfileClickListener,
                    onRecommendedUserProfileClickListener,
                    feedPosition
                )
            }
            RecommendedProfileViewType.INDIVIDUAL_LIST.value -> {
                val itemView = LayoutInflater.from(parent.context)
                    .inflate(
                        R.layout.list_style_recommended_profile_in_feed_list_item,
                        parent,
                        false
                    )
                ListStyleIndividualProfileViewHolder(
                    itemView,
                    parent.context,
                    ctaClickListener,
                    removeProfileClickListener,
                    onRecommendedUserProfileClickListener,
                    feedPosition
                )
            }
            RecommendedProfileViewType.AGGREGATED_GRID.value -> {
                val itemView = LayoutInflater.from(parent.context)
                    .inflate(
                        R.layout.grid_style_aggregated_profile_in_feed_list_item,
                        parent,
                        false
                    )
                AggregatedProfileViewHolder(
                    itemView,
                    parent.context,
                    onSeeAllRecommendationClickListener,
                    profileList,
                    aggregateAfterIndex
                )
            }
            else -> {
                val itemView = LayoutInflater.from(parent.context)
                    .inflate(
                        R.layout.grid_style_recommended_profile_in_feed_list_item,
                        parent,
                        false
                    )
                RecommendedProfileViewHolder(
                    itemView,
                    parent.context,
                    ctaClickListener,
                    removeProfileClickListener,
                    onRecommendedUserProfileClickListener,
                    feedPosition
                )
            }
        }
    }

    override fun getItemCount(): Int {
        if (showAggregatedView && profileList.size > aggregateAfterIndex) {
            return aggregateAfterIndex + 1
        }
        return profileList.size
    }

    override fun getItemViewType(position: Int): Int {
        if (showAggregatedView && position >= aggregateAfterIndex) {
            if (uiStyle == UIStyle.GRID) {
                if(position==0){
                    return RecommendedProfileViewType.INDIVIDUAL_GRID_FIRST_CARD.value
                }
                return RecommendedProfileViewType.AGGREGATED_GRID.value
            } else {
                return RecommendedProfileViewType.AGGREGATED_LIST.value
            }
        }
        if (uiStyle == UIStyle.GRID) {
            if(position==0){
                return RecommendedProfileViewType.INDIVIDUAL_GRID_FIRST_CARD.value
            }
            return RecommendedProfileViewType.INDIVIDUAL_GRID.value
        } else {
            return RecommendedProfileViewType.INDIVIDUAL_LIST.value

        }
    }

    override fun onBindViewHolder(holder: BasePositionalViewHolder, position: Int) {
        holder.bind(profileList[position], position)
    }

    fun setRecommedationCTAClickListener(ctaClickListener: OnFeedItemClickListener<Profile>?) {
        this.ctaClickListener = ctaClickListener

    }

    fun setSeeAllRecommendationClickListener(onSeeAllRecommendationClickListener: OnItemClickListener<Any>?) {
        this.onSeeAllRecommendationClickListener = onSeeAllRecommendationClickListener

    }

    fun setRemoveRecommendationClickListener(removeProfileClickListener: OnItemClickListener<Profile>?) {
        this.removeProfileClickListener = removeProfileClickListener
    }

    fun setOnUserProfileClickListener(onRecommendedUserProfileClickListener: OnItemClickListener<Profile>?) {
        this.onRecommendedUserProfileClickListener = onRecommendedUserProfileClickListener
    }

    fun setRecommendedProfileList(profileList: MutableList<Profile>?, position: Int) {
        if(profileList.isNullOrEmpty().not()) {
            this.profileList = profileList!!
            feedPosition = position
            notifyDataSetChanged()
        }
    }

    fun updateRecommendedProfileCompleteList(profileList: MutableList<Profile>) {
            this.profileList = profileList
            notifyDataSetChanged()
    }

    fun removeRecommendedProfileFromList(profile: Profile) {
        val selectedProfileIndex =
            profileList.indexOf(profile)
        profileList.remove(profile)
        notifyItemRemoved(selectedProfileIndex)
    }

    fun updateRecommendedProfileOnProfileList(profile: Profile) {
        val selectedProfileIndex =
            profileList.indexOf(profile)
        val currentState = profileList.get(selectedProfileIndex)
        currentState.myFollowState = profile.myFollowState
        notifyItemChanged(
            selectedProfileIndex
        )

    }

    fun findProfilesForIds(followedProfileIds: List<String>): MutableList<Profile> {
        val profiles = mutableListOf<Profile>()
        followedProfileIds.forEach { id ->
            profileList.firstOrNull { it.profileId == id }?.let {
                profiles.add(it)
            }
        }
        return profiles
    }

    fun findProfilesForId(followedProfileIds: List<String>): MutableList<Profile> {
        val profiles = mutableListOf<Profile>()
        followedProfileIds.forEach { id ->
            profileList.firstOrNull { it.profileId == id}?.let {
                profiles.add(it)
            }
        }
        return profiles
    }


    class RecommendedProfileViewHolder(
        val view: View,
        val context: Context,
        private val ctaClickListener: OnFeedItemClickListener<Profile>?,
        private val removeRecommendationClickListener: OnItemClickListener<Profile>?,
        private val onRecommendedUserProfileClickListener: OnItemClickListener<Profile>?,
        val feedPosition: Int
    ) : BasePositionalViewHolder(view) {

        override fun bind(data: Any?, position: Int) {
            val profile = data as Profile
            view.userName.text = profile.name
            view.userUniversity.text = profile.institute.shortForm
            Glide.with(context).load(profile.thumbnailUrl)
                .transform(CenterCrop(), RoundedCorners(96))
                .into(view.userImage)
            view.ctaButton.setOnClickListener {
                ctaClickListener?.onItemClick(it, position, feedPosition = feedPosition, data)
            }
            view.removeRecommendation.setOnClickListener {
                removeRecommendationClickListener?.onItemClick(it, 0, data)
            }
            view.setOnClickListener {
                onRecommendedUserProfileClickListener?.onItemClick(it, 0, data)
            }

            view.ctaButton.text = when (profile.myFollowState) {
                FollowState.FOLLOWING.state -> {
                    view.ctaButton.isSelected = false
                    "Following"
                }
                FollowState.NOT_FOLLOWING.state -> {
                    view.ctaButton.isSelected = true
                    "Follow"
                }
                FollowState.REQUESTED.state -> {
                    view.ctaButton.isSelected = false
                    "Requested"
                }

                else -> "Follow"
            }
        }

    }

    class AggregatedProfileViewHolder(
        val view: View,
        val context: Context,
        private val onSeeAllRecommendationClickListener: OnItemClickListener<Any>?,
        val profileList: List<Profile>,
        val aggregateAfterIndex: Int = 6
    ) : BasePositionalViewHolder(view) {

        override fun bind(data: Any?, position: Int) {
            val moreProfilesCount = profileList.size - aggregateAfterIndex - 1
            var userName = "See others you may know"

//            if(moreProfilesCount>0) {
//                userName =   profileList.get(aggregateAfterIndex).name + "and $moreProfilesCount others you may know"
//            }

            view.userName.text = userName

            val moreProfileImageList = mutableListOf<String>()

            profileList.forEachIndexed { index, profile ->
                if (index >= aggregateAfterIndex) {
                    moreProfileImageList.add(profile.thumbnailUrl)
                }
            }

            moreProfileImageList.forEachIndexed { index, profileThumbnailUrl ->
                when (index) {
                    0 -> Glide.with(context).load(profileThumbnailUrl)
                        .transform(CenterCrop(), RoundedCorners(96))
                        .into(view.userImage1)
                    1 -> Glide.with(context).load(profileThumbnailUrl)
                        .transform(CenterCrop(), RoundedCorners(96))
                        .into(view.userImage2)
                    2 -> Glide.with(context).load(profileThumbnailUrl)
                        .transform(CenterCrop(), RoundedCorners(96))
                        .into(view.userImage3)
                }

            }
            view.setOnClickListener {
                onSeeAllRecommendationClickListener?.onItemClick(
                    it, aggregateAfterIndex,
                    profileList[aggregateAfterIndex]
                )
            }
            view?.let {
                it.ctaButton.text = "See All"
                it.ctaButton.isSelected = true
            }
        }

    }

    class ListStyleIndividualProfileViewHolder(
        val view: View,
        val context: Context,
        private val ctaClickListener: OnFeedItemClickListener<Profile>?,
        private val removeRecommendationClickListener: OnItemClickListener<Profile>?,
        private val onRecommendedUserProfileClickListener: OnItemClickListener<Profile>?,
        val feedPosition: Int
    ) : BasePositionalViewHolder(view) {

        override fun bind(data: Any?, position: Int) {
            val profile = data as Profile
            view.tvUserName.text = profile.name
            view.tvUserUniversity.text = profile.institute.shortForm
            Glide.with(context).load(profile.thumbnailUrl)
                .transform(CenterCrop(), RoundedCorners(72))
                .into(view.display_pic)
            view.ctaButton.setOnClickListener {
                ctaClickListener?.onItemClick(it, position, feedPosition = feedPosition, data)
            }

            view.setOnClickListener {
                onRecommendedUserProfileClickListener?.onItemClick(it, 0, data)
            }

            view.ctaButton.text = when (profile.myFollowState) {
                FollowState.FOLLOWING.state -> {
                    view.ctaButton.isSelected = false
                    "Following"
                }
                FollowState.NOT_FOLLOWING.state -> {
                    view.ctaButton.isSelected = true
                    "Follow"
                }
                FollowState.REQUESTED.state -> {
                    view.ctaButton.isSelected = false
                   "Requested"
                }

                else -> "Follow"
            }
        }
    }

    enum class RecommendedProfileViewType(val value: Int) {
        INDIVIDUAL_GRID(0),
        AGGREGATED_GRID(1),
        AGGREGATED_LIST(3),
        INDIVIDUAL_LIST(4),
        INDIVIDUAL_GRID_FIRST_CARD(5)
    }

    enum class UIStyle(val value: String) {
        GRID("grid"),
        LIST("list")
    }


}