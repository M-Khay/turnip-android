package com.rooms.ui.room.donation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.GridLayoutManager
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.FragmentDonationParticipantsBinding
import com.rooms.network.data.donation.GetDonationResponse
import com.rooms.network.data.roomdetails.ItemType
import com.rooms.network.data.roomdetails.RoomDetailsResponse
import com.rooms.network.data.roomdetails.RoomInfo
import com.rooms.ui.bottomSheetDialog.AllStickerBottomSheet
import com.rooms.ui.bottomSheetDialog.YourDonationsBottomSheet
import com.rooms.ui.room.container.RoomDetailsContainerViewModel
import com.rooms.ui.room.details.ROOM_DETAILS_ARGS
import com.rooms.ui.room.details.RoomDetailsArgs
import com.rooms.util.AudioRoomCommonUtils
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success

class RoomDonationFragment : Fragment(), DonationListItemAdapter.DonationItemClickListener {

    private val roomContainerViewModel: RoomDetailsContainerViewModel by viewModels(ownerProducer = { requireParentFragment() })
    private val roomDonationViewModel: RoomDonationViewModel by viewModels()

    private var roomInfo: RoomInfo? = null
    private var donationResponse: GetDonationResponse? = null

    val mBinding : FragmentDonationParticipantsBinding by viewBinding(
        FragmentDonationParticipantsBinding::bind)

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return mBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val donationLayoutManager = GridLayoutManager(requireContext(), 3)
        mBinding.donationStickersRv.layoutManager = donationLayoutManager
        val receivedLayoutManager = GridLayoutManager(requireContext(), 3)
        mBinding.donationStickersRv.layoutManager = receivedLayoutManager
        setupObserver()
        wireListener()
    }

    override fun onResume() {
        super.onResume()
        if (roomInfo?.hasDonation == true) {
            fetchDonations()
        }
    }

    private fun wireListener() {
        mBinding.allDonationTv.setOnClickListener {
            val donationItemList = arrayListOf<DonationItems>()

            roomInfo?.let {
                it.registrationDetails?.forEach {
                    if (it.type == ItemType.DONATION.value) {
                        donationItemList.add(
                            DonationItems(
                                it._id,
                                it.imageUrlApp,
                                it.price,
                                it.totalInventory,
                                it.inventoryBought,
                                it.limitedInventory
                            )
                        )
                    }

                }
                AllStickerBottomSheet.newInstance(donationItemList).show(
                    childFragmentManager, tag
                )

            }
        }

        mBinding.donationSent.setOnClickListener {

            val donationItemList = arrayListOf<DonationItems>()
            donationResponse?.data?.sent?.let {
                it.forEach {
                    donationItemList.add(
                        DonationItems(
                            it.itemDetails._id,
                            it.itemDetails.imageUrlApp,
                            it.itemDetails.price.toFloat(),
                            0,
                            0,
                            it.itemDetails.limitedInventory
                        )
                    )
                }

                YourDonationsBottomSheet.newInstance(donationItemList)
                    .show(childFragmentManager, tag)
            }

        }

        mBinding.enableDonation.enableDonationBt.setOnClickListener {
            roomInfo?.let {
                roomDonationViewModel.enableDonations(it._id, requireContext())
            }
        }
    }


    private fun setupObserver() {
        roomContainerViewModel.roomDetails.observe(
            viewLifecycleOwner,
            Observer<StatefulResult<RoomDetailsResponse>> { state ->
                when (state) {
                    is Success<RoomDetailsResponse> -> {
                        mBinding.loadingView.rootView.visibility = View.GONE
                        roomInfo = state.data.data
                        if (roomInfo?.hasDonation == true)
                            fetchDonations()
                        else
                            setupEnableDonationView()
                    }
                    is Loading -> {
                        mBinding.loadingView.rootView.visibility = View.VISIBLE
                    }
                    is Failed -> {
                        mBinding.loadingView.rootView.visibility = View.GONE
                        mBinding.donationViewParticipant.visibility = View.GONE
                        mBinding.donationViewOwner.visibility = View.GONE
                    }

                    else -> {}
                }
            })

        roomDonationViewModel.donationSentOrReceived.observe(viewLifecycleOwner,
            Observer<StatefulResult<GetDonationResponse>> { state ->
                when (state) {
                    is Success<GetDonationResponse> -> {
                        mBinding.loadingView.rootView.visibility = View.GONE
                        donationResponse = state.data
                        setupView()
                    }
                    is Loading -> {
                        mBinding.loadingView.rootView.visibility = View.VISIBLE
                    }
                    is Failed -> {
                        mBinding.loadingView.rootView.visibility = View.GONE
                        mBinding.donationViewParticipant.visibility = View.GONE
                        mBinding.donationViewOwner.visibility = View.GONE
                    }

                    else -> {}
                }
            })

        roomDonationViewModel.roomDetails.observe(
            viewLifecycleOwner,
            { state ->
                when (state) {
                    is Success<RoomDetailsResponse> -> {
                        roomInfo = state.data.data
                        if (roomInfo?.hasDonation == true)
                            fetchDonations()
                        else
                            setupEnableDonationView()
                    }
                    is Loading -> {
                        mBinding.loadingView.rootView.visibility = View.VISIBLE
                    }
                    is Failed -> {
                        mBinding.loadingView.rootView.visibility = View.GONE
                        mBinding.donationViewParticipant.visibility = View.GONE
                        mBinding.donationViewOwner.visibility = View.GONE
                    }

                    else -> {}
                }
            })

    }

    private fun setupEnableDonationView() {
        mBinding.enableDonation.root.visibility = View.VISIBLE
        if (AudioRoomCommonUtils.isOwner(roomInfo?.role ?: "").not()) {
            mBinding.enableDonation.enableDonationStreamerView.visibility = View.GONE
        } else {
            mBinding.enableDonation
            mBinding.enableDonation.enableDonationVisitorView.visibility = View.GONE
        }
    }

    private fun fetchDonations() {
        roomInfo?.let {
            roomDonationViewModel.getDonations(it._id, requireContext())
        }
    }

    private fun setupView() {
        mBinding.enableDonation.root.visibility = View.GONE
        roomInfo?.let { roomInfo ->
            val donationItemList = mutableListOf<DonationItems>()
            roomInfo.registrationDetails?.forEach {
                if (it.type == ItemType.DONATION.value)
                    donationItemList.add(
                        DonationItems(
                            it._id,
                            it.imageUrlApp,
                            it.price,
                            it.totalInventory,
                            it.inventoryBought,
                            it.limitedInventory
                        )
                    )
            }
            donationResponse?.let {
                if (AudioRoomCommonUtils.isAdminOrOwner(roomInfo.role)) {
                    mBinding.donationViewParticipant.visibility = View.GONE
                    mBinding.donationViewOwner.visibility = View.VISIBLE

                    //when empty
                    if (it.data.received?.isNotEmpty() == false ) {

                        mBinding.donationReceivedTv.visibility = View.GONE
                        mBinding.allDonationTv.visibility = View.GONE
                        val adapter =
                            AllStickerListItemAdapter(requireContext(), donationItemList)
                        mBinding.receivedDonationRv.adapter = adapter
                        mBinding.emptyDonationContainer.visibility = View.VISIBLE
                        mBinding.allStickersTv.visibility = View.VISIBLE

                    } else {
                        val donationReceivedItemList = mutableListOf<DonationReceivedItem>()
                        mBinding.donationReceivedTv.text = resources.getString(
                            R.string.sticker_received,
                            it.data.received?.size
                        )
                        mBinding.emptyDonationContainer.visibility = View.GONE
                        mBinding.allStickersTv.visibility = View.GONE
                        mBinding.donationReceivedTv.visibility = View.VISIBLE
                        mBinding.allDonationTv.visibility = View.VISIBLE

                        it.data.received?.forEach { donationItem ->
                            donationReceivedItemList.add(
                                DonationReceivedItem(
                                    donationItem._id,
                                    donationItem.itemDetails.imageUrlApp,
                                    donationItem.userDetails.name,
                                    donationItem.itemDetails.price
                                )
                            )
                        }
                        val adapter = DonationReceivedListItemAdapter(
                            requireContext(),
                            donationReceivedItemList
                        )
                        mBinding.receivedDonationRv.adapter = adapter
                    }
                } else {
                    mBinding.donationViewParticipant.visibility = View.VISIBLE
                    mBinding.donationViewOwner.visibility = View.GONE
                    val adapter =
                        DonationListItemAdapter(requireContext(), donationItemList, this)
                    mBinding.donationStickersRv.adapter = adapter

                    if (it.data.sent?.isNotEmpty() == false) {
                        mBinding.donationSent.visibility = View.GONE
                    } else {
                        mBinding.donationSent.visibility = View.VISIBLE
                    }
                    mBinding.donationSent.text =
                        resources.getString(R.string.donation_sent, it.data.sent?.size)
                }
            }
        }


    }

    companion object {
        @JvmStatic
        fun newInstance(roomDetailsArgs: RoomDetailsArgs?) =
            RoomDonationFragment().apply {
                arguments = Bundle().apply {
                    putParcelable(ROOM_DETAILS_ARGS, roomDetailsArgs)
                }
            }
    }

    override fun onDonationItemClicked(donationItems: DonationItems) {
        if (!donationItems.limitedInventory || (donationItems.totalInventory - donationItems.inventoryBought > 0))
//            SendDonationFragment.newInstance(donationItems,
//                object : SendDonationFragment.DonationSuccessCallback {
//                    override fun onDonationSuccess() {
//                        roomContainerViewModel.fetchRoomDetails(roomInfo?._id,requireActivity())
//                    }
//                }).show(childFragmentManager, tag)

        childFragmentManager.beginTransaction().add( SendDonationFragment.newInstance(donationItems,
            object : SendDonationFragment.DonationSuccessCallback {
                override fun onDonationSuccess() {
                    roomContainerViewModel.fetchRoomDetails(roomInfo?._id,requireActivity())
                }
            }), tag).commitAllowingStateLoss()
    }


}