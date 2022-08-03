package com.rooms.ui.club

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.example.rooms_ui.R
import com.rooms.util.ClubBasicInfo

class ClubProfileAdapter(val context: Context,val clubList : List<ClubBasicInfo>, var selectedClubId : String?) : RecyclerView.Adapter<ClubProfileViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ClubProfileViewHolder {
        return ClubProfileViewHolder(
            LayoutInflater.from(parent.context)
            .inflate(R.layout.item_club_profile, parent, false))
    }

    override fun onBindViewHolder(holder: ClubProfileViewHolder, position: Int) {
        val data = clubList[position]
        holder.bind(data,context, selectedClubId == data.id, ::onClubChecked)
    }

    override fun getItemCount(): Int {
        return clubList.size
    }

    private fun onClubChecked(id : String) {
        selectedClubId = id
        notifyDataSetChanged()
    }

}

class ClubProfileViewHolder(val itemView : View) : RecyclerView.ViewHolder(itemView) {

    fun bind(data: ClubBasicInfo, context: Context, isChecked: Boolean, onClubChecked: (id: String) -> Unit) {
        itemView.findViewById<ImageView>(R.id.club_icon)?.let {
            Glide.with(context).load(data.thumbnail)
                .transform(CircleCrop())
                .into(it)
        }

        itemView.findViewById<TextView>(R.id.club_name)?.let {
            it.text = data.name
        }

        itemView.findViewById<CheckBox>(R.id.select_check)?.let {
            it.isChecked = isChecked
            it.setOnCheckedChangeListener { buttonView, checked ->
            if (checked) {
                onClubChecked(data.id)
            }}
        }

    }

}

