package com.rooms.ui.club

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.example.rooms_ui.R
import com.rooms.network.data.roomList.MyClubInfo
import com.rooms.util.ClubBasicInfo

class ClubProfileAdapter(
    val context: Context, val clubList: List<MyClubInfo>,
    var selectedClubId: String?, private val onClubChecked: (id: MyClubInfo?) -> Unit) : RecyclerView.Adapter<ClubProfileViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ClubProfileViewHolder {
        return ClubProfileViewHolder(
            LayoutInflater.from(parent.context)
            .inflate(R.layout.item_club_profile, parent, false))
    }

    override fun onBindViewHolder(holder: ClubProfileViewHolder, position: Int) {
        val data = clubList[position]
        holder.bind(data,context, selectedClubId == data._id, onClubChecked)
    }

    override fun getItemCount(): Int {
        return clubList.size
    }

}

class ClubProfileViewHolder(val itemView : View) : RecyclerView.ViewHolder(itemView) {

    fun bind(data: MyClubInfo, context: Context, isChecked: Boolean, onClubChecked: (id: MyClubInfo?) -> Unit) {
        itemView.findViewById<ImageView>(R.id.club_icon)?.let {
            Glide.with(context).load(data.thumbnailUrl)
                .transform(CircleCrop())
                .placeholder(gg.turnip.streamer.R.drawable.ic_profile_placeholder)
                .into(it)
        }

        itemView.findViewById<TextView>(R.id.club_name)?.let {
            it.text = data.name
        }

        val selectRadioBtn = itemView.findViewById<RadioButton>(R.id.select_check)
        selectRadioBtn.isChecked = isChecked

        itemView.setOnClickListener {
            onClubChecked(if (isChecked) null else data)
        }


    }

}

