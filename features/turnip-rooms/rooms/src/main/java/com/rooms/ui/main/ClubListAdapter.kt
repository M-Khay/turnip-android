package com.rooms.ui.main

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.rooms_ui.R
import com.rooms.network.data.roomhome.Club


class ClubListAdapter(
    val context: Context,
    private val clubList: List<Club>,
    private val clubListItemSelectedListener: ClubListItemSelectedListener
) : RecyclerView.Adapter<BaseViewHolder>() {
    interface ClubListItemSelectedListener {
        fun onClubSelected(roomSelected: ClubSelected?)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder {
        return ClubListItemViewHolder(
            LayoutInflater.from(context).inflate(R.layout.fragment_room_list_club_item_view, parent, false)) {
            clubListItemSelectedListener.onClubSelected(it)
        }
    }

    override fun onBindViewHolder(holder: BaseViewHolder, position: Int) {
        holder.bind(clubList[position])
    }

    override fun getItemCount(): Int {
        return clubList.size
    }


}

data class ClubSelected(
    val _id: String
)