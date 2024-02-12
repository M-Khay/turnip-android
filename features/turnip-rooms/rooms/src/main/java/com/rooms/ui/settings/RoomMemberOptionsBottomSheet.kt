package com.rooms.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.rooms_ui.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.rooms.network.data.roomdetails.RoomMemberInfo
import com.rooms.util.AudioRoomCommonUtils
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding
import kotlinx.android.synthetic.main.bottomsheet_member_list_options.*
import kotlinx.android.synthetic.main.bottomsheet_member_list_options.club_role_container
import kotlinx.android.synthetic.main.bottomsheet_member_list_options.remove_container
import kotlinx.android.synthetic.main.bottomsheet_member_list_options.room_role_iv
import kotlinx.android.synthetic.main.bottomsheet_member_list_options.room_role_tv

class RoomMemberOptionsBottomSheet(private val member: RoomMemberInfo) :
    BottomSheetDialogFragment() {

    private val binding : FragmentRoomFilesListBindings by viewBinding(FragmentRoomFilesListBindings::bind)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, gg.turnip.streamer.R.style.BottomSheetDialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_member_list_options, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        Glide.with(requireContext()).load(member.profilePicUrl)
            .error(Glide.with(requireContext()).load(R.drawable.room_member_placeholder)
                .transform(CenterCrop(), RoundedCorners(48)))
            .transform(CenterCrop(), RoundedCorners(48))
            .into(user_image)

        user_name.text = member.firstName

        if (AudioRoomCommonUtils.isAdmin(member.role)) {
            Glide.with(requireContext()).load(R.drawable.ic_admin_remove)
                .into(room_role_iv)
            room_role_tv.text = resources.getString(R.string.remove_club_admin)
        } else {
            room_role_tv.text = resources.getString(R.string.make_club_admin)
            Glide.with(requireContext()).load(R.drawable.ic_admin)
                .into(room_role_iv)
        }
        remove_container.setOnClickListener {
            (parentFragment as? RoomMembersFragment)?.removeMemberFromRoom(member.id)
            dismiss()
        }
        club_role_container.setOnClickListener {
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