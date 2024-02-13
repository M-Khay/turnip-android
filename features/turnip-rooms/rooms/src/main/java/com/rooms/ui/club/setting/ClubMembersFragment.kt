package com.rooms.ui.club.setting

import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.core.os.bundleOf
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import by.kirich1409.viewbindingdelegate.viewBinding
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.FragmentClubMembersBinding
import com.rooms.network.data.clubdetail.ClubMemberResponse
import com.rooms.network.data.clubdetail.FollowMember
import com.rooms.network.data.clubdetail.FollowersListItem
import com.rooms.network.data.clubsettings.UpdateClubDetailsRequest
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.club.ClubDetailsViewModel
import com.rooms.ui.settings.RoomSettingsFragment
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.Success

class ClubMembersFragment : BaseNavFragment(R.layout.fragment_club_members) {

    private val viewModel: ClubDetailsViewModel by viewModels()

    private var mMembersViewAdapter: ClubMembersAdapter? = null
    private var followMembers : FollowersListItem? = null
    private val args : ClubMembersFragmentArgs by navArgs()

    val mBinding : FragmentClubMembersBinding by viewBinding(
        FragmentClubMembersBinding::bind)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initAdapter()
        mBinding.backIcon.setOnClickListener { findNavController().popBackStack() }
        mBinding.textView11.text = if (args.showFollowing) getString(R.string.following) else getString(R.string.followers)
        wireObservers()

        if (args.showFollowing) {
            viewModel.fetchFollowings(args.clubId,0, requireContext())
        } else {
            viewModel.fetchFollowers(args.clubId, 0, requireContext())
        }
    }

    private fun initAdapter() {
        mBinding.membersRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        mMembersViewAdapter = ClubMembersAdapter(
            requireContext(), mutableListOf() ,args.isOwner,object :

                ClubMembersAdapter.ClubMemberEventListener{
                override fun onItemClicked(user: FollowMember) {
                    findNavController().navigate(R.id.clubDetailsFragment, bundleOf("clubId" to user._id,"referrerPageType" to "club_member_page","referrerZapId" to ""))
                }
            }
        )
        mBinding.membersRecyclerView.adapter = mMembersViewAdapter
    }

    private fun wireObservers() {

        viewModel.memberRemoveResponse.observe(
            viewLifecycleOwner
        ) { state ->
            when (state) {
                is Success<Any> -> {
                    viewModel.fetchMemberList(args.clubId, requireContext())
                }
                is Loading -> {
                    Log.d(RoomSettingsFragment.TAG, "member remove Loading ")
                }
                is Failed -> {
                    Log.d(RoomSettingsFragment.TAG, "error api failed")
                }

                else -> {}
            }
        }


        viewModel.followMembers.observe(viewLifecycleOwner) {
            when(it) {
                is Success<ClubMemberResponse> -> {
                    followMembers = it.data.data
                    onRoomDataUpdated()
                }

                else -> {}
            }
        }
    }

    private fun onRoomDataUpdated() {
        populateMembers()
    }

    private fun populateMembers() {
        mMembersViewAdapter?.updateMembersView(getMembers())
    }

    private fun getMembers(): MutableList<FollowMember> {
        val list : MutableList<FollowMember> = mutableListOf()
        followMembers?.profiles?.let {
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