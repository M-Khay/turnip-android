package com.rooms.ui.room.info

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import com.example.rooms_ui.R
import com.rooms.network.data.roomdetails.RoomDetailsResponse
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.room.container.RoomDetailsContainerViewModel
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success
import kotlinx.android.synthetic.main.fragment_room_info.*

class RoomInfoFragment : BaseNavFragment() {
    private val roomContainerViewModel: RoomDetailsContainerViewModel by viewModels(ownerProducer = { requireParentFragment() })

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_room_info, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        wireObserver()
    }

    private fun wireObserver() {
        roomContainerViewModel.roomDetails.observe(
            viewLifecycleOwner,
            Observer<StatefulResult<RoomDetailsResponse>> { state ->
                when (state) {
                    is Loading -> {
                        loading_view.visibility = View.VISIBLE
                    }
                    is Success<RoomDetailsResponse> -> {
                        loading_view.visibility = View.GONE

                    }
                }
            })
    }

    companion object {
        @JvmStatic
        fun newInstance() = RoomInfoFragment()
    }
}