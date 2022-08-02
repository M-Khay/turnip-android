package com.rooms.ui.room.info

import android.os.Bundle
import android.text.method.ScrollingMovementMethod
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.rooms_ui.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.rooms.network.data.registration.EndRegistrationRequest
import com.rooms.network.data.registration.RegistrationStateRequest
import com.rooms.network.data.roomdetails.RegistrationState
import com.rooms.network.data.roomdetails.RoomDetailsResponse
import com.rooms.network.data.roomdetails.RoomInfo
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.bottomSheetDialog.DateTimeUtil
import com.rooms.ui.bottomSheetDialog.RoomInfoContainerDialogFragment
import com.rooms.ui.bottomSheetDialog.RoomInfoMoreOptionsDialogFragment
import com.rooms.ui.bottomSheetDialog.RoomStatsBottomsheet
import com.rooms.ui.customView.TurnipBannerView
import com.rooms.ui.room.container.RoomDetailsContainerFragmentDirections
import com.rooms.ui.room.container.RoomDetailsContainerViewModel
import com.rooms.util.AudioRoomCommonUtils
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.Log
import kotlinx.android.synthetic.main.fragment_club_settings.remove_banner
import kotlinx.android.synthetic.main.fragment_club_settings.tvEditBanner
import kotlinx.android.synthetic.main.fragment_room_info.*
import kotlinx.android.synthetic.main.fragment_room_info.club_name
import kotlinx.android.synthetic.main.fragment_room_info.iv_room_cover
import kotlinx.android.synthetic.main.fragment_room_info.loading_view
import kotlinx.android.synthetic.main.fragment_room_info.room_name
import kotlinx.android.synthetic.main.registration_state_view.*
import kotlinx.android.synthetic.main.room_info_actions_view.*


private const val NEWLY_CREATED_ROOM = "newly_created_room"

