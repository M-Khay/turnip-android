package com.rooms.ui.club

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.rooms_ui.R
import com.rooms.network.data.clubdetail.About
import com.rooms.network.data.clubdetail.Banners
import com.rooms.ui.main.BaseViewHolder
import kotlinx.android.synthetic.main.leaderboard_list_item_view.view.*
import kotlinx.android.synthetic.main.sneakpeak_list_item_view.view.*

class SneakPeakAdapter(
    val context: Context,
    private var leaderboardList: About?,
    private val eventListener: SneakPeakListener
) :
    RecyclerView.Adapter<BaseViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder {
        val itemView = LayoutInflater.from(parent.context)
            .inflate(R.layout.sneakpeak_list_item_view, parent, false)
        return ClubMemberViewHolder(itemView, context, eventListener)
    }

    override fun onBindViewHolder(holder: BaseViewHolder, position: Int) {
        holder.bind(leaderboardList?.banners?.get(position))
    }

    override fun getItemCount(): Int {
        return leaderboardList?.banners?.size ?: 0
    }


    interface SneakPeakListener {
        fun onItemClicked(url: String?)
    }

    class ClubMemberViewHolder(
        val view: View, val context: Context,
        private val listener: SneakPeakListener
    ) :
        BaseViewHolder(view) {


        override fun bind(data: Any?) {
            if (data is Banners) {

                view.setOnClickListener {
                    listener.onItemClicked(data.imageCTA)
                }
                Glide.with(context).load(data.imageUrl)
                    .into(view.sneakPeakIv)
            }
        }
    }

    companion object {
        const val TAG = "ClubMembersAdapter"
    }

}