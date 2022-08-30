package com.rooms.ui.club.bottomsheet

import android.content.DialogInterface
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.rooms_ui.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.rooms.network.data.clubsettings.NotificationType
import com.rooms.ui.club.ClubDetailsFragment
import kotlinx.android.synthetic.main.bottomsheet_club_notifications.*

class ClubNotificationsBottomSheet(var currentSelection: NotificationType) : BottomSheetDialogFragment() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, gg.turnip.streamer.R.style.BottomSheetDialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_club_notifications,container,false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        all_events_tv.setOnClickListener {
            currentSelection = NotificationType.always
            changeViewForSelection()
            closeSheet()
        }

        some_events_tv.setOnClickListener {
            currentSelection = NotificationType.sometimes
            changeViewForSelection()
            closeSheet()
        }

        no_events_tv.setOnClickListener {
            currentSelection = NotificationType.never
            changeViewForSelection()
            closeSheet()
        }
        changeViewForSelection()
    }

    private fun closeSheet() {
        Handler(Looper.getMainLooper()).postDelayed({
            if (isResumed) {
                dismiss()
            }
        }, 500)
    }

    override fun onDismiss(dialog: DialogInterface) {
        (parentFragment as? ClubDetailsFragment?)?.updateNotificationsSetting(currentSelection)
        super.onDismiss(dialog)
    }

    private fun changeViewForSelection() {
        when (currentSelection) {
             NotificationType.always -> {
                 all_events_tv.isSelected = true
                 some_events_tv.isSelected = false
                 no_events_tv.isSelected = false
             }
            NotificationType.sometimes -> {
                all_events_tv.isSelected = false
                some_events_tv.isSelected = true
                no_events_tv.isSelected = false
            }
            NotificationType.never -> {
                all_events_tv.isSelected = false
                some_events_tv.isSelected = false
                no_events_tv.isSelected = true
            }
        }
    }

    companion object {
        fun newInstance(currentSelection : NotificationType): ClubNotificationsBottomSheet {
            return ClubNotificationsBottomSheet(currentSelection)
        }
    }
}