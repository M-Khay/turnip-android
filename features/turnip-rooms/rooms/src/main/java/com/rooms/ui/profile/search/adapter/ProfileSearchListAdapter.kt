package com.rooms.ui.profile.search.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.annotation.Keep
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.example.rooms_ui.R
import com.rooms.network.data.profile.Profile
import com.rooms.network.data.search.FollowRecommendationProfile
import com.rooms.ui.zap.adapter.OnItemClickListener

class ProfileSearchListAdapter(val context : Context) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var isFreshResultsShowing: Boolean = false
    private val searchedProfileList = mutableListOf<Profile>()
    private val historyProfileList = mutableListOf<Profile>()
    private val recommendedProfileList = mutableListOf<FollowRecommendationProfile>()
    private val finalResultList = mutableListOf<ProfileSearchResultData>()
    private var onProfileItemClickListener: OnItemClickListener<Profile>? = null
    private var onRemoveProfileClickListener: OnItemClickListener<Profile>? = null
    private var recommendedProfileActionListener: RecommendedProfileActionListener? = null
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {

        val inflater = LayoutInflater.from(parent.context)
        val viewHolder: RecyclerView.ViewHolder = when (viewType) {
            SearchItemViewType.FRESH_SEARCH_ITEM.value -> {
                FreshSearchProfileViewHolder(
                    inflater.inflate(
                        R.layout.fresh_search_profile_list_item_view,
                        parent,
                        false
                    )
                )
            }
            SearchItemViewType.SAVED_SEARCH_ITEM.value -> {
                SavedSearchProfileViewHolder(
                    DataBindingUtil.inflate(LayoutInflater.from(parent.context),R.layout.saved_search_profile_list_item_view, parent, false)
                )
            }
            SearchItemViewType.RECOMMENDED_PROFILE.value -> {
                RecommendedProfileViewHolder(DataBindingUtil.inflate(inflater,R.layout.item_recommended_profile,parent,false))
            }
            SearchItemViewType.ITEM_BANNER.value -> {
                ResultBannerViewHolder(DataBindingUtil.inflate(inflater,R.layout.item_viewall_banner,parent,false))
            }
            else -> {
                FreshSearchProfileViewHolder(
                    inflater.inflate(
                        R.layout.search_profile_for_tag_list_item,
                        parent,
                        false
                    )
                )
            }

        }

        // add logic for click listener here.
        return viewHolder
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is SearchProfileBaseViewHolder) {
            holder.bind(finalResultList[position].data,onProfileItemClickListener,onRemoveProfileClickListener)
        } else if (holder is RecommendedProfileViewHolder){
            holder.bind(finalResultList[position].data,onProfileItemClickListener, recommendedProfileActionListener)
        } else if (holder is ResultBannerViewHolder) {
            val bannerData = finalResultList[position].data as String
            holder.bind(bannerData == context.getString(R.string.recent_searches) && historyProfileList.size > 3, recommendedProfileActionListener,bannerData)
        }
    }

    fun setSearchedProfileList(searchedProfileList: List<Profile>?) {
        isFreshResultsShowing = true
        this.searchedProfileList.clear()
        searchedProfileList?.let {
            this.searchedProfileList.addAll(it)
            // The entire list needs to be changed when new data comes in.
        }
        createResultsListToShow()
    }


    fun showRecommendedProfiles(recommendedProfiles: List<FollowRecommendationProfile>?) {
        this.recommendedProfileList.clear()
        recommendedProfiles?.let {
            recommendedProfileList.addAll(recommendedProfiles)
        }
        if (isFreshResultsShowing.not()) {
            createResultsListToShow()
        }
    }

    fun setLastSearchedProfileList(searchedProfileList: List<Profile>?) {
        this.historyProfileList.clear()
        searchedProfileList?.let {
                this.historyProfileList.addAll(it)
                // The entire list needs to be changed when new data comes in.
        }
        createResultsListToShow()
    }


    fun clearSearchResults() {
        isFreshResultsShowing = false
        this.searchedProfileList.clear()
        // The entire list needs to be changed when new data comes in.
        createResultsListToShow()
    }

    @SuppressLint("NotifyDataSetChanged")
    fun createResultsListToShow() {
        finalResultList.clear()
        if (isFreshResultsShowing) {
            finalResultList.add(ProfileSearchResultData(SearchItemViewType.ITEM_BANNER,context.getString(R.string.top_results_text)))
            searchedProfileList.forEach {
                finalResultList.add(ProfileSearchResultData(SearchItemViewType.FRESH_SEARCH_ITEM,it))
            }
        } else {
            if (historyProfileList.isNotEmpty()) {
                finalResultList.add(ProfileSearchResultData(SearchItemViewType.ITEM_BANNER,context.getString(R.string.recent_searches)))
                historyProfileList.forEachIndexed { index, profile ->
                    if (index < 3) {
                        finalResultList.add(ProfileSearchResultData(SearchItemViewType.SAVED_SEARCH_ITEM,profile))
                    }
                }
            }
            if (recommendedProfileList.isNotEmpty()) {
                finalResultList.add(ProfileSearchResultData(SearchItemViewType.ITEM_BANNER,context.getString(R.string.profiles_you_may_know)))
                recommendedProfileList.forEach {
                    finalResultList.add(ProfileSearchResultData(SearchItemViewType.RECOMMENDED_PROFILE,it))
                }
            } else {
                finalResultList.add(ProfileSearchResultData(SearchItemViewType.ITEM_BANNER,context.getString(R.string.profiles_you_may_know)))
                finalResultList.add(ProfileSearchResultData(SearchItemViewType.RECOMMENDED_PROFILE,Any()))
                finalResultList.add(ProfileSearchResultData(SearchItemViewType.RECOMMENDED_PROFILE,Any()))
                finalResultList.add(ProfileSearchResultData(SearchItemViewType.RECOMMENDED_PROFILE,Any()))
                finalResultList.add(ProfileSearchResultData(SearchItemViewType.RECOMMENDED_PROFILE,Any()))
                finalResultList.add(ProfileSearchResultData(SearchItemViewType.RECOMMENDED_PROFILE,Any()))
                finalResultList.add(ProfileSearchResultData(SearchItemViewType.RECOMMENDED_PROFILE,Any()))
                finalResultList.add(ProfileSearchResultData(SearchItemViewType.RECOMMENDED_PROFILE,Any()))
            }

        }
        notifyDataSetChanged()
    }

    fun setOnProfileClickListener(onProfileItemClickListener: OnItemClickListener<Profile>) {
        this.onProfileItemClickListener = onProfileItemClickListener

    }

    fun setOnRemoveProfileClickListener(onRemoveProfileClickListener: OnItemClickListener<Profile>) {
        this.onRemoveProfileClickListener = onRemoveProfileClickListener
    }

    fun setRecommendedProfileActionListener(listener: RecommendedProfileActionListener) {
        this.recommendedProfileActionListener = listener
    }


    fun getIsFreshResultShowing() = isFreshResultsShowing

    override fun getItemCount(): Int {
        return finalResultList.size
    }

    override fun getItemViewType(position: Int): Int {
        return finalResultList[position].itemType.value
        }

    fun findProfilesForId(followedProfileIds: List<String>): MutableList<Profile> {
        val profiles = mutableListOf<Profile>()
        followedProfileIds.forEach {id ->
            finalResultList.firstOrNull {  (it.data is Profile && it.data.profileId == id) || (it.data is FollowRecommendationProfile && it.data.profileId == id)}?.let { result ->
                if (result.data is Profile) {
                    profiles.add(result.data)
                } else if (result.data is FollowRecommendationProfile) {
                    profiles.add(Profile(result.data._id,result.data.profileId,result.data.username,result.data.name,result.data.thumbnailUrl))
                }
            }
        }
        return profiles
    }

    enum class SearchItemViewType(val value: Int) {
        FRESH_SEARCH_ITEM(0),
        SAVED_SEARCH_ITEM(1),
        RECOMMENDED_PROFILE(2),
        ITEM_BANNER(3)
    }

}

@Keep
data class ProfileSearchResultData(val itemType : ProfileSearchListAdapter.SearchItemViewType, val data: Any)

interface RecommendedProfileActionListener {
    fun followProfile(profile : String, follow : Boolean)
    fun openViewAllSearches()
}