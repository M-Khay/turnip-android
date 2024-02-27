package com.rooms.ui.room.leaderboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import by.kirich1409.viewbindingdelegate.viewBinding
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.FragmentRoomLeaderboardBinding
import com.rooms.network.data.roomdetails.RoomDetailsResponse
import com.rooms.network.data.roomdetails.RoomInfo
import com.rooms.ui.room.container.RoomDetailsContainerViewModel
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success

class RoomLeaderboardFragment : Fragment(R.layout.fragment_room_leaderboard) {

    private val roomContainerViewModel: RoomDetailsContainerViewModel by viewModels(ownerProducer = { requireParentFragment() })

    private var roomInfo: RoomInfo? = null

    private val binding : FragmentRoomLeaderboardBinding by viewBinding(FragmentRoomLeaderboardBinding::bind)


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        wireObserver()
        binding.rvLeaderBoard.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
        binding.rvLeaderBoard.layoutManager = (object : LinearLayoutManager(requireContext()) {
            override fun checkLayoutParams(lp: RecyclerView.LayoutParams): Boolean {
                // force height of viewHolder here, this will override layout_height from xml
                lp.height = 1940
                return true
            }
        })

    }

    private fun wireObserver() {
        roomContainerViewModel.roomDetails.observe(
            viewLifecycleOwner,
            Observer<StatefulResult<RoomDetailsResponse>> { state ->
                when (state) {
                    is Loading -> {
                    }
                    is Success<RoomDetailsResponse> -> {
                        roomInfo = state.data.data
                        showLeaderBoardInfo()
                    }

                    else -> {}
                }
            })    }

    private fun showLeaderBoardInfo() {
        val adapter = RoomLeaderboardAdapter(
            requireContext(),
            roomInfo?.leaderBoard,
            object : RoomLeaderboardAdapter.LeaderboardEventListener {
                override fun onItemClicked(url: String) {

                }

            })
        binding.rvLeaderBoard.adapter = adapter

    }

    companion object {

        @JvmStatic
        fun newInstance() =
            RoomLeaderboardFragment().apply {
                arguments = Bundle().apply {

                }
            }
    }
}