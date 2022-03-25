package com.rooms.ui.room.polls.response

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.example.rooms_ui.R
import com.rooms.network.data.poll.PollUserData
import com.rooms.network.data.roomdetails.RoomMemberInfo

class PollResponseAdapter(
    val context: Context,
    val members: List<PollUserData>
) : RecyclerView.Adapter<PollResponseAdapter.ResponseViewHolder>(){

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ResponseViewHolder {
        val itemView = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_list_poll_user_response, parent, false)
        return ResponseViewHolder(itemView,context)
    }

    override fun onBindViewHolder(holder: ResponseViewHolder, position: Int) {
        holder.onBind(members[position])
    }

    override fun getItemCount() = members.size


    class ResponseViewHolder(
        val view: View,
        val context: Context
    ) : RecyclerView.ViewHolder(view) {

        fun onBind(roomMemberInfo: PollUserData) {
            Glide.with(context)
                .load(roomMemberInfo.profilePic)
                .transform(CircleCrop())
                .placeholder(R.drawable.ic_placeholder_room_club)
                .into(view.findViewById(R.id.display_pic))

            view.findViewById<TextView>(R.id.tvUserName).text = roomMemberInfo.name
        }
    }
}