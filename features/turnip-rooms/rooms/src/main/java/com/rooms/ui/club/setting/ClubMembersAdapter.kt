package com.rooms.ui.club.setting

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
import com.rooms.ui.main.BaseViewHolder
import com.rooms.util.AudioRoomCommonUtils
import kotlinx.android.synthetic.main.item_members_list_view.view.*

class ClubMembersAdapter(
    val context: Context,
    private var membersList: MutableList<RoomMemberInfo>,
    private var isOwner: Boolean,
    private val eventListener: ClubMemberEventListener
) :
    RecyclerView.Adapter<BaseViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder {
        val itemView = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_members_list_view, parent, false)
        return ClubMemberViewHolder(itemView, context, isOwner, eventListener)
    }

    override fun onBindViewHolder(holder: BaseViewHolder, position: Int) {
        holder.bind(membersList[position])
    }

    override fun getItemCount(): Int {
        return membersList.size
    }

    fun updateMembersView(members: MutableList<RoomMemberInfo>) {
        membersList.clear()
        membersList.addAll(members)
        notifyDataSetChanged()
    }

    interface ClubMemberEventListener {
        fun onOptionsClicked(user: RoomMemberInfo)
    }

    class ClubMemberViewHolder(
        val view: View, val context: Context,
        val isOwner: Boolean,
        private val listener: ClubMemberEventListener
    ) :
        BaseViewHolder(view) {


        override fun bind(data: Any?) {
            if (data is RoomMemberInfo) {

                view.speaker_state.visibility = View.GONE

                AudioRoomCommonUtils.setRoomDisplayName(
                    context,
                    data.role,
                    data.firstName,
                    view.tvUserName,
                    null
                )
                if (AudioRoomCommonUtils.isOwner(data.role) || (!isOwner && AudioRoomCommonUtils.isAdmin(data.role))) {
                    view.remove.visibility = View.GONE
                } else {
                    view.remove.setOnClickListener {
                        listener.onOptionsClicked(user = data)
                    }
                }
                Glide.with(context).load(data.profilePicUrl)
                    .error(Glide.with(context).load(R.drawable.room_member_placeholder)
                        .transform(CenterCrop(), RoundedCorners(48)))
                    .transform(CenterCrop(), RoundedCorners(48))
                    .into(view.display_pic)
            }
        }
    }

    companion object {
        const val TAG = "ClubMembersAdapter"
    }

}