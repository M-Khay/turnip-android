package com.rooms.ui.room.info

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.rooms_ui.R
import com.rooms.ui.room.info.adapter.RegistrationItem
import com.rooms.ui.room.info.adapter.RegistrationItemClickListener
import com.rooms.ui.room.info.adapter.RegistrationSelectedItemAdapter
import com.rooms.ui.room.info.adapter.RegistrationUnselectedItemAdapter
import kotlinx.android.synthetic.main.fragment_add_or_edit_registration.*

class RoomRegistrationDetailsFragment : Fragment(), RegistrationItemClickListener {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_add_or_edit_registration, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val layoutManager = GridLayoutManager(requireContext(), 2)
        unselectedRegistrationItem.layoutManager = layoutManager
        selectedRegistrationItem.layoutManager = LinearLayoutManager(requireContext())

        val allRegistrationItems = mutableListOf<RegistrationItem>()
        val usedRegistrationItems = mutableListOf<RegistrationItem>()
//        allRegistrationItems.add(RegistrationItem("name","Name",false))
//        allRegistrationItems.add(RegistrationItem("phone","Phone Number",false))
        allRegistrationItems.add(RegistrationItem("email", "Email Address", false))
        allRegistrationItems.add(RegistrationItem("discord", "Discord Id", false))

        usedRegistrationItems.add(RegistrationItem("name", "Name", false))
        usedRegistrationItems.add(RegistrationItem("phone", "Phone Number", false))

        unselectedRegistrationItem.adapter =
            RegistrationUnselectedItemAdapter(allRegistrationItems, this)
        selectedRegistrationItem.adapter =
            RegistrationSelectedItemAdapter(allRegistrationItems, this)

        wireListeners()

    }

    private fun wireListeners() {
        registrationSwitch.setOnCheckedChangeListener { _, isChecked ->
            registration_details_view.visibility = if (isChecked) View.VISIBLE else View.GONE
        }
        slotSwitch.setOnCheckedChangeListener { _, isChecked ->
            slot_details_view.visibility = if (isChecked) View.VISIBLE else View.GONE

        }
    }


    override fun onItemClicked(registrationItem: RegistrationItem, selected: Boolean) {

    }

}