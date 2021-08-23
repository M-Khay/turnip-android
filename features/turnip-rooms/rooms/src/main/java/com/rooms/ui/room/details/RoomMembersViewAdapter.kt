package com.rooms.ui.room.details

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.animation.AlphaAnimation
import android.view.animation.Animation
import android.view.animation.AnimationSet
import android.view.animation.ScaleAnimation
import androidx.annotation.Keep
import androidx.recyclerview.widget.RecyclerView
import com.example.rooms_ui.R
import com.rooms.network.data.roomdetails.RoomMemberInfo
import com.rooms.util.RoomCommonUtils

private const val SOUND_THRESHOLD_FOR_SPEECH_INDICATOR = 20

class RoomMembersViewAdapter    (
    val context: Context,
    private val members: MutableList<RoomMembersInfoWithViewType>,
    private var muteStatusInfo: Map<Int, Boolean>?,
    var audioVolumeInfo: Map<Int, Int>?,
    val selfUID: Int,
    private val listener: RoomMemberEventListener?
) : RecyclerView.Adapter<BaseViewHolder>() {

    val mItemSpeakingAnimation = getItemAnimation()
    private var hasAudience: Boolean = false
    private var audienceCount : Int? = null

    fun updateAudioInfo(muteInfo: Map<Int, Boolean>, volumeInfo: Map<Int, Int>) {
        if (muteStatusInfo != muteInfo) {
            muteStatusInfo = muteInfo
            members.updateMuteState(muteInfo)
        }
        if (audioVolumeInfo != volumeInfo) {
            audioVolumeInfo = volumeInfo
            members.updateVolumeInfo(volumeInfo)
        }
        notifyDataSetChanged()
    }

    private fun onUserProfileClicked(
        user: RoomMemberInfo,
        isMuted: Boolean
    ) {
        if (RoomCommonUtils.isOwner(user.role).not() && selfUID != user.agoraUid) {
            listener?.onUserProfileClick(user, isMuted)
        }
    }

    override fun getItemViewType(position: Int): Int {
        return members[position].memberViewType.value
    }

    fun updateMembersView(memberList: List<RoomMemberInfo>) {
        Log.d(TAG, "updateMembersView: notify members count ${memberList.size}")
        members.clear()
        memberList.filter { it.publisher }.forEach {
            members.add(RoomMembersInfoWithViewType(RoomMemberViewType.PUBLISHER, it))
        }
        if (hasAudience) {
            members.add(RoomMembersInfoWithViewType(RoomMemberViewType.AUDIENCE_HEADER, null))
            memberList.filter { !it.publisher }.forEach {
                members.add(RoomMembersInfoWithViewType(RoomMemberViewType.AUDIENCE, it))
            }
            audienceCount =   memberList.filter { !it.publisher }.size
        }
        muteStatusInfo?.let { members.updateMuteState(it) }
        audioVolumeInfo?.let { members.updateVolumeInfo(it) }
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int {
        Log.d(TAG, "getItemCount: ${members.size}")
        return members.size
    }
    
    fun getAudienceCount() = audienceCount

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder {
        var holder: BaseViewHolder? = null
        when (viewType) {
            RoomMemberViewType.PUBLISHER.value -> {
                holder = PublisherViewHolder(
                    LayoutInflater.from(parent.context).inflate(
                        R.layout.item_audio_lobby_publisher_view, parent, false
                    ), this, context, ::onUserProfileClicked
                )
            }

            RoomMemberViewType.AUDIENCE_HEADER.value -> {
                holder = HeaderViewHolder(
                    LayoutInflater.from(parent.context).inflate(
                        R.layout.item_audio_lobby_header_view, parent, false
                    ) ,this
                )
            }

            RoomMemberViewType.AUDIENCE.value -> {
                holder = AudienceViewHolder(
                    LayoutInflater.from(parent.context).inflate(
                        R.layout.item_audio_lobby_audience_view, parent, false
                    ), this, context, ::onUserProfileClicked
                )
            }
            else -> {
                holder = PublisherViewHolder(
                    LayoutInflater.from(parent.context).inflate(
                        R.layout.item_audio_lobby_publisher_view, parent, false
                    ), this, context, ::onUserProfileClicked
                )
            }
        }

        return holder
    }

    override fun onBindViewHolder(holder: BaseViewHolder, position: Int) {
        val data = members[position]
//        data.data?.let {
            holder.bind(
                data.data
            )
//        }
    }

    private fun getItemAnimation(): Animation {
        val set = AnimationSet(true).apply {
            duration = 200
        }
        set.addAnimation(AlphaAnimation(0f, 1f))
        set.addAnimation(
            ScaleAnimation(
                0.8f,
                1f,
                0.8f,
                1f,
                Animation.RELATIVE_TO_SELF,
                0.5f,
                Animation.RELATIVE_TO_SELF,
                0.5f
            )
        )
        return set
    }


    interface RoomMemberEventListener {
        fun onUserProfileClick(
            user: RoomMemberInfo,
            isMuted: Boolean
        )
    }

    companion object {
        const val TAG = "RoomMembersViewAdapter"
    }

    fun toggleAudienceSection(isEnabled: Boolean?) {
        hasAudience = isEnabled ?: false
    }
}


@Keep
data class RoomMembersInfoWithViewType(
    val memberViewType: RoomMemberViewType,
    val data: RoomMemberInfo?
)

@Keep
enum class RoomMemberViewType(val value: Int) {
    PUBLISHER(0),
    AUDIENCE_HEADER(1),
    AUDIENCE(2)
}

fun MutableList<RoomMembersInfoWithViewType>.updateMuteState(stateMap: Map<Int, Boolean>) =
    this.forEach { member ->
        member.data?.let {
            stateMap[it.agoraUid]?.let { state ->
                it.muted = state
            }
        }
    }

fun MutableList<RoomMembersInfoWithViewType>.updateVolumeInfo(volumeInfoMap: Map<Int, Int>) =
    this.forEach { member ->
        member.data?.let {
            volumeInfoMap[it.agoraUid]?.let { volumeInfo ->
                it.volumeInfo = volumeInfo
            }
        }
    }

fun RoomMemberInfo.isSpeaking(selfUID: Int): Boolean {
    val isSpeaking =
        !muted && volumeInfo?.let {
            (it > SOUND_THRESHOLD_FOR_SPEECH_INDICATOR)
                    || (agoraUid == selfUID && it > SOUND_THRESHOLD_FOR_SPEECH_INDICATOR)
        } ?: false
    Log.d(RoomMembersViewAdapter.TAG, "isSpeaking: $isSpeaking user: $agoraUid")
    return isSpeaking
}