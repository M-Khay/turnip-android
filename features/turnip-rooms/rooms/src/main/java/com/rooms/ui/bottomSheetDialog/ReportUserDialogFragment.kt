package com.rooms.ui.bottomSheetDialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.rooms_ui.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.rooms.ui.room.details.RoomAudioLobbyFragment
import kotlinx.android.synthetic.main.bottomsheet_report_user.*

const val USER_ID = "AUDIO_SOURCE"

class ReportUserDialogFragment : BottomSheetDialogFragment() {

    companion object {
        fun newInstance(userId: String): ReportUserDialogFragment =
            ReportUserDialogFragment().apply {
                arguments = Bundle().apply {
                    putString(USER_ID, userId)
                }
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
        return inflater.inflate(R.layout.bottomsheet_change_audio_channel, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        wireListeners()
    }

    private fun wireListeners() {
        report_cancel.setOnClickListener {
            dismiss()
        }

        report_submit.setOnClickListener {
            arguments?.getString(USER_ID)?.let {
                (parentFragment as? RoomAudioLobbyFragment)?.sendUserReport(it)
            }
            dismiss()
        }
    }

}