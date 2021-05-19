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

private const val SOUND_THRESHOLD_FOR_SPEECH_INDICATOR = 10

class RoomMembersViewAdapter    (
    val context: Context, private val members: MutableList<RoomMembersInfoWithViewType>,
    private val muteStatusInfo: MutableMap<Int, Boolean>,
    val audioVolumeInfo: MutableMap<Int, Int>,
    private val hostUid: Int,
    private val listener: RoomMemberEventListener?
) : RecyclerView.Adapter<BaseViewHolder>() {

    val mItemSpeakingAnimation = getItemAnimation()
    private var hasAudience: Boolean = false
    private var audienceCount : Int? = null

    fun updateAudioInfo(muteInfo: Map<Int, Boolean>, volumeInfo: Map<Int, Int>) {
        with(muteStatusInfo) {
            clear()
            putAll(muteInfo)
        }
        with(audioVolumeInfo) {
            clear()
            putAll(volumeInfo)
        }
        notifyDataSetChanged()
    }

    private fun onUserProfileClicked(
        user: RoomMemberInfo,
        x: Int,
        y: Int,
        peekLeft: Boolean,
        isMuted: Boolean
    ) {
        listener?.onUserProfileClick(user, x, y, peekLeft, isMuted)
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

        notifyDataSetChanged()
    }

    override fun getItemCount(): Int {
        Log.d(TAG, "getItemCount: ${members.size}")
        return members.size
    }

    fun isMuted(id: Int): Boolean {
        return muteStatusInfo.containsKey(id) && muteStatusInfo[id] ?: false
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

    fun isSpeaking(agoraUid: Int, volumeInfo: MutableMap<Int, Int>): Boolean {
        val isSpeaking =
            !isMuted(agoraUid) && ((volumeInfo.containsKey(agoraUid) && (volumeInfo[agoraUid]!! > SOUND_THRESHOLD_FOR_SPEECH_INDICATOR))
                    || (agoraUid == hostUid && volumeInfo.containsKey(0) && volumeInfo[0]!! > SOUND_THRESHOLD_FOR_SPEECH_INDICATOR))
        Log.d(TAG, "isSpeaking: $isSpeaking user: $agoraUid")
        return isSpeaking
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
            xPos: Int,
            yPos: Int,
            peekLeft: Boolean,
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