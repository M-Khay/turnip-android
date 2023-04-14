package com.rooms.ui.profile.search.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.rooms_ui.R
import com.rooms.network.data.profile.Profile
import com.rooms.network.data.search.FollowRecommendationProfile
import com.rooms.ui.zap.adapter.OnItemClickListener

class ProfileSearchListAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var isFreshResultsShowing: Boolean = false
    private val searchedProfileList = mutableListOf<Profile>()
    private val recommendedProfileList = mutableListOf<FollowRecommendationProfile>()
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
                    inflater.inflate(
                        R.layout.saved_search_profile_list_item_view,
                        parent,
                        false
                    )
                )
            }
            SearchItemViewType.RECOMMENDED_PROFILE.value -> {
                RecommendedProfileViewHolder(inflater.inflate(R.layout.item_recommended_profile,parent,false))
            }
            else -> {
                FreshSearchProfileViewHolder(
                    inflater.inflate(
                        R.layout.fresh_search_profile_list_item_view,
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
            holder.bind(searchedProfileList[position],onProfileItemClickListener,onRemoveProfileClickListener)
        } else if (holder is RecommendedProfileViewHolder){
            holder.bind(recommendedProfileList[position],onProfileItemClickListener, recommendedProfileActionListener)
        }

    }

    @SuppressLint("NotifyDataSetChanged")
    fun setSearchedProfileList(searchedProfileList: List<Profile>?) {
        isFreshResultsShowing = true
        searchedProfileList?.let {
            this.searchedProfileList.clear()
            this.searchedProfileList.addAll(it)
            // The entire list needs to be changed when new data comes in.
            notifyDataSetChanged()
        }
    }


    @SuppressLint("NotifyDataSetChanged")
    fun showRecommendedProfiles(recommendedProfiles: List<FollowRecommendationProfile>?) {
        recommendedProfiles?.let {
            this.recommendedProfileList.clear()
            recommendedProfileList.addAll(recommendedProfiles)
            notifyDataSetChanged()
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    fun setLastSearchedProfileList(searchedProfileList: List<Profile>?) {
        searchedProfileList?.let {
            if (!isFreshResultsShowing) {
                this.searchedProfileList.clear()
                this.searchedProfileList.addAll(it)
                // The entire list needs to be changed when new data comes in.
                notifyDataSetChanged()
            }
        }
    }


    fun clearSearchResults() {
        isFreshResultsShowing = false
        this.searchedProfileList.clear()
        // The entire list needs to be changed when new data comes in.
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
        return if (searchedProfileList.isEmpty()) recommendedProfileList.size else searchedProfileList.size
    }

    override fun getItemViewType(position: Int): Int {
        return if (searchedProfileList.isEmpty()) {
            SearchItemViewType.RECOMMENDED_PROFILE.value
        } else if (isFreshResultsShowing) {
                SearchItemViewType.FRESH_SEARCH_ITEM.value
            } else {
                SearchItemViewType.SAVED_SEARCH_ITEM.value
            }
        }

    enum class SearchItemViewType(val value: Int) {
        FRESH_SEARCH_ITEM(0),
        SAVED_SEARCH_ITEM(1),
        RECOMMENDED_PROFILE(2)
    }

}

interface RecommendedProfileActionListener {
    fun followProfile(profile : String, follow : Boolean)
}