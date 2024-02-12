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
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.example.rooms_ui.R
import com.example.tunrip_mqtt.data.ReactionData
import com.rooms.network.data.roomdetails.RoomMemberInfo

private const val SOUND_THRESHOLD_FOR_SPEECH_INDICATOR = 20

class RoomMembersViewAdapter(
    val context: Context,
    private val publisherMembers: MutableList<RoomMemberInfo>,
    private val audienceMembers: MutableList<RoomMemberInfo>,
    var muteStatusInfo: Map<Int, Boolean>?,
    var audioVolumeInfo: Map<Int, Int>?,
    var usersAudioOutputVolumeInfo: Map<Int, Int>?,
    private val selfUID: Int,
    private val listener: RoomMemberEventListener?,
    private val memberLimit: Int,
    private var roleIconMap: Map<String, String>?
) : RecyclerView.Adapter<BaseViewHolder>() {

    val mItemSpeakingAnimation = getItemAnimation()
    private var hasAudience: Boolean = false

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

    fun updateMembersView() {
        Log.d(TAG, "updateMembersView: $audienceMembers $publisherMembers")
        membersToShow.clear()
        publisherMembers.forEach {
            membersToShow.add(RoomMembersInfoWithViewType(RoomMemberViewType.PUBLISHER, it))
        }
        if (hasAudience) {
            membersToShow.add(RoomMembersInfoWithViewType(RoomMemberViewType.AUDIENCE_HEADER, null))

            val selfIndex = audienceMembers.indexOfFirst { it.agoraUid == selfUID }
            if (selfIndex > 0) {
                val self = audienceMembers[selfIndex]
                audienceMembers.removeAt(selfIndex)
                audienceMembers.add(0,self)
            }
            
            if (getTotalMemberCount() > audienceMembers.size + publisherMembers.size) {
                audienceMembers.forEach { data ->
                    membersToShow.add(
                        RoomMembersInfoWithViewType(
                            RoomMemberViewType.AUDIENCE,
                            data
                        )
                    )
                }
                membersToShow.add(RoomMembersInfoWithViewType(RoomMemberViewType.AUDIENCE_COUNTER,null))
            } else {
                audienceMembers.forEach { data ->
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
    
    fun getAudienceCount() :Int {
        val audienceCount =  getTotalMemberCount() - getPublishersCount()
        //Log.d(TAG, "getAudienceCount: $audienceCount")
        return audienceCount
    }

    private fun getPublishersCount() = publisherMembers.size

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder {
        val holder: BaseViewHolder?
        when (viewType) {
            RoomMemberViewType.PUBLISHER.value -> {
                holder = PublisherViewHolder(
                    DataBindingUtil.inflate(LayoutInflater.from(parent.context),R.layout.item_audio_lobby_publisher_view, parent, false),
                    this, context, ::onUserProfileClicked,
                    roleIconMap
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
                    DataBindingUtil.inflate(LayoutInflater.from(parent.context),R.layout.item_audio_lobby_audience_view, parent, false)
                    , this, context, ::onUserProfileClicked, roleIconMap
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
                    DataBindingUtil.inflate(LayoutInflater.from(parent.context),R.layout.item_audio_lobby_publisher_view, parent, false)
                    , this, context, ::onUserProfileClicked, roleIconMap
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
        Log.d(TAG, "onMemberJoined: $memberInfo ${audienceMembers.size}")
        if (memberInfo.agoraUid == selfUID) {
            updateMembersView()
            return
        }
//        if (memberInfo.publisher.not() && itemCount > 0 && getItemViewType(itemCount-1) == RoomMemberViewType.AUDIENCE_COUNTER.value){
//            onCountUpdatedCollapsedMember()
//            return
//        }
        val member = membersToShow.firstOrNull { it.data?.agoraUid == memberInfo.agoraUid }
        if (member != null) {
            return
        }
        if (memberInfo.publisher) {
            muteStatusInfo?.get(memberInfo.agoraUid)?.let {
                memberInfo.muted = it
            }
            membersToShow.add(publisherMembers.size -1, RoomMembersInfoWithViewType(RoomMemberViewType.PUBLISHER,memberInfo))
            notifyItemInserted(getPublishersCount())
        } else {
            val size = membersToShow.size
            if (isShowingCollapsedMemberView()) {
                membersToShow.add(size-1, RoomMembersInfoWithViewType(RoomMemberViewType.AUDIENCE,memberInfo))
            } else {
                membersToShow.add(size, RoomMembersInfoWithViewType(RoomMemberViewType.AUDIENCE,memberInfo))
            }
            notifyItemInserted(size)
            onCountUpdatedCollapsedMember()
        }
    }

    private fun onCountUpdatedCollapsedMember() {
        val collapsedItems = getTotalMemberCount() - publisherMembers.size - audienceMembers.size
        Log.d(TAG, "onCountUpdatedCollapsedMember: $collapsedItems ")

        val shouldShowCollapsed = (collapsedItems) > 0
        val isShowingCollapsed = isShowingCollapsedMemberView()
        if (shouldShowCollapsed != isShowingCollapsed || (collapsedItems < 3 && collapsedItems > -3)) {
            updateMembersView()
        } else {
            notifyItemChanged(itemCount - 1)
            updateAudienceCountTag()
        }
    }

    private fun isShowingCollapsedMemberView() =
        itemCount > 0 && getItemViewType(itemCount - 1) == RoomMemberViewType.AUDIENCE_COUNTER.value

    fun onMemberLeft(memberInfo: RoomMemberInfo) {
        Log.d(TAG, "onMemberLeft: $memberInfo")
        val index = membersToShow.indexOfFirst { it.data?.agoraUid == memberInfo.agoraUid }
        if (getCollapsedItemsCount() == 0) {
            updateMembersView()
            return
        }
        if (index > -1) {
            membersToShow.removeAt(index)
            notifyItemRemoved(index)
            onCountUpdatedCollapsedMember()
        } else {
            onCountUpdatedCollapsedMember()
        }
    }

    private fun updateAudienceCountTag() {
        notifyItemChanged(publisherMembers.size)
    }

    fun onMemberUpdated(memberInfo: RoomMemberInfo) {
        Log.d(TAG, "onMemberUpdated: $memberInfo")
        val index = membersToShow.indexOfFirst { it.data?.agoraUid == memberInfo.agoraUid }

        if (index > -1 && if (memberInfo.publisher) (getItemViewType(index) == RoomMemberViewType.PUBLISHER.value)
            else (getItemViewType(index) == RoomMemberViewType.AUDIENCE.value)) {
            muteStatusInfo?.get(memberInfo.agoraUid)?.let {
                memberInfo.muted = it
            }
            membersToShow[index].data = memberInfo
            notifyItemChanged(index)
        } else {
            updateMembersView()
        }
    }

    fun getCollapsedItemsCount(): Int {
        val audienceShown = shownAudienceMembersCount()
        //Log.d(TAG, "shownAudienceCount: $audienceShown")
        return (getAudienceCount() - audienceShown)
    }

    //  total minus (audience banner & collapsed item)
    private fun shownAudienceMembersCount() : Int {
        return itemCount - publisherMembers.size - 2
    }

    fun onMemberCountUpdated(value: Int?) {
        value?.let {
            //Log.d(TAG, "onMemberCountUpdated: firebase count : $it")
            totalMembers = it
            onCountUpdatedCollapsedMember()
        }
    }
    var totalMembers : Int = 0

    private fun getTotalMemberCount() : Int {
        return if (totalMembers >= memberLimit) totalMembers else audienceMembers.size + publisherMembers.size
    }

    fun onLobbyReaction(userId: String, payload: ReactionData) {
        val index = membersToShow.indexOfFirst { it.data?.id == userId }
        if (index > -1) {
            membersToShow[index].data!!.interaction = payload.reaction
            notifyItemChanged(index)
        }
    }

    fun setRoleIcons(map: Map<String, String>?) {
        map?.let {
            roleIconMap = map
            notifyDataSetChanged()
        }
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