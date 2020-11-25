package com.rooms.ui.roomdetails

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.request.RequestOptions
import com.example.rooms_ui.R
import com.rooms.network.data.roomdetails.RoomMemberInfo

class RoomMembersViewAdapter(val context: Context, private val members : List<RoomMemberInfo>
) : RecyclerView.Adapter<RoomMembersViewAdapter.BaseViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder {
        val itemView = LayoutInflater.from(parent.context).inflate(R.layout.item_room_details_member,parent,false)
        return BaseViewHolder(itemView)
    }

    override fun getItemCount(): Int {
        return members.size
    }

    override fun onBindViewHolder(holder: BaseViewHolder, position: Int) {
        holder.setData(members[position], context)
    }

    class BaseViewHolder(val view : View) : RecyclerView.ViewHolder(view) {

        fun setData(member : RoomMemberInfo, context: Context) {
            view.findViewById<TextView>(R.id.name).text = member.firstName
            Glide.with(context).load(member.profilePicUrl)
                .transform( CenterCrop(), RoundedCorners(96))
                .into( view.findViewById(R.id.profile_icon))

        }
    }

}