package com.rooms.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.widget.AppCompatButton
import com.example.rooms_ui.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.rooms.ui.club.ClubDetailsFragment
import com.rooms.ui.club.setting.ClubSettingsFragment
import com.rooms.ui.room.container.RoomDetailsContainerFragment

class DeleteConfirmBottomSheet(private val isDeleteRoom : Boolean) : BottomSheetDialogFragment() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, gg.turnip.streamer.R.style.BottomSheetDialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_delete_room,container,false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (isDeleteRoom.not()) {
            view.findViewById<TextView>(R.id.tvTitle).text = getString(R.string.delete_club)
            view.findViewById<TextView>(R.id.tvDesc).text = getString(R.string.confirm_delete_club)
            view.findViewById<AppCompatButton>(R.id.delete_confirm).text = getString(R.string.delete_club_confirm)
        }
        view.findViewById<View>(R.id.delete_confirm).setOnClickListener {
            if (isDeleteRoom) {
                (parentFragment as? RoomDetailsContainerFragment)?.deleteRoomConfirmed()
            } else {
                (parentFragment as? ClubDetailsFragment)?.deleteClub()
            }
            dismiss()
        }
        view.findViewById<View>(R.id.btnCancel).setOnClickListener {
            dismiss()
        }
    }

    companion object {
        fun newInstance(isDeleteRoom: Boolean) : DeleteConfirmBottomSheet{
            return DeleteConfirmBottomSheet(isDeleteRoom)
        }
    }
}