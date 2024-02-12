package com.rooms.ui.room.bottomsheet

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.rooms_ui.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.rooms.ui.club.setting.ClubSettingsFragment

class SwitchToPublicBottomSheet : BottomSheetDialogFragment() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, gg.turnip.streamer.R.style.BottomSheetDialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_switch_public,container,false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<View>(R.id.switch_to_public).setOnClickListener {
            (parentFragment as? ClubSettingsFragment)?.enablePublicConfirmed()
            dismiss()
        }

        view.findViewById<View>(R.id.cancel).setOnClickListener {
            dismiss()
        }


    }

    companion object {
        fun newInstance(): SwitchToPublicBottomSheet {
            return SwitchToPublicBottomSheet()
        }
    }
}