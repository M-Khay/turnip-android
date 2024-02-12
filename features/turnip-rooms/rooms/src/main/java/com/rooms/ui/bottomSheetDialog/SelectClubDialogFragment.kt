package com.rooms.ui.bottomSheetDialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.rooms_ui.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.rooms.network.data.roomhome.Club
import com.rooms.ui.bottomSheetDialog.adapter.SelectClubAdapter

class SelectClubDialogFragment(): BottomSheetDialogFragment() {

    lateinit var listener: SelectedClubListener
    var ownedClubList: List<Club>? = null

    interface SelectedClubListener {
        fun selectedClub(club: Club)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.TurnipTransparentBottomSheetDialogTheme)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_select_club, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val club_list_rv = view.findViewById<RecyclerView>(R.id.club_list_rv)
        club_list_rv.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
        club_list_rv.adapter = SelectClubAdapter(requireContext(), ownedClubList?: emptyList(), object :
            SelectedClubListener {
            override fun selectedClub(club: Club) {
                dismiss()
                listener.selectedClub(club)
            }

        })
    }

    companion object {
        fun newInstance(
            selectedClubListener: SelectedClubListener,
            clubList: List<Club>?
        ): SelectClubDialogFragment =
            SelectClubDialogFragment().apply {
                listener = selectedClubListener
                ownedClubList = clubList
            }
    }


}