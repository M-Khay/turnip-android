package com.rooms.ui.personal

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.rooms_ui.R
import com.rooms.ui.BaseNavFragment

class PersonalRoomListFragment : BaseNavFragment() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_personal_room_list, container, false)
    }

    companion object {
        @JvmStatic
        fun newInstance() =
            PersonalRoomListFragment()
    }
}