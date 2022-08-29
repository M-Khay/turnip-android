package com.rooms.ui.club.bottomsheet

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.rooms_ui.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.rooms.network.data.roomList.MyClubInfo
import com.rooms.ui.club.ClubDetailsFragment
import com.rooms.ui.club.ClubProfileAdapter
import com.rooms.util.ClubBasicInfo
import com.rooms.util.RoomPrefsUtil
import kotlinx.android.synthetic.main.bottomsheet_club_profile.*

class ClubSelectBottomsheet(val selectedClubID : String?) : BottomSheetDialogFragment() {

    var adapter : ClubProfileAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.MyBottomSheetDialogTheme)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_club_profile,container,false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        close_button.setOnClickListener {
            dismiss()
        }

        populateClubList()
    }


    private fun onClubChecked(club : MyClubInfo?) {
        if (club != null) {
            if (selectedClubID != club._id) {
                (parentFragment as? ClubDetailsFragment?)?.onClubSelected(club)
            }
            dismiss()
        } else {
            adapter?.notifyDataSetChanged()
        }
    }

    private fun populateClubList() {
        val clubList = RoomPrefsUtil.getClubsList()
        adapter = ClubProfileAdapter(requireContext(),clubList, selectedClubID, ::onClubChecked)
        clubs_list.layoutManager = LinearLayoutManager(requireContext())
        clubs_list.adapter = adapter
    }

}