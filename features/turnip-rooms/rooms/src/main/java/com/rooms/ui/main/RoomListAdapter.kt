package com.rooms.ui.main

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.annotation.Keep
import androidx.recyclerview.widget.RecyclerView
import com.example.rooms_ui.R
import com.rooms.ui.room.polls.PollSelectionListener
import com.rooms.ui.room.polls.PollViewHolder

class RoomListAdapter(
    val context: Context,
    private var roomList: List<RoomsListWithType>,
    private val roomListItemSelectedListener: RoomListItemSelectedListener,
    private val pollListener : PollSelectionListener
) :
    RecyclerView.Adapter<BaseViewHolder>() {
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
    override fun onBindViewHolder(holder: BaseViewHolder, position: Int) {
        if (holder is RoomPollItemViewHolder) {
            holder.setIndex(position.toString())
        }
        holder.bind(roomList[position].data)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder {

        var holder: BaseViewHolder? = null
        when (viewType) {
            ContentType.MY_ROOMS.value -> holder = MyRoomsViewHolder(
                LayoutInflater.from(context)
                    .inflate(R.layout.fragment_room_list_my_room_item, parent, false)
            ) {
                roomListItemSelectedListener.onRoomSelected(it,false)
            }
            ContentType.MY_CLUB.value -> holder = MyRoomsViewHolder(
                LayoutInflater.from(context)
                    .inflate(R.layout.fragment_room_list_claim_my_club_item, parent, false)
            ) {
                roomListItemSelectedListener.onRoomSelected(it,false)
            }
            ContentType.OTHER_ROOMS.value -> holder = OtherRoomsViewHolder(
                LayoutInflater.from(context).inflate(
                    R.layout.fragment_room_list_other_room_item,
                    parent,
                    false
                )
            ) {
                roomListItemSelectedListener.onRoomSelected(it,false)
            }
            ContentType.ALL_ROOMS_HEADER.value -> holder = RoomsHeadViewHolder(
                LayoutInflater.from(context).inflate(
                    R.layout.fragment_room_list_header_item,
                    parent,
                    false
                )
            )
            ContentType.GET_START_HEADER.value -> holder = GetStartHeaderViewHolder(
                LayoutInflater.from(context).inflate(
                    R.layout.fragment_room_list_get_started_hearder_item,
                    parent,
                    false
                )
            )
            ContentType.FOOTER.value -> holder = RoomsFooterViewHolder(
                LayoutInflater.from(context).inflate(
                    R.layout.fragment_room_list_footer_item,
                    parent,
                    false
                )
            )
            ContentType.AUDIO_ROOMS_WITH_CLUB.value -> holder = AudioRoomsWithClubViewHolder(
                LayoutInflater.from(context)
                    .inflate(R.layout.fragment_room_list_all_room_item, parent, false),
                {
                    roomListItemSelectedListener.onRoomSelected(it,false)
                }, { name, inviteDynamicLink ->
                    roomListItemSelectedListener.onShareButtonClicked(name, inviteDynamicLink)
                })
            ContentType.AUDIO_ROOMS_WITHOUT_CLUB.value -> holder = AudioRoomsWithoutClubViewHolder(
                LayoutInflater.from(context)
                    .inflate(R.layout.fragment_room_list_all_room_without_club_item, parent, false),
                {
                    roomListItemSelectedListener.onRoomSelected(it,false)
                }, { name, inviteDynamicLink ->
                    roomListItemSelectedListener.onShareButtonClicked(name, inviteDynamicLink)
                })
            ContentType.CHAT_ROOMS_WITHOUT_CLUB.value -> holder = ChatRoomsWithoutClubViewHolder(
                LayoutInflater.from(context)
                    .inflate(R.layout.fragment_chat_room_without_club_item, parent, false),
                {
                    roomListItemSelectedListener.onRoomSelected(it,false)
                }, { name, inviteDynamicLink ->
                    roomListItemSelectedListener.onShareButtonClicked(name, inviteDynamicLink)
                })
            ContentType.CHAT_ROOMS_WITH_CLUB.value -> holder = ChatRoomsWithClubViewHolder(
                LayoutInflater.from(context)
                    .inflate(R.layout.fragment_chat_room_with_club_item, parent, false),
                {
                    roomListItemSelectedListener.onRoomSelected(it,false)
                }, { name, inviteDynamicLink ->
                    roomListItemSelectedListener.onShareButtonClicked(name, inviteDynamicLink)
                })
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
    MY_ROOMS(0),
    MY_CLUB(1),
    OTHER_ROOMS(2),
    ALL_ROOMS_HEADER(3),
    GET_START_HEADER(4),
    FOOTER(5),
    AUDIO_ROOMS_WITH_CLUB(6),
    AUDIO_ROOMS_WITHOUT_CLUB(7),
    CHAT_ROOMS_WITHOUT_CLUB(8),
    CHAT_ROOMS_WITH_CLUB(9),
    POLL_ITEM(10)
}
