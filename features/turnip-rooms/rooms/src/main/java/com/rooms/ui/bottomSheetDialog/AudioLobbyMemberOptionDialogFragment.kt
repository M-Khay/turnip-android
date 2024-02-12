package com.rooms.ui.bottomSheetDialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.BottomsheetAudioRoomMemberOptionBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.rooms.network.data.roomdetails.RoomMemberInfo
import com.rooms.ui.room.details.RoomAudioLobbyFragment
import com.rooms.util.AudioRoomCommonUtils
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding

class AudioLobbyMemberOptionDialogFragment(
    val user: RoomMemberInfo?,
    val hasAudience: Boolean?,
    val isMuted: Boolean?,
    val permissions: List<String>?
) : BottomSheetDialogFragment() {

    val mBinding : BottomsheetAudioRoomMemberOptionBinding by viewBinding(BottomsheetAudioRoomMemberOptionBinding::bind)


    constructor():this(null,null,null,null)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.TurnipTransparentBottomSheetDialogTheme)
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
        setupView()
        wireListeners()
    }

    private fun wireListeners() {
        mBinding.muteActionContainer.setOnClickListener {
            if (isMuted?.not()==true) {
                (parentFragment as? RoomAudioLobbyFragment)?.muteUser(
                    userId = user?.id?:""
                )
            }
            dismiss()

        }

        mBinding.audioLoobyRoleContainer.setOnClickListener {
            (parentFragment as? RoomAudioLobbyFragment)?.changeUserRole(
                userId = user?.id?:"",
                isPublisher = user?.publisher?.not()?:false
            )
            dismiss()
        }

        mBinding.removeContainer.setOnClickListener {
            (parentFragment as? RoomAudioLobbyFragment)?.kickUser(userId = user?.id?:"")
            dismiss()

        }
        mBinding.reportContainer.setOnClickListener {
            (parentFragment as? RoomAudioLobbyFragment)?.reportUser(userId = user?.id?:"")
            dismiss()
        }

        mBinding.banContainer.setOnClickListener {
            (parentFragment as? RoomAudioLobbyFragment)?.banUser(userId = user?.id?:"")
            dismiss()
        }

        mBinding.clubRoleContainer.setOnClickListener {
            AudioRoomCommonUtils.isAdmin(user?.role)
            (parentFragment as? RoomAudioLobbyFragment)?.updateUserClubLevelRole(
                userId =  user?.id?:"",
                makeAdmin = AudioRoomCommonUtils.isAdmin(user?.role).not()
            )
            dismiss()
        }

        mBinding.userVolumeSlider.addOnChangeListener { slider, value, fromUser ->
            (parentFragment as? RoomAudioLobbyFragment)?.changeOtherMemberAudioVolume(
                user?.id?:"",
                user?.agoraUid?:-999,
                slider.value.toInt()
            )
        }

        mBinding.blockContainer.setOnClickListener {
            (parentFragment as? RoomAudioLobbyFragment)?.blockUser(user?.firstName)
            dismiss()
        }


    }

    private fun setupView() {
        Glide.with(requireContext()).load(user?.profilePicUrl)
            .transform(CenterCrop(), RoundedCorners(40))
            .into(mBinding.userImage)
        mBinding.userName.text = user?.firstName


        if (hasAudience==true) {
            if (AudioRoomCommonUtils.hasUpdatePublisherRoomPermission(permissions ?: emptyList())) {
                mBinding.audioLoobyRoleContainer.visibility = View.VISIBLE
                if (user?.publisher==true) {
                    mBinding.muteActionContainer.visibility = View.VISIBLE
                    mBinding.roleText.text = resources.getString(R.string.move_audience_text)
                } else {
                    mBinding.muteActionContainer.visibility = View.GONE
                    mBinding.roleImage.setImageDrawable(resources.getDrawable(R.drawable.ic_publisher))
                    mBinding.roleText.text = resources.getString(R.string.move_publisher_text)
                }
            }

        } else {
            mBinding.audioLoobyRoleContainer.visibility = View.GONE
            mBinding.muteActionContainer.visibility = View.VISIBLE
        }



        if (AudioRoomCommonUtils.hasChangeClubRolePermission(permissions ?: emptyList())) {
            mBinding.clubRoleContainer.visibility = View.VISIBLE
        } else {
            mBinding.clubRoleContainer.visibility = View.GONE
        }
        if (AudioRoomCommonUtils.hasBanMemeberPermission(
                permissions ?: emptyList()
            ) && AudioRoomCommonUtils.isOwner(user?.role).not()
        ) {
            mBinding.banContainer.visibility = View.VISIBLE
        } else {
            mBinding.banContainer.visibility = View.GONE
        }


        if (AudioRoomCommonUtils.isAdmin(user?.role)) {
            Glide.with(requireContext()).load(R.drawable.ic_admin_remove)
                .into(mBinding.roomRoleIv)
            mBinding.roomRoleTv.text = resources.getString(R.string.remove_club_admin)
        } else {
            mBinding.roomRoleTv.text = resources.getString(R.string.make_club_admin)
            Glide.with(requireContext()).load(R.drawable.ic_admin)
                .into(mBinding.roomRoleIv)
        }

        if (AudioRoomCommonUtils.hasMuteUserPermission(permissions) && AudioRoomCommonUtils.isOwner(user?.role).not() && isMuted?.not()== true
        ) {
            mBinding.muteActionContainer.visibility = View.VISIBLE
        } else {
            mBinding.muteActionContainer.visibility = View.GONE
        }

        if (AudioRoomCommonUtils.hasRemoveUserPermission(permissions) && AudioRoomCommonUtils.isOwner(user?.role)
                .not()
        ) {
            mBinding.removeContainer.visibility = View.VISIBLE
        } else {
            mBinding.removeContainer.visibility = View.GONE
        }

        if (user?.publisher==true) {
            mBinding.userVolumeContainer.visibility = View.VISIBLE
            mBinding.userVolumeSlider.setLabelFormatter { value -> "${value.toInt()}%" }
            mBinding.userVolumeSlider.value = user.audioOutputVolumeInfo?.toFloat() ?: 100.0F
        } else {
            mBinding.userVolumeContainer.visibility = View.GONE
        }

    }
}