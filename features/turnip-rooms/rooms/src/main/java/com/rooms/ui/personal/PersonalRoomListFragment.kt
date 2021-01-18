package com.rooms.ui.personal

import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.rooms_ui.R
import com.rooms.network.data.pusher.RoomPusherEvent
import com.rooms.network.data.roomList.Room
import com.rooms.network.data.roomhome.Club
import com.rooms.service.event.RoomEvent
import com.rooms.service.event.RoomRxBus
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.bottomSheetDialog.CreateNewRoomDialogFragment
import com.rooms.ui.bottomSheetDialog.RoomSwitchConfirmationDialogFragment
import com.rooms.ui.main.*
import kotlinx.android.synthetic.main.fragment_personal_room_list.*
import kotlinx.android.synthetic.main.fragment_rooms_list.roomList
import kotlinx.android.synthetic.main.rooms_header_layout.*

class PersonalRoomListFragment : BaseNavFragment(), RoomListAdapter.RoomListItemSelectedListener {

    var personalRoomList = mutableListOf<Room>()
    var ownedClubList = mutableListOf<Club>()
    private val sharedViewModel: RoomSharedViewModel by viewModels(ownerProducer = { requireActivity() })


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_personal_room_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setting.visibility = View.GONE
        back_icon.setOnClickListener {
            onBackPressed()
        }
        roomList.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
        personalRoomList.clear()
        personalRoomList =
            PersonalRoomListFragmentArgs.fromBundle(requireArguments()).personalRoomList.toMutableList()
        ownedClubList =
            PersonalRoomListFragmentArgs.fromBundle(requireArguments()).ownedClubList.toMutableList()

        populateRoomList()

        create_personal_room_layout.setOnClickListener {
            CreateNewRoomDialogFragment.newInstance(false, null, null, ownedClubList).show(
                childFragmentManager, tag
            )
        }

        wireObservers()
    }

    private fun wireObservers() {
        sharedViewModel.pusherRoomEvent.observe(viewLifecycleOwner, Observer {
            onPusherRoomEvent(it)
        })
    }

    private fun onPusherRoomEvent(event: RoomPusherEvent?) {
        event?.payload?.let {
            var itemIndex = -1
            var roomInfo : Room? = null
            personalRoomList.forEachIndexed { index, room ->
                if (it._id == room._id) {
                    itemIndex = index
                    roomInfo = room
                }
            }
            if (itemIndex > -1 && roomInfo != null) {

                personalRoomList[itemIndex] = roomInfo!!.copy(memberCount = it.memberCount,members = it.members)
                populateRoomList()
            }
        }
    }

    private fun populateRoomList() {
        val roomListWithType = mutableListOf<RoomsListWithType>()
        personalRoomList.let {
            if (it.isNotEmpty()) {
                repeat(it.size) { count ->
                    if (it[count].club == null) {
                        roomListWithType.add(
                            RoomsListWithType(
                                RoomType.ALL_ROOMS_WITHOUT_CLUB,
                                personalRoomList[count]
                            )
                        )

                    } else {
                        roomListWithType.add(
                            RoomsListWithType(
                                RoomType.ALL_ROOMS_WITH_CLUB,
                                personalRoomList[count]
                            )
                        )
                    }

                }
            } else {
                create_personal_room_layout.visibility = View.GONE
                roomListWithType.add(
                    RoomsListWithType(
                        RoomType.MY_ROOMS,
                        null
                    )
                )

            }

        }
        setUpAdapter(roomListWithType)
    }

    private fun setUpAdapter(roomListWithType: MutableList<RoomsListWithType>) {
        if (roomList.adapter == null) {
            roomList.adapter = RoomListAdapter(
                requireContext(),
                roomListWithType,
                this
            )
        } else {
            (roomList.adapter as RoomListAdapter).updateRoomListData(roomListWithType)
        }
    }

    override fun onRoomSelected(roomSelected: RoomSelected?) {
        roomSelected?.let {
            if (isInAnotherRoom(roomSelected.agoraChannel)) {
                showSwitchChannelDialog(roomSelected)
            } else
                launchRoomDetails(roomSelected)
        }
    }

    fun launchRoomDetails(roomSelected: RoomSelected) {
        val action =
            PersonalRoomListFragmentDirections.actionPersonalRoomListFragmentToRoomDetailsFragment(
                roomSelected._id,
                roomSelected.name,
                roomSelected.token,
                roomSelected.agoraChannel,
                roomSelected.thumbnail_url
            )
        findNavController().navigate(action)

    }

    private fun showSwitchChannelDialog(roomSelected: RoomSelected) {
        val dialog = RoomSwitchConfirmationDialogFragment.newInstance(roomSelected)
        dialog.show(childFragmentManager, "room_switch_confirmation")
    }

    // check if user has already joined any other channel currently
    private fun isInAnotherRoom(channel: String): Boolean {
        val roomEvent = RoomRxBus.getLatestValue()
        if (roomEvent != null && roomEvent is RoomEvent) {
            return roomEvent.channelKey != channel && roomEvent.isJoined
        }
        return false
    }


    override fun onShareButtonClicked(roomName:String, inviteDynamicLink: String) {
        if (!TextUtils.isEmpty(inviteDynamicLink)) {
            val shareRoomInviteLink = Intent(Intent.ACTION_SEND)
            shareRoomInviteLink.type = "text/*"
            shareRoomInviteLink.putExtra(
                Intent.EXTRA_TEXT,
                "Join $roomName @ $inviteDynamicLink"
            )
            val intent = Intent.createChooser(shareRoomInviteLink, "Invite Friends to your room")
            startActivity(intent)
        }
    }

}