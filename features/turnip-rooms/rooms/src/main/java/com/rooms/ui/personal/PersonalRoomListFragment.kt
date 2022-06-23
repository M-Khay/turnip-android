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
import com.rooms.network.data.roomList.PersonalRoomListResponse
import com.rooms.network.data.roomList.Room
import com.rooms.network.data.roomhome.Club
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.bottomSheetDialog.createRoom.CreateNewRoomDialogFragment
import com.rooms.ui.bottomSheetDialog.RoomSwitchConfirmationDialogFragment
import com.rooms.ui.bottomSheetDialog.RoomSwitchConfirmationListener
import com.rooms.ui.main.*
import com.rooms.ui.inAppNotification.InsideRoomHeaderNotificationView
import com.rooms.ui.room.polls.PollSelectionListener
import com.rooms.util.AudioRoomCommonUtils
import com.rooms.util.AudioRoomCommonUtils.isInAnotherRoom
import gg.turnip.in_app_notification.InAppNotificationApi
import gg.turnip.platform.App
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success
import kotlinx.android.synthetic.main.fragment_personal_room_list.*
import kotlinx.android.synthetic.main.fragment_personal_room_list.loading_view
import kotlinx.android.synthetic.main.fragment_rooms_list.roomList
import kotlinx.android.synthetic.main.rooms_header_layout.*

