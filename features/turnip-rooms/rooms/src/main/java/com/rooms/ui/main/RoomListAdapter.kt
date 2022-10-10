package com.rooms.ui.main

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.annotation.Keep
import androidx.recyclerview.widget.RecyclerView
import com.example.rooms_ui.R
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.database.DataSnapshot
import com.rooms.firebaseDatabase.data.PollInfoData
import com.rooms.firebaseDatabase.data.UserOption
import com.rooms.network.data.roomhome.RoomsActivity
import com.rooms.ui.room.polls.PollSelectionListener

import gg.turnip.auth.util.AuthPrefsUtil
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.realtime.TurnipRealTimeApi
import gg.turnip.streamer.utils.Log

class RoomListAdapter(
    val context: Context,
    private var roomList: List<RoomsListWithType>,
    private val roomListItemSelectedListener: RoomListItemSelectedListener,
    private  val currentDestinationId : Int?,
    private val pollListener : PollSelectionListener?
) :
    RecyclerView.Adapter<RoomListBaseViewHolder>() {

    /**
     * local map of info data and poll ids
     */
    var pollDetailsDataMap : MutableMap<String,PollInfoData> = mutableMapOf()

    interface RoomListItemSelectedListener {
        fun onRoomSelected(roomSelected: RoomSelected?,isNewleyCreatedRoom: Boolean)
        fun onShareButtonClicked(roomName: String, inviteDynamicLink: String)
    }

    override fun getItemCount(): Int {
        return roomList.size
    }

    override fun getItemViewType(position: Int): Int {
        return roomList[position].contentType.value
    }

    override fun getItemId(position: Int): Long {
        return super.getItemId(position)
    }

    override fun onBindViewHolder(holder: RoomListBaseViewHolder, position: Int) {
        Log.d(TAG, "onBindViewHolder: $position")
        if (holder is RoomPollItemViewHolder) {
            val activityData = roomList[position].data
            if (activityData is RoomsActivity) {
                val detailsFetched = pollDetailsDataMap[activityData._id]
                if (detailsFetched == null) {
                    fetchPollDetails(activityData)
                } else {
                    activityData.pollDetails = detailsFetched
                }
            }
            holder.bind(activityData,position,currentDestinationId)
        } else {
            holder.bind(roomList[position].data,position,currentDestinationId)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RoomListBaseViewHolder {
        var holder: RoomListBaseViewHolder? = null
        when (viewType) {
            ContentType.ALL_ROOMS_HEADER.value -> holder = RoomsHeadViewHolder(
                LayoutInflater.from(context).inflate(
                    R.layout.fragment_room_list_header_item,
                    parent,
                    false
                )
            )
            ContentType.AUDIO_ROOMS_WITH_CLUB.value -> {
                holder = AudioRoomsWithClubViewHolder(
                    context,
                    LayoutInflater.from(context)
                        .inflate(R.layout.fragment_room_list_all_room_item, parent, false),
                    {
                        roomListItemSelectedListener.onRoomSelected(it, false)
                    }, { name, inviteDynamicLink ->
                        roomListItemSelectedListener.onShareButtonClicked(name, inviteDynamicLink)
                    })
            }
            ContentType.AUDIO_ROOMS_WITHOUT_CLUB.value -> {
                holder = AudioRoomsWithoutClubViewHolder(
                    LayoutInflater.from(context)
                        .inflate(
                            R.layout.fragment_room_list_all_room_without_club_item,
                            parent,
                            false
                        ),context,
                    {
                        roomListItemSelectedListener.onRoomSelected(it, false)
                    }, { name, inviteDynamicLink ->
                        roomListItemSelectedListener.onShareButtonClicked(name, inviteDynamicLink)
                    })
            }
            ContentType.CHAT_ROOMS_WITHOUT_CLUB.value -> {
                holder = ChatRoomsWithoutClubViewHolder(
                    context,
                    LayoutInflater.from(context)
                        .inflate(R.layout.fragment_chat_room_without_club_item, parent, false),
                    {
                        roomListItemSelectedListener.onRoomSelected(it, false)
                    }, { name, inviteDynamicLink ->
                        roomListItemSelectedListener.onShareButtonClicked(name, inviteDynamicLink)
                    })
            }
            ContentType.CHAT_ROOMS_WITH_CLUB.value -> {
                holder = ChatRoomsWithClubViewHolder(
                    LayoutInflater.from(context)
                        .inflate(R.layout.fragment_chat_room_with_club_item, parent, false),
                    {
                        roomListItemSelectedListener.onRoomSelected(it, false)
                    }, { name, inviteDynamicLink ->
                        roomListItemSelectedListener.onShareButtonClicked(name, inviteDynamicLink)
                    })
            }
            ContentType.POLL_ITEM.value -> holder = RoomPollItemViewHolder(
                context,
                LayoutInflater.from(context)
                    .inflate(R.layout.item_home_poll_item, parent, false)
                ,pollListener,
                {
                    roomListItemSelectedListener.onRoomSelected(it,false)
                }, { name, inviteDynamicLink ->
                    roomListItemSelectedListener.onShareButtonClicked(name, inviteDynamicLink)
                })

        }
        return holder!!
    }

    fun updateRoomListData(roomListWithType: MutableList<RoomsListWithType>) {
        roomList = roomListWithType
        notifyDataSetChanged()
    }

    private fun fetchPollDetails(data : RoomsActivity) {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)?.getPollDetails(
            data._id, data.club?._id ?: "",
            data.room?._id ?: "",
            pollInfoOnCompleteListener
        )
    }

    private fun fetchPollResponseForPoll(info: PollInfoData) {
            TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)?.getPollResponseForUser(
                info._id, info.club,
                info.room, AuthPrefsUtil.getPrimaryClubId(),pollResponseOnCompleteListener
            )
    }

    private val pollInfoOnCompleteListener : OnCompleteListener<DataSnapshot> =
        OnCompleteListener<DataSnapshot> { pollData ->
            try {
                Log.d(TAG, "poll info: $pollData")
                pollData.result?.getValue(PollInfoData::class.java)?.let { info ->
                    pollDetailsDataMap[info._id] = info
                    fetchPollResponseForPoll(info)
                    notifyOnPollDetailsFetched(info)
                }
            } catch (e: java.lang.Exception) {
                Log.e(TAG, "populateSelectedResponseForPollId: ", e)
            }
        }

    private val pollResponseOnCompleteListener : OnCompleteListener<DataSnapshot> =
        OnCompleteListener<DataSnapshot> { pollData ->
            try {
                Log.d(TAG, "poll info response: $pollData")
                pollData.result?.getValue(UserOption::class.java)?.let { response ->
                    pollDetailsDataMap.onEach {  data ->
                        if (data.value.options?.containsKey(response.option) == true) {
                            val info = data.value
                            info.userResponse = response
                            pollDetailsDataMap[info._id] = info
                            notifyOnPollDetailsFetched(info)
                        }
                    }
                }
            } catch (e: java.lang.Exception) {
                Log.e(TAG, "populateSelectedResponseForPollId: ", e)
            }
        }

    private fun notifyOnPollDetailsFetched(info: PollInfoData) {
        val index = roomList.indexOfFirst { it.contentType == ContentType.POLL_ITEM && (it.data as? RoomsActivity)?._id == info._id  }
        if (index> -1) {
            notifyItemChanged(index)
        }
    }

    fun onPollResponseSubmitted(pollId: String) {
        pollDetailsDataMap.remove(pollId)
    }

}

@Keep
data class RoomsListWithType(val contentType: ContentType, val data: Any?)

@Keep
enum class ContentType(val value: Int) {
    ALL_ROOMS_HEADER(3),
    AUDIO_ROOMS_WITH_CLUB(6),
    AUDIO_ROOMS_WITHOUT_CLUB(7),
    CHAT_ROOMS_WITHOUT_CLUB(8),
    CHAT_ROOMS_WITH_CLUB(9),
    POLL_ITEM(10)
}
