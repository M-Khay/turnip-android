package com.rooms.ui.roomdetails

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.FragmentRoomDetailsBinding
import com.rooms.network.data.roomdetails.RoomDetailsResponse
import com.rooms.network.data.roomdetails.RoomInfo
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success
import kotlinx.android.synthetic.main.view_room_details_controls.view.*

class RoomDetailsFragment : Fragment() {

    private val viewModel: RoomDetailsViewModel by viewModels()
    private val args: RoomDetailsFragmentArgs by navArgs()
    private var roomInfo : RoomInfo? = null
    private lateinit var binding : FragmentRoomDetailsBinding


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // This callback will only be called when MyFragment is at least Started.
        val callback: OnBackPressedCallback =
            object : OnBackPressedCallback(true /* enabled by default */) {
                override fun handleOnBackPressed() {
                    onBackPressed()
                }
            }
        requireActivity().onBackPressedDispatcher.addCallback(this.viewLifecycleOwner, callback)
        binding = DataBindingUtil.inflate(inflater,R.layout.fragment_room_details,container,false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        Log.d(TAG, "onViewCreated: ${args.roomID}")
        initView()
        wireObservers()
        viewModel.getRoomDetails(args.roomID,requireActivity())
    }

    private fun initView() {
        binding.backIcon.setOnClickListener { onBackPressed() }
    }

    private fun onBackPressed() {
        findNavController().navigateUp()
    }

    private fun wireObservers() {
        viewModel.roomDetails.observe(viewLifecycleOwner, Observer<StatefulResult<RoomDetailsResponse>> { state ->
            when (state) {
                is Success<RoomDetailsResponse> -> {
                    roomInfo = state.data.data
                    populateView()
                }
                is Loading -> {
                    Log.d(TAG, "room details Loading ")
                }
                is Failed -> {
                    Log.d(TAG, "room details API Failed ")
                }
            }
        })
    }

    private fun populateView() {
        roomInfo?.let {
            binding.channelName.text = roomInfo?.name
            Glide.with(this).load(roomInfo?.thumbnailUrl).into(binding.profileIcon)
            binding.memberCount.text = getString(R.string.member_count,roomInfo?.memberCount.toString())

            if (roomInfo?.memberCount!! > 0) {
                //member's list
                binding.membersView.layoutManager =  GridLayoutManager(requireContext(),3)
                binding.membersView.adapter = RoomMembersViewAdapter(requireContext(),roomInfo?.members!!)
            }

            initControlsView()
        }
    }

    private fun initControlsView() {
        binding.controlsView.mic_control.setOnClickListener { toggleMic() }
        binding.controlsView.speaker_control.setOnClickListener { toggleSpeaker() }
        if (roomInfo?.host == true) {
            binding.controlsView.invite.setOnClickListener { onInviteClicked() }
            binding.controlsView.leave.setOnClickListener{onLeaveChannelClick()}
        }
    }

    private fun onLeaveChannelClick() {

    }

    private fun onInviteClicked() {

    }

    private fun toggleSpeaker() {

    }

    private fun toggleMic() {

    }

    companion object {
        const val TAG = "RoomsDetailsFragment"
    }

}