class PersonalRoomListFragment : BaseNavFragment(), RoomListAdapter.RoomListItemSelectedListener,
    CreateNewRoomDialogFragment.CreateNewRoomListener {

    var personalRoomList = mutableListOf<Room>()
    var ownedClubList = mutableListOf<Club>()
    private val sharedViewModel: RoomSharedViewModel by viewModels(ownerProducer = { requireActivity() })


    private val viewModel: PersonalRoomListViewModel by viewModels()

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
        viewModel.getPersonalRoomList()

        roomList.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
        ownedClubList =
            PersonalRoomListFragmentArgs.fromBundle(requireArguments()).ownedClubList.toMutableList()


        create_personal_room_layout.setOnClickListener {
//            CreateNewRoomDialogFragment.newInstance(false, null, null, ownedClubList, this).show(
//                childFragmentManager, tag
//            )
        }

        wireObservers()
    }


        override fun onResume() {
            super.onResume()
            setupInAppHeaderNotification()
        }

    private fun setupInAppHeaderNotification() {
        val currentlyJoinedRoomInfo = AudioRoomCommonUtils.getCurrentJoinedRoomInfo()
        val currentJoinedChannel = AudioRoomCommonUtils.getCurrentlyJoinedChannel()
        var room: Room? = null
        personalRoomList?.forEach {
            if (currentJoinedChannel == it.agoraChannel) {
                room = it
            }
        }
        //todo
        if (currentlyJoinedRoomInfo != null) {
            val insideRoomNotificationView =
                InsideRoomHeaderNotificationView(requireContext(), null, findNavController())
            val view = insideRoomNotificationView.getView(currentlyJoinedRoomInfo)
            room?.let {
                App.getAPI(InAppNotificationApi::class.java)?.setupInAppHeaderNotification(view)
            }
            App.getAPI(InAppNotificationApi::class.java)?.showInAppHeaderNotification()
        } else {
            App.getAPI(InAppNotificationApi::class.java)?.hideInAppHeaderNotification()
        }
    }

    private fun wireObservers() {
        sharedViewModel.pusherRoomEvent.observe(viewLifecycleOwner, Observer {
                onPusherRoomEvent(it.getContentIfNotHandled())
        })

        viewModel.personalRoomList.observe(viewLifecycleOwner, personalRoomListObserver)

        swipe_refresh.setOnRefreshListener { fetchPersonalRoomsList() }
    }

    private fun fetchPersonalRoomsList() {
        viewModel.getPersonalRoomList()
    }

    private fun onPusherRoomEvent(event: RoomPusherEvent?) {
        event?.payload?.let { eventMetadata ->
            var itemIndex = -1
            var roomInfo: Room? = null
            personalRoomList.forEachIndexed { index, room ->
                if (eventMetadata._id == room._id) {
                    itemIndex = index
                    roomInfo = room
                }
            }
            if (itemIndex > -1 && roomInfo != null) {
                personalRoomList[itemIndex] =
                    roomInfo!!.copy(memberCount = eventMetadata.memberCount, members = eventMetadata.members, score = eventMetadata.score)
                personalRoomList.sortByDescending { it.score }
                populateRoomList()
            }
        }
    }



    private val personalRoomListObserver =
        Observer<StatefulResult<PersonalRoomListResponse>> { state ->
            when (state) {
                is Success<PersonalRoomListResponse> -> {
                    swipe_refresh.isRefreshing = false
                    loading_view.visibility = View.GONE
                    personalRoomList.clear()
                    personalRoomList.addAll(state.data.data.rooms)
                    populateRoomList()
                }
                is Loading -> {
                    loading_view.visibility = View.VISIBLE
                } else -> {
                    swipe_refresh.isRefreshing = false
            }
            }
        }

    private fun populateRoomList() {
        val roomListWithType = mutableListOf<RoomsListWithType>()
        personalRoomList.let {
            val currentJoinedChannel = AudioRoomCommonUtils.getCurrentlyJoinedChannel()
            if (it.isNotEmpty()) {
                repeat(it.size) { count ->
                    it[count].joined = currentJoinedChannel == it[count].agoraChannel
                    if (it[count].club == null) {
                        roomListWithType.add(
                            RoomsListWithType(
                                ContentType.AUDIO_ROOMS_WITHOUT_CLUB,
                                it[count]
                            )
                        )
                    } else {
                        roomListWithType.add(
                            RoomsListWithType(
                                ContentType.AUDIO_ROOMS_WITH_CLUB,
                                it[count]
                            )
                        )
                    }

                }
            } else {
                create_personal_room_layout.visibility = View.GONE
                roomListWithType.add(
                    RoomsListWithType(
                        ContentType.MY_ROOMS,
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
                this,
                object : PollSelectionListener {
                    override fun onOptionSelection(pollId: String, optionId: String) {
                        TODO("Not yet implemented")
                    }

                    override fun deletePoll(pollId: String) {
                        TODO("Not yet implemented")
                    }

                    override fun endPoll(pollId: String) {
                        TODO("Not yet implemented")
                    }

                    override fun seeResponses(pollId: String) {
                        TODO("Not yet implemented")
                    }

                }
            )
        } else {
            (roomList.adapter as RoomListAdapter).updateRoomListData(roomListWithType)
        }
    }

    override fun onRoomSelected(roomSelected: RoomSelected?,isNewleyCreatedRoom: Boolean) {
        roomSelected?.let {
            if (isInAnotherRoom(roomSelected.agoraChannel)) {
                showSwitchChannelDialog(roomSelected,isNewleyCreatedRoom)
            } else
                launchRoomDetails(roomSelected,isNewleyCreatedRoom)
        }
    }

    fun launchRoomDetails(roomSelected: RoomSelected,isNewleyCreatedRoom: Boolean) {
        val action =
            PersonalRoomListFragmentDirections.actionPersonalRoomListFragmentToRoomDetailsContainerFragment(
                roomSelected._id,
                roomSelected.name,
                roomSelected.agoraChannel,
                roomSelected.thumbnail_url,
                isNewleyCreatedRoom,
                roomSelected.clubId ?: ""
            )
        findNavController().navigate(action)

    }

    private fun showSwitchChannelDialog(roomSelected: RoomSelected,isNewleyCreatedRoom: Boolean) {
        val dialog = RoomSwitchConfirmationDialogFragment.newInstance(roomSelected,
            object : RoomSwitchConfirmationListener {
                override fun onConfirmed(roomSelected: RoomSelected) {
                    launchRoomDetails(roomSelected,isNewleyCreatedRoom)
                }
            })
        dialog.show(childFragmentManager, "room_switch_confirmation")
    }


    override fun onShareButtonClicked(roomName: String, inviteDynamicLink: String) {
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

    fun refreshRoomList() {
        viewModel.getPersonalRoomList()
    }

    override fun onNewRoomCreated(room: Room) {
        onRoomSelected(
            RoomSelected(
                room._id,
                room.agoraChannel,
                room.name,
                room.thumbnailUrl,
                room.club?._id
            ),
            isNewleyCreatedRoom = true
        )

    }

    override fun startClubCreationFlow() {
        // Not required
    }
}