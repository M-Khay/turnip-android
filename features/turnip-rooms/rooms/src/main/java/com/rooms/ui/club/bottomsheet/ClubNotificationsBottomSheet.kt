package com.rooms.ui.club.bottomsheet

import android.content.DialogInterface
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.rooms_ui.databinding.BottomsheetClubNotificationsBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.rooms.network.data.clubsettings.NotificationType
import com.rooms.ui.club.ClubDetailsFragment
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding

class ClubNotificationsBottomSheet(var currentSelection: NotificationType) : BottomSheetDialogFragment() {

    val mBinding : BottomsheetClubNotificationsBinding by viewBinding(
        BottomsheetClubNotificationsBinding::bind)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, gg.turnip.streamer.R.style.BottomSheetDialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return mBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        mBinding.allEventsTv.setOnClickListener {
            currentSelection = NotificationType.always
            changeViewForSelection()
            closeSheet()
        }

        mBinding.someEventsTv.setOnClickListener {
            currentSelection = NotificationType.sometimes
            changeViewForSelection()
            closeSheet()
        }

        mBinding.noEventsTv.setOnClickListener {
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
                 mBinding.allEventsTv.isSelected = true
                 mBinding.someEventsTv.isSelected = false
                 mBinding.noEventsTv.isSelected = false
             }
            NotificationType.sometimes -> {
                mBinding.allEventsTv.isSelected = false
                mBinding.someEventsTv.isSelected = true
                mBinding.noEventsTv.isSelected = false
            }
            NotificationType.never -> {
                mBinding.allEventsTv.isSelected = false
                mBinding.someEventsTv.isSelected = false
                mBinding.noEventsTv.isSelected = true
            }
        }
    }

    companion object {
        fun newInstance(currentSelection : NotificationType): ClubNotificationsBottomSheet {
            return ClubNotificationsBottomSheet(currentSelection)
        }
    }
}