package com.rooms.ui.zap.adapter

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.rooms_ui.R
import gg.turnip.auth.network.data.UserInterestObject
import kotlinx.android.synthetic.main.user_interest_list_item.view.*

class UserSelectedInterestListAdapter(
    val userSelectedInterestList: MutableList<UserInterestObject> = emptyList<UserInterestObject>().toMutableList()
) :
    RecyclerView.Adapter<UserSelectedInterestListAdapter.UserSelectedInterestItemViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserSelectedInterestListAdapter.UserSelectedInterestItemViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val view = inflater.inflate(
            com.example.rooms_ui.R.layout.user_selected_interest_list_item,
            parent,
            false
        )
        return UserSelectedInterestItemViewHolder(view)
    }

    override fun getItemCount(): Int {
        return userSelectedInterestList.size?:0

    }

    fun setUserSelectedInterestList(list: List<UserInterestObject>){
        userSelectedInterestList.clear()
        userSelectedInterestList.addAll(list)
        notifyDataSetChanged()
    }


    override fun onBindViewHolder(holder: UserSelectedInterestItemViewHolder, position: Int) {
        holder.bind(
            userSelectedInterestList?.get(position),
            position
        )
    }
    class UserSelectedInterestItemViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {

        fun bind(
            data: UserInterestObject?,
            position: Int
        ) {
//            itemView.addInterestCTA.visibility = View.GONE
            itemView.interestTV.text = data?.name
            Glide.with(itemView.context).load(data?.imageUrl).into(itemView.interestIv)

        }
    }
}