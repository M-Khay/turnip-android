package com.rooms.ui.settings.adapter

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.ItemMembersListViewBinding
import com.rooms.network.data.roomdetails.RoomMemberInfo
import com.rooms.util.AudioRoomCommonUtils
import com.turnipstyle.adapter.BaseViewHolder

class AudioRoomMembersListAdapter(
    val context: Context,
    private val isOwner: Boolean,
    private var activeMemberList: MutableList<RoomMemberInfo>,
    private var inactiveMemberList: MutableList<RoomMemberInfo>,
    private val muteStatusInfo: MutableMap<Int, Boolean>,
    private val eventListener : MemberListEventListener

) : RecyclerView.Adapter<BaseViewHolder>() {


    private fun isMuted(id : Int): Boolean {
        return muteStatusInfo.containsKey(id) && muteStatusInfo[id] ?: false
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder {
        when (viewType) {
            ViewType.ACTIVE_MEMBER.value -> {
                val itemView = DataBindingUtil.inflate<ItemMembersListViewBinding>(LayoutInflater.from(parent.context),R.layout.item_members_list_view, parent, false)
                return MemberViewHolder(itemView, true, context, isOwner, eventListener, ::isMuted)
            }
            ViewType.HOST.value -> {
                val itemView = DataBindingUtil.inflate<ItemMembersListViewBinding>(LayoutInflater.from(parent.context),R.layout.item_members_list_view, parent, false)
                return HostViewHolder(itemView, context)
            }
            ViewType.ACTIVE_TAG.value -> {
                val itemView = LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_member_tag, parent, false)
                return TagViewHolder(itemView, true, context)
            }
            ViewType.OTHER_TAG.value -> {
                val itemView = LayoutInflater.from(parent.context)
                    .inflate(R.layout.item_member_tag, parent, false)
                return TagViewHolder(itemView, false, context)
            }
            else -> {
                val itemView = DataBindingUtil.inflate<ItemMembersListViewBinding>(LayoutInflater.from(parent.context),R.layout.item_members_list_view, parent, false)
                return MemberViewHolder(itemView, false, context, isOwner,eventListener, ::isMuted)
            }

        }

    }

    override fun getItemCount(): Int {
        var count = 1 + activeMemberList.size
        if (inactiveMemberList.isNotEmpty()) {
            count += inactiveMemberList.size + 1
        }
        return count
    }

    override fun onBindViewHolder(holder: BaseViewHolder, position: Int) {
        when (holder) {
            is MemberViewHolder -> {
                val activeMembers = activeMemberList.size
                holder.bind(if (position <= activeMembers) activeMemberList[position-1] else inactiveMemberList[position-activeMembers-2])
            }
            is HostViewHolder -> {
                holder.bind(activeMemberList[0])
            }
            is TagViewHolder -> {
                holder.bind(if (position == 0) activeMemberList.size else inactiveMemberList.size)
            }
            else -> {
                holder.bind(null)
            }
        }
    }

    override fun getItemViewType(position: Int): Int {
        val lastIndexActiveMember = activeMemberList.size
        val value = when {
            position == 0 -> ViewType.ACTIVE_TAG.value
            position == 1 -> ViewType.HOST.value
            position <= lastIndexActiveMember -> ViewType.ACTIVE_MEMBER.value
            position == lastIndexActiveMember + 1 -> ViewType.OTHER_TAG.value
            else -> ViewType.INACTIVE_MEMBER.value
        }
        Log.d(TAG, "getItemViewType: position $position value $value")
        return value
    }

    fun updateMembersView(
        activeMembers: List<RoomMemberInfo>,
        inactiveMembers: List<RoomMemberInfo>
    ) {
        activeMemberList.clear()
        activeMemberList.addAll(activeMembers)
        inactiveMemberList.clear()
        inactiveMemberList.addAll(inactiveMembers)
        notifyDataSetChanged()
    }

    fun updateSpeakerStatus(userAudioState: Map<Int, Boolean>) {
        with(muteStatusInfo) {
            clear()
            putAll(userAudioState)
        }
        notifyDataSetChanged()
    }

    enum class ViewType(val value: Int) {
        ACTIVE_TAG(0),
        HOST(1),
        ACTIVE_MEMBER(2),
        OTHER_TAG(3),
        INACTIVE_MEMBER(4)
    }

    class MemberViewHolder(
        val binding: ItemMembersListViewBinding, val isActive: Boolean, val context: Context,
        val isOwner: Boolean,
        private val listener: MemberListEventListener, val isMuted: (id : Int) -> Boolean) :
        BaseViewHolder(binding.root) {

        override fun bind(data: Any?) {

            if (data is RoomMemberInfo) {

                if (AudioRoomCommonUtils.isOwner(data.role) || (!isOwner && AudioRoomCommonUtils.isAdmin(data.role))) {
                    binding.remove.visibility = View.GONE
                } else {
                    binding.remove.setOnClickListener {
//                        listener.onOptionsClicked(user = data)
                        listener.onRemoveMember(user = data)

                    }
                }
//                view.remove.setOnClickListener {
//                    listener.onRemoveMember(user = data)
//                }
                if (isActive) {
                    val isMicEnabled = !isMuted(data.agoraUid)
                    binding.speakerState.isActivated = isMicEnabled
                    binding.speakerState.setOnClickListener {
                        if (isMicEnabled) {
                            listener.onMuteUser(user = data)
                        }
                    }
                } else {
                    binding.speakerState.visibility = View.GONE
                }

                binding.tvUserName.text = data.firstName

                Glide.with(context).load(data.profilePicUrl)
                    .error(Glide.with(context).load(R.drawable.room_member_placeholder)
                        .transform(CenterCrop(), RoundedCorners(48)))
                    .transform(CenterCrop(), RoundedCorners(48))
                    .into(binding.displayPic)
            }
        }
    }

    class TagViewHolder(val view: View, val isActive: Boolean, val context: Context) :
        BaseViewHolder(view) {
        override fun bind(data: Any?) {
            if (data is Int) {
                view.findViewById<TextView>(R.id.list_tag).text = if(isActive) "Active ($data)" else "Members ($data)"
            }
        }
    }

    class HostViewHolder(val binding: ItemMembersListViewBinding, val context: Context) : BaseViewHolder(binding.root) {
        override fun bind(data: Any?) {
            if (data is RoomMemberInfo) {
                binding.tvUserName.text = context.getString(R.string.member_host_tag,data.firstName)
                Glide.with(context).load(data.profilePicUrl)
                    .error(Glide.with(context).load(R.drawable.room_member_placeholder)
                        .transform(CenterCrop(), RoundedCorners(48)))
                    .transform(CenterCrop(), RoundedCorners(48))
                    .into(binding.displayPic)
                binding.speakerState.visibility = View.GONE
                binding.remove.visibility = View.GONE
            }
        }
    }

    interface MemberListEventListener {
        fun onRemoveMember(user : RoomMemberInfo)
        fun onMuteUser(user: RoomMemberInfo)
    }

    companion object {
        const val TAG = "MembersListAdapter"
    }
}