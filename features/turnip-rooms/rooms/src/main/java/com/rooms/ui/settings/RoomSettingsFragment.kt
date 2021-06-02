package com.rooms.ui.settings

import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.rooms_ui.R
import com.rooms.service.RoomService
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.room.details.RoomAudioLobbyViewModel
import com.rooms.util.RoomCommonUtils
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success
import kotlinx.android.synthetic.main.fragment_room_settings.*

class RoomSettingsFragment : BaseNavFragment() {

    private val viewModel: RoomAudioLobbyViewModel by viewModels()
    private val args: RoomSettingsFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_room_settings, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        populateRoomData()
        wireObservers()
        initListeners()
        setupView()
    }

    private fun setupView() {
        if (RoomCommonUtils.hasDeleteRoomPermission(args.permissionList?.toList() ?: arrayListOf() )) {
            delete_room.visibility = View.VISIBLE
        }
        if (RoomCommonUtils.hasFetchMemberPermission(args.permissionList?.toList() ?: arrayListOf() )) {
            members.visibility = View.VISIBLE
        }
    }

    private fun initListeners() {
        back_icon.setOnClickListener { findNavController().popBackStack() }

        delete_room.setOnClickListener {
            val dialog = DeleteConfirmBottomSheet.newInstance(isDeleteRoom = true)
            dialog.show(childFragmentManager, "delete_room_bottom_sheet")
        }
        share_room.setOnClickListener {
            inviteUsingLink()
        }

        members.setOnClickListener {
            findNavController().navigate(
                RoomSettingsFragmentDirections.actionRoomSettingsFragmentToRoomMembersFragment(
                    args.roomId,
                    args.isOwner
                )
            )
        }
        profile_icon.setOnClickListener {
            onProfileIconClicked()
        }
        room_name.setOnFocusChangeListener { v, hasFocus ->
            if (!hasFocus) {
                updateRoomName(room_name.text)
            }
        }
    }

    private fun updateRoomName(text: CharSequence?) {
        text?.let { name ->
            viewModel.updateRoomDetails(
                args.roomId,
                requireContext(),
                name.toString(),
                args.thumbnail ?: ""
            )
        }
    }

    private fun onProfileIconClicked() {

    }

    fun deleteRoom() {
        viewModel.deleteRoom(args.roomId, requireActivity())
    }

    private fun wireObservers() {

        viewModel.roomDeleteResponse.observe(
            viewLifecycleOwner,
            Observer<StatefulResult<Any>> { state ->
                when (state) {
                    is Success<Any> -> {
                        onDeleteRoomSuccess()
                    }
                    is Loading -> {
                        Log.d(TAG, "room delete Loading ")
                    }
                    is Failed -> {
                        Log.d(TAG, "room delete api failed")
                    }
                }
            })

        viewModel.roomDetailsUpdateResponse.observe(
            viewLifecycleOwner,
            Observer<StatefulResult<Any>> { state ->
                when (state) {
                    is Success<Any> -> {
                        // do nothing
                    }
                    is Loading -> {
                        Log.d(TAG, "room delete Loading ")
                    }
                    is Failed -> {
                        Log.d(TAG, "room delete api failed")
                    }
                }
            })

    }

    private fun onDeleteRoomSuccess() {
        findNavController().popBackStack(R.id.roomsListFragment, false)
        requireActivity().startService(Intent(context, RoomService::class.java).apply {
            action = RoomService.RoomAction.LEAVE_ROOM.name
        })
    }

    private fun inviteUsingLink() {
        if (!TextUtils.isEmpty(args.inviteLink)) {
            val shareRoomInviteLink = Intent(Intent.ACTION_SEND)
            shareRoomInviteLink.type = "text/*"
            shareRoomInviteLink.putExtra(
                Intent.EXTRA_TEXT,
                "Join ${args.roomName} @ ${args.inviteLink}"
            )
            val intent = Intent.createChooser(shareRoomInviteLink, "Invite Friends to your room")
            startActivity(intent)
        }
    }

    private fun populateRoomData() {
        room_name.text = args.roomName
        Glide.with(this).load(args.thumbnail)
            .transform(CenterCrop(), RoundedCorners(96))
            .into(room_image)
    }

    companion object {
        const val TAG = "RoomSettingsFragment"
    }
}