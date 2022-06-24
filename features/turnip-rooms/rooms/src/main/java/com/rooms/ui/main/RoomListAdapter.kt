package com.rooms.ui.main

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.annotation.Keep
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.findNavController
import androidx.navigation.fragment.NavHostFragment.findNavController
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.RecyclerView
import com.example.rooms_ui.R
import com.rooms.network.data.roomhome.ActivityType
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.analytics.Property
import com.rooms.ui.room.polls.PollSelectionListener
import com.rooms.ui.room.polls.PollViewHolder

class RoomListAdapter(
    val context: Context,
    private var roomList: List<RoomsListWithType>,
    private val roomListItemSelectedListener: RoomListItemSelectedListener,
    private  val currentDestinationId : Int?,
    private val pollListener : PollSelectionListener?

) :
    RecyclerView.Adapter<RoomListBaseViewHolder>() {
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
        holder.bind(roomList[position].data,position,currentDestinationId)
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
                        ),
                    {
                        roomListItemSelectedListener.onRoomSelected(it, false)
                    }, { name, inviteDynamicLink ->
                        roomListItemSelectedListener.onShareButtonClicked(name, inviteDynamicLink)
                    })
            }
            ContentType.CHAT_ROOMS_WITHOUT_CLUB.value -> {
                holder = ChatRoomsWithoutClubViewHolder(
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
