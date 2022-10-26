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
import com.rooms.network.data.clubdetail.FollowMember
import com.rooms.network.data.roomdetails.RoomMemberInfo
import com.rooms.ui.main.BaseViewHolder
import kotlinx.android.synthetic.main.item_follow_member.view.*

class ClubMembersAdapter(
    val context: Context,
    private var membersList: MutableList<FollowMember>,
    private var isOwner: Boolean,
    private val eventListener: ClubMemberEventListener
) :
    RecyclerView.Adapter<BaseViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder {
        val itemView = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_follow_member, parent, false)
        return ClubMemberViewHolder(itemView, context, isOwner, eventListener)
    }

    override fun onBindViewHolder(holder: BaseViewHolder, position: Int) {
        holder.bind(membersList[position])
    }

    override fun getItemCount(): Int {
        return membersList.size
    }

    fun updateMembersView(members:List<FollowMember>) {
        membersList.clear()
        membersList.addAll(members)
        notifyDataSetChanged()
    }

    interface ClubMemberEventListener {
        fun onItemClicked(user: FollowMember)
    }

    class ClubMemberViewHolder(
        val view: View, val context: Context,
        val isOwner: Boolean,
        private val listener: ClubMemberEventListener
    ) :
        BaseViewHolder(view) {


        override fun bind(data: Any?) {
            if (data is FollowMember) {

                view.tvUserName.text = data.name
                Glide.with(context).load(data.thumbnailUrl)
                    .error(Glide.with(context).load(R.drawable.room_member_placeholder)
                        .transform(CenterCrop(), RoundedCorners(48)))
                    .transform(CenterCrop(), RoundedCorners(48))
                    .into(view.display_pic)
                itemView.setOnClickListener {
                    listener.onItemClicked(data)
                }
            }
        }
    }

    companion object {
        const val TAG = "ClubMembersAdapter"
    }

}