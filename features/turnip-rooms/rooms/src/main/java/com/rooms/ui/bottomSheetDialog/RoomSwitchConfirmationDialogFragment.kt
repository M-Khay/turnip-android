package com.rooms.ui.bottomSheetDialog

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.bumptech.glide.Glide
import com.bumptech.glide.request.RequestOptions
import com.example.rooms_ui.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.rooms.service.event.RoomEvent
import com.rooms.service.event.RoomRxBus
import com.rooms.ui.main.RoomSelected
import kotlinx.android.synthetic.main.bottomsheet_room_switch.view.*

interface RoomSwitchConfirmationListener {
    fun onConfirmed(roomSelected: RoomSelected)
}

class RoomSwitchConfirmationDialogFragment(
    private val roomSelected: RoomSelected?,
    private val roomSwitchConfirmationListener: RoomSwitchConfirmationListener?
) : BottomSheetDialogFragment() {

    constructor(): this(null,null)

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        return inflater.inflate(R.layout.bottomsheet_room_switch, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val event = getCurrentChannelInfo()
        if (event != null && event is RoomEvent) {
            view.userRegisteredStatetitle.text = getString(R.string.leave_room_of, event.channelName)
            val glideOptions = RequestOptions().fitCenter().circleCrop()
            Glide.with(requireContext()).load(event.channelThumbnail).apply(glideOptions)
                .into(view.image_owner)
            Glide.with(requireContext()).load(event.channelThumbnail).apply(glideOptions)
                .into(view.image_self)
            view.continue_action.setOnClickListener { onRoomSwitchConfirmed() }
        } else {
            Log.e(TAG, "onViewCreated: RoomEvent is null")
        }

    }

    private fun getCurrentChannelInfo(): Any? {
        return RoomRxBus.getLatestValue()
    }

    private fun onRoomSwitchConfirmed() {
        roomSelected?.let {

        roomSwitchConfirmationListener?.onConfirmed(roomSelected)
        }
//        (parentFragment as? RoomsListFragment)?.launchRoomDetails(roomSelected)
        dismiss()
    }

    companion object {
        const val TAG = "RoomSwitchConfirmation"
        fun newInstance(
            roomSelected: RoomSelected,
            roomSwitchConfirmationListener: RoomSwitchConfirmationListener
        ): RoomSwitchConfirmationDialogFragment {
            return RoomSwitchConfirmationDialogFragment(
                roomSelected,
                roomSwitchConfirmationListener
            )
        }
    }
}
