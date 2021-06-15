package com.rooms.ui.bottomSheetDialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.GridLayoutManager
import com.example.rooms_ui.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.rooms.ui.room.donation.DonationItems
import com.rooms.ui.room.donation.DonationListItemAdapter
import kotlinx.android.synthetic.main.bottomsheet_all_stickers.*

class AllStickerBottomSheet : BottomSheetDialogFragment() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.BottomSheetDialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_all_stickers, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val receivedLayoutManager = GridLayoutManager(requireContext(), 3)
        donation_rv.layoutManager = receivedLayoutManager
        val donationItemList = arguments?.getParcelableArrayList<DonationItems>(ALL_DONATION_ITEM)
        donationItemList?.let {
            val adapter =
                DonationListItemAdapter(requireContext(), donationItemList, null)
            donation_rv.adapter = adapter
        }
    }

    companion object{
        val ALL_DONATION_ITEM = "all_donation_item"
        fun newInstance(donationItems: ArrayList<DonationItems>)= AllStickerBottomSheet().apply {
            arguments= Bundle().apply {
                putParcelableArrayList(ALL_DONATION_ITEM,donationItems)
            }
        }
    }
}