package com.rooms.ui.club

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import by.kirich1409.viewbindingdelegate.viewBinding
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.FragmentSneakPeakBinding
import com.rooms.network.data.clubdetail.ClubDetails
import com.rooms.network.data.clubdetail.ClubDetailsResponse
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.LiveEvent

class SneakPeakFragment : Fragment(R.layout.fragment_sneak_peak) {

    private val clubDetailsViewModel: ClubDetailsViewModel by viewModels(ownerProducer = { requireActivity() })

    private var clubDetails: ClubDetails? = null

    val mBinding : FragmentSneakPeakBinding by viewBinding(
        FragmentSneakPeakBinding::bind)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        wireObservers()
        mBinding.rvSneakPeak.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
//        rvSneakPeak.layoutManager = (object : LinearLayoutManager(requireContext()) {
//            override fun checkLayoutParams(lp: RecyclerView.LayoutParams): Boolean {
//                // force height of viewHolder here, this will override layout_height from xml
//                 lp.height = 1740
//                return true
//            }
//        })
    }


    private fun wireObservers() {
        clubDetailsViewModel.clubDetails.observe(viewLifecycleOwner, clubDetailsObserver)

    }

    private val clubDetailsObserver =
        Observer<StatefulResult<LiveEvent<ClubDetailsResponse>>> { state ->
            when (state) {
                is Success<LiveEvent<ClubDetailsResponse>> -> {
                    clubDetails = state.data.peekContent().data
                    showSneakPeakInfo()
                }
                is Loading -> {
                }
                is Failed -> {
                }

                else -> {}
            }
        }

    private fun showSneakPeakInfo() {
        val adapter = SneakPeakAdapter(
            requireContext(),
            clubDetails?.about,
            object : SneakPeakAdapter.SneakPeakListener {
                override fun onItemClicked(url: String?) {
                    url?.let {
                        val openURL = Intent(Intent.ACTION_VIEW)
                        openURL.data = Uri.parse(url)
                        startActivity(openURL)
                    }
                }

            })
        mBinding.rvSneakPeak.adapter = adapter
    }

    companion object {
        @JvmStatic
        fun newInstance() =
            SneakPeakFragment().apply {
                arguments = Bundle().apply {
                }
            }
    }
}