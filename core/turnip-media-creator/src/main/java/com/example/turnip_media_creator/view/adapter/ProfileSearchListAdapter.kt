package com.example.turnip_media_creator.view.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.data.Profile
import com.example.turnip_media_creator.view.OnItemClickListener
import com.example.turnip_media_creator.view.viewholder.FreshSearchProfileViewHolder
import com.example.turnip_media_creator.view.viewholder.SearchProfileBaseViewHolder

class ProfileSearchListAdapter : RecyclerView.Adapter<SearchProfileBaseViewHolder>() {

    private var isFreshResultsShowing: Boolean = false
    private val searchedProfileList = mutableListOf<Profile>()
    private var onProfileItemClickListener: OnItemClickListener<Profile>? = null
    private var onRemoveProfileClickListener: OnItemClickListener<Profile>? = null
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SearchProfileBaseViewHolder {
        val inflater = LayoutInflater.from(parent.context)
              val viewHolder=   FreshSearchProfileViewHolder(
                    inflater.inflate(
                        R.layout.search_profile_for_tag_list_item,
                        parent,
                        false
                    )
                )
        // add logic for click listener here.
        return viewHolder
    }

    override fun onBindViewHolder(holder: SearchProfileBaseViewHolder, position: Int) {
        holder.bind(searchedProfileList[position],onProfileItemClickListener,onRemoveProfileClickListener)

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

    fun getIsFreshResultShowing() = isFreshResultsShowing

    override fun getItemCount(): Int {
        return searchedProfileList.size
    }

    override fun getItemViewType(position: Int): Int {
        return if (isFreshResultsShowing) {
            SearchItemViewType.FRESH_SEARCH_ITEM.value
        } else {
            SearchItemViewType.SAVED_SEARCH_ITEM.value
        }
    }

    enum class SearchItemViewType(val value: Int) {
        FRESH_SEARCH_ITEM(0),
        SAVED_SEARCH_ITEM(1)
    }

}