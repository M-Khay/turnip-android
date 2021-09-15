package com.rooms.ui.club.setting

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.rooms_ui.R
import com.rooms.network.data.clubdetail.ClubDetails
import com.rooms.network.data.clubdetail.ClubDetailsResponse
import com.rooms.network.data.roomList.Room
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.bottomSheetDialog.createRoom.CreateNewRoomDialogFragment
import com.rooms.ui.club.ClubDetailsViewModel
import com.rooms.ui.settings.RoomSettingsFragment
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success
import kotlinx.android.synthetic.main.fragment_club_settings.*
import kotlinx.android.synthetic.main.fragment_club_settings.back_icon
import kotlinx.android.synthetic.main.fragment_club_settings.profile_icon

class ClubSettingsFragment :BaseNavFragment(), CreateNewRoomDialogFragment.CreateNewRoomListener {

    private val viewModel: ClubDetailsViewModel by viewModels(ownerProducer = {requireParentFragment()})
    private var clubDetails : ClubDetails? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_club_settings,container,false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val data : StatefulResult<ClubDetailsResponse>? = viewModel.clubDetails.value
        if (data is Success) {
            clubDetails = data.data.data
            onClubDataUpdated()
        }
        wireObservers()
        initListeners()
    }

    private fun initListeners() {
        back_icon.setOnClickListener { findNavController().popBackStack() }

        profile_icon.setOnClickListener {
            onProfileIconClicked()
        }
        club_name.setOnFocusChangeListener { v, hasFocus ->
            if (!hasFocus) {
                updateClubName(club_name.text)
            }
        }
    }

    private fun updateClubName(text: CharSequence?) {
        text?.let { name ->
            clubDetails?.let {
                viewModel.updateClubDetails(it._id, requireContext(), name.toString(), it.thumbnailUrl)
            }
        }
    }

    private fun onProfileIconClicked() {

    }

    private fun wireObservers() {

        viewModel.clubDetails.observe(
            viewLifecycleOwner,
            Observer<StatefulResult<ClubDetailsResponse>> { state ->
                when (state) {
                    is Success<ClubDetailsResponse> -> {
                        clubDetails = state.data.data
                        onClubDataUpdated()
                    }
                    is Loading -> {
                        Log.d(RoomSettingsFragment.TAG, "room details Loading ")
                    }
                    is Failed -> {
                        Log.d(RoomSettingsFragment.TAG,"error api failed")
                    }
                }
            })

        viewModel.clubDetailsUpdateResponse.observe(
            viewLifecycleOwner,
            Observer<StatefulResult<Any>> { state ->
                when (state) {
                    is Success<Any> -> {
                        viewModel.getClubDetails(clubDetails!!._id)
                    }
                    is Loading -> {
                        Log.d(RoomSettingsFragment.TAG, "club delete Loading ")
                    }
                    is Failed -> {
                        Log.d(RoomSettingsFragment.TAG,"club delete api failed")
                    }
                }
            })

    }

    private fun onClubDataUpdated() {
            clubDetails?.let {
                club_name.text = it.name
                Glide.with(this).load(it.thumbnailUrl)
                    .transform(RoundedCorners(32))
                    .into(club_image)
            }
    }

    override fun onNewRoomCreated(room: Room) {
        //@Mukesh : Probably you don't have to do anything to handle this,
        // in case you need to listen to callback, use this interface method.

    }

    override fun startClubCreationFlow() {
        // Not required.
    }
}