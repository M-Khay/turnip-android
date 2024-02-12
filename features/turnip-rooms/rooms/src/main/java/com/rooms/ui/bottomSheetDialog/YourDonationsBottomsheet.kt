package com.rooms.ui.bottomSheetDialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.rooms_ui.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.rooms.ui.room.donation.DonationItems
import com.rooms.ui.room.donation.YourDonationListItemAdapter

class YourDonationsBottomSheet :  BottomSheetDialogFragment() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.BottomSheetDialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_your_donations, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val receivedLayoutManager = GridLayoutManager(requireContext(), 3)
        val donation_rv = view.findViewById<RecyclerView>(R.id.donation_rv)
        donation_rv.layoutManager = receivedLayoutManager
        val donationItemList = arguments?.getParcelableArrayList<DonationItems>(ALL_DONATION_ITEM)
        donationItemList?.let {
            val adapter =
                YourDonationListItemAdapter(requireContext(), donationItemList)
            donation_rv.adapter = adapter
        }
    }

    companion object{
        val ALL_DONATION_ITEM = "all_donation_item"
        fun newInstance(donationItems: ArrayList<DonationItems>)= YourDonationsBottomSheet().apply {
            arguments= Bundle().apply {
                putParcelableArrayList(ALL_DONATION_ITEM,donationItems)
            }
        }
    }
}