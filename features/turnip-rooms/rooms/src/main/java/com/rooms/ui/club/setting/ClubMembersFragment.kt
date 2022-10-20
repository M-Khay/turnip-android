package com.rooms.ui.club.setting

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
import com.example.rooms_ui.R
import com.rooms.network.data.clubdetail.ClubMemberResponse
import com.rooms.network.data.clubdetail.FollowMember
import com.rooms.network.data.clubdetail.FollowersListItem
import com.rooms.network.data.clubsettings.UpdateClubDetailsRequest
import com.rooms.network.data.roomdetails.RoomMemberInfo
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.club.ClubDetailsViewModel
import com.rooms.ui.settings.ClubOptionsBottomSheet
import com.rooms.ui.settings.RoomSettingsFragment
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success
import kotlinx.android.synthetic.main.fragment_club_members.*

class ClubMembersFragment : BaseNavFragment() {

    private val viewModel: ClubDetailsViewModel by viewModels()

    private var mMembersViewAdapter: ClubMembersAdapter? = null
    private var followMembers : FollowersListItem? = null
    private val args : ClubMembersFragmentArgs by navArgs()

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

        textView11.text = if (args.showFollowing) getString(R.string.following) else getString(R.string.followers)

        if (args.showFollowing) {
            viewModel.fetchFollowings(args.clubId,requireContext())
        } else {
            viewModel.fetchFollowers(args.clubId, requireContext())
        }
        //viewModel.fetchMemberList(args.clubId,requireContext())

        wireObservers()
        populateMembers()
    }

    private fun wireObservers() {

        viewModel.memberRemoveResponse.observe(
            viewLifecycleOwner,
            Observer<StatefulResult<Any>> { state ->
                when (state) {
                    is Success<Any> -> {
                        viewModel.fetchMemberList(args.clubId,requireContext())
                    }
                    is Loading -> {
                        Log.d(RoomSettingsFragment.TAG, "member remove Loading ")
                    }
                    is Failed -> {
                        Log.d(RoomSettingsFragment.TAG,"error api failed")
                    }
                }
            })


        viewModel.followMembers.observe(viewLifecycleOwner) {
            when(it) {
                is Success<ClubMemberResponse> -> {
                    followMembers = it.data.data
                    onRoomDataUpdated()
                }
            }
        }
    }

    private fun onRoomDataUpdated() {
        populateMembers()
    }

    private fun populateMembers() {
        if (mMembersViewAdapter == null) {
            mMembersViewAdapter = ClubMembersAdapter(
                requireContext(), getMembers(),args.isOwner,object :

                    ClubMembersAdapter.ClubMemberEventListener{
                    override fun onOptionsClicked(user: RoomMemberInfo) {
                        val dialog = ClubOptionsBottomSheet.newInstance(user,args.isOwner)
                        dialog.show(childFragmentManager, "club_option_bottom_sheet")
                    }
                }
            )
            members_recycler_view.adapter = mMembersViewAdapter
        } else {
            mMembersViewAdapter?.updateMembersView(getMembers())
        }
    }

    private fun getMembers(): MutableList<FollowMember> {
        val list : MutableList<FollowMember> = mutableListOf()
        followMembers?.following?.let {
            it.forEach { member ->
                list.add(member)
            }
        }
        return list
    }

    fun removeMemberFromRoom(userId: String) {
        viewModel.removeMember(args.clubId,userId,requireContext())
    }

    fun updateUserRole(userId: String, makeAdmin : Boolean) {
        viewModel.updateRole(args.clubId,userId,UpdateClubDetailsRequest(if (makeAdmin) "admin" else "user"))
    }

    companion object {
        const val TAG = "ClubMembersFragment"
    }
}