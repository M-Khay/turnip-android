package com.rooms.ui.room.info

import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import android.text.method.ScrollingMovementMethod
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.rooms_ui.R
import com.rooms.network.data.registration.EndRegistrationRequest
import com.rooms.network.data.registration.RegistrationStateRequest
import com.rooms.network.data.roomdetails.RegistrationState
import com.rooms.network.data.roomdetails.RoomDetailsResponse
import com.rooms.network.data.roomdetails.RoomInfo
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.bottomSheetDialog.DateTimeUtil
import com.rooms.ui.bottomSheetDialog.RoomInfoMoreOptionsDialogFragment
import com.rooms.ui.bottomSheetDialog.RoomInformationContainerDialogFragment
import com.rooms.ui.room.container.RoomDetailsContainerViewModel
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.Log
import kotlinx.android.synthetic.main.fragment_room_info.*
import kotlinx.android.synthetic.main.registration_state_view.*
import kotlinx.android.synthetic.main.room_info_actions_view.*


private const val NEWLY_CREATED_ROOM = "newly_created_room"

class RoomInfoFragment : BaseNavFragment(),
    RoomInfoMoreOptionsDialogFragment.MoreOptionsCallbackListener {
    private val roomContainerViewModel: RoomDetailsContainerViewModel by viewModels(ownerProducer = { requireParentFragment() })
    val addOrEditRoomInfoViewModel: AddOrEditRoomInfoViewModel by viewModels({ this })
    val roomRegistrationDetailsViewModel: RoomRegistrationDetailsViewModel by viewModels({this})
    val roomInfoViewModel: RoomInfoViewModel by viewModels()


    private var roomInfo: RoomInfo? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_room_info, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        wireObserver()
        wireListeners()


    }

    private fun wireObserver() {
        roomContainerViewModel.roomDetails.observe(
            viewLifecycleOwner,
            Observer<StatefulResult<RoomDetailsResponse>> { state ->
                when (state) {
                    is Loading -> {
                        loading_view.visibility = View.VISIBLE
                    }
                    is Success<RoomDetailsResponse> -> {
                        loading_view.visibility = View.GONE
                        roomInfo = state.data.data
                        setupRoomInfoView()
                    }
                }
            })

        addOrEditRoomInfoViewModel.addOrEditRoomInfo.observe(
            viewLifecycleOwner,
            Observer<StatefulResult<RoomDetailsResponse>> { state ->
                when (state) {
                    is Loading -> {

                    }
                    is Success<RoomDetailsResponse> -> {
                        roomInfo = state.data.data
                        setupRoomInfoView()
                    }
                }
            })

        roomRegistrationDetailsViewModel.roomDetails.observe(
            viewLifecycleOwner,
            Observer<StatefulResult<RoomDetailsResponse>> { state ->
                when (state) {
                    is Success<RoomDetailsResponse> -> {
                        roomInfo = state.data.data
                        setupRoomInfoView()
                        // To be replaced with Livedata that is consumed onlhy once.
                        Log.d("RoomRegistration", state.data.toString())
                    }
                    is Failed -> {
                        Log.d("RoomRegistration", "FAILED")
                    }
                }
            })

    }

    private fun showRegistrationState(state: RegistrationState) {
        when (state) {
            RegistrationState.SOLD_OUT -> {
                userRegistered.visibility = View.GONE
                registrationState.visibility = View.VISIBLE
                registrationStateContainer.visibility = View.VISIBLE
                title.text = resources.getString(R.string.registration_full)
                icon.setImageResource(R.drawable.ic_registration_full)
            }
            RegistrationState.INACTIVE -> {
                registrationState.visibility = View.VISIBLE
                registrationStateContainer.visibility = View.VISIBLE
                title.text = resources.getString(R.string.registration_ended)
                icon.setImageResource(R.drawable.ic_registration_ended)
                userRegistered.visibility = View.GONE
            }

            RegistrationState.REGISTERED -> {
                registrationState.visibility = View.VISIBLE
                userRegistered.visibility = View.VISIBLE
                registrationStateContainer.visibility = View.GONE
            }
        }
    }

    private fun setupRoomInfoView() {
        // show bottom sheet to fill in room info, only after the first time room is created and user is visiting that room
        if (arguments?.getBoolean(NEWLY_CREATED_ROOM) == true) {
            arguments?.putBoolean(NEWLY_CREATED_ROOM, false)
            RoomInformationContainerDialogFragment.newInstance(roomInfo)
                .show(childFragmentManager, tag)
        }

        if (roomInfo?.host == true) {
            controls_view.visibility = View.VISIBLE
        }
        if (roomInfo?.registrationDetails?.isNotEmpty() == true) {
//            if (roomInfo?.registrationDetails?.get(0)?.registrationRequired == true) {
            // show view as per registration state.
            when (roomInfo?.registrationDetails?.get(0)?.state) {
                RegistrationState.SOLD_OUT.value -> {
                    showRegistrationState(RegistrationState.SOLD_OUT)
                }
                RegistrationState.INACTIVE.value -> {
                    showRegistrationState(RegistrationState.INACTIVE)
                }

//                }

            }
            // check the room registration state first and then check if the user has registered or not,
            // otherwise the UI breaks in some corner cases
            if (roomInfo?.hasRegistration == true && roomInfo?.roomEntryAllowed == true && roomInfo?.host == false) {
                showRegistrationState(RegistrationState.REGISTERED)
            }
            roomInfo?.registrationDetails?.get(0)?.let {
                if (it.limitedInventory) {
                    event_slot_container.visibility = View.VISIBLE
                    event_slot_tv.text = "${it.inventoryBought} / ${it.totalInventory}"
                }
            }

        }

        roomInfo?.club?.name?.let {
            club_header_container.visibility = View.VISIBLE

            club_name.visibility = View.VISIBLE
            club_name.text = it
        }
        roomInfo?.club?.thumbnailUrl?.let {
            club_icon.visibility = View.VISIBLE
            Glide.with(this).load(it)
                .transform(CenterCrop(), RoundedCorners(18))
                .error(
                    Glide.with(this).load(R.drawable.ic_placeholder_room_club)
                        .transform(CenterCrop(), RoundedCorners(18))
                )
                .into(club_icon)
        }
        roomInfo?.thumbnailUrl?.let {
            room_icon.visibility = View.VISIBLE
            Glide.with(this).load(it)
                .transform(CenterCrop(), RoundedCorners(96))
                .error(
                    Glide.with(this).load(R.drawable.ic_placeholder_room_club)
                        .transform(CenterCrop(), RoundedCorners(96))
                )
                .into(room_icon)
        }

        roomInfo?.name?.let {
            room_name.visibility = View.VISIBLE
            room_name.text = it
        }

        roomInfo?.details?.eventTime?.let {
            event_time_container.visibility = View.VISIBLE
            event_time_tv.text = DateTimeUtil.getFormattedDateTime(it)
            event_time_tv.movementMethod = ScrollingMovementMethod()
            add_edit_details.text = resources.getString(R.string.edit_details_text)

        }
        roomInfo?.details?.prizeMoney?.let {
            event_price_container.visibility = View.VISIBLE
            event_price_tv.text = "₹ $it"
            add_edit_details.text = resources.getString(R.string.edit_details_text)

        }


        roomInfo?.details?.description?.let {
            if (it.isNotEmpty()) {
                event_details_container.visibility = View.VISIBLE
                event_details_tv.text = it
                add_edit_details.text = resources.getString(R.string.edit_details_text)
            }
        }
    }

    fun wireListeners() {
        add_edit_details.setOnClickListener {
            // open bottom sheet from here.
//            AddOrEditRoomInfoDialogFragment.newInstance(roomInfo)
//                .show(childFragmentManager, tag)
            RoomInformationContainerDialogFragment.newInstance(roomInfo)
                .show(childFragmentManager, tag)
        }

        more_options.setOnClickListener {
            RoomInfoMoreOptionsDialogFragment.newInstance(this).show(childFragmentManager, tag)
        }
//        share.setOnClickListener {
//            inviteUsingLink()
//        }
//        share_whatsapp.setOnClickListener {
//            try {
//                shareOnWhatsapp()
//            } catch (e: Exception) {
//                Log.d("Error while sharing", e.localizedMessage)
//            }
//        }
    }

    private fun shareOnWhatsapp() {
        val intent = Intent().apply {
            action = Intent.ACTION_SEND
            setPackage("com.whatsapp")
            type = "text/plain";
            putExtra(Intent.EXTRA_TEXT, "Join ${roomInfo?.name} @ ${roomInfo?.inviteDynamicLink}")
        }
        startActivity(intent)
    }


    private fun inviteUsingLink() {
        if (!TextUtils.isEmpty(roomInfo?.inviteDynamicLink)) {
            val shareRoomInviteLink = Intent(Intent.ACTION_SEND)
            shareRoomInviteLink.type = "text/*"
            shareRoomInviteLink.putExtra(
                Intent.EXTRA_TEXT,
                "Join ${roomInfo?.name} @ ${roomInfo?.inviteDynamicLink}"
            )
            val intent = Intent.createChooser(shareRoomInviteLink, "Invite Friends to your room")
            startActivity(intent)
        }
    }

    companion object {
        @JvmStatic
        fun newInstance(isNewleyCreatedRoom: Boolean) = RoomInfoFragment().apply {
            arguments = Bundle().apply {
                putBoolean(NEWLY_CREATED_ROOM, isNewleyCreatedRoom)
            }
        }
    }

    override fun endRegistration() {
        roomInfoViewModel.endRoomRegistration(
            EndRegistrationRequest(
                RegistrationStateRequest(
                    RegistrationState.INACTIVE.value
                )
            ), roomInfo?._id ?: " ", requireContext()
        )
    }

    override fun showAllEntries() {
    }
}