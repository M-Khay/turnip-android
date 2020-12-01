package com.rooms.ui.roomdetails

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.rooms_ui.R
import com.rooms.network.data.roomdetails.RoomMemberInfo
import kotlinx.android.synthetic.main.item_room_details_member.view.*

class RoomMembersViewAdapter(val context: Context, private val members : MutableList<RoomMemberInfo>, private val muteStatusInfo : MutableMap<Int,Boolean>
) : RecyclerView.Adapter<RoomMembersViewAdapter.BaseViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder {
        val itemView = LayoutInflater.from(parent.context).inflate(R.layout.item_room_details_member,parent,false)
        return BaseViewHolder(itemView)
    }

    fun updateMuteStatusInfo(muteInfo : Map<Int,Boolean>) {
        with(muteStatusInfo) {
            clear()
            putAll(muteInfo)
        }
        notifyDataSetChanged()
    }

    fun updateMembersView(memberList: List<RoomMemberInfo>) {
        with(members) {
            clear()
            addAll(memberList)
        }
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int {
        return members.size
    }

    private fun isMuted(id : Int): Boolean {
        return muteStatusInfo.containsKey(id) && muteStatusInfo[id] ?: false
    }

    override fun onBindViewHolder(holder: BaseViewHolder, position: Int) {
        val data = members[position]
        holder.setData(data, isMuted(data.agoraUid),context)
    }

    class BaseViewHolder(val view : View) : RecyclerView.ViewHolder(view) {

        fun setData(member : RoomMemberInfo, isMuted : Boolean, context: Context) {
            view.name.text = if (member.host) context.resources.getString(R.string.room_details_host_name,member.firstName) else member.firstName
            Glide.with(context).load(member.profilePicUrl)
                .error(Glide.with(context).load(R.drawable.room_member_placeholder).transform(CenterCrop(), RoundedCorners(96)))
                .transform( CenterCrop(), RoundedCorners(96))
                .into( view.profile_icon)
            view.user_mute_state.visibility = if (isMuted) View.VISIBLE else View.GONE

        }
    }

}