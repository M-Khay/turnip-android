package com.rooms.ui.club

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
import com.example.rooms_ui.databinding.FragmentClubRoomsListBinding
import com.rooms.network.data.clubdetail.ClubDetails
import com.rooms.network.data.clubdetail.ClubDetailsResponse
import com.rooms.network.data.pusher.RoomPusherEvent
import com.rooms.network.data.roomList.Room
import com.rooms.ui.main.ContentType
import com.rooms.ui.main.RoomListAdapter
import com.rooms.ui.main.RoomSelected
import com.rooms.ui.main.RoomSharedViewModel
import com.rooms.ui.main.RoomsListWithType
import com.rooms.util.AudioRoomCommonUtils
import com.rooms.util.AudioRoomCommonUtils.launchShareRoom
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.LiveEvent

class ClubRoomsListFragment : Fragment(),
    RoomListAdapter.RoomListItemSelectedListener {

    private var updatedRoomList: MutableList<Room>? = null
    private val clubDetailsViewModel: ClubDetailsViewModel by viewModels(ownerProducer = { requireActivity() })
    private val sharedViewModel: RoomSharedViewModel by viewModels(ownerProducer = { requireActivity() })

    private var clubDetails: ClubDetails? = null

    val mBinding : FragmentClubRoomsListBinding by viewBinding(
        FragmentClubRoomsListBinding::bind)

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return mBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        wireObservers()
    }

    override fun onResume() {
        super.onResume()
        //(parentFragment as? ClubDetailsFragment)?.showClubHeaders()
    }

    private fun wireObservers() {
        clubDetailsViewModel.clubDetails.observe(viewLifecycleOwner, clubDetailsObserver)

        sharedViewModel.pusherRoomEvent.observe(viewLifecycleOwner) {
            onPusherRoomEvent(it.getContentIfNotHandled())
        }
    }

    private fun setRoomListToAdapter(roomListWithType: MutableList<RoomsListWithType>) {
        if (mBinding.clubRoomList.adapter == null) {
            mBinding.clubRoomList.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
            mBinding.clubRoomList.adapter = RoomListAdapter(
                requireContext(),
                roomListWithType,
                this,
                findNavController().currentDestination?.id,
                null
            )
        } else {
            (mBinding.clubRoomList.adapter as RoomListAdapter).updateRoomListData(roomListWithType)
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

    private val clubDetailsObserver = Observer<StatefulResult<LiveEvent<ClubDetailsResponse>>> { state ->
        when (state) {
            is Success<LiveEvent<ClubDetailsResponse>> -> {
//                room_list_swipe_container.isRefreshing = false
                clubDetails = state.data.peekContent().data
//                nitClubDetailsView()
                updatedRoomList = clubDetails?.rooms as MutableList<Room>?
                populateRoomList()
            }
            is Loading -> {

            }
            is Failed -> {

            }

            else -> {}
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

    override fun onRoomSelected(roomSelected: RoomSelected?, isNewleyCreatedRoom: Boolean) {
        (parentFragment as? ClubDetailsFragment)?.onRoomSelected(roomSelected, isNewleyCreatedRoom)
    }

    override fun onShareButtonClicked(roomName: String, inviteDynamicLink: String) {
        if (!TextUtils.isEmpty(inviteDynamicLink)) {
            launchShareRoom(roomName, inviteDynamicLink, requireContext())
        }
    }
}