package com.rooms.ui.club

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.rooms_ui.R
import com.rooms.network.data.clubdetail.Boards
import com.rooms.network.data.clubdetail.LeaderBoard
import com.rooms.ui.main.BaseViewHolder
import kotlinx.android.synthetic.main.leaderboard_hashtag_list_item_view.view.*
import kotlinx.android.synthetic.main.leaderboard_list_item_view.view.*

class LeaderboardHashtagAdapter(
    val context: Context,
    private var leaderboardList: LeaderBoard?,
    private val eventListener: HashtagClickListener
) :
    RecyclerView.Adapter<LeaderboardHashtagAdapter.HashtagViewHolder>() {
    private var selectedPosition = 0

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HashtagViewHolder {
        val itemView = LayoutInflater.from(parent.context)
            .inflate(R.layout.leaderboard_hashtag_list_item_view, parent, false)
        return HashtagViewHolder(itemView, context, eventListener)
    }

    override fun onBindViewHolder(holder: HashtagViewHolder, position: Int) {
        holder.bind(leaderboardList?.boards?.get(position),selectedPosition == position)
        holder.itemView.setOnClickListener {
            eventListener.onItemClicked(position)
            selectedPosition = position
            notifyDataSetChanged()
        }
    }

    override fun getItemCount(): Int {
        return leaderboardList?.boards?.size ?: 0
    }


    interface HashtagClickListener {
        fun onItemClicked(position: Int)
    }

    class HashtagViewHolder(
        val view: View, val context: Context,
        private val listener: HashtagClickListener
    ) : RecyclerView.ViewHolder(view)  {


         fun bind(data: Any?,isSelected: Boolean) {
            if (data is Boards) {
                view.hashtag.text = data.title
                view.hashtag.isSelected= isSelected

            }
        }
    }

    companion object {
        const val TAG = "ClubMembersAdapter"
    }

}