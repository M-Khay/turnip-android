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
import com.rooms.network.data.roomdetails.RoomMemberInfo
import com.rooms.ui.room.roomreactions.RoomReactions
import com.rooms.ui.room.roomreactions.getInteractionDrawable
import com.rooms.util.AudioRoomCommonUtils
import kotlinx.android.synthetic.main.item_audio_lobby_audience_view.view.*
import kotlinx.android.synthetic.main.item_audio_lobby_publisher_view.view.*
import kotlinx.android.synthetic.main.item_audio_lobby_header_view.view.*


abstract class BaseViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    abstract fun bind(data: Any?)

}

open class PublisherViewHolder(
    val view: View,
    private val roomMembersViewAdapter: RoomMembersViewAdapter,
    val context: Context,
    val onItemClick: (user: RoomMemberInfo, isMuted: Boolean) -> Unit,
    val roleIconMap: Map<String, String>?
) : BaseViewHolder(view) {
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
        if (view.tag != member.agoraUid.toString().plus(member.role)) {
            view.tag = member.agoraUid.toString().plus(member.role)
            AudioRoomCommonUtils.setRoomDisplayName(
                context,
                member.role,
                member.firstName,
                view.name,
                roleIconMap
            )

            Glide.with(context).load(member.profilePicUrl)
                .transform(CircleCrop())
                .placeholder(R.drawable.ic_turnip_logo)
                .into(view.profile_icon)
        }

        view.person_view.setOnClickListener {
                onItemClick(member, member.muted)
        }

        view.user_mute_state.visibility = if (member.muted) View.VISIBLE else View.GONE
        if (member.isSpeaking()) {
            if (view.speech_indicator.visibility == View.GONE) {
                view.speech_indicator.visibility = View.VISIBLE
                view.speech_indicator.startAnimation(animation)
            }
        } else {
            view.speech_indicator.visibility = View.GONE
        }
        setUpReaction(member.interaction)
    }

    private fun setUpReaction(interaction: String?) {
        if (interaction.isNullOrEmpty() || interaction == RoomReactions.NONE.reaction) {
            view.reaction_publisher.visibility = View.GONE
            view.reaction_publisher.tag = RoomReactions.NONE.reaction
        } else if (view.reaction_publisher.tag != interaction){
            view.reaction_publisher.tag = interaction
            view.reaction_publisher.visibility = View.VISIBLE
            view.reaction_publisher.setImageResource(getInteractionDrawable(interaction))
            val animation = AnimationUtils.loadAnimation(context,R.anim.reactions_scale_animation)
            view.reaction_publisher.startAnimation(animation)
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
    private val view: View,
    private val roomMembersViewAdapter: RoomMembersViewAdapter,
    private val context: Context,
    private val onItemClick: (user: RoomMemberInfo, isMuted: Boolean) -> Unit,
    private val roleIconMap: Map<String, String>?
) : BaseViewHolder(view) {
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
        if (view.tag != member.agoraUid.toString().plus(member.role)) {
            view.tag = member.agoraUid.toString().plus(member.role)
            AudioRoomCommonUtils.setRoomDisplayName(
                context,
                member.role,
                member.firstName,
                view.name_audience,
                roleIconMap
            )

            Glide.with(context).load(member.profilePicUrl)
                .transform(CircleCrop())
                .placeholder(R.drawable.ic_turnip_logo)
                .into(view.profile_icon_audience)

        }

        view.person_view_audience.setOnClickListener {
                onItemClick(member, member.muted)
        }

        if (member.isSpeaking()) {
            if (view.speech_indicator_audienece.visibility == View.GONE) {
                view.speech_indicator_audienece.visibility = View.VISIBLE
                view.speech_indicator_audienece.startAnimation(animation)
            }
        } else {
            view.speech_indicator_audienece.visibility = View.GONE
        }
        view.hand_audience.visibility = if (member.handRaised == true)  View.VISIBLE else View.GONE
        setUpReaction(member.interaction)
    }

    private fun setUpReaction(interaction: String?) {
        if (interaction.isNullOrEmpty() || interaction == RoomReactions.NONE.reaction) {
            view.reaction_audience.visibility = View.GONE
            view.reaction_audience.tag = RoomReactions.NONE.reaction
        } else if (view.reaction_audience.tag != interaction){
            view.reaction_audience.tag = interaction
            view.reaction_audience.visibility = View.VISIBLE
            view.reaction_audience.setImageResource(getInteractionDrawable(interaction))
            val animation = AnimationUtils.loadAnimation(context,R.anim.reactions_scale_animation)
            view.reaction_audience.startAnimation(animation)
        }
    }
}

class HeaderViewHolder(
    val view: View, private val roomMembersViewAdapter: RoomMembersViewAdapter
) : BaseViewHolder(view) {

    override fun bind(data: Any?) {
        view.audience_header.text = "Audience (${roomMembersViewAdapter.getAudienceCount()})"
    }
}
