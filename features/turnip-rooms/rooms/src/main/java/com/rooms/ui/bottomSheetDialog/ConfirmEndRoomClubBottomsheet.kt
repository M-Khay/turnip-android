package com.rooms.ui.bottomSheetDialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.rooms_ui.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.rooms.ui.room.container.RoomDetailsContainerFragment
import com.rooms.ui.room.details.RoomAudioLobbyFragment
import kotlinx.android.synthetic.main.bottomsheet_confirm_end_club.*

class ConfirmEndRoomClubBottomsheet : BottomSheetDialogFragment() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.BottomSheetDialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_confirm_end_club, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()
    }

    private fun initView() {
        leave_cancel.setOnClickListener {
            dismiss()
        }

        leave_confirm.setOnClickListener {
            (parentFragment as? RoomDetailsContainerFragment?)?.endRoomConfirm()
            dismiss()
        }
    }


    companion object {
        fun newInstance(): ConfirmEndRoomClubBottomsheet = ConfirmEndRoomClubBottomsheet()
    }


}