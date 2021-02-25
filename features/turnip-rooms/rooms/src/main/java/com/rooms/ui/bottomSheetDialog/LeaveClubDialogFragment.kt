package com.rooms.ui.bottomSheetDialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.rooms_ui.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.rooms.ui.club.ClubDetailsFragment


//TODO

// Refactor this calls, and merge DeleteConfirmBottomsheet such that it takes the arugment of title, description and cta button text.
class LeaveClubDialogFragment : BottomSheetDialogFragment() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, gg.turnip.streamer.R.style.BottomSheetDialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_leave_club, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<View>(R.id.delete_confirm).setOnClickListener {
            (parentFragment as? ClubDetailsFragment)?.onConfirmedLeaveClub()
            dismiss()
        }
        view.findViewById<View>(R.id.btnCancel).setOnClickListener {
            dismiss()
        }
    }

    companion object {
        fun newInstance(): LeaveClubDialogFragment {
            return LeaveClubDialogFragment()
        }
    }
}