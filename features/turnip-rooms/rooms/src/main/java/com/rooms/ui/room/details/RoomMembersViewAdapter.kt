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

private const val SOUND_THRESHOLD_FOR_SPEECH_INDICATOR = 20

class RoomMembersViewAdapter    (
    val context: Context,
    private var members: MutableList<RoomMemberInfo>,
    var muteStatusInfo: Map<Int, Boolean>?,
    var audioVolumeInfo: Map<Int, Int>?,
    var usersAudioOutputVolumeInfo: Map<Int, Int>?,
    val selfUID: Int,
    private val listener: RoomMemberEventListener?
) : RecyclerView.Adapter<BaseViewHolder>() {

    val mItemSpeakingAnimation = getItemAnimation()
    private var hasAudience: Boolean = false
    private var audienceCount : Int = 0
    private var publisherCount : Int = 0

    private var membersToShow : MutableList<RoomMembersInfoWithViewType> = mutableListOf()

    fun updateAudioInfo( volumeInfo: Map<Int, Int>) {
        audioVolumeInfo = volumeInfo
        membersToShow.updateVolumeInfo(volumeInfo,::notifyPositionItemUpdate)
    }

    fun updateUserAudioOutputVolumeInfo( audioVolumeInfo: Map<Int, Int>) {
        usersAudioOutputVolumeInfo = audioVolumeInfo
        membersToShow.updateUserAudioOutputVolumeInfo(audioVolumeInfo,::notifyPositionItemUpdate)
    }

    fun updateMuteInfo(muteInfo: Map<Int, Boolean>) {
        muteStatusInfo = muteInfo
        membersToShow.updateMuteState(muteInfo,::notifyPositionItemUpdate)
    }

    private fun onUserProfileClicked(
        user: RoomMemberInfo,
        isMuted: Boolean
    ) {
        if (selfUID != user.agoraUid) {
            listener?.onUserProfileClick(user, isMuted)
        }
    }

    override fun getItemViewType(position: Int): Int {
        return membersToShow[position].memberViewType.value
    }

    fun updateMembersView(memberList: MutableList<RoomMemberInfo>) {
//        Log.d(TAG, "updateMembersView: notify members count ${memberList.size}")
//        members.clear()
//        memberList.filter { it.publisher }.forEach {
//            members.add(RoomMembersInfoWithViewType(RoomMemberViewType.PUBLISHER, it))
//        }
//        if (hasAudience) {
//            members.add(RoomMembersInfoWithViewType(RoomMemberViewType.AUDIENCE_HEADER, null))
//            memberList.filter { !it.publisher }.forEach {
//                members.add(RoomMembersInfoWithViewType(RoomMemberViewType.AUDIENCE, it))
//            }
//            audienceCount =   memberList.filter { !it.publisher }.size
//        }
//        muteStatusInfo?.let { members.updateMuteState(it,null) }
//        audioVolumeInfo?.let { members.updateVolumeInfo(it, null) }
//        usersAudioOutputVolumeInfo?.let { members.updateUserAudioOutputVolumeInfo(it, null) }
//        notifyDataSetChanged()
        updateMembers(memberList)
    }

    private val SHOW_LIMIT = 10
    val MIN_SHOW = 5

    private fun updateMembers(memberList: MutableList<RoomMemberInfo>) {
        Log.d(TAG, "updateMembersView: notify members count ${memberList.size}")
        members.clear()
        members = memberList

        val partitions = memberList.partition { it.publisher }
        recreateList(partitions)

    }

    private fun recreateList(partitions: Pair<List<RoomMemberInfo>, List<RoomMemberInfo>>) {
        membersToShow.clear()
        partitions.first.forEach {
            membersToShow.add(RoomMembersInfoWithViewType(RoomMemberViewType.PUBLISHER, it))
            publisherCount = partitions.first.size
        }
        if (hasAudience) {
            membersToShow.add(RoomMembersInfoWithViewType(RoomMemberViewType.AUDIENCE_HEADER, null))

            audienceCount = partitions.second.size
            if (partitions.second.size > SHOW_LIMIT) {
                partitions.second.slice(0 until SHOW_LIMIT).forEach { data ->
                    membersToShow.add(
                        RoomMembersInfoWithViewType(
                            RoomMemberViewType.AUDIENCE,
                            data
                        )
                    )
                }
                membersToShow.add(RoomMembersInfoWithViewType(RoomMemberViewType.AUDIENCE_COUNTER,null))
            } else {
                partitions.second.forEach { data ->
                    membersToShow.add(
                        RoomMembersInfoWithViewType(
                            RoomMemberViewType.AUDIENCE,
                            data
                        )
                    )
                }
            }
        }

        muteStatusInfo?.let { membersToShow.updateMuteState(it, null) }
        audioVolumeInfo?.let { membersToShow.updateVolumeInfo(it, null) }
        usersAudioOutputVolumeInfo?.let { membersToShow.updateUserAudioOutputVolumeInfo(it, null) }
        notifyDataSetChanged()
    }

    private fun notifyPositionItemUpdate(index : Int) {
        notifyItemChanged(index)
    }


    override fun getItemCount(): Int {
        return membersToShow.size
    }
    
    fun getAudienceCount() = audienceCount

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder {
        val holder: BaseViewHolder?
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
            RoomMemberViewType.AUDIENCE_COUNTER.value -> {
                holder = AudienceCounterViewHolder(
                    LayoutInflater.from(parent.context).inflate(
                        R.layout.item_audio_lobby_expand_audience, parent, false
                    ), context, this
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
        val data = membersToShow[position]
            holder.bind(
                data.data
            )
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

    fun onMemberJoined(memberInfo: RoomMemberInfo) {
        Log.d(TAG, "onMemberJoined: $memberInfo")
        val member = membersToShow.firstOrNull { it.data?.agoraUid == memberInfo.agoraUid }
        if (member != null) {
            return
        } else if (memberInfo.publisher.not() && audienceCount > MIN_SHOW){
            audienceCount++
            notifyItemChanged(itemCount - 1)
            return
        }
        if (memberInfo.publisher) {
            membersToShow.add(publisherCount, RoomMembersInfoWithViewType(RoomMemberViewType.PUBLISHER,memberInfo))
            notifyItemInserted(publisherCount)
            publisherCount++
        } else {
            val size = membersToShow.size
            membersToShow.add(size, RoomMembersInfoWithViewType(RoomMemberViewType.AUDIENCE,memberInfo))
            notifyItemInserted(size)
            audienceCount++
        }
    }

    fun onMemberLeft(memberInfo: RoomMemberInfo) {
        Log.d(TAG, "onMemberLeft: $memberInfo")
        val index = membersToShow.indexOfFirst { it.data?.agoraUid == memberInfo.agoraUid }
        if (memberInfo.publisher) {
            publisherCount--
        } else {
            audienceCount--
        }
        if (audienceCount <= MIN_SHOW) {
            //updateMembers()
            //return
        }
        if (index > -1) {
            membersToShow.removeAt(index)
            notifyItemRemoved(index)
        }
    }

    fun onMemberUpdated(memberInfo: RoomMemberInfo) {
        Log.d(TAG, "onMemberUpdated: $memberInfo")
        val index = membersToShow.indexOfFirst { it.data?.agoraUid == memberInfo.agoraUid }
        if (index > -1) {
            membersToShow[index].data = memberInfo
            notifyItemChanged(index)
        }
    }

    fun getCollapsedItemsCount(): Int {
        return (audienceCount -SHOW_LIMIT)
    }
}


@Keep
data class RoomMembersInfoWithViewType(
    val memberViewType: RoomMemberViewType,
    var data: RoomMemberInfo?
)

@Keep
enum class RoomMemberViewType(val value: Int) {
    PUBLISHER(0),
    AUDIENCE_HEADER(1),
    AUDIENCE(2),
    AUDIENCE_COUNTER(3)
}

fun MutableList<RoomMembersInfoWithViewType>.updateMuteState(
    stateMap: Map<Int, Boolean>,
    itemUpdated: ((index: Int) -> Unit)?
) =
    this.forEachIndexed { index,member ->
        member.data?.let {
            stateMap[it.agoraUid]?.let { state ->
                if (it.muted != state) {
                    it.muted = state
                    itemUpdated?.let {
                        it(index)
                    }
                }
            }
        }
    }

fun MutableList<RoomMembersInfoWithViewType>.updateVolumeInfo(
    volumeInfoMap: Map<Int, Int>,
    itemUpdated: ((index: Int) -> Unit)?
) =
    this.forEachIndexed { index,member ->
        member.data?.let {
            volumeInfoMap[it.agoraUid]?.let { volumeInfo ->
                if (volumeInfo != it.volumeInfo) {
                    it.volumeInfo = volumeInfo
                    itemUpdated?.let {
                        it(index)
                    }
                }
            }
        }
    }


fun MutableList<RoomMembersInfoWithViewType>.updateUserAudioOutputVolumeInfo(
    audioOutputVolumeInfo: Map<Int, Int>,
    itemUpdated: ((index: Int) -> Unit)?
) =
    this.forEachIndexed { index,member ->
        member.data?.let {
            audioOutputVolumeInfo[it.agoraUid]?.let { volumeInfo ->
                if (volumeInfo != it.audioOutputVolumeInfo) {
                    it.audioOutputVolumeInfo = volumeInfo
                    itemUpdated?.let {
                        it(index)
                    }
                }
            }
        }
    }



fun RoomMemberInfo.isSpeaking(): Boolean {
    return !muted && getVolumeInfoInt() > SOUND_THRESHOLD_FOR_SPEECH_INDICATOR
}