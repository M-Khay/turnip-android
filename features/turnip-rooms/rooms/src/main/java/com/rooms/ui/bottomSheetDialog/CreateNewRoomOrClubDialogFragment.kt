package com.rooms.ui.bottomSheetDialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.rooms_ui.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.rooms.network.data.roomInvite.InvitedRoomDetails

const val IS_A_CLUB = "is_a_club"
const val IS_A_CLUB_ROOM = "is_a_club_room"
const val CLUB_NAME = "club_name"

class CreateNewRoomDialogFragment : BottomSheetDialogFragment() {

    companion object {
        fun newInstance(isAClubRoom: Boolean, clubName: String?): CreateNewRoomDialogFragment =
            CreateNewRoomDialogFragment().apply {
                arguments = Bundle().apply {
                    putBoolean(IS_A_CLUB_ROOM, isAClubRoom)
                    putString(CLUB_NAME, clubName ?: "")
                }
            }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.MyBottomSheetDialogTheme)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_create_new_room_or_club, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        arguments?.getString(IS_A_CLUB_ROOM)
    }

}