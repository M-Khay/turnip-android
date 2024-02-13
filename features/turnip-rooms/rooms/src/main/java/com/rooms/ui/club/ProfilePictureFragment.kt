package com.rooms.ui.club

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.example.rooms_ui.R
import com.rooms.network.data.clubdetail.ClubDetailsResponse
import com.rooms.ui.BaseNavFragment
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.LiveEvent

class ProfilePictureFragment : BaseNavFragment(R.layout.fragment_profile_picture) {

    private val viewModel: ClubDetailsViewModel by viewModels(ownerProducer = { requireActivity() })

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_profile_picture, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<View>(R.id.back_icon).setOnClickListener {
            findNavController().popBackStack()
        }

        viewModel.clubDetails.observe(viewLifecycleOwner
        ) {
            val data = (it as? Success<LiveEvent<ClubDetailsResponse>>)?.data?.peekContent()?.data;
            (data?.originalProfilePic ?: data?.thumbnailUrl)?.let { url ->
                Glide.with(requireContext()).load(url).into(view.findViewById(R.id.profile_icon))
            }

        }
    }
}