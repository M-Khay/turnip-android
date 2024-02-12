package com.rooms.ui.bottomSheetDialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.rooms_ui.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.rooms.ui.room.container.RoomDetailsContainerFragment

class RoomEndedBottomsheet : BottomSheetDialogFragment() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.BottomSheetDialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_room_ended, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()
    }

    private fun initView() {
        view?.findViewById<View>(R.id.leave_cancel)?.setOnClickListener {
            dismiss()
        }

        view?.findViewById<View>(R.id.leave_confirm)?.setOnClickListener {
            (parentFragment as? RoomDetailsContainerFragment?)?.onLeaveChannelClick()
            dismiss()
        }
    }


    companion object {
        fun newInstance(): RoomEndedBottomsheet = RoomEndedBottomsheet()
    }


}