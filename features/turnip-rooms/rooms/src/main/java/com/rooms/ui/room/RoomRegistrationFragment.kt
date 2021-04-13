package com.rooms.ui.room

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.constraintlayout.widget.ConstraintLayout
import com.example.rooms_ui.R
import com.rooms.ui.BaseNavFragment

class RoomRegistrationFragment : BaseNavFragment() {


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment

        val view = inflater.inflate(R.layout.fragment_room_registration, container, false)

        val parentContainer = view.findViewById<LinearLayout>(R.id.field_container)
        for(i in 0..3){
            val element = inflater.inflate(R.layout.room_registration_item_view,container,false)
            parentContainer.addView(element)
        }
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

    }
}