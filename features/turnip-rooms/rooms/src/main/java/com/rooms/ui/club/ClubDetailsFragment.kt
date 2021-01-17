package com.rooms.ui.club

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.text.TextUtils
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
import com.example.rooms_ui.R
import com.rooms.network.data.clubdetail.ClubDetails
import com.rooms.network.data.clubdetail.ClubDetailsResponse
import com.rooms.network.data.roomhome.Club
import com.rooms.service.event.RoomEvent
import com.rooms.service.event.RoomRxBus
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.bottomSheetDialog.CreateNewRoomDialogFragment
import com.rooms.ui.bottomSheetDialog.RoomSwitchConfirmationDialogFragment
import com.rooms.ui.main.*
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success
import kotlinx.android.synthetic.main.empty_ghost_view_with_button.*
import kotlinx.android.synthetic.main.fragment_club_details.*
import kotlinx.android.synthetic.main.rooms_header_layout.*

val TAG = ClubDetailsFragment::class.java.name

class ClubDetailsFragment : BaseNavFragment(),
    RoomListAdapter.RoomListItemSelectedListener {

    private val args: ClubDetailsFragmentArgs by navArgs()
    private val viewModel: ClubDetailsViewModel by viewModels(ownerProducer = {requireParentFragment()})

    private var clubDetails: ClubDetails? = null
    private var delayedFetch : Boolean = false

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
        viewModel.clubDetails.observe(viewLifecycleOwner, clubDetailsObserver)
        clubRoomList.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
        back_icon.setOnClickListener {
            onBackPressed()
        }
        addMemeber.setOnClickListener {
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

        addNewRoomToClub.setOnClickListener {
            CreateNewRoomDialogFragment.newInstance(true, null,args.roomId,  emptyList<Club>()).show(
                childFragmentManager, tag
            )
        }
        empty_ghost_view_cta.setOnClickListener {
            CreateNewRoomDialogFragment.newInstance(true, null,args.roomId, emptyList<Club>()).show(
                childFragmentManager, tag
            )
        }
        setting.setOnClickListener {
            delayedFetch = true
            findNavController().navigate(ClubDetailsFragmentDirections.actionClubDetailsFragmentToClubSettingsFragment())
        }

        addMemeber.setOnClickListener {
            shareClubLink()
        }
    }

    private fun scheduleFetchClubDetails() {
        if (delayedFetch) {
            delayedFetch = false
            //delay for data to reflect on recent changes
            Handler().postDelayed({viewModel.getClubDetails(args.roomId)},500)
        } else {
            viewModel.getClubDetails(args.roomId)
        }
    }

    private val clubDetailsObserver = Observer<StatefulResult<ClubDetailsResponse>> { state ->
        when (state) {
            is Success<ClubDetailsResponse> -> {
                loading_view.visibility= View.GONE
                val allRoomsList = state.data.data.rooms
                clubDetails = state.data.data
                initClubDetailsView()
                    val roomListWithType = mutableListOf<RoomsListWithType>()
                if (allRoomsList.isNotEmpty()) {
                    roomsListTitle.visibility = View.VISIBLE
                    allRoomsList.let {
                        repeat(it.size) { count ->
                            roomListWithType.add(
                                RoomsListWithType(
                                    RoomType.ALL_ROOMS_WITHOUT_CLUB,
                                    allRoomsList[count]
                                )
                            )
                        }
                    }
                    empty_room_list_ghost_view.visibility = View.GONE

                } else {
                    roomsListTitle.visibility = View.INVISIBLE
                    empty_room_list_ghost_view.visibility = View.VISIBLE
                }
                clubRoomList.adapter = RoomListAdapter(
                    requireContext(),
                    roomListWithType,
                    this
                )
            }
            is Loading -> {
                loading_view.visibility= View.VISIBLE
            }
            is Failed -> {
                empty_room_list_ghost_view.visibility = View.VISIBLE
            }
        }
    }

    private fun initClubDetailsView() {
        clubDetails?.let {
            Glide.with(requireContext()).load(it.thumbnailUrl).fitCenter()
                .into(clubImage as ImageView)
            clubName.text = it.name
            roomCount.text = "${it.roomCount} Rooms"
            memberCount.text = "${it.memberCount} Members"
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
            ClubDetailsFragmentDirections.actionClubDetailsFragmentToRoomDetailsFragment(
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

     fun refreshRoomList(){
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
            val intent = Intent.createChooser(shareClubInviteLink, "Invite friends to your club")
            startActivity(intent)
        }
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