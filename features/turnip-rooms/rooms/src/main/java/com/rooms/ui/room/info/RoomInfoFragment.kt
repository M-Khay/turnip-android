package com.rooms.ui.room.info

import android.os.Bundle
import android.text.method.ScrollingMovementMethod
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.FragmentRoomInfoBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.rooms.network.data.registration.EndRegistrationRequest
import com.rooms.network.data.registration.RegistrationStateRequest
import com.rooms.network.data.roomdetails.RegistrationState
import com.rooms.network.data.roomdetails.RoomDetailsResponse
import com.rooms.network.data.roomdetails.RoomInfo
import com.rooms.ui.bottomSheetDialog.RoomInfoContainerDialogFragment
import com.rooms.ui.bottomSheetDialog.RoomInfoMoreOptionsDialogFragment
import com.rooms.ui.room.container.RoomDetailsContainerFragmentDirections
import com.rooms.ui.room.container.RoomDetailsContainerViewModel
import com.rooms.ui.widget.bannerView.TurnipBannerView
import com.rooms.util.AudioRoomCommonUtils
import com.rooms.util.DateTimeUtil
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.Log


private const val NEWLY_CREATED_ROOM = "newly_created_room"

class RoomInfoFragment(var roomInfo: RoomInfo) : BottomSheetDialogFragment(),
    RoomInfoMoreOptionsDialogFragment.MoreOptionsCallbackListener {
    private val roomContainerViewModel: RoomDetailsContainerViewModel by viewModels(ownerProducer = { requireParentFragment() })
    val addOrEditRoomInfoViewModel: AddOrEditRoomInfoViewModel by viewModels({ this })
    val roomRegistrationDetailsViewModel: RoomRegistrationDetailsViewModel by viewModels({ this })
    val roomInfoViewModel: RoomInfoViewModel by viewModels()

    private val binding : FragmentRoomInfoBinding by viewBinding(FragmentRoomInfoBinding::bind)


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.TurnipTransparentBottomSheetDialogTheme)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()
        wireObserver()
        wireListeners()
        binding.ivRoomCover.initialize(this)
    }

    fun initView() {
        binding.loadingView.visibility = View.GONE
        setupRoomInfoView()
        binding.closeButton.setOnClickListener {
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

                    else -> {}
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

                    else -> {}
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

                    else -> {}
                }
            })

    }

    private fun showRegistrationState(state: RegistrationState) {
        when (state) {
            RegistrationState.SOLD_OUT -> {
                binding.registrationState.root.visibility = View.VISIBLE
                binding.registrationState.userRegisteredStateContainer.visibility = View.GONE
                binding.registrationState.roomRegistrationStateContainer.visibility = View.VISIBLE
                binding.registrationState.roomRegistrationStateTitle.text = resources.getString(R.string.registration_full)
                binding.registrationState.roomRegistrationStateIcon.setImageResource(R.drawable.ic_registration_full)
            }
            RegistrationState.INACTIVE -> {
                binding.registrationState.root.visibility = View.VISIBLE
                binding.registrationState.userRegisteredStateContainer.visibility = View.GONE
                binding.registrationState.roomRegistrationStateContainer.visibility = View.VISIBLE
                binding.registrationState.roomRegistrationStateTitle.text = resources.getString(R.string.registration_ended)
                binding.registrationState.roomRegistrationStateIcon.setImageResource(R.drawable.ic_registration_ended)
            }

            RegistrationState.REGISTERED -> {
                binding.registrationState.root.visibility = View.VISIBLE
                binding.registrationState.userRegisteredStateContainer.visibility = View.VISIBLE
                binding.registrationState.roomRegistrationStateContainer.visibility = View.GONE
            }
            else -> {
                // when room does not have any state left don't show anything.
                binding.registrationState.userRegisteredStateContainer.visibility = View.GONE
                binding.registrationState.root.visibility = View.GONE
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

        binding.controlsView.root.visibility = if (AudioRoomCommonUtils.hasEditRoomPermissions(roomInfo?.permissions ?: arrayListOf()))  View.VISIBLE else View.GONE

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
                    binding.eventSlotContainer.visibility = View.VISIBLE
                    binding.eventSlotTv.text =
                        "${registrationDetails.totalInventory - registrationDetails.inventoryBought} / ${registrationDetails.totalInventory}"
                } else {
                    binding.eventSlotContainer.visibility = View.GONE
                }

                // entry price view
                if (registrationDetails.price > 0) {
                    binding.controlsView.paymentDetails.visibility = View.VISIBLE
                    binding.controlsView.entryFeeTV.text =
                        resources.getString(
                            R.string.entry_amount_text,
                            registrationDetails.price.toInt()
                        )
                } else {
                    binding.controlsView.paymentDetails.visibility = View.GONE
                }

                // only visible if the user is host, since the entire view is invisible to non host users.
                binding.controlsView.moreOptions.visibility = View.VISIBLE
                binding.controlsView.addEditDetails.text = resources.getString(R.string.edit_details_text)
            }
        } else {
            // No type of registration exists, show UI accordingly.
            binding.eventSlotContainer.visibility = View.GONE
            binding.controlsView.paymentDetails.visibility = View.GONE
            binding.controlsView.moreOptions.visibility = View.GONE
            showRegistrationState(RegistrationState.ACTIVE)
            binding.controlsView.addEditDetails.text = resources.getString(R.string.add_details_text)
        }

        roomInfo?.club?.name?.let {
            binding.clubHeaderContainer.visibility = View.VISIBLE

            binding.clubName.visibility = View.VISIBLE
            binding.clubName.text = it
        }
        roomInfo?.club?.thumbnailUrl?.let {
            binding.clubIcon.visibility = View.VISIBLE
            Glide.with(this).load(it)
                .transform(CenterCrop(), RoundedCorners(18))
                .error(
                    Glide.with(this).load(R.drawable.ic_placeholder_room_club)
                        .transform(CenterCrop(), RoundedCorners(18))
                )
                .into(binding.clubIcon)
        }
        roomInfo.thumbnailUrl?.let {
            binding.roomIcon.visibility = View.VISIBLE
            Glide.with(this).load(it)
                .transform(CenterCrop(), RoundedCorners(96))
                .error(
                    Glide.with(this).load(R.drawable.ic_placeholder_room_club)
                        .transform(CenterCrop(), RoundedCorners(96))
                )
                .into(binding.roomIcon)
        }

        roomInfo?.name?.let {
            binding.roomName.visibility = View.VISIBLE
            binding.roomName.text = it
        }

        roomInfo?.details?.eventTime?.let {
            binding.eventTimeContainer.visibility = View.VISIBLE
            binding.eventTimeTv.text = DateTimeUtil.getFormattedDateTimeAsDateAndTime(it)
            binding.eventTimeTv.movementMethod = ScrollingMovementMethod()
            binding.controlsView.addEditDetails.text = resources.getString(R.string.edit_details_text)

        }
        roomInfo?.details?.prizeMoney?.let {
            binding.eventPriceContainer.visibility = View.VISIBLE
            binding.eventPriceTv.text = "₹ $it"
            binding.controlsView.addEditDetails.text = resources.getString(R.string.edit_details_text)

        }

        roomInfo?.details?.description?.let {
            if (it.isNotEmpty()) {
                binding.eventDetailsContainer.visibility = View.VISIBLE
                binding.eventDetailsTv.text = it
                binding.controlsView.addEditDetails.text = resources.getString(R.string.edit_details_text)
            }
        }
        roomInfo?.details?.coverImageUrl?.let {
            if(it.isNotEmpty()){
                binding.roomCoverImageIv.visibility = View.VISIBLE
                Glide.with(requireContext())
                    .load(it)
                    .transform(CenterCrop(), RoundedCorners(36))
                    .into(binding.roomCoverImageIv)
            }
        }
        if(roomInfo?.details?.coverImageUrl==null){
            binding.roomCoverImageIv.visibility = View.GONE

        }


        binding.ivRoomCover.visibility  = if(AudioRoomCommonUtils.hasEditRoomPermissions(roomInfo?.permissions)) View.VISIBLE else View.GONE
        binding.ivRoomCover.setDataAndListener(
            TurnipBannerView.BannerViewData(roomInfo?.details?.coverImageUrl),
            TurnipBannerView.UploadBannerRequestData("image/jpeg",5000,"roomCover",   roomInfo?._id,null),turnipBannerViewCallback)
    }

    fun wireListeners() {
        binding.clubHeaderContainer.setOnClickListener {
            findNavController().apply {
                navigate(RoomDetailsContainerFragmentDirections.actionRoomDetailsContainerFragmentToClubDetailsFragment(roomInfo.club?._id?:""))
            }
        }
        binding.controlsView.addEditDetails.setOnClickListener {
            RoomInfoContainerDialogFragment.newInstance(roomInfo)
                .show(childFragmentManager, tag)
        }
        binding.controlsView.moreOptions.setOnClickListener {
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
            binding.loadingView.visibility = View.GONE
            roomContainerViewModel.getRoomDetails(roomInfo?._id,requireActivity())
        }

        override fun onUploadFailed() {
            binding.loadingView.visibility = View.GONE
        }

        override fun onUploadingStarted() {
            binding.loadingView.visibility = View.VISIBLE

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