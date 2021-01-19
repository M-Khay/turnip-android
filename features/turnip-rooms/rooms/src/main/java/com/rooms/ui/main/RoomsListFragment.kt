package com.rooms.ui.main

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.rooms_ui.R
import com.google.android.gms.tasks.OnSuccessListener
import com.google.firebase.dynamiclinks.PendingDynamicLinkData
import com.rooms.appState.AppEventListener
import com.rooms.appState.UserStateManager
import com.rooms.database.ClubIcons
import com.rooms.database.RoomIcons
import com.rooms.network.data.clubdetail.ClubDetailsResponse
import com.rooms.network.data.pusher.RoomPusherEvent
import com.rooms.network.data.roomInvite.JoinRoomResponse
import com.rooms.network.data.roomInvite.RoomInviteResponse
import com.rooms.network.data.roomList.Room
import com.rooms.network.data.roomList.RoomsListResponse
import com.rooms.network.data.roomhome.Club
import com.rooms.network.data.roomhome.RoomsHomeResponse
import com.rooms.service.event.RoomEvent
import com.rooms.service.event.RoomRxBus
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.bottomSheetDialog.*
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
    ClubListAdapter.ClubListItemSelectedListener,
    AppEventListener , CreateNewRoomDialogFragment.CreateNewRoomListener{

    private val viewModel: RoomsListViewModel by viewModels()
    private val sharedViewModel: RoomSharedViewModel by viewModels(ownerProducer = { requireActivity() })
    private val TAG = RoomsListFragment::javaClass.name

    private var ownedClubList = mutableListOf<Club>()

    private var personalRoomList = arrayListOf<Room>()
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
                if (isClubInvite) {
                    viewModel.joinInvitedClub(it)
                } else {
                    viewModel.joinInvitedRoom(it)
                }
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
            if (create_fab_option.visibility == View.VISIBLE) {
                dismissFab()
            } else {
                showFab()
            }
        }
        create_fab_option.findViewById<TextView>(R.id.room_tv).setOnClickListener {
            dismissFab()
            CreateNewRoomDialogFragment.newInstance(false, null, null, ownedClubList,this).show(
                childFragmentManager, tag
            )
        }
        create_fab_option.findViewById<TextView>(R.id.club_tv).setOnClickListener {
            dismissFab()
            CreateNewClubDialogFragment.newInstance(true, null).show(
                childFragmentManager, tag
            )
        }

        fab_overlay.setOnClickListener {
            dismissFab()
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
        viewModel.joinClubDetails.observe(
            viewLifecycleOwner,
            Observer<StatefulResult<ClubDetailsResponse>> { state ->
                when (state) {
                    is Success<ClubDetailsResponse> -> {
                        onClubSelected(ClubSelected(state.data.data._id))
                        viewModel.clearLastInvitedClubDetails()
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
                        loading_view.visibility = View.GONE
                        error_view.visibility = View.GONE
                        roomList.visibility = View.VISIBLE
                        val roomListWithType = mutableListOf<RoomsListWithType>()

                        sharedViewModel.subscribeToRoomEvents(state.data.data.pusherChannels)
                        sharedViewModel.saveSubscribeChannels(state.data.data.pusherChannels)

                        personalRoomList.clear()
                        val allRoomsList = state.data.data.rooms
                        val currentJoinedChannel = getCurrentlyJoinedChannel()
                        allRoomsList.let {
                            if (it.isNotEmpty()) {
                                create_fab.visibility = View.VISIBLE
                                roomListWithType.add(
                                    RoomsListWithType(
                                        RoomType.HEADER,
                                        "All rooms"
                                    )
                                )
                            } else {
                                create_fab.visibility = View.GONE
                                roomListWithType.add(
                                    RoomsListWithType(
                                        RoomType.MY_ROOMS,
                                        null
                                    )
                                )

                            }
                            repeat(it.size) { count ->
                                allRoomsList[count].joined =
                                    currentJoinedChannel == allRoomsList[count].agoraChannel
                                if (it[count].club == null) {
                                    if (!personalRoomList.contains(it[count]))
                                        personalRoomList.add(it[count])
                                    roomListWithType.add(
                                        RoomsListWithType(
                                            RoomType.ALL_ROOMS_WITHOUT_CLUB,
                                            allRoomsList[count]
                                        )
                                    )

                                } else {
                                    roomListWithType.add(
                                        RoomsListWithType(
                                            RoomType.ALL_ROOMS_WITH_CLUB,
                                            allRoomsList[count]
                                        )
                                    )
                                }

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

                        val clubsList = state.data.data.clubs.toMutableList()
                        ownedClubList.clear()
                        clubsList.forEach {
                            if (it.owner) {
                                ownedClubList.add(it)
                            }
                        }
                        clubsList.add(
                            0, Club(
                                "",
                                "Personal",
                                state.data.data.personalRooms.roomsCount,
                                false,
                                "",
                                false,
                                0
                            )
                        )

                        clubList.adapter = ClubListAdapter(
                            context = requireContext(),
                            clubList = clubsList,
                            clubListItemSelectedListener = this
                        )

                        val clubOptions = state.data.data.clubOptions
                        val clubIconsList = mutableListOf<ClubIcons>()
                        clubOptions.iconUrls.forEach {
                            clubIconsList.add(
                                ClubIcons(
                                    0,
                                    it.iconSelectedUrl,
                                    it.iconUnselectedUrl
                                )
                            )
                        }
                        viewModel.saveClubIconsListInDB(clubIconsList)

                        val roomOptions = state.data.data.roomOptions
                        val roomIconsList = mutableListOf<RoomIcons>()
                        roomOptions.iconUrls.forEach {
                            roomIconsList.add(
                                RoomIcons(
                                    0,
                                    it.iconSelectedUrl,
                                    it.iconUnselectedUrl
                                )
                            )
                        }
                        viewModel.saveRoomIconsListInDB(roomIconsList)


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
            //viewModel.getRoomsList(requireActivity())
            viewModel.getRoomsHomeList(requireActivity())
        }
    }

    companion object {
        val dynamicLinkSuccessListener =
            OnSuccessListener<PendingDynamicLinkData> { pendingDynamicLinkData ->
                val deepLink = pendingDynamicLinkData.link
                if (deepLink.toString().contains("club")) {
                    isClubInvite = true
                    inviteCode = deepLink.toString().replace("https://clubs.turnip.gg/", "")
                } else {
                    inviteCode = deepLink.toString().replace("https://rooms.turnip.gg/", "")
                }
            }
        var inviteCode: String? = null
        var isClubInvite: Boolean = false
    }

    override fun onResume() {
        super.onResume()
        UserStateManager.registerAppStateListener(this)
//        viewModel.getRoomsList(requireActivity())
        viewModel.getRoomsHomeList(requireActivity())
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
        val action =
            RoomsListFragmentDirections.actionRoomsListFragmentToRoomDetailsFragment(
                roomSelected._id,
                roomSelected.name,
                roomSelected.token,
                roomSelected.agoraChannel,
                roomSelected.thumbnail_url
            )
        findNavController().navigate(action)


    }

    private fun showSwitchChannelDialog(roomSelected: RoomSelected) {
        val dialog = RoomSwitchConfirmationDialogFragment.newInstance(roomSelected,
            object : RoomSwitchConfirmationListener {
                override fun onConfirmed(roomSelected: RoomSelected) {
                    launchRoomDetails(roomSelected)
                }
            })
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
        viewModel.getRoomsHomeList(requireActivity())
    }

    override fun onClubSelected(clubSelected: ClubSelected?) {
        if (clubSelected?._id == "") {
            if (AuthUtils.isUserTokenPresent()) {
                val action =
                    RoomsListFragmentDirections.actionRoomsListFragmentToPersonalRoomListFragment(
                        personalRoomList.toTypedArray(),
                        ownedClubList.toTypedArray()
                    )
                findNavController().navigate(action)
            } else {
                initiateLogin()
            }

        } else {
            val action =
                RoomsListFragmentDirections.actionRoomsListFragmentToClubDetailsFragment(
                    clubSelected?._id ?: ""
                )
            findNavController().navigate(action)
        }
    }

    private fun dismissFab() {
        create_fab.setImageResource(R.drawable.ic_fab_open)
        create_fab_option.visibility = View.GONE
        create_fab.backgroundTintList =
            ColorStateList.valueOf(resources.getColor(R.color.colorAccent))
        fab_overlay.visibility = View.GONE

    }

    private fun showFab() {
        create_fab.backgroundTintList = ColorStateList.valueOf(resources.getColor(R.color.grey_med))
        create_fab.setImageResource(R.drawable.ic_fab_close)
        create_fab_option.visibility = View.VISIBLE
        fab_overlay.visibility = View.VISIBLE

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

    override fun onNewRoomCreated(room: Room) {
        onRoomSelected(RoomSelected(room._id,room.agoraChannel,room.token,room.name,room.thumbnailUrl))

    }

    override fun startClubCreationFlow() {
        CreateNewClubDialogFragment.newInstance(true, null).show(
            childFragmentManager, tag
        )
    }

}