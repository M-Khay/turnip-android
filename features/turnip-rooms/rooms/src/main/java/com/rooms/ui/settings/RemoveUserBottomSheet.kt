package com.rooms.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.BottomsheetRemoveUserBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.rooms.network.data.roomdetails.RoomMemberInfo
import com.rooms.ui.club.setting.ClubMembersFragment
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding

class RemoveUserBottomSheet(private val member: RoomMemberInfo, private val removeFromRoom : Boolean) : BottomSheetDialogFragment() {

    private val binding : BottomsheetRemoveUserBinding by viewBinding(BottomsheetRemoveUserBinding::bind)


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, gg.turnip.streamer.R.style.BottomSheetDialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.remove.setOnClickListener {
            if (removeFromRoom) {
                (parentFragment as? RoomMembersFragment)?.removeMemberFromRoom(member.id)
            } else {
                (parentFragment as? ClubMembersFragment)?.removeMemberFromRoom(member.id)
            }
            dismiss()
        }
        binding.bottomSheetTitle.text = if (removeFromRoom)  getString(R.string.remove_from_room, member.firstName) else getString(R.string.remove_from_club, member.firstName)
    }

    companion object {
        fun newInstance(member : RoomMemberInfo, removeFromRoom: Boolean ) : RemoveUserBottomSheet{
            return RemoveUserBottomSheet(member, removeFromRoom)
        }
    }
}