package com.rooms.ui.club

import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.rooms_ui.R
import com.rooms.network.data.clubdetail.ClubDetails
import com.rooms.network.data.clubdetail.ClubDetailsResponse
import com.rooms.network.data.pusher.RoomPusherEvent
import com.rooms.network.data.roomList.Room
import com.rooms.ui.bottomSheetDialog.RoomSwitchConfirmationDialogFragment
import com.rooms.ui.bottomSheetDialog.RoomSwitchConfirmationListener
import com.rooms.ui.inAppNotification.InsideRoomHeaderNotificationView
import com.rooms.ui.main.*
import com.rooms.ui.room.polls.PollSelectionListener
import com.rooms.util.AudioRoomCommonUtils
import gg.turnip.in_app_notification.InAppNotificationApi
import gg.turnip.platform.App
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success
import kotlinx.android.synthetic.main.fragment_club_rooms_list.*

class ClubRoomsListFragment : Fragment(),
    RoomListAdapter.RoomListItemSelectedListener {

    private var updatedRoomList: MutableList<Room>? = null
    private val clubDetailsViewModel: ClubDetailsViewModel by viewModels(ownerProducer = { requireActivity() })
    private val sharedViewModel: RoomSharedViewModel by viewModels(ownerProducer = { requireActivity() })

    private var clubDetails: ClubDetails? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_club_rooms_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        wireObservers()
        clubRoomList.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
    }

    override fun onResume() {
        super.onResume()
        val currentlyJoinedRoomInfo = AudioRoomCommonUtils.getCurrentJoinedRoomInfo()
        val currentJoinedChannel = AudioRoomCommonUtils.getCurrentlyJoinedChannel()
        var room: Room? = null
        updatedRoomList?.forEach {
            if (currentJoinedChannel == it.agoraChannel) {
                room = it
            }
        }
        if (currentlyJoinedRoomInfo != null) {
            //TODO change to activity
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
        clubDetailsViewModel.clubDetails.observe(viewLifecycleOwner, clubDetailsObserver)

        sharedViewModel.pusherRoomEvent.observe(viewLifecycleOwner, Observer {
            onPusherRoomEvent(it.getContentIfNotHandled())
        })
    }

    private fun setRoomListToAdapter(roomListWithType: MutableList<RoomsListWithType>) {
        if (clubRoomList.adapter == null) {
            clubRoomList.adapter = RoomListAdapter(
                requireContext(),
                roomListWithType,
                this,
                object :PollSelectionListener {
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
            (clubRoomList.adapter as RoomListAdapter).updateRoomListData(roomListWithType)
        }
    }


    private fun populateRoomList() {
        updatedRoomList?.let { allRoomsList ->
            val roomListWithType = mutableListOf<RoomsListWithType>()
            val currentJoinedChannel = AudioRoomCommonUtils.getCurrentlyJoinedChannel()
            if (allRoomsList.isNotEmpty()) {
                allRoomsList.let {
                    repeat(it.size) { count ->
                        allRoomsList[count].joined =
                            currentJoinedChannel == allRoomsList[count].agoraChannel
                        if (it[count].roomType == com.rooms.network.data.roomdetails.RoomType.CHAT.value) {
                            roomListWithType.add(
                                RoomsListWithType(
                                    ContentType.CHAT_ROOMS_WITHOUT_CLUB,
                                    allRoomsList[count]
                                )
                            )
                        } else {
                            roomListWithType.add(
                                RoomsListWithType(
                                    ContentType.AUDIO_ROOMS_WITHOUT_CLUB,
                                    allRoomsList[count]
                                )
                            )
                        }
                    }
                }
            }
            setRoomListToAdapter(roomListWithType)
        }
    }

    private val clubDetailsObserver = Observer<StatefulResult<ClubDetailsResponse>> { state ->
        when (state) {
            is Success<ClubDetailsResponse> -> {
//                room_list_swipe_container.isRefreshing = false
                clubDetails = state.data.data
//                nitClubDetailsView()
                updatedRoomList = clubDetails?.rooms as MutableList<Room>?
                populateRoomList()
            }
            is Loading -> {
            }
            is Failed -> {
            }
        }
    }

    private fun onPusherRoomEvent(event: RoomPusherEvent?) {
        event?.payload?.let { eventMetadata ->

            clubDetails?.let { clubDetails ->
                var itemIndex = -1
                var roomInfo: Room? = null
                clubDetails.rooms.forEachIndexed { index, room ->
                    if (eventMetadata._id == room._id) {
                        itemIndex = index
                        roomInfo = room
                    }
                }
                if (itemIndex > -1 && updatedRoomList != null && roomInfo != null) {
                    updatedRoomList!![itemIndex] =
                        roomInfo!!.copy(
                            members = eventMetadata.members,
                            memberCount = eventMetadata.memberCount,
                            score = eventMetadata.score
                        )
                    updatedRoomList?.sortByDescending { it.score }
                    populateRoomList()
                }

            }

        }

    }


    companion object {
        @JvmStatic
        fun newInstance() =
            ClubRoomsListFragment().apply {
                arguments = Bundle().apply {

                }
            }
    }

    override fun onRoomSelected(roomSelected: RoomSelected?, isNewleCreatedRoom: Boolean) {
        roomSelected?.let {
            if (AudioRoomCommonUtils.isInAnotherRoom(roomSelected.agoraChannel)) {
                showSwitchChannelDialog(roomSelected, isNewleCreatedRoom)
            } else
                launchRoomDetails(roomSelected, isNewleCreatedRoom)
        }
    }


    private fun showSwitchChannelDialog(roomSelected: RoomSelected, isNewleyCreatedRoom: Boolean) {
        val dialog = RoomSwitchConfirmationDialogFragment.newInstance(roomSelected,
            object : RoomSwitchConfirmationListener {
                override fun onConfirmed(roomSelected: RoomSelected) {
                    launchRoomDetails(roomSelected, isNewleyCreatedRoom)
                }
            })
        dialog.show(childFragmentManager, "room_switch_confirmation")
    }


    fun launchRoomDetails(roomSelected: RoomSelected, isNewleyCreatedRoom: Boolean) {
        if (findNavController().currentDestination?.id == R.id.clubDetailsFragment) {
            val action =
                ClubDetailsFragmentDirections.actionClubDetailsFragmentToRoomDetailsContainerFragment(
                    roomSelected._id,
                    roomSelected.name,
                    roomSelected.agoraChannel,
                    roomSelected.thumbnail_url,
                    isNewleyCreatedRoom,
                    roomSelected.clubId ?: ""
                )
            findNavController().navigate(action)
        }
    }

    override fun onShareButtonClicked(roomName: String, inviteDynamicLink: String) {
        if (!TextUtils.isEmpty(inviteDynamicLink)) {
            val shareRoomInviteLink = Intent(Intent.ACTION_SEND)
            shareRoomInviteLink.type = "text/*"
            shareRoomInviteLink.putExtra(
                Intent.EXTRA_TEXT,
                "Join $roomName @ $inviteDynamicLink"
            )
            val intent =
                Intent.createChooser(shareRoomInviteLink, "Invite Friends to your room")
            startActivity(intent)
        }
    }
}