package com.rooms.ui

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.viewModels
import androidx.fragment.app.viewModels
import com.example.rooms_ui.R
import gg.turnip.streamer.StreamerSharedViewModel

class RoomsLandingPageFragment : Fragment() {

    private val viewModel: RoomsLandingPageViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        viewModel.getRoomsList(requireActivity())
        return inflater.inflate(R.layout.fragment_rooms_landing_page, container, false)
    }

    companion object {
        @JvmStatic
        fun newInstance() =
            RoomsLandingPageFragment()
    }
}