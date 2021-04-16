package com.rooms.ui.bottomSheetDialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.rooms_ui.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlinx.android.synthetic.main.bottomsheet_room_info_more_options.*

class RoomInfoMoreOptionsDialogFragment : BottomSheetDialogFragment() {
    interface MoreOptionsCallbackListener {
        fun endRegistration()
        fun showAllEntries()
    }

    private var listener: MoreOptionsCallbackListener? = null

    companion object {
        fun newInstance(listener: MoreOptionsCallbackListener): RoomInfoMoreOptionsDialogFragment =
            RoomInfoMoreOptionsDialogFragment().apply {
                this.listener = listener
            }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.MyBottomSheetDialogTheme)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_room_info_more_options, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        all_entries.setOnClickListener {

            listener?.showAllEntries()
            dismiss()
        }

        end_registration.setOnClickListener {
            listener?.endRegistration()
            dismiss()
        }
    }

}