package com.rooms.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.rooms_ui.R
import com.rooms.network.data.roomdetails.RoomInfo
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.room.RoomDetailsViewModel
import com.rooms.ui.settings.adapter.MembersListAdapter
import kotlinx.android.synthetic.main.fragment_room_members.*
import kotlinx.android.synthetic.main.fragment_room_members.back_icon
import kotlinx.android.synthetic.main.fragment_room_settings.*

class RoomMembersFragment : BaseNavFragment() {

    private val viewModel: RoomDetailsViewModel by viewModels(ownerProducer = {requireParentFragment()})
    private var roomInfo: RoomInfo? = null
    private var mMembersViewAdapter: MembersListAdapter? = null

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
        populateMembers()
    }

    private fun populateMembers() {
        if (mMembersViewAdapter == null) {
            mMembersViewAdapter = MembersListAdapter(
                requireContext(), listOf(), mutableMapOf()
            )
            members_recycler_view.adapter = mMembersViewAdapter
        } else {
            mMembersViewAdapter?.updateMembersView(listOf())
        }
    }

}