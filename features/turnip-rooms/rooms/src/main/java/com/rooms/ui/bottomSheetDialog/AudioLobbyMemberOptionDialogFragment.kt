package com.rooms.ui.bottomSheetDialog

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
import com.rooms.ui.room.details.RoomAudioLobbyFragment
import com.rooms.util.AudioRoomCommonUtils
import com.turnipstyle.data.AnnouncementType
import kotlinx.android.synthetic.main.bottomsheet_audio_room_member_option.*

class AudioLobbyMemberOptionDialogFragment(
    val user: RoomMemberInfo?,
    val hasAudience: Boolean?,
    val isMuted: Boolean?,
    val permissions: List<String>?
) : BottomSheetDialogFragment() {


    constructor():this(null,null,null,null)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.MyBottomSheetDialogTheme)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_audio_room_member_option, container, false)
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupView()
        wireListeners()
    }

    private fun wireListeners() {
        mute_action_container.setOnClickListener {
            if (isMuted?.not()==true) {
                (parentFragment as? RoomAudioLobbyFragment)?.muteUser(
                    userId = user?.id?:""
                )
            }
            dismiss()

        }

        audio_looby_role_container.setOnClickListener {
            (parentFragment as? RoomAudioLobbyFragment)?.changeUserRole(
                userId = user?.id?:"",
                isPublisher = user?.publisher?.not()?:false
            )
            dismiss()
        }

        remove_container.setOnClickListener {
            (parentFragment as? RoomAudioLobbyFragment)?.kickUser(userId = user?.id?:"")
            dismiss()

        }
        report_container.setOnClickListener {
            (parentFragment as? RoomAudioLobbyFragment)?.reportUser(userId = user?.id?:"")
            dismiss()
        }

        ban_container.setOnClickListener {
            (parentFragment as? RoomAudioLobbyFragment)?.banUser(userId = user?.id?:"")
            dismiss()
        }

        club_role_container.setOnClickListener {
            AudioRoomCommonUtils.isAdmin(user?.role)
            (parentFragment as? RoomAudioLobbyFragment)?.updateUserClubLevelRole(
                userId =  user?.id?:"",
                makeAdmin = AudioRoomCommonUtils.isAdmin(user?.role).not()
            )
            dismiss()
        }

        userVolumeSlider.addOnChangeListener { slider, value, fromUser ->
            (parentFragment as? RoomAudioLobbyFragment)?.changeOtherMemberAudioVolume(
                user?.id?:"",
                user?.agoraUid?:-999,
                slider.value.toInt()
            )
        }

        block_container.setOnClickListener {
            (parentFragment as? RoomAudioLobbyFragment)?.blockUser(user?.firstName)
            dismiss()
        }


    }

    private fun setupView() {
        Glide.with(requireContext()).load(user?.profilePicUrl)
            .transform(CenterCrop(), RoundedCorners(40))
            .into(user_image)
        user_name.text = user?.firstName


        if (hasAudience==true) {
            if (AudioRoomCommonUtils.hasUpdatePublisherRoomPermission(permissions ?: emptyList())) {
                audio_looby_role_container.visibility = View.VISIBLE
                if (user?.publisher==true) {
                    mute_action_container.visibility = View.VISIBLE
                    role_text.text = resources.getString(R.string.move_audience_text)
                } else {
                    mute_action_container.visibility = View.GONE
                    role_image.setImageDrawable(resources.getDrawable(R.drawable.ic_publisher))
                    role_text.text = resources.getString(R.string.move_publisher_text)
                }
            }

        } else {
            audio_looby_role_container.visibility = View.GONE
            mute_action_container.visibility = View.VISIBLE
        }



        if (AudioRoomCommonUtils.hasChangeClubRolePermission(permissions ?: emptyList())) {
            club_role_container.visibility = View.VISIBLE
        } else {
            club_role_container.visibility = View.GONE
        }
        if (AudioRoomCommonUtils.hasBanMemeberPermission(
                permissions ?: emptyList()
            ) && AudioRoomCommonUtils.isOwner(user?.role).not()
        ) {
            ban_container.visibility = View.VISIBLE
        } else {
            ban_container.visibility = View.GONE
        }


        if (AudioRoomCommonUtils.isAdmin(user?.role)) {
            Glide.with(requireContext()).load(R.drawable.ic_admin_remove)
                .into(room_role_iv)
            room_role_tv.text = resources.getString(R.string.remove_club_admin)
        } else {
            room_role_tv.text = resources.getString(R.string.make_club_admin)
            Glide.with(requireContext()).load(R.drawable.ic_admin)
                .into(room_role_iv)
        }

        if (AudioRoomCommonUtils.hasMuteUserPermission(permissions) && AudioRoomCommonUtils.isOwner(user?.role).not() && isMuted?.not()== true
        ) {
            mute_action_container.visibility = View.VISIBLE
        } else {
            mute_action_container.visibility = View.GONE
        }

        if (AudioRoomCommonUtils.hasRemoveUserPermission(permissions) && AudioRoomCommonUtils.isOwner(user?.role)
                .not()
        ) {
            remove_container.visibility = View.VISIBLE
        } else {
            remove_container.visibility = View.GONE
        }

        if (user?.publisher==true) {
            user_volume_container.visibility = View.VISIBLE
            userVolumeSlider.setLabelFormatter { value -> "${value.toInt()}%" }
            userVolumeSlider.value = user?.audioOutputVolumeInfo?.toFloat() ?: 100.0F
        } else {
            user_volume_container.visibility = View.GONE
        }

    }
}