package com.rooms.ui.club

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.navArgs
import com.example.rooms_ui.R
import com.rooms.network.data.clubdetail.ClubDetailsResponse
import com.rooms.network.data.roomdetails.RoomDetailsResponse
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.main.RoomSharedViewModel
import com.rooms.ui.room.RoomDetailsFragment
import com.rooms.ui.room.RoomDetailsViewModel
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success

val TAG = ClubDetailsFragment::class.java.name

class ClubDetailsFragment : BaseNavFragment() {

    private val args: ClubDetailsFragmentArgs by navArgs()
    private val sharedViewModel: RoomSharedViewModel by viewModels(ownerProducer = { requireActivity() })
    private val viewModel: ClubDetailsViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_club_details, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.getClubDetails(args.roomId)
        viewModel.clubDetails.observe(viewLifecycleOwner, clubDetailsObserver)

    }

    private val clubDetailsObserver = Observer<StatefulResult<ClubDetailsResponse>> { state ->
        when (state) {
            is Success<ClubDetailsResponse> -> {
            }
            is Loading -> {
                Log.d(TAG, "room details Loading ")
            }
            is Failed -> {
            }
        }
    }

}