package com.rooms.ui.zap.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.GridStyleAggregatedProfileInFeedListItemBinding
import com.example.rooms_ui.databinding.ListStyleRecommendedProfileInFeedListItemBinding
import com.rooms.network.data.clubdetail.FollowState
import com.rooms.network.data.zap.Profile
import com.rooms.ui.main.BasePositionalViewHolder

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

                ListStyleIndividualProfileViewHolder(
                    DataBindingUtil.inflate(LayoutInflater.from(parent.context),
                        R.layout.list_style_recommended_profile_in_feed_list_item,parent,false),
                    parent.context,
                    ctaClickListener,
                    removeProfileClickListener,
                    onRecommendedUserProfileClickListener,
                    feedPosition
                )
            }
            RecommendedProfileViewType.AGGREGATED_GRID.value -> {
                AggregatedProfileViewHolder(
                    DataBindingUtil.inflate(LayoutInflater.from(parent.context),
                        R.layout.grid_style_aggregated_profile_in_feed_list_item,parent,false),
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
            view.findViewById<TextView>(R.id.userName).text = profile.name
            view.findViewById<TextView>(R.id.userUniversity).text = profile.institute.shortForm
            Glide.with(context).load(profile.thumbnailUrl)
                .transform(CenterCrop(), RoundedCorners(96))
                .into(view.findViewById<ImageView>(R.id.userImage))
            view.findViewById<View>(R.id.ctaButton).setOnClickListener {
                ctaClickListener?.onItemClick(it, position, feedPosition = feedPosition, data)
            }
            view.findViewById<View>(R.id.removeRecommendation).setOnClickListener {
                removeRecommendationClickListener?.onItemClick(it, 0, data)
            }
            view.setOnClickListener {
                onRecommendedUserProfileClickListener?.onItemClick(it, 0, data)
            }
            val ctaButton = view.findViewById<TextView>(R.id.ctaButton)

            ctaButton.text = when (profile.myFollowState) {
                FollowState.FOLLOWING.state -> {
                    ctaButton.isSelected = false
                    "Following"
                }
                FollowState.NOT_FOLLOWING.state -> {
                    ctaButton.isSelected = true
                    "Follow"
                }
                FollowState.REQUESTED.state -> {
                    ctaButton.isSelected = false
                    "Requested"
                }

                else -> "Follow"
            }
        }

    }

    class AggregatedProfileViewHolder(
        val binding: GridStyleAggregatedProfileInFeedListItemBinding,
        val context: Context,
        private val onSeeAllRecommendationClickListener: OnItemClickListener<Any>?,
        val profileList: List<Profile>,
        val aggregateAfterIndex: Int = 6
    ) : BasePositionalViewHolder(binding.root) {

        override fun bind(data: Any?, position: Int) {
            val moreProfilesCount = profileList.size - aggregateAfterIndex - 1
            var userName = "See others you may know"

//            if(moreProfilesCount>0) {
//                userName =   profileList.get(aggregateAfterIndex).name + "and $moreProfilesCount others you may know"
//            }

            binding.userName.text = userName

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
                        .into(binding.userImage1)
                    1 -> Glide.with(context).load(profileThumbnailUrl)
                        .transform(CenterCrop(), RoundedCorners(96))
                        .into(binding.userImage2)
                    2 -> Glide.with(context).load(profileThumbnailUrl)
                        .transform(CenterCrop(), RoundedCorners(96))
                        .into(binding.userImage3)
                }

            }
            binding.root.setOnClickListener {
                onSeeAllRecommendationClickListener?.onItemClick(
                    it, aggregateAfterIndex,
                    profileList[aggregateAfterIndex]
                )
            }
            binding.root.findViewById<TextView>(R.id.ctaButton).text = "See All"
            binding.root.findViewById<TextView>(R.id.ctaButton)?.isSelected = true
        }

    }

    class ListStyleIndividualProfileViewHolder(
        val binding: ListStyleRecommendedProfileInFeedListItemBinding,
        val context: Context,
        private val ctaClickListener: OnFeedItemClickListener<Profile>?,
        private val removeRecommendationClickListener: OnItemClickListener<Profile>?,
        private val onRecommendedUserProfileClickListener: OnItemClickListener<Profile>?,
        val feedPosition: Int
    ) : BasePositionalViewHolder(binding.root) {

        override fun bind(data: Any?, position: Int) {
            val profile = data as Profile
            binding.tvUserName.text = profile.name
            binding.tvUserUniversity.text = profile.institute.shortForm
            Glide.with(context).load(profile.thumbnailUrl)
                .transform(CenterCrop(), RoundedCorners(72))
                .into(binding.displayPic)
            binding.ctaButton.setOnClickListener {
                ctaClickListener?.onItemClick(it, position, feedPosition = feedPosition, data)
            }

            binding.root.setOnClickListener {
                onRecommendedUserProfileClickListener?.onItemClick(it, 0, data)
            }

            binding.ctaButton.text = when (profile.myFollowState) {
                FollowState.FOLLOWING.state -> {
                    binding.ctaButton.isSelected = false
                    "Following"
                }
                FollowState.NOT_FOLLOWING.state -> {
                    binding.ctaButton.isSelected = true
                    "Follow"
                }
                FollowState.REQUESTED.state -> {
                    binding.ctaButton.isSelected = false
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