package com.rooms.ui.settings

import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.example.rooms_ui.R
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.room.RoomDetailsViewModel
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success
import kotlinx.android.synthetic.main.fragment_room_settings.*
import androidx.lifecycle.Observer
import androidx.navigation.fragment.navArgs
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.rooms.network.data.roomdetails.RoomDetailsResponse
import com.rooms.network.data.roomdetails.RoomInfo
import com.rooms.service.RoomService

class RoomSettingsFragment : BaseNavFragment() {

    private val viewModel: RoomDetailsViewModel by viewModels()
    private val args : RoomSettingsFragmentArgs by navArgs()
    private var roomInfo: RoomInfo? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_room_settings,container,false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        populateRoomData()
        wireObservers()
        initListeners()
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
            findNavController().navigate(RoomSettingsFragmentDirections.actionRoomSettingsFragmentToRoomMembersFragment(args.roomId))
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
                    viewModel.updateRoomDetails(args.roomId, requireContext(), name.toString(), args.thumbnail ?: "")
        }
    }

    private fun onProfileIconClicked() {

    }

    fun deleteRoom() {
            viewModel.deleteRoom(args.roomId, requireActivity())
    }

    private fun wireObservers() {

        viewModel.roomDetails.observe(
            viewLifecycleOwner,
            Observer<StatefulResult<RoomDetailsResponse>> { state ->
                when (state) {
                    is Success<RoomDetailsResponse> -> {
                        roomInfo = state.data.data
                        Log.d(TAG, "wireObservers: Response ${roomInfo?.members} ")
                        populateRoomData()
                    }
                    is Loading -> {
                        Log.d(TAG, "room details Loading ")
                    }
                    is Failed -> {
                        Log.d(TAG,"error api failed")
                    }
                }
            })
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
                        Log.d(TAG,"room delete api failed")
                    }
                }
            })

        viewModel.roomDetailsUpdateResponse.observe(
            viewLifecycleOwner,
            Observer<StatefulResult<Any>> { state ->
                when (state) {
                    is Success<Any> -> {
                        viewModel.getRoomDetails(args.roomId,requireActivity())
                    }
                    is Loading -> {
                        Log.d(TAG, "room delete Loading ")
                    }
                    is Failed -> {
                        Log.d(TAG,"room delete api failed")
                    }
                }
            })

    }

    private fun onDeleteRoomSuccess() {
        findNavController().popBackStack(R.id.roomsListFragment, false)
        requireActivity().startService(Intent(context, RoomService::class.java).apply {
            action = RoomService.Action.LEAVE_ROOM.name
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
                    .transform(RoundedCorners(32))
                    .into(room_image)
    }

    companion object {
        const val TAG = "RoomSettingsFragment"
    }
}