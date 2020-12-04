package com.rooms.ui.roomdetails

import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.Animation
import android.view.animation.ScaleAnimation
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.rooms_ui.R
import com.rooms.network.data.roomdetails.RoomMemberInfo
import kotlinx.android.synthetic.main.item_room_details_member.view.*

private const val SOUND_THRESHOLD_FOR_SPEECH_INDICATOR = 10

class RoomMembersViewAdapter(val context: Context, private val members : MutableList<RoomMemberInfo>,
                             private val muteStatusInfo : MutableMap<Int,Boolean>,
                             private val audioVolumeInfo : MutableMap<Int,Int>,
                             private val hostUid : Int
) : RecyclerView.Adapter<RoomMembersViewAdapter.BaseViewHolder>() {

    private var mItemSpeakingAnimation : Animation = ScaleAnimation(0.9f, 1f, 0.9f, 1f,
        Animation.RELATIVE_TO_SELF, 0.5f, Animation.RELATIVE_TO_SELF, 0.5f).apply {
        duration = 2000
        repeatMode = Animation.INFINITE
    }


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder {
        val itemView = LayoutInflater.from(parent.context).inflate(R.layout.item_room_details_member,parent,false)
        return BaseViewHolder(itemView)
    }

    fun updateAudioInfo(muteInfo : Map<Int,Boolean>, volumeInfo : Map<Int,Int>) {
        Log.d(TAG, "updateAudioInfo: notify")
        if (volumeInfo.isNotEmpty()) {
            Log.d(TAG, "updateAudioInfo: size ${volumeInfo.size} item 0 : ${volumeInfo.keys}")
        }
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

    fun updateMembersView(memberList: List<RoomMemberInfo>) {
        Log.d(TAG, "updateMembersView: notify")
        with(members) {
            clear()
            addAll(memberList)
        }
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int {
        return members.size
    }

    private fun isMuted(id : Int): Boolean {
        return muteStatusInfo.containsKey(id) && muteStatusInfo[id] ?: false
    }

    override fun onBindViewHolder(holder: BaseViewHolder, position: Int) {
        val data = members[position]
        holder.setData(data, isMuted(data.agoraUid),isSpeaking(data.agoraUid),context,mItemSpeakingAnimation)
    }

    private fun isSpeaking(agoraUid: Int): Boolean {
        val isSpeaking = (audioVolumeInfo.containsKey(agoraUid) && (audioVolumeInfo[agoraUid]!! > SOUND_THRESHOLD_FOR_SPEECH_INDICATOR))
                || (agoraUid == hostUid && audioVolumeInfo.containsKey(0) && audioVolumeInfo[0]!! > SOUND_THRESHOLD_FOR_SPEECH_INDICATOR)
        Log.d(TAG, "isSpeaking: $isSpeaking user: $agoraUid")
        return isSpeaking
    }

    class BaseViewHolder(val view : View) : RecyclerView.ViewHolder(view) {

        fun setData(member : RoomMemberInfo, isMuted : Boolean,isSpeaking : Boolean, context: Context, animation: Animation) {
            view.name.text = if (member.host) context.resources.getString(R.string.room_details_host_name,member.firstName) else member.firstName
            Glide.with(context).load(member.profilePicUrl)
                .error(Glide.with(context).load(R.drawable.room_member_placeholder).transform(CenterCrop(), RoundedCorners(96)))
                .transform( CenterCrop(), RoundedCorners(96))
                .into( view.profile_icon)
            view.user_mute_state.visibility = if (isMuted) View.VISIBLE else View.GONE
            if (isSpeaking) {
                view.speech_indicator.visibility = View.VISIBLE
                view.speech_indicator.startAnimation(animation)
            } else {
                view.speech_indicator.visibility = View.GONE
            }
        }
    }

    companion object {
        const val TAG = "RoomMembersViewAdapter"
    }


}