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
import com.turnipstyle.adapter.BaseViewHolder
import kotlinx.android.synthetic.main.leaderboard_list_item_view.view.*

class LeaderboardAdapter(
    val context: Context,
    private var leaderboardList: LeaderBoard?,
    private val eventListener: LeaderboardEventListener
) :
    RecyclerView.Adapter<BaseViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder {
        val itemView = LayoutInflater.from(parent.context)
            .inflate(R.layout.leaderboard_list_item_view, parent, false)
        return ClubMemberViewHolder(itemView, context, eventListener)
    }

    override fun onBindViewHolder(holder: BaseViewHolder, position: Int) {
        holder.bind(leaderboardList?.boards?.get(position))
    }

    override fun getItemCount(): Int {
        return leaderboardList?.boards?.size ?: 0
    }


    interface LeaderboardEventListener {
        fun onItemClicked(url: String)
    }

    class ClubMemberViewHolder(
        val view: View, val context: Context,
        private val listener: LeaderboardEventListener
    ) :
        BaseViewHolder(view) {


        override fun bind(data: Any?) {
            if (data is Boards) {

                view.setOnClickListener {
                    listener.onItemClicked(data.imageUrl)
                }
                Glide.with(context).load(data.imageUrl)
                    .into(view.leadboardIv)


            }
        }
    }

    companion object {
        const val TAG = "ClubMembersAdapter"
    }

}