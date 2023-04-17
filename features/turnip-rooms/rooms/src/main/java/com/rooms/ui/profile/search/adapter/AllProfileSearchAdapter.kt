package com.rooms.ui.profile.search.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.rooms_ui.R
import com.rooms.network.data.profile.Profile

class AllProfileSearchAdapter(val context : Context, val list : List<Profile>) : RecyclerView.Adapter<SearchProfileBaseViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SearchProfileBaseViewHolder {
        return   SavedSearchProfileViewHolder(
            LayoutInflater.from(parent.context).inflate(
                R.layout.saved_search_profile_list_item_view,
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int {
        return list.size
    }

    override fun onBindViewHolder(holder: SearchProfileBaseViewHolder, position: Int) {
        holder.bind(list[position],null,null)
    }

}