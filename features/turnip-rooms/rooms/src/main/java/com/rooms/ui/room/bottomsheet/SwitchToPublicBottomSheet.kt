package com.rooms.ui.room.bottomsheet

import android.content.DialogInterface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.rooms_ui.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.rooms.ui.club.setting.ClubSettingsFragment
import kotlinx.android.synthetic.main.bottomsheet_switch_public.*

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

        switch_to_public.setOnClickListener {
            (parentFragment as? ClubSettingsFragment)?.enablePublicConfirmed()
            dismiss()
        }

        cancel.setOnClickListener {
            dismiss()
        }


    }

    companion object {
        fun newInstance(): SwitchToPublicBottomSheet {
            return SwitchToPublicBottomSheet()
        }
    }
}