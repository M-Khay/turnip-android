package com.rooms.ui.main

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.rooms_ui.R
import com.facebook.stetho.dumpapp.ArgsHelper
import com.rooms.ui.roomdetails.RoomDetailsFragmentArgs
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Log
import kotlinx.android.synthetic.main.fragment_rooms_list.*

class RoomsListFragment : Fragment(), RoomListAdapter.RoomSelectionListener {

    private val viewModel: RoomsListViewModel by viewModels()
    private val TAG = RoomsListFragment::javaClass.name
    private var userId = ""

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

        viewModel.getRoomsList(requireActivity())
        wireObservers()
    }

    private fun wireObservers() {
        viewModel.roomsList.observe(
            viewLifecycleOwner,
            Observer<StatefulResult<RoomsList>> { state ->
                when (state) {
                    is Success<RoomsList> -> {
                        Log.d(TAG, "Observer callback ${state.data}")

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
                                        roomsWithAccessList[0]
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
                                        "Rooms you have access to"
                                    )
                                )
                            repeat(it.size) {
                                roomListWithType.add(
                                    RoomsListWithType(
                                        RoomType.OTHER_ROOMS,
                                        turnipRoomsList[0]
                                    )
                                )
                            }

                        }

//                       val turnipRoomsList = state.data.data.turnipRooms
                        roomList.adapter = RoomListAdapter(
                            requireContext(),
                            roomListWithType,
                            this
                        )

                        userId = state.data.data.myRooms?.get(0)?.userId ?: ""

                    }
                    is Loading -> {

                    }
                    is Failed -> {
                        Log.d(TAG, state.apiErrorMessage)
                    }
                }
            })
    }

    companion object {
        @JvmStatic
        fun newInstance() =
            RoomsListFragment()
    }

    override fun onRoomSelected(roomSelected: RoomSelected) {
        Log.d(TAG, roomSelected._id)
        val action = RoomsListFragmentDirections.actionRoomsListFragmentToRoomDetailsFragment(roomSelected._id, roomSelected.channel_name,roomSelected.token, userId)
        findNavController().navigate(action)
    }
}