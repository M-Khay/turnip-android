package com.rooms.ui.club

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.text.TextUtils
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.rooms_ui.R
import com.rooms.network.data.clubdetail.ClubDetails
import com.rooms.network.data.clubdetail.ClubDetailsResponse
import com.rooms.network.data.pusher.RoomPusherEvent
import com.rooms.network.data.roomList.Room
import com.rooms.network.data.roomhome.Club
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.bottomSheetDialog.LeaveClubDialogFragment
import com.rooms.ui.bottomSheetDialog.RoomSwitchConfirmationDialogFragment
import com.rooms.ui.bottomSheetDialog.RoomSwitchConfirmationListener
import com.rooms.ui.bottomSheetDialog.createRoom.CreateNewRoomDialogFragment
import com.rooms.ui.club.dialog.ClubOptionsDialog
import com.rooms.ui.club.setting.ClubAdminDialogFragment
import com.rooms.ui.inAppNotification.InsideRoomHeaderNotificationView
import com.rooms.ui.main.*
import com.rooms.ui.settings.DeleteConfirmBottomSheet
import com.rooms.ui.settings.RoomSettingsFragment
import com.rooms.util.RoomCommonUtils
import gg.turnip.in_app_notification.InAppNotificationApi
import gg.turnip.platform.App
import gg.turnip.realtime.EventType
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success
import kotlinx.android.synthetic.main.empty_club_view_with_button.*
import kotlinx.android.synthetic.main.fragment_club_details.*

val TAG = ClubDetailsFragment::class.java.name

