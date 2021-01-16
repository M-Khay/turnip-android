package com.rooms.ui.personal

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.rooms_ui.R
import com.rooms.network.data.roomList.Room
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.main.RoomListAdapter
import com.rooms.ui.main.RoomSelected
import com.rooms.ui.main.RoomType
import com.rooms.ui.main.RoomsListWithType
import kotlinx.android.synthetic.main.fragment_personal_room_list.*
import kotlinx.android.synthetic.main.fragment_rooms_list.*
import kotlinx.android.synthetic.main.fragment_rooms_list.roomList
import kotlinx.android.synthetic.main.rooms_header_layout.*

class PersonalRoomListFragment : BaseNavFragment(), RoomListAdapter.RoomListItemSelectedListener {

    var personalRoomList = mutableListOf<Room>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_personal_room_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setting.visibility = View.GONE
        back_icon.setOnClickListener {
            onBackPressed()
        }
        roomList.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
        val roomListWithType = mutableListOf<RoomsListWithType>()
        personalRoomList.clear()
        personalRoomList =
            PersonalRoomListFragmentArgs.fromBundle(requireArguments()).personalRoomList.toMutableList()
//        personalRoomList = args
        personalRoomList.let {
            if (it.isNotEmpty()){
                repeat(it.size) { count ->
                    if (it[count].club == null) {
                        roomListWithType.add(
                            RoomsListWithType(
                                RoomType.ALL_ROOMS_WITHOUT_CLUB,
                                personalRoomList[count]
                            )
                        )

                    } else {
                        roomListWithType.add(
                            RoomsListWithType(
                                RoomType.ALL_ROOMS_WITH_CLUB,
                                personalRoomList[count]
                            )
                        )
                    }

                }
        }else{
                create_personal_room_layout.visibility = View.GONE
                roomListWithType.add(
                    RoomsListWithType(
                        RoomType.MY_ROOMS,
                        null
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


    override fun onRoomSelected(roomSelected: RoomSelected?) {
            if(roomSelected?._id !=""){

            }else{

            }
    }
}