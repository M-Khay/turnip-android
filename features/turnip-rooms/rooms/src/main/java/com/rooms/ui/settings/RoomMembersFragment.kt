package com.rooms.ui.settings

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.rooms_ui.databinding.FragmentRoomMembersBinding
import com.rooms.network.data.clubsettings.UpdateClubDetailsRequest
import com.rooms.network.data.roomdetails.RoomMemberInfo
import com.rooms.network.data.roomdetails.RoomMembersList
import com.rooms.network.data.roomdetails.RoomMembersResponse
import com.rooms.network.data.roomdetails.RoomType
import com.rooms.service.event.RoomEvent
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.room.details.RoomAudioLobbyViewModel
import com.rooms.ui.settings.adapter.AudioRoomMembersListAdapter
import com.rooms.ui.settings.adapter.ChatRoomMemberListAdapter
import com.rooms.ui.settings.adapter.MuteUserBottomSheet
import com.rooms.util.AudioRoomCommonUtils
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success
import okhttp3.ResponseBody

class RoomMembersFragment : BaseNavFragment() {

    private val viewModel: RoomAudioLobbyViewModel by viewModels(ownerProducer = { requireParentFragment() })
    private var audioRoomMembersListAdapter: AudioRoomMembersListAdapter? = null
    private var chatRoomMemberListAdapter: ChatRoomMemberListAdapter? = null
    private var roomMembers: RoomMembersList? = null
    private val args: RoomMembersFragmentArgs by navArgs()

    private val binding : FragmentRoomMembersBinding by viewBinding(FragmentRoomMembersBinding::bind)


    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.membersRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.backIcon.setOnClickListener { findNavController().popBackStack() }

