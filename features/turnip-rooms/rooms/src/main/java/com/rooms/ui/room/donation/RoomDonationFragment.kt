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
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success
import kotlinx.android.synthetic.main.enable_donation_view.*
import kotlinx.android.synthetic.main.fragment_donation_participants.*

class RoomDonationFragment : Fragment(), DonationListItemAdapter.DonationItemClickListener {

    private val roomContainerViewModel: RoomDetailsContainerViewModel by viewModels(ownerProducer = { requireParentFragment() })
    private val roomDonationViewModel: RoomDonationViewModel by viewModels()

    private var roomInfo: RoomInfo? = null
    private var donationResponse: GetDonationResponse? = null


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_donation_participants, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val donationLayoutManager = GridLayoutManager(requireContext(), 3)
        donation_stickers_rv.layoutManager = donationLayoutManager
        val receivedLayoutManager = GridLayoutManager(requireContext(), 3)
        received_donation_rv.layoutManager = receivedLayoutManager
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
        all_donation_tv.setOnClickListener {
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

        donation_sent.setOnClickListener {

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

        enable_donation_bt.setOnClickListener {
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
                        loading_view.visibility = View.GONE
                        roomInfo = state.data.data
                        if (roomInfo?.hasDonation == true)
                            fetchDonations()
                        else
                            setupEnableDonationView()
                    }
                    is Loading -> {
                        loading_view.visibility = View.VISIBLE
                    }
                    is Failed -> {
                        loading_view.visibility = View.GONE
                        donation_view_participant.visibility = View.GONE
                        donation_view_owner.visibility = View.GONE
                    }

                }
            })

        roomDonationViewModel.donationSentOrReceived.observe(viewLifecycleOwner,
            Observer<StatefulResult<GetDonationResponse>> { state ->
                when (state) {
                    is Success<GetDonationResponse> -> {
                        loading_view.visibility = View.GONE
                        donationResponse = state.data
                        setupView()
                    }
                    is Loading -> {
                        loading_view.visibility = View.VISIBLE
                    }
                    is Failed -> {
                        loading_view.visibility = View.GONE
                        donation_view_participant.visibility = View.GONE
                        donation_view_owner.visibility = View.GONE
                    }
                }
            })

        roomDonationViewModel.roomDetails.observe(
            viewLifecycleOwner,
            Observer<StatefulResult<RoomDetailsResponse>> { state ->
                when (state) {
                    is Success<RoomDetailsResponse> -> {
                        roomInfo = state.data.data
                        if (roomInfo?.hasDonation == true)
                            fetchDonations()
                        else
                            setupEnableDonationView()
                    }
                    is Loading -> {
                        loading_view.visibility = View.VISIBLE
                    }
                    is Failed -> {
                        loading_view.visibility = View.GONE
                        donation_view_participant.visibility = View.GONE
                        donation_view_owner.visibility = View.GONE
                    }
                }
            })

    }

    private fun setupEnableDonationView() {
        enable_donation.visibility = View.VISIBLE
        if (AudioRoomCommonUtils.isOwner(roomInfo?.role ?: "").not()) {
            enable_donation_streamer_view.visibility = View.GONE
        } else {
            enable_donation_visitor_view.visibility = View.GONE
        }
    }

    private fun fetchDonations() {
        roomInfo?.let {
            roomDonationViewModel.getDonations(it._id, requireContext())
        }
    }

    private fun setupView() {
        enable_donation.visibility = View.GONE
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
                    donation_view_participant.visibility = View.GONE
                    donation_view_owner.visibility = View.VISIBLE

                    //when empty
                    if (it.data.received?.isNotEmpty() == false ) {
                        donation_received_tv.visibility = View.GONE
                        all_donation_tv.visibility = View.GONE
                        val adapter =
                            AllStickerListItemAdapter(requireContext(), donationItemList)
                        received_donation_rv.adapter = adapter
                        empty_donation_container.visibility = View.VISIBLE
                        all_stickers_tv.visibility = View.VISIBLE

                    } else {
                        val donationReceivedItemList = mutableListOf<DonationReceivedItem>()
                        donation_received_tv.text = resources.getString(
                            R.string.sticker_received,
                            it.data.received?.size
                        )
                        empty_donation_container.visibility = View.GONE
                        all_stickers_tv.visibility = View.GONE
                        donation_received_tv.visibility = View.VISIBLE
                        all_donation_tv.visibility = View.VISIBLE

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
                        received_donation_rv.adapter = adapter
                    }
                } else {
                    donation_view_participant.visibility = View.VISIBLE
                    donation_view_owner.visibility = View.GONE
                    val adapter =
                        DonationListItemAdapter(requireContext(), donationItemList, this)
                    donation_stickers_rv.adapter = adapter

                    if (it.data.sent?.isNotEmpty() == false) {
                        donation_sent.visibility = View.GONE
                    } else {
                        donation_sent.visibility = View.VISIBLE
                    }
                    donation_sent.text =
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