class RoomInfoFragment(var roomInfo: RoomInfo) : BottomSheetDialogFragment(),
    RoomInfoMoreOptionsDialogFragment.MoreOptionsCallbackListener {
    private val roomContainerViewModel: RoomDetailsContainerViewModel by viewModels(ownerProducer = { requireParentFragment() })
    val addOrEditRoomInfoViewModel: AddOrEditRoomInfoViewModel by viewModels({ this })
    val roomRegistrationDetailsViewModel: RoomRegistrationDetailsViewModel by viewModels({ this })
    val roomInfoViewModel: RoomInfoViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.MyBottomSheetDialogTheme)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_room_info, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()
        wireObserver()
        wireListeners()
        iv_room_cover.initialize(this)
    }

    fun initView() {
        loading_view.visibility = View.GONE
        setupRoomInfoView()
        close_button.setOnClickListener {
            dismiss()
        }
    }

    override fun onResume() {
        super.onResume()
        setupRoomInfoView()
    }


    private fun wireObserver() {

//        roomContainerViewModel.roomDetails.observe(
//            viewLifecycleOwner,
//            Observer<StatefulResult<RoomDetailsResponse>> { state ->
//                when (state) {
//                    is Loading -> {
//                        loading_view.visibility = View.VISIBLE
//                    }
//                    is Success<RoomDetailsResponse> -> {
//                        loading_view.visibility = View.GONE
//                        roomInfo = state.data.data
//                        setupRoomInfoView()
//                    }
//                }
//            })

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

        roomInfoViewModel.roomDetails.observe(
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
                registrationState.visibility = View.VISIBLE
                userRegisteredStateContainer.visibility = View.GONE
                roomRegistrationStateContainer.visibility = View.VISIBLE
                roomRegistrationStateTitle.text = resources.getString(R.string.registration_full)
                roomRegistrationStateIcon.setImageResource(R.drawable.ic_registration_full)
            }
            RegistrationState.INACTIVE -> {
                registrationState.visibility = View.VISIBLE
                userRegisteredStateContainer.visibility = View.GONE
                roomRegistrationStateContainer.visibility = View.VISIBLE
                roomRegistrationStateTitle.text = resources.getString(R.string.registration_ended)
                roomRegistrationStateIcon.setImageResource(R.drawable.ic_registration_ended)
            }

            RegistrationState.REGISTERED -> {
                registrationState.visibility = View.VISIBLE
                userRegisteredStateContainer.visibility = View.VISIBLE
                roomRegistrationStateContainer.visibility = View.GONE
            }
            else -> {
                // when room does not have any state left don't show anything.
                userRegisteredStateContainer.visibility = View.GONE
                registrationState.visibility = View.GONE
            }
        }
    }

    private fun setupRoomInfoView() {
        // show bottom sheet to fill in room info, only after the first time room is created and user is visiting that room
        if (arguments?.getBoolean(NEWLY_CREATED_ROOM) == true) {
            arguments?.putBoolean(NEWLY_CREATED_ROOM, false)
            RoomInfoContainerDialogFragment.newInstance(roomInfo)
                .show(childFragmentManager, tag)
        }

        controls_view.visibility = if (AudioRoomCommonUtils.hasEditRoomPermissions(roomInfo?.permissions ?: arrayListOf()))  View.VISIBLE else View.GONE

        if (roomInfo?.hasRegistration == true) {
            getRegistrationItemDetails()?.let { registrationDetails ->
                // show view as per registration state.
                when (registrationDetails.state) {
                    RegistrationState.SOLD_OUT.value -> {
                        showRegistrationState(RegistrationState.SOLD_OUT)
                    }
                    RegistrationState.INACTIVE.value -> {
                        showRegistrationState(RegistrationState.INACTIVE)
                    }
                    RegistrationState.ACTIVE.value -> {
                        showRegistrationState(RegistrationState.ACTIVE)
                    }

                }
                // check the room registration state before checking if the user has registered or not,
                // otherwise the UI breaks in some corner cases
                if (roomInfo?.hasRegistration == true && roomInfo?.roomEntryAllowed == true && AudioRoomCommonUtils.isAdminOrOwner(
                        roomInfo?.role ?: ""
                    ).not()
                ) {
                    showRegistrationState(RegistrationState.REGISTERED)
                }
                // slot view
                if (registrationDetails.limitedInventory) {
                    event_slot_container.visibility = View.VISIBLE
                    event_slot_tv.text =
                        "${registrationDetails.totalInventory - registrationDetails.inventoryBought} / ${registrationDetails.totalInventory}"
                } else {
                    event_slot_container.visibility = View.GONE
                }

                // entry price view
                if (registrationDetails.price > 0) {
                    paymentDetails.visibility = View.VISIBLE
                    entryFeeTV.text =
                        resources.getString(
                            R.string.entry_amount_text,
                            registrationDetails.price.toInt()
                        )
                } else {
                    paymentDetails.visibility = View.GONE
                }

                // only visible if the user is host, since the entire view is invisible to non host users.
                more_options.visibility = View.VISIBLE
                add_edit_details.text = resources.getString(R.string.edit_details_text)
            }
        } else {
            // No type of registration exists, show UI accordingly.
            event_slot_container.visibility = View.GONE
            paymentDetails.visibility = View.GONE
            more_options.visibility = View.GONE
            showRegistrationState(RegistrationState.ACTIVE)
            add_edit_details.text = resources.getString(R.string.add_details_text)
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
        roomInfo?.details?.coverImageUrl?.let {
            if(it.isNotEmpty()){
                roomCoverImageIv.visibility = View.VISIBLE
                Glide.with(requireContext())
                    .load(it)
                    .transform(CenterCrop(), RoundedCorners(36))
                    .into(roomCoverImageIv as ImageView)
            }
        }
        if(roomInfo?.details?.coverImageUrl==null){
            roomCoverImageIv.visibility = View.GONE

        }


        iv_room_cover.visibility  = if(AudioRoomCommonUtils.hasEditRoomPermissions(roomInfo?.permissions)) View.VISIBLE else View.GONE
        iv_room_cover.setDataAndListener(
            TurnipBannerView.BannerViewData(roomInfo?.details?.coverImageUrl),
            TurnipBannerView.UploadBannerRequestData("image/jpeg",5000,"roomCover",   roomInfo?._id,null),turnipBannerViewCallback)
    }

    fun wireListeners() {
        club_header_container.setOnClickListener {
            findNavController().apply {
                navigate(RoomDetailsContainerFragmentDirections.actionRoomDetailsContainerFragmentToClubDetailsFragment(roomInfo?.club?._id?:"",false))
            }
        }
        add_edit_details.setOnClickListener {
            RoomInfoContainerDialogFragment.newInstance(roomInfo)
                .show(childFragmentManager, tag)
        }
        more_options.setOnClickListener {
            RoomInfoMoreOptionsDialogFragment.newInstance(
                this,
                getRegistrationItemDetails()?.state,
                getRegistrationItemDetails()?.inventoryBought
            ).show(childFragmentManager, tag)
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

    fun launchRoomRegistrationDetails() {
        roomInfo?._id?.let {
            findNavController().navigate(
                RoomDetailsContainerFragmentDirections.actionRoomDetailsContainerFragmentToRoomRegistrationDetailsFragment(
                    it
                )
            )
        }
    }

    private fun getRegistrationItemDetails() = roomInfo?.registrationDetails?.firstOrNull { it.type == "roomEntry" }

    private val turnipBannerViewCallback = object : TurnipBannerView.TurnipBannerViewCallback{
        override fun onUploadSuccessful() {
            loading_view.visibility = View.GONE
            roomContainerViewModel.getRoomDetails(roomInfo?._id,requireActivity())
        }

        override fun onUploadFailed() {
            loading_view.visibility = View.GONE
        }

        override fun onUploadingStarted() {
            loading_view.visibility = View.VISIBLE

        }
        override fun onRemoveSuccessful() {

        }

    }

    companion object {
        @JvmStatic
        fun newInstance(isNewleyCreatedRoom: Boolean, roomInfo: RoomInfo) = RoomInfoFragment(roomInfo).apply {
            arguments = Bundle().apply {
                putBoolean(NEWLY_CREATED_ROOM, isNewleyCreatedRoom)
            }
        }
    }

}