        wireObservers()
        viewModel.fetchMemberList(args.roomId, requireContext())
    }

    private fun wireObservers() {

        viewModel.roomMembers.observe(
            viewLifecycleOwner,
            Observer<StatefulResult<RoomMembersResponse>> { state ->
                when (state) {
                    is Success<RoomMembersResponse> -> {
                        roomMembers = state.data.data
                        populateData()
                    }
                    is Loading -> {
                        Log.d(RoomSettingsFragment.TAG, "room details Loading ")
                    }
                    is Failed -> {
                        Log.d(RoomSettingsFragment.TAG, "error api failed")
                    }

                    else -> {}
                }
            })

        viewModel.memberRemoveResponse.observe(
            viewLifecycleOwner,
            Observer<StatefulResult<Any>> { state ->
                when (state) {
                    is Success<Any> -> {
                        viewModel.fetchMemberList(args.roomId, requireContext())
                    }
                    is Loading -> {
                        Log.d(RoomSettingsFragment.TAG, "member remove Loading ")
                    }
                    is Failed -> {
                        Log.d(RoomSettingsFragment.TAG, "error api failed")
                    }

                    else -> {}
                }
            })


        viewModel.memberRoleChangeResponse.observe(
            viewLifecycleOwner,
            Observer<StatefulResult<ResponseBody>> { state ->
                when (state) {
                    is Success<ResponseBody> -> {
                        viewModel.fetchMemberList(args.roomId, requireContext())
                    }
                    is Loading -> {
                        Log.d(RoomSettingsFragment.TAG, "member role change Loading ")
                    }
                    is Failed -> {
                        Log.d(RoomSettingsFragment.TAG, "error api failed")
                    }

                    else -> {}
                }
            })

        viewModel.roomStatusEvent.observe(viewLifecycleOwner, Observer {
            updateView(it)
        })
    }

    private fun updateView(it: RoomEvent?) {
        it?.userAudioState?.let { audioInfo ->
            audioRoomMembersListAdapter?.updateSpeakerStatus(
                audioInfo
            )
        }
    }

    private fun populateData() {
        if (args.roomType == RoomType.CHAT.value) {
            populateMembersForChatRoom()
        } else {

            populateMembersForAudioRoom()
        }

    }

    private fun populateMembersForAudioRoom() {
        val members =
            getAudioRoomMemberList()

        if (audioRoomMembersListAdapter == null) {
            audioRoomMembersListAdapter = AudioRoomMembersListAdapter(
                requireContext(),
                args.isOwner,
                members.first,
                members.second,
                mutableMapOf(),
                object :

                    AudioRoomMembersListAdapter.MemberListEventListener {
                    override fun onRemoveMember(user: RoomMemberInfo) {
                        val dialog = RemoveUserBottomSheet.newInstance(user, true)
                        dialog.show(childFragmentManager, "remove_user_bottom_sheet")
                    }

                    override fun onMuteUser(user: RoomMemberInfo) {
                        val dialog = MuteUserBottomSheet.newInstance(user)
                        dialog.show(childFragmentManager, "mute_user_bottom_sheet")
                    }

                }
            )
            binding.membersRecyclerView.adapter = audioRoomMembersListAdapter
        } else {
            audioRoomMembersListAdapter?.updateMembersView(members.first, members.second)
        }
    }


    private fun populateMembersForChatRoom() {
        val members =
            getChatRoomMemberList()

        if (chatRoomMemberListAdapter == null) {
            chatRoomMemberListAdapter = ChatRoomMemberListAdapter(
                requireContext(), args.isOwner, members.second, mutableMapOf(), object :

                    ChatRoomMemberListAdapter.MemberListEventListener {
                    override fun onOptionsClicked(user: RoomMemberInfo) {
                        val dialog = RoomMemberOptionsBottomSheet.newInstance(user)
                        dialog.show(childFragmentManager, "remove_user_bottom_sheet")
                    }

                    override fun onRemoveMember(user: RoomMemberInfo) {
                        val dialog = RemoveUserBottomSheet.newInstance(user, true)
                        dialog.show(childFragmentManager, "remove_user_bottom_sheet")
                    }

                    override fun onMuteUser(user: RoomMemberInfo) {
                        val dialog = MuteUserBottomSheet.newInstance(user)
                        dialog.show(childFragmentManager, "mute_user_bottom_sheet")
                    }

                }
            )
            binding.membersRecyclerView.adapter = chatRoomMemberListAdapter
        } else {
            chatRoomMemberListAdapter?.updateMembersView(members.second)
        }
    }


    fun removeMemberFromRoom(userId: String) {
        viewModel.removeMember(args.roomId, userId, requireContext())
    }

    fun changeMemberRole(userId: String, isAdmin: Boolean) {
        viewModel.updateRole(
            args.clubId, userId,
            UpdateClubDetailsRequest(if (isAdmin) "user" else "admin"), requireContext()
        )
    }

    fun muteMemberInRoom(userId: String) {
        viewModel.muteMember(args.roomId, userId, requireContext())
    }

    private fun getAudioRoomMemberList(): Pair<MutableList<RoomMemberInfo>, MutableList<RoomMemberInfo>> {
        val activeList: MutableList<RoomMemberInfo> = mutableListOf()
        val inactiveList: MutableList<RoomMemberInfo> = mutableListOf()
        var owner: RoomMemberInfo? = null

        roomMembers?.let {
            it.members.forEach { member ->
                if (AudioRoomCommonUtils.isOwner(member.role)) {
                    owner = member
                } else if (member.active) {
                    activeList.add(member)
                } else {
                    inactiveList.add(member)
                }
            }
            owner?.let { host ->
                activeList.add(0, host)
            }
        }
        return Pair(activeList, inactiveList)
    }

    private fun getChatRoomMemberList(): Pair<MutableList<RoomMemberInfo>, MutableList<RoomMemberInfo>> {
        val activeList: MutableList<RoomMemberInfo> = mutableListOf()
        val inactiveList: MutableList<RoomMemberInfo> = mutableListOf()
        var owner: RoomMemberInfo? = null

        roomMembers?.let {
            it.members.forEach { member ->
                if (AudioRoomCommonUtils.isOwner(member.role)) {
                    owner = member
                } else if (member.active) {
                    activeList.add(member)
                } else {
                    inactiveList.add(member)
                }
            }
            owner?.let { host ->
                inactiveList.add(0, host)
            }
        }
        return Pair(activeList, inactiveList)
    }


    companion object {
        const val TAG = "RoomMembersFragment"
    }

}