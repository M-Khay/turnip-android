package com.rooms.ui.profile.search.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View.OnClickListener
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.rooms_ui.R
import com.rooms.network.data.profile.Profile
import com.rooms.ui.zap.adapter.OnItemClickListener

class ProfileSearchListAdapter : RecyclerView.Adapter<SearchProfileBaseViewHolder>() {

    private val searchedProfileList = mutableListOf<Profile>()
    private var onProfileItemClickListener: OnItemClickListener<Profile>?  = null
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SearchProfileBaseViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val viewHolder: SearchProfileBaseViewHolder = SearchProfileViewHolder(
            inflater.inflate(
                R.layout.search_profile_list_item_view,
                parent,
                false
            )
        )
        // add logic for click listener here.
        return viewHolder
    }

    override fun onBindViewHolder(holder: SearchProfileBaseViewHolder, position: Int) {
        holder.bind(searchedProfileList[position])
        holder.itemView.setOnClickListener {
            onProfileItemClickListener?.onItemClick(it,position,searchedProfileList[position])
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    fun setSearchedProfileList(searchedProfileList: List<Profile>?) {
        searchedProfileList?.let {
            this.searchedProfileList.clear()
            this.searchedProfileList.addAll(it)
            // The entire list needs to be changed when new data comes in.
            notifyDataSetChanged()
        }
    }

    fun clearSearchResults(){
        this.searchedProfileList.clear()
        // The entire list needs to be changed when new data comes in.
        notifyDataSetChanged()
    }

    fun setOnProfileClickListener(setOnProfileItemClickListener: OnItemClickListener<Profile>){
        this.onProfileItemClickListener =  setOnProfileItemClickListener

    }

    override fun getItemCount(): Int {
        return searchedProfileList.size
    }


}