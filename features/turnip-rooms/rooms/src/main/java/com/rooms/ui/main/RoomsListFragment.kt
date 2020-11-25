package com.rooms.ui.main

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import android.text.TextUtils
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.rooms_ui.R
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.rooms.service.event.RoomEvent
import com.rooms.service.event.RoomRxBus
import com.rooms.ui.bottomSheetDialog.RoomSwitchConfirmationDialog
import com.rooms.ui.signInDialog.SignInDialogFragment
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.platform.TurnipActivity
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Log
import gg.turnip.streamer.utils.Prefs
import kotlinx.android.synthetic.main.dialog_bottom_room_switch.view.*
import kotlinx.android.synthetic.main.fragment_rooms_list.*

class RoomsListFragment : Fragment(), RoomListAdapter.RoomSelectionListener {

    private val viewModel: RoomsListViewModel by viewModels()
    private val TAG = RoomsListFragment::javaClass.name

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.getRoomsList(requireActivity())
    }


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_rooms_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        AnalyticsApiImpl.setScreen(
            requireContext(),
            Constants.AUDIO_ROOMS,
            Constants.PROP_AUDIO_ROOMS_LIST
        )

        roomList.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)

        wireObservers()
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
    }
    override fun onStart() {
        super.onStart()
        (requireActivity() as TurnipActivity).toggleBottomNavigationViewVisibility(true)
    }

    override fun onResume() {
        super.onResume()
    }

    private fun wireObservers() {
        viewModel.roomsList.observe(
            viewLifecycleOwner,
            Observer<StatefulResult<RoomsList>> { state ->
                when (state) {
                    is Success<RoomsList> -> {
                        loading_view.visibility  = View.GONE

                        val roomListWithType = mutableListOf<RoomsListWithType>()
                        val myRoomsList = state.data.data.myRooms
                        roomListWithType.add(RoomsListWithType(RoomType.HEADER, "Your audio room"))
                        roomListWithType.add(
                            RoomsListWithType(
                                RoomType.MY_ROOMS,
                                myRoomsList?.get(0)
                            )
                        )

                        val roomsWithAccessList = state.data.data.roomsWithAccess

                        roomsWithAccessList?.let {
                            if (it.isNotEmpty())
                                roomListWithType.add(
                                    RoomsListWithType(
                                        RoomType.HEADER,
                                        "Rooms you have access to"
                                    )
                                )
                            repeat(it.size) {
                                roomListWithType.add(
                                    RoomsListWithType(
                                        RoomType.OTHER_ROOMS,
                                        roomsWithAccessList[it]
                                    )
                                )
                            }

                        }

                        val turnipRoomsList = state.data.data.turnipRooms

                        turnipRoomsList?.let {
                            if (it.isNotEmpty())
                                roomListWithType.add(
                                    RoomsListWithType(
                                        RoomType.HEADER,
                                        "Have fun with turnip rooms"
                                    )
                                )
                            repeat(it.size) {
                                roomListWithType.add(
                                    RoomsListWithType(
                                        RoomType.OTHER_ROOMS,
                                        turnipRoomsList[it]
                                    )
                                )
                            }

                        }

                        roomList.adapter = RoomListAdapter(
                            requireContext(),
                            roomListWithType,
                            this
                        )
                    }
                    is Loading -> {
                        loading_view.visibility  = View.VISIBLE

                    }
                    is Failed -> {
                        loading_view.visibility  = View.VISIBLE
                        Log.d(TAG, state.apiErrorMessage)
                    }
                }
            })
    }

    override fun onPause() {
        super.onPause()
    }

    override fun onStop() {
        super.onStop()
    }
    override fun onDestroy() {
        super.onDestroy()
    }

    override fun onDestroyView() {
        super.onDestroyView()
    }

    override fun onRoomSelected(roomSelected: RoomSelected?) {
        if (roomSelected == null || TextUtils.isEmpty(roomSelected.token)) {
            initiateLogin()
        } else if (isInAnotherRoom(roomSelected.channel_key)) {
           showSwitchChannelDialog(roomSelected)
        } else if (checkAudioPermission()){
            launchRoomDetails(roomSelected)
        }
    }

    fun launchRoomDetails(roomSelected: RoomSelected) {
        val action = RoomsListFragmentDirections.actionRoomsListFragmentToRoomDetailsFragment(
            roomSelected._id,
            roomSelected.channel_name,
            roomSelected.token,
            roomSelected.channel_key,
            roomSelected.thumbnail_url
        )
        findNavController().navigate(action)
    }

    private fun showSwitchChannelDialog(roomSelected: RoomSelected) {
        val dialog = RoomSwitchConfirmationDialog.newInstance(roomSelected)
        dialog.show(childFragmentManager,"room_switch_confirmation")
    }

    private fun initiateLogin() {
        val loginDialog = SignInDialogFragment.newInstance()
        loginDialog.show(childFragmentManager,"login_fragment")
    }


    private fun checkAudioPermission() : Boolean{
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M &&
            ContextCompat.checkSelfPermission(requireContext(),
                Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.RECORD_AUDIO),2121)
            return false
        }
        return true
    }

    // check if a user is currently in given channel key
    fun getCurrentlyJoinedChannel() : String {
        val roomEvent = RoomRxBus.getLatestValue()
        if (roomEvent != null && roomEvent is RoomEvent) {
            return roomEvent.channelKey ?: ""
        }
        return ""
    }

    // check if user has already joined any other channel currently
    private fun isInAnotherRoom(channel : String) : Boolean{
        val roomEvent = RoomRxBus.getLatestValue()
        if ( roomEvent != null && roomEvent is RoomEvent) {
            return roomEvent.channelKey != channel && roomEvent.isJoined
        }
        return false
    }

}