package com.rooms.ui.main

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
import com.google.android.gms.tasks.OnSuccessListener
import com.google.firebase.dynamiclinks.PendingDynamicLinkData
import com.rooms.appState.AppEventListener
import com.rooms.appState.UserStateManager
import com.rooms.network.data.pusher.RoomPusherEvent
import com.rooms.network.data.roomInvite.JoinRoomResponse
import com.rooms.network.data.roomInvite.RoomInviteResponse
import com.rooms.network.data.roomList.RoomsListResponse
import com.rooms.network.data.roomhome.RoomsHomeResponse
import com.rooms.service.event.RoomEvent
import com.rooms.service.event.RoomRxBus
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.bottomSheetDialog.CreateNewRoomDialogFragment
import com.rooms.ui.bottomSheetDialog.RoomSwitchConfirmationDialogFragment
import com.rooms.ui.bottomSheetDialog.SignupToJoinRoomDialogFragment
import com.rooms.ui.signInDialog.SignInDialogFragment
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.AuthUtils
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Log
import kotlinx.android.synthetic.main.error_tryagain_state_rooms.*
import kotlinx.android.synthetic.main.fragment_rooms_list.*

class RoomsListFragment : BaseNavFragment(), RoomListAdapter.RoomListItemSelectedListener,
    AppEventListener {

    private val viewModel: RoomsListViewModel by viewModels()
    private val sharedViewModel: RoomSharedViewModel by viewModels(ownerProducer = { requireActivity() })
    private val TAG = RoomsListFragment::javaClass.name

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_rooms_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        AnalyticsApiImpl.setScreen(
            requireContext(),
            Constants.AUDIO_ROOMS,
            Constants.PROP_AUDIO_ROOMS_LIST
        )

        roomList.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
        clubList.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        inviteCode?.let {
            if (AuthUtils.isUserTokenPresent()) {
                viewModel.joinInvitedRoom(it)
                inviteCode = null
            } else {
                viewModel.getInvitedRoomDetails(it)
            }
        }
        wireObservers()
        ivProfile.setOnClickListener {
            TurnipPlatformApiImpl
            if (findNavController().currentDestination?.id == R.id.roomsListFragment)
                findNavController().navigate(R.id.action_roomsListFragment_to_profileFragment)
            AnalyticsApiImpl.track(requireContext(), Constants.PROFILE)
        }
        try_again_btn.setOnClickListener { viewModel.getRoomsList(requireActivity()) }
        create_fab.setOnClickListener {
            CreateNewRoomDialogFragment.newInstance(true, null).show(
                childFragmentManager, tag)
        }
    }


    private fun wireObservers() {
        viewModel.joinRoomDetails.observe(
            viewLifecycleOwner,
            Observer<StatefulResult<JoinRoomResponse>> { state ->
                when (state) {
                    is Success<JoinRoomResponse> -> {
                        gotoInvitedRoom(state.data)
                        viewModel._joinRoomDetails.value = null
                    }
                    is Loading -> {
                        loading_view.visibility = View.VISIBLE
                    }
                }
            })
        viewModel.invitedRoomDetails.observe(
            viewLifecycleOwner,
            Observer<StatefulResult<RoomInviteResponse>> { state ->
                when (state) {
                    is Success<RoomInviteResponse> -> {
                        showSignUpToJoinRoomDialog(state.data)
                        viewModel._invitedRoomDetails.value = null
                    }
                    is Loading -> {
                        loading_view.visibility = View.VISIBLE
                    }
                }
            })

        viewModel.roomsHomeList.observe(
            viewLifecycleOwner,
            Observer<StatefulResult<RoomsHomeResponse>> { state ->
                when (state) {
                    is Success<RoomsHomeResponse> -> {
                        Log.d("RoomsHomeResponse", state.data.toString())
                    }
                }
            })
        viewModel.roomsList.observe(
            viewLifecycleOwner,
            Observer<StatefulResult<RoomsListResponse>> { state ->
                when (state) {
                    is Success<RoomsListResponse> -> {
                        loading_view.visibility = View.GONE
                        error_view.visibility = View.GONE
                        roomList.visibility = View.VISIBLE
                        val currentJoinedChannel = getCurrentlyJoinedChannel()
                        val roomListWithType = mutableListOf<RoomsListWithType>()
                        val myRoomsList = state.data.data.myRooms
                        sharedViewModel.subscribeToRoomEvents(state.data.data.pusherChannels)
                        sharedViewModel.saveSubscribeChannels(state.data.data.pusherChannels)
                        myRoomsList?.get(0)?.joined =
                            currentJoinedChannel == myRoomsList?.get(0)?.agoraChannel
                        roomListWithType.add(
                            RoomsListWithType(
                                RoomType.HEADER,
                                "Your audio room"
                            )
                        )
                        roomListWithType.add(
                            RoomsListWithType(
                                RoomType.MY_ROOMS,
                                myRoomsList?.get(0)
                            )
                        )

                        val roomsWithAccessList = state.data.data.roomsWithAccess

                        roomsWithAccessList?.let {
                            if (it.isNotEmpty())
                                roomListWithType.add(
                                    RoomsListWithType(
                                        RoomType.HEADER,
                                        "Rooms you have access to"
                                    )
                                )
                            repeat(it.size) { count ->
                                roomsWithAccessList[count]?.joined =
                                    currentJoinedChannel == roomsWithAccessList[count]?.agoraChannel

                                roomListWithType.add(
                                    RoomsListWithType(
                                        RoomType.OTHER_ROOMS,
                                        roomsWithAccessList[count]
                                    )
                                )
                            }

                        }

                        val turnipRoomsList = state.data.data.turnipRooms

                        turnipRoomsList?.let {
                            if (it.isNotEmpty())
                                roomListWithType.add(
                                    RoomsListWithType(
                                        RoomType.HEADER,
                                        "Have fun with turnip rooms"
                                    )
                                )
                            repeat(it.size) { count ->
                                turnipRoomsList[count]?.joined =
                                    currentJoinedChannel == turnipRoomsList[count]?.agoraChannel
                                roomListWithType.add(
                                    RoomsListWithType(
                                        RoomType.OTHER_ROOMS,
                                        turnipRoomsList[count]
                                    )
                                )
                            }

                        }
                        roomListWithType.add(
                            RoomsListWithType(
                                RoomType.FOOTER,
                                null
                            )
                        )

                        roomList.adapter = RoomListAdapter(
                            requireContext(),
                            roomListWithType,
                            this
                        )
                        clubList.adapter = RoomListAdapter(
                            requireContext(),
                            roomListWithType,
                            this
                        )
                    }
                    is Loading -> {

                        if (roomList.adapter == null)
                            loading_view.visibility = View.VISIBLE
                        error_view.visibility = View.GONE

                    }
                    is Failed -> {
                        loading_view.visibility = View.GONE
                        error_view.visibility = View.VISIBLE
                        roomList.visibility = View.GONE
                        Log.d(TAG, state.apiErrorMessage)
                    }
                }
            })
        sharedViewModel.pusherRoomEvent.observe(viewLifecycleOwner, Observer {
            onPusherRoomEvent(it)
        })
    }

    private fun onPusherRoomEvent(event: RoomPusherEvent?) {
        event?.let {
            viewModel.getRoomsList(requireActivity())
        }
    }

    companion object {
        val dynamicLinkSuccessListener =
            OnSuccessListener<PendingDynamicLinkData> { pendingDynamicLinkData ->
                val deepLink = pendingDynamicLinkData.link
                inviteCode = deepLink.toString().replace("https://rooms.turnip.gg/", "")
            }
        var inviteCode: String? = null
    }

    override fun onResume() {
        super.onResume()
        UserStateManager.registerAppStateListener(this)
        viewModel.getRoomsList(requireActivity())
//        viewModel.getRoomsHomeList(requireActivity())
    }

    override fun onPause() {
        super.onPause()
        UserStateManager.removeAppStateListener(this)
    }

    override fun onStop() {
        super.onStop()
        //to stop showing invited room details again and again in case when user is not logged in
        inviteCode = null
    }

    private fun showSignUpToJoinRoomDialog(roomInviteResponse: RoomInviteResponse) {
        if (!SignupToJoinRoomDialogFragment.newInstance(roomInviteResponse.data.room).isVisible)
            SignupToJoinRoomDialogFragment.newInstance(roomInviteResponse.data.room)
                .run {
                    show(
                        this@RoomsListFragment.requireParentFragment()
                            .requireParentFragment().childFragmentManager, tag
                    )
                }
    }

    private fun gotoInvitedRoom(data: JoinRoomResponse) {

        val action =
            RoomsListFragmentDirections.actionRoomsListFragmentToRoomDetailsFragment(
                data.data._id,
                data.data.name,
                data.data.token,
                data.data.agoraChannel,
                data.data.thumbnailUrl
            )
        findNavController().navigate(action)
    }

    override fun onRoomSelected(roomSelected: RoomSelected?) {
        if (roomSelected == null || TextUtils.isEmpty(roomSelected.token)) {
            initiateLogin()
        } else if (isInAnotherRoom(roomSelected.agoraChannel)) {
            showSwitchChannelDialog(roomSelected)
        } else
            launchRoomDetails(roomSelected)
    }

    fun launchRoomDetails(roomSelected: RoomSelected) {
//        val action =
//            RoomsListFragmentDirections.actionRoomsListFragmentToRoomDetailsFragment(
//                roomSelected._id,
//                roomSelected.name,
//                roomSelected.token,
//                roomSelected.agoraChannel,
//                roomSelected.thumbnail_url
//            )
//        findNavController().navigate(action)

        val tempclubId = "5ff4d2fb0c5c7a43a0be607e"
        val action =
            RoomsListFragmentDirections.actionRoomsListFragmentToClubDetailsFragment(tempclubId)
//        RoomsListFragmentDirections.
        findNavController().navigate(action)

    }

    private fun showSwitchChannelDialog(roomSelected: RoomSelected) {
        val dialog = RoomSwitchConfirmationDialogFragment.newInstance(roomSelected)
        dialog.show(childFragmentManager, "room_switch_confirmation")
    }

    private fun initiateLogin() {
        val loginDialog = SignInDialogFragment.newInstance()
        loginDialog.show(childFragmentManager, "login_fragment")
    }

    private fun getCurrentlyJoinedChannel(): String {
        val roomEvent = RoomRxBus.getLatestValue()
        if (roomEvent != null && roomEvent is RoomEvent && roomEvent.isJoined) {
            return roomEvent.channelKey ?: ""
        }
        return ""
    }

    // check if user has already joined any other channel currently
    private fun isInAnotherRoom(channel: String): Boolean {
        val roomEvent = RoomRxBus.getLatestValue()
        if (roomEvent != null && roomEvent is RoomEvent) {
            return roomEvent.channelKey != channel && roomEvent.isJoined
        }
        return false
    }

    override fun onLoginStateChanged() {
        //refresh logic
        viewModel.getRoomsList(requireActivity())
    }

//  override fun onClubSelected(roomSelected: ClubSelected?) {
//        val action = RoomsListFragmentDirections.action(
//            roomSelected.
//        )
//        findNavController().navigate(action)
//    }


}