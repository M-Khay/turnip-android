package com.rooms.ui.room.dialog

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.*
import androidx.fragment.app.DialogFragment
import com.example.rooms_ui.R
import com.rooms.ui.room.container.RoomDetailsContainerFragment
import com.rooms.ui.room.details.RoomAudioLobbyFragment

class LeaveRoomDialogFragment : DialogFragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_leave_room, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupView()
        dialog?.window?.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

//        dialog?.window?.let {
//            it.setGravity(Gravity.CENTER)
//            val params: WindowManager.LayoutParams = it.attributes
//            it.attributes = params
//        }
    }

    private fun setupView() {
        view?.findViewById<View>(R.id.leave_button)?.setOnClickListener {
            (parentFragment as? RoomDetailsContainerFragment?)?.onLeaveChannelClick()
            dismiss()
        }
        view?.findViewById<View>(R.id.end_button)?.setOnClickListener {
            (parentFragment as? RoomDetailsContainerFragment?)?.openEndRoomBottomsheet()
            dismiss()
        }
    }
}