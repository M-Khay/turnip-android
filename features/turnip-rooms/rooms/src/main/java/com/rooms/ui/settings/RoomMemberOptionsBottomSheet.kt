package com.rooms.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.BottomsheetMemberListOptionsBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.rooms.network.data.roomdetails.RoomMemberInfo
import com.rooms.util.AudioRoomCommonUtils
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding
class RoomMemberOptionsBottomSheet(private val member: RoomMemberInfo) :
    BottomSheetDialogFragment() {

    private val binding : BottomsheetMemberListOptionsBinding by viewBinding(BottomsheetMemberListOptionsBinding::bind)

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

        Glide.with(requireContext()).load(member.profilePicUrl)
            .error(Glide.with(requireContext()).load(R.drawable.room_member_placeholder)
                .transform(CenterCrop(), RoundedCorners(48)))
            .transform(CenterCrop(), RoundedCorners(48))
            .into(binding.userImage)

        binding.userName.text = member.firstName

        if (AudioRoomCommonUtils.isAdmin(member.role)) {
            Glide.with(requireContext()).load(R.drawable.ic_admin_remove)
                .into(binding.roomRoleIv)
            binding.roomRoleTv.text = resources.getString(R.string.remove_club_admin)
        } else {
            binding.roomRoleTv.text = resources.getString(R.string.make_club_admin)
            Glide.with(requireContext()).load(R.drawable.ic_admin)
                .into(binding.roomRoleIv)
        }
        binding.removeContainer.setOnClickListener {
            (parentFragment as? RoomMembersFragment)?.removeMemberFromRoom(member.id)
            dismiss()
        }
        binding.clubRoleContainer.setOnClickListener {
            (parentFragment as? RoomMembersFragment)?.changeMemberRole(member.id, AudioRoomCommonUtils.isAdmin(member.role))
            dismiss()
        }
    }

    companion object {
        fun newInstance(member: RoomMemberInfo): RoomMemberOptionsBottomSheet {
            return RoomMemberOptionsBottomSheet(member)
        }
    }
}