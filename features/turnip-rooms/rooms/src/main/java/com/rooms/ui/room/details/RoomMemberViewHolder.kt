package com.rooms.ui.room.details

import android.content.Context
import android.view.View
import android.view.animation.Animation
import android.view.animation.AnimationUtils
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CircleCrop
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.ItemAudioLobbyAudienceViewBinding
import com.example.rooms_ui.databinding.ItemAudioLobbyPublisherViewBinding
import com.rooms.network.data.roomdetails.RoomMemberInfo
import com.rooms.ui.room.roomreactions.RoomReactions
import com.rooms.ui.room.roomreactions.getInteractionDrawable
import com.rooms.util.AudioRoomCommonUtils


abstract class BaseViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    abstract fun bind(data: Any?)

}

open class PublisherViewHolder(
    val binding: ItemAudioLobbyPublisherViewBinding,
    private val roomMembersViewAdapter: RoomMembersViewAdapter,
    val context: Context,
    val onItemClick: (user: RoomMemberInfo, isMuted: Boolean) -> Unit,
    val roleIconMap: Map<String, String>?
) : BaseViewHolder(binding.root) {
    override fun bind(data: Any?) {
        val roomMemberInfo = data as RoomMemberInfo

        setData(
            roomMemberInfo,
            context,
            roomMembersViewAdapter.mItemSpeakingAnimation
        )
    }

    private fun setData(
        member: RoomMemberInfo,
        context: Context,
        animation: Animation
    ) {
        if (binding.root.tag != member.agoraUid.toString().plus(member.role)) {
            binding.root.tag = member.agoraUid.toString().plus(member.role)
            AudioRoomCommonUtils.setRoomDisplayName(
                context,
                member.role,
                member.firstName,
                binding.name,
                roleIconMap
            )

            Glide.with(context).load(member.profilePicUrl)
                .transform(CircleCrop())
                .placeholder(R.drawable.ic_turnip_logo)
                .into(binding.profileIcon)
        }

        binding.personView.setOnClickListener {
                onItemClick(member, member.muted)
        }

        binding.userMuteState.visibility = if (member.muted) View.VISIBLE else View.GONE
        if (member.isSpeaking()) {
            if (binding.speechIndicator.visibility == View.GONE) {
                binding.speechIndicator.visibility = View.VISIBLE
                binding.speechIndicator.startAnimation(animation)
            }
        } else {
            binding.speechIndicator.visibility = View.GONE
        }
        setUpReaction(member.interaction)
    }

    private fun setUpReaction(interaction: String?) {
        if (interaction.isNullOrEmpty() || interaction == RoomReactions.NONE.reaction) {
            binding.reactionPublisher.visibility = View.GONE
            binding.reactionPublisher.tag = RoomReactions.NONE.reaction
        } else if (binding.reactionPublisher.tag != interaction){
            binding.reactionPublisher.tag = interaction
            binding.reactionPublisher.visibility = View.VISIBLE
            binding.reactionPublisher.setImageResource(getInteractionDrawable(interaction))
            val animation = AnimationUtils.loadAnimation(context,R.anim.reactions_scale_animation)
            binding.reactionPublisher.startAnimation(animation)
        }
    }
}

class AudienceCounterViewHolder(
    private val view: View,
    private val context: Context,
    val adapter: RoomMembersViewAdapter
    ) : BaseViewHolder(view) {

    override fun bind(data: Any?) {
        view.findViewById<TextView>(R.id.count).text  = "+${adapter.getCollapsedItemsCount()} "
    }

}


class AudienceViewHolder(
    private val binding: ItemAudioLobbyAudienceViewBinding,
    private val roomMembersViewAdapter: RoomMembersViewAdapter,
    private val context: Context,
    private val onItemClick: (user: RoomMemberInfo, isMuted: Boolean) -> Unit,
    private val roleIconMap: Map<String, String>?
) : BaseViewHolder(binding.root) {
    override fun bind(data: Any?) {
        val roomMemberInfo = data as RoomMemberInfo

        setData(
            roomMemberInfo,
            context,
            roomMembersViewAdapter.mItemSpeakingAnimation
        )
    }

    private fun setData(
        member: RoomMemberInfo,
        context: Context,
        animation: Animation
    ) {
        if (binding.root.tag != member.agoraUid.toString().plus(member.role)) {
            binding.root.tag = member.agoraUid.toString().plus(member.role)
            AudioRoomCommonUtils.setRoomDisplayName(
                context,
                member.role,
                member.firstName,
                binding.nameAudience,
                roleIconMap
            )

            Glide.with(context).load(member.profilePicUrl)
                .transform(CircleCrop())
                .placeholder(R.drawable.ic_turnip_logo)
                .into(binding.profileIconAudience)

        }

        binding.personViewAudience.setOnClickListener {
                onItemClick(member, member.muted)
        }

        if (member.isSpeaking()) {
            if (binding.speechIndicatorAudienece.visibility == View.GONE) {
                binding.speechIndicatorAudienece.visibility = View.VISIBLE
                binding.speechIndicatorAudienece.startAnimation(animation)
            }
        } else {
            binding.speechIndicatorAudienece.visibility = View.GONE
        }
        binding.handAudience.visibility = if (member.handRaised == true)  View.VISIBLE else View.GONE
        setUpReaction(member.interaction)
    }

    private fun setUpReaction(interaction: String?) {
        if (interaction.isNullOrEmpty() || interaction == RoomReactions.NONE.reaction) {
            binding.reactionAudience.visibility = View.GONE
            binding.reactionAudience.tag = RoomReactions.NONE.reaction
        } else if (binding.reactionAudience.tag != interaction){
            binding.reactionAudience.tag = interaction
            binding.reactionAudience.visibility = View.VISIBLE
            binding.reactionAudience.setImageResource(getInteractionDrawable(interaction))
            val animation = AnimationUtils.loadAnimation(context,R.anim.reactions_scale_animation)
            binding.reactionAudience.startAnimation(animation)
        }
    }
}

class HeaderViewHolder(
    val view: View, private val roomMembersViewAdapter: RoomMembersViewAdapter
) : BaseViewHolder(view) {

    override fun bind(data: Any?) {
        view.findViewById<TextView>(R.id.audience_header).text = "Audience (${roomMembersViewAdapter.getAudienceCount()})"
    }
}
