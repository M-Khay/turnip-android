package com.rooms.ui.bottomSheetDialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import com.example.rooms_ui.R
import com.rooms.network.data.roomhome.Club

class SelectClubDialogFragment() : DialogFragment() {

    lateinit var listener: SelectedClubListener
    lateinit var ownedClubList: List<Club>

    interface SelectedClubListener {
        fun selectedClub()
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.MyBottomSheetDialogTheme)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_select_club, container, false)
    }

    companion object {
        fun newInstance(
            selectedClubListener: SelectedClubListener,
            clubList: List<Club>
        ): SelectClubDialogFragment =
            SelectClubDialogFragment().apply {
                listener = selectedClubListener
                ownedClubList = clubList
            }
    }


}