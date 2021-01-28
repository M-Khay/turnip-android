package com.rooms.ui.settings.adapter

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import com.example.rooms_ui.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.rooms.network.data.roomdetails.RoomMemberInfo
import com.rooms.ui.settings.RoomMembersFragment

class MuteUserBottomSheet(val user : RoomMemberInfo) : BottomSheetDialogFragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_mute_user,container,false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<TextView>(R.id.tvTitle).text = getString(R.string.mute_user_name,user.firstName)
        view.findViewById<View>(R.id.mute_confirm).setOnClickListener {
                (parentFragment as? RoomMembersFragment)?.muteMemberInRoom(user.id)
                dismiss()
        }
        view.findViewById<View>(R.id.btnCancel).setOnClickListener {
            dismiss()
        }
    }

    companion object {
        fun newInstance(user: RoomMemberInfo): MuteUserBottomSheet {
            return MuteUserBottomSheet(user)
        }

        const val TAG = "MuteUserBottomSheet"
    }
}