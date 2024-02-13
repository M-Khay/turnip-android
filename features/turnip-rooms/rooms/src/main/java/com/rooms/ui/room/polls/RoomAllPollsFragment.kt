package com.rooms.ui.room.polls

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.FragmentRoomAllPollsBinding
import com.rooms.firebaseDatabase.data.PollInfoData
import com.rooms.ui.BaseNavFragment
import com.turnipstyle.util.RandomUtils
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding
import gg.turnip.streamer.network.remote.Success

class RoomAllPollsFragment : BaseNavFragment() {

    val viewModel : RoomAllPollsViewModel by viewModels()
    val commonViewModel : PollBottomsheetViewModel by viewModels()

    val args : RoomAllPollsFragmentArgs by navArgs()
    private var mPollsAdapter : AllPollsAdapter? = null

    private val binding : FragmentRoomAllPollsBinding by viewBinding(FragmentRoomAllPollsBinding::bind)


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.subscribeToPolls(requireContext(),args.clubId,args.roomId)
    }

    private fun wireObservers() {
        commonViewModel.endPollResponse.observe(viewLifecycleOwner) {
            when (it) {
                is Success<Any> -> {
                    Toast.makeText(
                        requireContext(),
                        getString(R.string.poll_ended_successfully),
                        Toast.LENGTH_SHORT
                    ).show()
                }

                is Error -> {
                    RandomUtils.showErrorToast(requireContext())
                }

                else -> {

                }
            }
        }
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
        wireObservers()

        viewModel.roomPollsInfo.observe(viewLifecycleOwner, Observer {
            populatePolls(it)
        })
    }

    private fun initView() {
        mPollsAdapter = AllPollsAdapter(requireContext(), mutableListOf(), args.isAdmin,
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
                    findNavController().navigate(RoomAllPollsFragmentDirections.actionRoomAllPollsFragmentToPollsResponseFragment(pollId,args.isAdmin))
                }
            })

        binding.allPollsRv.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
        binding.allPollsRv.adapter = mPollsAdapter

        binding.backIcon.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun populatePolls(polls: MutableList<PollInfoData>) {
        polls.sortByDescending { it._id }
        mPollsAdapter?.updateItems(polls)
    }

    override fun onDestroy() {
        super.onDestroy()
        viewModel.unSubscribeToPolls(requireContext(),args.clubId,args.roomId)
    }
}