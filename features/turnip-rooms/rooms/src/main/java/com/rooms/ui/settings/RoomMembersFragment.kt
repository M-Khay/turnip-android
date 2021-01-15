package com.rooms.ui.settings

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.rooms_ui.R
import com.rooms.network.data.roomdetails.*
import com.rooms.service.event.RoomEvent
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.room.RoomDetailsViewModel
import com.rooms.ui.settings.adapter.MembersListAdapter
import com.rooms.ui.settings.adapter.MuteUserBottomSheet
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success
import kotlinx.android.synthetic.main.fragment_room_members.*
import kotlinx.android.synthetic.main.fragment_room_members.back_icon

class RoomMembersFragment : BaseNavFragment() {

    private val viewModel: RoomDetailsViewModel by viewModels(ownerProducer = {requireParentFragment()})
    private var roomInfo: RoomInfo? = null
    private var mMembersViewAdapter: MembersListAdapter? = null
    private var roomMembers : RoomMembersList? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_room_members,container,false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        members_recycler_view.layoutManager = LinearLayoutManager(requireContext())
        back_icon.setOnClickListener { findNavController().popBackStack() }

        val data : StatefulResult<RoomDetailsResponse>? = viewModel.roomDetails.value
        if (data is Success) {
            roomInfo = data.data.data
            onRoomDataUpdated()
        }

        wireObservers()
        populateMembers()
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
                        Log.d(RoomSettingsFragment.TAG,"error api failed")
                    }
                }
            })

        viewModel.roomMembers.observe(
            viewLifecycleOwner,
            Observer<StatefulResult<RoomMembersResponse>> { state ->
                when (state) {
                    is Success<RoomMembersResponse> -> {
                        roomMembers = state.data.data
                        onRoomDataUpdated()
                    }
                    is Loading -> {
                        Log.d(RoomSettingsFragment.TAG, "room details Loading ")
                    }
                    is Failed -> {
                        Log.d(RoomSettingsFragment.TAG,"error api failed")
                    }
                }
            })

        viewModel.memberRemoveResponse.observe(
            viewLifecycleOwner,
            Observer<StatefulResult<Any>> { state ->
                when (state) {
                    is Success<Any> -> {
                        viewModel.fetchMemberList(roomInfo!!._id,requireContext())
                    }
                    is Loading -> {
                        Log.d(RoomSettingsFragment.TAG, "member remove Loading ")
                    }
                    is Failed -> {
                        Log.d(RoomSettingsFragment.TAG,"error api failed")
                    }
                }
            })

        viewModel.roomStatusEvent.observe(viewLifecycleOwner, Observer {
            updateView(it)
        })
    }

    private fun updateView(it: RoomEvent?) {
        it?.userAudioState?.let { audioInfo -> mMembersViewAdapter?.updateSpeakerStatus(audioInfo) }
    }

    private fun onRoomDataUpdated() {
        populateMembers()
    }

    private fun populateMembers() {
        val members = getMemberList()
        if (mMembersViewAdapter == null) {
            mMembersViewAdapter = MembersListAdapter(
                requireContext(), members.first,members.second,mutableMapOf(), object :

                    MembersListAdapter.MemberListEventListener{
                    override fun onRemoveMember(user: RoomMemberInfo) {
                        val dialog = RemoveUserBottomSheet.newInstance(user,true)
                        dialog.show(childFragmentManager, "remove_user_bottom_sheet")
                    }

                    override fun onMuteUser(user: RoomMemberInfo) {
                        val dialog = MuteUserBottomSheet.newInstance(user)
                        dialog.show(childFragmentManager, "mute_user_bottom_sheet")
                    }

                }
            )
            members_recycler_view.adapter = mMembersViewAdapter
        } else {
            mMembersViewAdapter?.updateMembersView(members.first,members.second)
        }
    }

    fun removeMemberFromRoom(userId: String) {
        roomInfo?.let {
            viewModel.removeMember(it._id,userId,requireContext())
        }
    }

    fun muteMemberInRoom(userId: String) {
        roomInfo?.let {
            viewModel.muteMember(it._id,userId,requireContext())
        }
    }

    private fun getMemberList(): Pair<MutableList<RoomMemberInfo>,MutableList<RoomMemberInfo>> {
        val activeList : MutableList<RoomMemberInfo> = mutableListOf()
        val inactiveList : MutableList<RoomMemberInfo> = mutableListOf()
        var host : RoomMemberInfo? = null

        roomMembers?.let {
            it.members.forEach { member ->
                if (member.host) {
                    host = member
                } else if (member.active) {
                    activeList.add(member)
                } else {
                    inactiveList.add(member)
                }
            }
            host?.let { host ->
                activeList.add(0,host)
            }

        }
        return Pair(activeList,inactiveList)
    }

    companion object {
        const val TAG = "RoomMembersFragment"
    }

}