package com.rooms.ui.settings

import android.content.Intent
import android.os.Bundle
import android.text.TextUtils
import android.text.TextWatcher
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
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.rooms.network.data.roomdetails.*
import com.rooms.service.RoomService

class RoomSettingsFragment : BaseNavFragment() {

    private val viewModel: RoomDetailsViewModel by viewModels(ownerProducer = {requireParentFragment()})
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
        val data : StatefulResult<RoomDetailsResponse>? = viewModel.roomDetails.value
        if (data is Success) {
            roomInfo = data.data.data
            viewModel.fetchMemberList(roomInfo!!._id,requireContext())
        }
        wireObservers()
        initListeners()
    }

    private fun initListeners() {
        back_icon.setOnClickListener { findNavController().popBackStack() }
        delete_room.setOnClickListener {
            val dialog = DeleteRoomBottomSheet.newInstance()
            dialog.show(childFragmentManager, "delete_room_bottom_sheet")
        }
        share_room.setOnClickListener {
            inviteUsingLink()
        }

        members.setOnClickListener {
            findNavController().navigate(RoomSettingsFragmentDirections.actionRoomSettingsFragmentToRoomMembersFragment())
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
                roomInfo?.let {
                    viewModel.updateRoomDetails(it._id, requireContext(), name.toString(), it.thumbnailUrl)
                }
        }
    }

    private fun onProfileIconClicked() {

    }

    fun deleteRoom() {
        roomInfo?.let {
            viewModel.deleteRoom(it._id, requireActivity())
        }
    }

    private fun wireObservers() {

        viewModel.roomDetails.observe(
            viewLifecycleOwner,
            Observer<StatefulResult<RoomDetailsResponse>> { state ->
                when (state) {
                    is Success<RoomDetailsResponse> -> {
                        roomInfo = state.data.data
                        Log.d(TAG, "wireObservers: Response ${roomInfo?.members} ")
                        onRoomDataUpdated()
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
                        viewModel.getRoomDetails(roomInfo!!._id,requireActivity())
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
        if (!TextUtils.isEmpty(roomInfo?.inviteDynamicLink)) {
            val shareRoomInviteLink = Intent(Intent.ACTION_SEND)
            shareRoomInviteLink.type = "text/*"
            shareRoomInviteLink.putExtra(
                Intent.EXTRA_TEXT,
                "Join ${roomInfo?.name} @ ${roomInfo?.inviteDynamicLink}"
            )
            val intent = Intent.createChooser(shareRoomInviteLink, "Invite Friends to your room")
            startActivity(intent)
        }
    }

    private fun onRoomDataUpdated() {
            roomInfo?.let {
                room_name.text = it.name
                Glide.with(this).load(it.thumbnailUrl)
                    .transform(RoundedCorners(32))
                    .into(room_image)
            }
    }

    companion object {
        const val TAG = "RoomSettingsFragment"
    }
}