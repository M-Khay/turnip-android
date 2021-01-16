package com.rooms.ui.club.setting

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
import com.rooms.network.data.clubdetail.ClubDetails
import com.rooms.network.data.clubdetail.ClubDetailsResponse
import com.rooms.network.data.roomdetails.RoomMemberInfo
import com.rooms.network.data.roomdetails.RoomMembersList
import com.rooms.network.data.roomdetails.RoomMembersResponse
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.club.ClubDetailsViewModel
import com.rooms.ui.settings.RemoveUserBottomSheet
import com.rooms.ui.settings.RoomMembersFragment
import com.rooms.ui.settings.RoomSettingsFragment
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success
import kotlinx.android.synthetic.main.fragment_room_members.*

class ClubMembersFragment : BaseNavFragment() {

    private val viewModel: ClubDetailsViewModel by viewModels(ownerProducer = {requireParentFragment()})
    private var clubDetails : ClubDetails? = null

    private var mMembersViewAdapter: ClubMembersAdapter? = null
    private var roomMembers : RoomMembersList? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_club_members,container,false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        members_recycler_view.layoutManager = LinearLayoutManager(requireContext())
        back_icon.setOnClickListener { findNavController().popBackStack() }

        val data : StatefulResult<ClubDetailsResponse>? = viewModel.clubDetails.value
        if (data is Success) {
            clubDetails = data.data.data
            onRoomDataUpdated()
        }

        wireObservers()
        populateMembers()
    }

    private fun wireObservers() {
        viewModel.clubDetails.observe(
            viewLifecycleOwner,
            Observer<StatefulResult<ClubDetailsResponse>> { state ->
                when (state) {
                    is Success<ClubDetailsResponse> -> {
                        clubDetails = state.data.data
                        onRoomDataUpdated()
                    }
                    is Loading -> {
                        Log.d(RoomMembersFragment.TAG, "room details Loading ")
                    }
                    is Failed -> {
                        Log.d(RoomSettingsFragment.TAG,"error api failed")
                    }
                }
            })

        viewModel.clubMembers.observe(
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
                        viewModel.fetchMemberList(clubDetails!!._id,requireContext())
                    }
                    is Loading -> {
                        Log.d(RoomSettingsFragment.TAG, "member remove Loading ")
                    }
                    is Failed -> {
                        Log.d(RoomSettingsFragment.TAG,"error api failed")
                    }
                }
            })
    }

    private fun onRoomDataUpdated() {
        populateMembers()
    }

    private fun populateMembers() {
        val members = getMemberList()
        if (mMembersViewAdapter == null) {
            mMembersViewAdapter = ClubMembersAdapter(
                requireContext(), members, object :

                    ClubMembersAdapter.ClubMemberEventListener{
                    override fun onRemoveMember(user: RoomMemberInfo) {
                        val dialog = RemoveUserBottomSheet.newInstance(user,false)
                        dialog.show(childFragmentManager, "remove_user_bottom_sheet")
                    }
                }
            )
            members_recycler_view.adapter = mMembersViewAdapter
        } else {
            mMembersViewAdapter?.updateMembersView(members)
        }
    }

    fun removeMemberFromRoom(userId: String) {
        clubDetails?.let {
            viewModel.removeMember(it._id,userId,requireContext())
        }
    }

    private fun getMemberList(): MutableList<RoomMemberInfo> {
        val activeList : MutableList<RoomMemberInfo> = mutableListOf()
        roomMembers?.let {
            activeList.addAll(it.members)
        }
        return activeList
    }

    companion object {
        const val TAG = "ClubMembersFragment"
    }
}