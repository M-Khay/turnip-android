package com.rooms.ui.club

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.rooms_ui.databinding.FragmentLeaderboardBinding
import com.rooms.network.data.clubdetail.ClubDetails
import com.rooms.network.data.clubdetail.ClubDetailsResponse
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.LiveEvent

class LeaderboardFragment : Fragment() {

    private val clubDetailsViewModel: ClubDetailsViewModel by viewModels(ownerProducer = { requireActivity() })
    private var clubDetails: ClubDetails? = null

    val mBinding : FragmentLeaderboardBinding by viewBinding(
        FragmentLeaderboardBinding::bind)


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return mBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        wireObservers()

        mBinding.rvLeaderBoardHashtag.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        mBinding.rvLeaderBoard.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)

//        rvLeaderBoard.layoutManager = (object : LinearLayoutManager(requireContext()) {
//            override fun checkLayoutParams(lp: RecyclerView.LayoutParams): Boolean {
//                // force height of viewHolder here, this will override layout_height from xml
//                lp.height = 1940
//                return true
//            }
//        })
    }

    private fun wireObservers() {
        clubDetailsViewModel.clubDetails.observe(viewLifecycleOwner, clubDetailsObserver)

    }

    private val clubDetailsObserver = Observer<StatefulResult<LiveEvent<ClubDetailsResponse>>> { state ->
        when (state) {
            is Success<LiveEvent<ClubDetailsResponse>> -> {
                clubDetails = state.data.peekContent().data
                showLeaderBoardInfo()
            }
            is Loading -> {
            }
            is Failed -> {
            }

            else -> {}
        }
    }

    private fun showLeaderBoardInfo() {

        val hashtagAdapter = LeaderboardHashtagAdapter(requireContext(),clubDetails?.leaderBoard, object : LeaderboardHashtagAdapter.HashtagClickListener{
            override fun onItemClicked(position: Int) {
                (mBinding.rvLeaderBoard.layoutManager as LinearLayoutManager).scrollToPositionWithOffset(position,0)
            }

        })
        mBinding.rvLeaderBoardHashtag.adapter = hashtagAdapter
        val adapter = LeaderboardAdapter(
            requireContext(),
            clubDetails?.leaderBoard,
            object : LeaderboardAdapter.LeaderboardEventListener {
                override fun onItemClicked(url: String) {

                }

            })
        mBinding.rvLeaderBoard.adapter = adapter
    }

    companion object {
        @JvmStatic
        fun newInstance() =
            LeaderboardFragment().apply {
                arguments = Bundle().apply {

                }
            }
    }
}
