package com.rooms.ui.room.polls

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.rooms_ui.R
import com.rooms.firebaseDatabase.data.PollInfoData
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.room.container.RoomDetailsContainerFragmentDirections
import kotlinx.android.synthetic.main.bottomsheet_polls.*
import kotlinx.android.synthetic.main.fragment_room_all_polls.*

class RoomAllPollsFragment : BaseNavFragment() {

    val viewModel : RoomAllPollsViewModel by viewModels()
    val commonViewModel : PollBottomsheetViewModel by viewModels()

    val args : RoomAllPollsFragmentArgs by navArgs()
    private var mPollsAdapter : PollsAdapter? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.subscribeToPolls(requireContext(),args.clubId,args.roomId)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_room_all_polls, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initView()

        viewModel.roomPollsInfo.observe(viewLifecycleOwner, Observer {
            populatePolls(it)
        })
    }

    private fun initView() {
        mPollsAdapter = PollsAdapter(requireContext(), mutableListOf(), args.isAdmin,
            object : PollSelectionListener {

                override fun onOptionSelection(pollId: String, optionId: String) {
                    commonViewModel.submitPollResponse(requireContext(),pollId,optionId)
                }

                override fun deletePoll(pollId: String) {
                    commonViewModel.deletePoll(requireContext(),pollId)
                }

                override fun endPoll(pollId: String) {
                    commonViewModel.endPoll(requireContext(),pollId)
                }

                override fun seeResponses(pollId: String) {
                    findNavController().navigate(RoomAllPollsFragmentDirections.actionRoomAllPollsFragmentToPollsResponseFragment(pollId))
                }
            })

        all_polls_rv.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
        all_polls_rv.adapter = mPollsAdapter
    }

    private fun populatePolls(polls: MutableList<PollInfoData>) {
        mPollsAdapter?.updateItems(polls)
    }

    override fun onDestroy() {
        super.onDestroy()
        viewModel.unSubscribeToPolls(requireContext(),args.clubId,args.roomId)
    }
}