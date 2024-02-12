package com.rooms.ui.bottomSheetDialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.BottomsheetChatRoomMemeberOptionBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.rooms.ui.room.chat.RoomChatFragment
import com.rooms.util.AudioRoomCommonUtils
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding
import gg.turnip.chat.ui.data.RoomChatMessage


class ChatRoomMemberOptionsDialogFragment(
    val chatMessage: RoomChatMessage?,
    val permissions: List<String>?
) : BottomSheetDialogFragment() {

    val mBinding : BottomsheetChatRoomMemeberOptionBinding by viewBinding(BottomsheetChatRoomMemeberOptionBinding::bind)

    constructor(): this(null,null)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.TurnipTransparentBottomSheetDialogTheme)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_chat_room_memeber_option, container, false)
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupView()
        wireListeners()
    }

    private fun wireListeners() {

        mBinding.removeContainer.setOnClickListener {
            (parentFragment as? RoomChatFragment)?.kickUser(userId = chatMessage?.senderId?:"")
            dismiss()

        }
        mBinding.reportContainer.setOnClickListener {
            (parentFragment as? RoomChatFragment)?.reportUser(userId = chatMessage?.senderId?:"")
            dismiss()
        }

        mBinding.banContainer.setOnClickListener {
            (parentFragment as? RoomChatFragment)?.banUser(userId = chatMessage?.senderId?:"")
            dismiss()
        }

        mBinding.clubRoleContainer.setOnClickListener {
//            RoomCommonUtils.isAdmin(user.role)
//            (parentFragment as? RoomAudioLobbyFragment)?.updateUserClubLevelRole(
//                userId = chatMessage.senderId,
//                makeAdmin = RoomCommonUtils.isAdmin(user.role).not()
//            )
            dismiss()
        }

        mBinding.blockContainer.setOnClickListener {
            (parentFragment as? RoomChatFragment)?.blockUser(chatMessage?.sender?:"")
            dismiss()
        }


    }

    private fun setupView() {
        Glide.with(requireContext()).load(chatMessage?.profilePic)
            .transform(CenterCrop(), RoundedCorners(40))
            .into(mBinding.userImage)
        mBinding.userName.text = chatMessage?.sender
//
//        if (RoomCommonUtils.hasChangeClubRolePermission(permissions ?: emptyList())) {
//            club_role_container.visibility = View.VISIBLE
//        } else {
//            club_role_container.visibility = View.GONE
//        }
        if (AudioRoomCommonUtils.hasBanMemeberPermission(
                permissions ?: emptyList()
            )
//            && RoomCommonUtils.isOwner(user.role).not()
        ) {
            mBinding.banContainer.visibility = View.VISIBLE
        } else {
            mBinding.banContainer.visibility = View.GONE
        }

//        if (RoomCommonUtils.isAdmin(user.role)) {
//            Glide.with(requireContext()).load(R.drawable.ic_admin_remove)
//                .into(room_role_iv)
//            room_role_tv.text = resources.getString(R.string.remove_club_admin)
//        } else {
//            room_role_tv.text = resources.getString(R.string.make_club_admin)
//            Glide.with(requireContext()).load(R.drawable.ic_admin)
//                .into(room_role_iv)
//        }

        if (AudioRoomCommonUtils.hasRemoveUserPermission(permissions)
//            && RoomCommonUtils.isOwner(user.role).not()
        ) {
            mBinding.removeContainer.visibility = View.VISIBLE
        } else {
            mBinding.removeContainer.visibility = View.GONE
        }
    }
}