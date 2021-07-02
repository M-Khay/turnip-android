package com.rooms.ui.room.details

import android.content.Context
import android.util.Log
import android.view.View
import android.view.animation.Animation
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.rooms_ui.R
import com.rooms.network.data.roomdetails.RoomMemberInfo
import com.rooms.util.RoomCommonUtils
import kotlinx.android.synthetic.main.item_audio_lobby_audience_view.view.*
import kotlinx.android.synthetic.main.item_audio_lobby_publisher_view.view.*
import kotlinx.android.synthetic.main.item_audio_lobby_publisher_view.view.*
import kotlinx.android.synthetic.main.item_audio_lobby_header_view.view.*


abstract class BaseViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
    abstract fun bind(data: Any?)

}

open class PublisherViewHolder(
    val view: View,
    val roomMembersViewAdapter: RoomMembersViewAdapter,
    val context: Context,
    val onItemClick: (
        user: RoomMemberInfo,
        x: Int, y: Int, left: Boolean, isMuted: Boolean
    ) -> Unit
) : BaseViewHolder(view) {
    override fun bind(data: Any?) {
        val roomMemberInfo = data as RoomMemberInfo

        setData(
            roomMemberInfo,
            roomMembersViewAdapter.isMuted(data.agoraUid),
            roomMembersViewAdapter.isSpeaking(
                data.agoraUid,
                roomMembersViewAdapter.audioVolumeInfo
            ),
            context,
            roomMembersViewAdapter.mItemSpeakingAnimation,
            adapterPosition
        )
    }

    fun setData(
        member: RoomMemberInfo,
        isMuted: Boolean,
        isSpeaking: Boolean,
        context: Context,
        animation: Animation,
        position: Int
    ) {
        if (view.tag != member.agoraUid.toString().plus(member.role)) {
            view.tag = member.agoraUid.toString().plus(member.role)
            RoomCommonUtils.getRoomDisplayName(
                context,
                member.role,
                member.firstName,
                view.name
            )

            Glide.with(context).load(member.profilePicUrl)
                .error(
                    Glide.with(context).load(R.drawable.ic_placeholder_room_club).transform(
                        CenterCrop(), RoundedCorners(
                            96
                        )
                    )
                )
                .transform(CenterCrop(), RoundedCorners(96))
                .into(view.profile_icon)


        }

        if (!member.host) {
            view.person_view.setOnClickListener {
                val originalPos = IntArray(2)
                view.name.getLocationInWindow(originalPos)
                val viewPeekLeft: Boolean = position % 3 != 2
                val x =
                    originalPos[0] + if (viewPeekLeft) view.name.width / 2 else -view.width / 4
                val y = originalPos[1] - 16
                Log.d(
                    RoomMembersViewAdapter.TAG,
                    "setData: position : $position isLeft : $viewPeekLeft"
                )
                onItemClick(member, x, y, viewPeekLeft, isMuted)
            }
        }else{
            view.person_view.setOnClickListener {

            }
        }

        view.user_mute_state.visibility = if (isMuted) View.VISIBLE else View.GONE
        if (isSpeaking) {
            if (view.speech_indicator.visibility == View.GONE) {
                view.speech_indicator.visibility = View.VISIBLE
                view.speech_indicator.startAnimation(animation)
            }
        } else {
            view.speech_indicator.visibility = View.GONE
        }
    }
}


class AudienceViewHolder(
    private val view: View,
    private val roomMembersViewAdapter: RoomMembersViewAdapter,
    private val context: Context,
    private val onItemClick: (
        user: RoomMemberInfo,
        x: Int, y: Int, left: Boolean, isMuted: Boolean
    ) -> Unit
) : BaseViewHolder(view) {
    override fun bind(data: Any?) {
        val roomMemberInfo = data as RoomMemberInfo

        setData(
            roomMemberInfo,
            roomMembersViewAdapter.isMuted(data.agoraUid),
            roomMembersViewAdapter.isSpeaking(
                data.agoraUid,
                roomMembersViewAdapter.audioVolumeInfo
            ),
            context,
            roomMembersViewAdapter.mItemSpeakingAnimation,
            adapterPosition
        )
    }

    private fun setData(
        member: RoomMemberInfo,
        isMuted: Boolean,
        isSpeaking: Boolean,
        context: Context,
        animation: Animation,
        position: Int
    ) {
        if (view.tag != member.agoraUid.toString().plus(member.role)) {
            view.tag = member.agoraUid.toString().plus(member.role)
            RoomCommonUtils.getRoomDisplayName(
                context,
                member.role,
                member.firstName,
                view.name_audience
            )

            Glide.with(context).load(member.profilePicUrl)
                .error(
                    Glide.with(context).load(R.drawable.ic_placeholder_room_club).transform(
                        CenterCrop(), RoundedCorners(
                            60
                        )
                    )
                )
                .transform(CenterCrop(), RoundedCorners(60))
                .into(view.profile_icon_audience)

        }

        if(!member.host) {
            view.person_view_audience.setOnClickListener {
                val originalPos = IntArray(2)
                view.name_audience.getLocationInWindow(originalPos)
                val viewPeekLeft: Boolean = position % 3 != 2
                val x =
                    originalPos[0] + if (viewPeekLeft) view.name_audience.width / 2 else -view.width / 4
                val y = originalPos[1] - 16
                Log.d(
                    RoomMembersViewAdapter.TAG,
                    "setData: position : $position isLeft : $viewPeekLeft"
                )
                onItemClick(member, x, y, viewPeekLeft, isMuted)
            }
        }

        // Audience is always in mute state
        view.user_mute_state_audience.visibility = View.VISIBLE
        if (isSpeaking) {
            if (view.speech_indicator_audienece.visibility == View.GONE) {
                view.speech_indicator_audienece.visibility = View.VISIBLE
                view.speech_indicator_audienece.startAnimation(animation)
            }
        } else {
            view.speech_indicator_audienece.visibility = View.GONE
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
