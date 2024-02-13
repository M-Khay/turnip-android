package com.rooms.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.BottomsheetClubMemberOptionsBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.rooms.network.data.roomdetails.RoomMemberInfo
import com.rooms.ui.club.setting.ClubMembersFragment
import com.rooms.util.AudioRoomCommonUtils
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding

class ClubOptionsBottomSheet(private val member: RoomMemberInfo?, private val isOwner : Boolean?) : BottomSheetDialogFragment() {

    private val binding : BottomsheetClubMemberOptionsBinding by viewBinding(BottomsheetClubMemberOptionsBinding::bind)

    constructor(): this(null, null)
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

        if (isOwner == true) {
            if (AudioRoomCommonUtils.isAdminOrOwner(member?.role)) {
                binding.makeAdmin.visibility = View.GONE
                binding.removeAdmin.visibility = View.VISIBLE
            } else {
                binding.makeAdmin.visibility = View.VISIBLE
                binding.removeAdmin.visibility = View.GONE
            }
        } else {
            binding.makeAdmin.visibility = View.GONE
            binding.removeAdmin.visibility = View.GONE
        }

        AudioRoomCommonUtils.setRoomDisplayName(
            requireContext(),
            member?.role?:"",
            member?.firstName?:"",
            binding.tvUserName,
            null
        )

        Glide.with(requireContext()).load(member?.profilePicUrl)
            .error(Glide.with(requireContext()).load(R.drawable.room_member_placeholder)
                .transform(CenterCrop(), RoundedCorners(48)))
            .transform(CenterCrop(), RoundedCorners(48))
            .into(binding.displayPic)

        wireListeners()
    }

    private fun wireListeners() {
        binding.makeAdmin.setOnClickListener {
            (parentFragment as? ClubMembersFragment)?.updateUserRole(member?.id?:"", true)
            dismiss()
        }

        binding.removeAdmin.setOnClickListener {
            (parentFragment as? ClubMembersFragment)?.updateUserRole(member?.id?:"", false)
            dismiss()
        }

        binding.removeFromClub.setOnClickListener {
            (parentFragment as? ClubMembersFragment)?.removeMemberFromRoom(member?.id?:"")
            dismiss()
        }
    }

    companion object {
        fun newInstance(member : RoomMemberInfo, isOwner: Boolean ) : ClubOptionsBottomSheet{
            return ClubOptionsBottomSheet(member, isOwner)
        }
    }
}