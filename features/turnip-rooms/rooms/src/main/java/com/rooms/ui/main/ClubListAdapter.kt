package com.rooms.ui.main

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.example.rooms_ui.R
import com.rooms.network.data.roomhome.Club


class ClubListAdapter(
    val context: Context,
    private var clubList: MutableList<Club>,
    private val clubListItemSelectedListener: ClubListItemSelectedListener
) : RecyclerView.Adapter<ClubListBaseViewHolder>() {
    interface ClubListItemSelectedListener {
        fun onClubSelected(clubSelected: ClubSelected?)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ClubListBaseViewHolder {

        return ClubListItemViewHolder(
            DataBindingUtil.inflate(LayoutInflater.from(context),R.layout.fragment_room_list_club_item_view, parent, false)) {
            clubListItemSelectedListener.onClubSelected(it)
        }
    }

    override fun onBindViewHolder(holder: ClubListBaseViewHolder, position: Int) {
        holder.bind(clubList[position],position)
    }

    override fun getItemCount(): Int {
        return clubList.size
    }

    fun onUpdatedClubList(clubsList: MutableList<Club>) {
        with(clubList) {
            clear()
            addAll(clubsList)
        }
        notifyDataSetChanged()
    }


}

data class ClubSelected(
    val _id: String
)