class ClubDetailsFragment : BaseNavFragment(),
    RoomListAdapter.RoomListItemSelectedListener,
    CreateNewRoomDialogFragment.CreateNewRoomListener {

    private val args: ClubDetailsFragmentArgs by navArgs()
    private val viewModel: ClubDetailsViewModel by viewModels(ownerProducer = { requireParentFragment() })
    private val sharedViewModel: RoomSharedViewModel by viewModels(ownerProducer = { requireActivity() })

    private var clubDetails: ClubDetails? = null
    private var delayedFetch: Boolean = false
    private var updatedRoomList: MutableList<Room>? = null
    private var leaveClub: Boolean = false
    private var deletedClub = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_club_details, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        scheduleFetchClubDetails()
        wireObservers()
        clubRoomList.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
        initListeners()
    }

    private fun initListeners() {
        back_icon.setOnClickListener {
            onBackPressed()
        }
        share_room.setOnClickListener {
            if (!TextUtils.isEmpty(clubDetails?.inviteDynamicLink)) {
                val shareRoomInviteLink = Intent(Intent.ACTION_SEND)
                shareRoomInviteLink.type = "text/*"
                shareRoomInviteLink.putExtra(
                    Intent.EXTRA_TEXT,
                    "Join ${clubDetails?.name} @ ${clubDetails?.inviteDynamicLink}"
                )
                val intent =
                    Intent.createChooser(shareRoomInviteLink, "Invite Friends to your club")
                startActivity(intent)
            }
        }

        addNewRoomToClub.setOnClickListener {
            CreateNewRoomDialogFragment.newInstance(
                true,
                args.roomId,
                emptyList<Club>(),
                this
            ).show(
                childFragmentManager, tag
            )
        }
        empty_ghost_view_cta.setOnClickListener {
            CreateNewRoomDialogFragment.newInstance(
                true,
                args.roomId,
                emptyList<Club>(),
                this
            ).show(
                childFragmentManager, tag
            )
        }
        setting.setOnClickListener {
            clubDetails?.let {
                ClubOptionsDialog.newInstance(it.permissions, it.memberCount)
                    .show(childFragmentManager, tag)
            }
        }

        share_room.setOnClickListener {
            shareClubLink()
        }

        room_list_swipe_container.setOnRefreshListener { scheduleFetchClubDetails() }

    }

    fun leaveClubCTA() {
        val dialog = LeaveClubDialogFragment.newInstance()
        dialog.show(childFragmentManager, "leave_club_bottom_sheet")
    }

    fun navigateToSettings() {
        delayedFetch = true
        findNavController().navigate(ClubDetailsFragmentDirections.actionClubDetailsFragmentToClubSettingsFragment())
    }

    fun navigateToClubMembers() {
        clubDetails?.let {
            findNavController().navigate(
                ClubDetailsFragmentDirections.actionClubDetailsFragmentToClubMembersFragment(
                    it.userId,
                    it._id,
                    it.owner
                )
            )
        }
    }

    private fun wireObservers() {
        viewModel.clubDetails.observe(viewLifecycleOwner, clubDetailsObserver)

        sharedViewModel.pusherRoomEvent.observe(viewLifecycleOwner, Observer {
            onPusherRoomEvent(it.getContentIfNotHandled())
        })

        viewModel.leaveClubResponse.observe(viewLifecycleOwner, Observer { state ->
            when (state) {
                is Success<Any> -> {
                    if (leaveClub) {
                        findNavController().popBackStack()
                    }
                }
                is Error -> {
                    Log.d(TAG, "leaveClubResponse: error")
                }
                else -> {
                }
            }
        })


        viewModel.clubDeleteResponse.observe(
            viewLifecycleOwner,
            Observer<StatefulResult<Any>> { state ->
                when (state) {
                    is Success<Any> -> {
                        if (deletedClub) {
                            onDeleteClubSuccess()
                        }
                    }
                    is Loading -> {
                        Log.d(RoomSettingsFragment.TAG, "club delete Loading ")
                    }
                    is Failed -> {
                        Log.d(RoomSettingsFragment.TAG, "club delete api failed")
                    }
                }
            })
    }

    private fun onDeleteClubSuccess() {
        findNavController().popBackStack(R.id.roomsListFragment, false)
    }

    fun onDeleteClicked() {
        val dialog = DeleteConfirmBottomSheet.newInstance(false)
        dialog.show(childFragmentManager, "delete_room_bottom_sheet")
    }

    fun inviteUsingLink() {
        if (!TextUtils.isEmpty(clubDetails?.inviteDynamicLink)) {
            val shareRoomInviteLink = Intent(Intent.ACTION_SEND)
            shareRoomInviteLink.type = "text/*"
            shareRoomInviteLink.putExtra(
                Intent.EXTRA_TEXT,
                "Join ${clubDetails?.name} @ ${clubDetails?.inviteDynamicLink}"
            )
            val intent = Intent.createChooser(shareRoomInviteLink, "Invite Friends to your club")
            startActivity(intent)
        }
    }


    private fun onPusherRoomEvent(event: RoomPusherEvent?) {
        event?.payload?.let { eventMetadata ->

            if (event.eventType == EventType.CLUB_ROLE_CHANGE.eventName) {
                if (eventMetadata._id == clubDetails?._id) {
                    if (eventMetadata.role == "admin") {
                        showClubAdminSheet()
                    } else {
                        Log.d(TAG, "removed from admin")
                    }
                    scheduleFetchClubDetails()
                } else {
                    //do nothing , as changed role for other club
                }
            } else {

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

    }

    private fun showClubAdminSheet() {
        ClubAdminDialogFragment.newInstance().show(childFragmentManager, tag)
    }

    private fun scheduleFetchClubDetails() {
        clubDetails = null
        if (delayedFetch) {
            delayedFetch = false
            //delay for data to reflect on recent changes
            Handler().postDelayed({
                if (isAdded) {
                    viewModel.getClubDetails(args.roomId)
                }
            }, 500)
        } else {
            viewModel.getClubDetails(args.roomId)
        }
    }

    private val clubDetailsObserver = Observer<StatefulResult<ClubDetailsResponse>> { state ->
        when (state) {
            is Success<ClubDetailsResponse> -> {
                room_list_swipe_container.isRefreshing = false
                loading_view.visibility = View.GONE
                clubDetails = state.data.data
                initClubDetailsView()
                updatedRoomList = clubDetails?.rooms as MutableList<Room>?
                populateRoomList()
            }
            is Loading -> {
                loading_view.visibility = View.VISIBLE
            }
            is Failed -> {
                room_list_swipe_container.isRefreshing = false
                empty_room_list_ghost_view.visibility = View.VISIBLE
            }
        }
    }

    private fun populateRoomList() {
        updatedRoomList?.let { allRoomsList ->
            val roomListWithType = mutableListOf<RoomsListWithType>()
            val currentJoinedChannel = RoomCommonUtils.getCurrentlyJoinedChannel()
            if (allRoomsList.isNotEmpty()) {
                roomsListTitle.visibility = View.VISIBLE
                allRoomsList.let {
                    repeat(it.size) { count ->
                        allRoomsList[count].joined =
                            currentJoinedChannel == allRoomsList[count].agoraChannel
                        roomListWithType.add(
                            RoomsListWithType(
                                RoomType.ALL_ROOMS_WITHOUT_CLUB,
                                allRoomsList[count]
                            )
                        )
                    }
                }
                empty_room_list_ghost_view.visibility = View.GONE
                if (RoomCommonUtils.hasCreateRoomPermissions(clubDetails?.permissions ?: emptyList())) {
                    addNewRoomToClub.visibility = View.VISIBLE
                }
            } else {
                roomsListTitle.visibility = View.INVISIBLE
                empty_room_list_ghost_view.visibility = View.VISIBLE
                addNewRoomToClub.visibility = View.GONE
                if (RoomCommonUtils.hasCreateRoomPermissions(clubDetails?.permissions ?: emptyList())) {
                    empty_ghost_view_cta.visibility = View.VISIBLE
                }else{
                    empty_ghost_view_cta.visibility = View.GONE

                }
            }
            setRoomListToAdapter(roomListWithType)
        }
    }

    private fun setRoomListToAdapter(roomListWithType: MutableList<RoomsListWithType>) {
        if (clubRoomList.adapter == null) {
            clubRoomList.adapter = RoomListAdapter(
                requireContext(),
                roomListWithType,
                this
            )
        } else {
            (clubRoomList.adapter as RoomListAdapter).updateRoomListData(roomListWithType)
        }
    }

    private fun initClubDetailsView() {
        clubDetails?.let {
            if (RoomCommonUtils.hasCreateRoomPermissions(it.permissions)) {
                addNewRoomToClub.visibility = View.VISIBLE
                empty_ghost_view_cta.visibility = View.VISIBLE
            } else {
                addNewRoomToClub.visibility = View.GONE
                empty_ghost_view_cta.visibility = View.GONE
            }
            Glide.with(requireContext()).load(it.thumbnailUrl)
                .transform(CenterCrop(), RoundedCorners(76))
                .into(clubImage as ImageView)
            clubName.text = it.name
            roomCount.text = "${it.roomCount} Rooms"
            memberCount.text =
                if (it.memberCount == 1) "${it.memberCount} Member" else "${it.memberCount} Members"
        }
    }

    override fun onRoomSelected(roomSelected: RoomSelected?, isNewleCreatedRoom: Boolean) {
        roomSelected?.let {
            if (RoomCommonUtils.isInAnotherRoom(roomSelected.agoraChannel)) {
                showSwitchChannelDialog(roomSelected, isNewleCreatedRoom)
            } else
                launchRoomDetails(roomSelected, isNewleCreatedRoom)
        }
    }


    fun launchRoomDetails(roomSelected: RoomSelected, isNewleyCreatedRoom: Boolean) {
        if (findNavController().currentDestination?.id == R.id.clubDetailsFragment) {
            val action =
                ClubDetailsFragmentDirections.actionClubDetailsFragmentToRoomDetailsContainerFragment(
                    roomSelected._id,
                    roomSelected.name,
                    roomSelected.token,
                    roomSelected.agoraChannel,
                    roomSelected.thumbnail_url,
                    isNewleyCreatedRoom
                )
            findNavController().navigate(action)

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


    fun refreshRoomList() {
        scheduleFetchClubDetails()
    }


    private fun shareClubLink() {
        if (!TextUtils.isEmpty(clubDetails?.inviteDynamicLink)) {
            val shareClubInviteLink = Intent(Intent.ACTION_SEND)
            shareClubInviteLink.type = "text/*"
            shareClubInviteLink.putExtra(
                Intent.EXTRA_TEXT,
                "Join Club ${clubDetails?.name} @ ${clubDetails?.inviteDynamicLink}"
            )
            val intent =
                Intent.createChooser(shareClubInviteLink, "Invite friends to your club")
            startActivity(intent)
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

    override fun onNewRoomCreated(room: Room) {
        onRoomSelected(
            RoomSelected(
                room._id,
                room.agoraChannel,
                room.token,
                room.name,
                room.thumbnailUrl
            ),
            isNewleCreatedRoom = true
        )
    }

    override fun startClubCreationFlow() {
        // Not required.
    }

    fun deleteClub() {
        clubDetails?.let {
            deletedClub = true
            viewModel.deleteClub(it._id, requireActivity())
        }
    }

    fun onConfirmedLeaveClub() {
        clubDetails?.let {
            leaveClub = true
            viewModel.leaveClub(it._id, requireContext())
        }

    }

    override fun onResume() {
        super.onResume()
        val currentlyJoinedRoomInfo = RoomCommonUtils.getCurrentJoinedRoomInfo()
        val currentJoinedChannel = RoomCommonUtils.getCurrentlyJoinedChannel()
        var room: Room? = null
        updatedRoomList?.forEach {
            if (currentJoinedChannel == it.agoraChannel) {
                room = it
            }
        }
        if (currentlyJoinedRoomInfo != null) {
            val insideRoomNotificationView =
                InsideRoomHeaderNotificationView(requireContext(), room, findNavController())
            val view = insideRoomNotificationView.getView(currentlyJoinedRoomInfo)
            room?.let {
                App.getAPI(InAppNotificationApi::class.java)?.setupInAppHeaderNotification(view)
            }
            App.getAPI(InAppNotificationApi::class.java)?.showInAppHeaderNotification()
        } else {
            App.getAPI(InAppNotificationApi::class.java)?.hideInAppHeaderNotification()
        }
    }


}