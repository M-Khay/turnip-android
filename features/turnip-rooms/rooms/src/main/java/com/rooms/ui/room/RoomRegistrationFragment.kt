package com.rooms.ui.room

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.navigation.fragment.navArgs
import com.example.rooms_ui.R
import com.rooms.network.data.roomdetails.Fields
import com.rooms.ui.BaseNavFragment

class RoomRegistrationFragment : BaseNavFragment() {
    val arguments: RoomRegistrationFragmentArgs by navArgs()
    val registrationFieldViewList = mutableListOf<View>()
    var registrationFields: MutableList<Fields>? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_room_registration, container, false)
        val parentContainer = view.findViewById<LinearLayout>(R.id.field_container)
        registrationFields = arguments.registrationDetails?.registrationTemplate?.fields
        registrationFields?.forEachIndexed { index, field ->
            registrationFieldViewList.add(
                inflater.inflate(
                    R.layout.room_registration_item_view,
                    container,
                    false
                )
            )
            registrationFieldViewList[index].findViewById<TextView>(R.id.field_title).text = field.name
            parentContainer.addView(registrationFieldViewList[index])
        }

        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

    }
}