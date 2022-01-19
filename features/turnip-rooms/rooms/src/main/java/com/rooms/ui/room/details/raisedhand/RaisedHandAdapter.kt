package com.rooms.ui.room.details.raisedhand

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
import com.rooms.network.data.roomdetails.RoomMemberInfo

class RaisedHandAdapter(val context: Context,
                        val members : List<RoomMemberInfo>,
                        val isMod : Boolean,
                        private val itemClickListener: ItemClickListener) : RecyclerView.Adapter<RaisedHandAdapter.MemberViewHolder>(){

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MemberViewHolder {
        val itemView = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_raise_hand_option, parent, false)
        return MemberViewHolder(itemView,context, isMod, itemClickListener)
    }

    override fun onBindViewHolder(holder: MemberViewHolder, position: Int) {
        holder.onBind(members[position])
    }

    override fun getItemCount() = members.size


    class MemberViewHolder(
        val view: View,
        val context: Context,
        val isMod: Boolean,
        private val itemClickListener: ItemClickListener
    ) : RecyclerView.ViewHolder(view) {

        fun onBind(roomMemberInfo: RoomMemberInfo) {
            Glide.with(context)
                .load(roomMemberInfo.profilePicUrl)
                .transform(CircleCrop())
                .placeholder(R.drawable.ic_placeholder_room_club)
                .into(view.findViewById(R.id.display_pic))

            view.findViewById<TextView>(R.id.tvUserName).text =
                context.getString(R.string.first_name_last_name, roomMemberInfo.firstName,roomMemberInfo.lastName)

            val speakerIcon = view.findViewById<ImageView>(R.id.make_speaker_icon)
            if (isMod) {
                speakerIcon.isSelected = false
                speakerIcon.setOnClickListener {
                    val nextState = roomMemberInfo.publisher.not()
                    speakerIcon.isSelected = nextState
                    itemClickListener.makeSpeakerClicked(roomMemberInfo)
                    roomMemberInfo.publisher = nextState
                }
            } else {
                speakerIcon.visibility = View.GONE
            }
        }
    }

    interface ItemClickListener {
        fun makeSpeakerClicked(roomMemberInfo: RoomMemberInfo)
    }
}