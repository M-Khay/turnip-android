package com.rooms.ui.bottomSheetDialog

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import com.example.rooms_ui.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.rooms.network.data.editroom.AddOrEditRoomInfo
import com.rooms.network.data.editroom.EditRoomInfoRequest
import com.rooms.network.data.roomdetails.RoomDetails
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.Log
import kotlinx.android.synthetic.main.bottomsheet_add_or_edit_room_info.*
import java.util.*

class AddOrEditRoomInfoDialogFragment : BottomSheetDialogFragment() {
    val ROOM_NAME = "room_name"
    val ROOM_ID = "room_id"
    val addOrEditRoomInfoViewModel: AddOrEditRoomInfoViewModel by viewModels({ requireParentFragment() })

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.MyBottomSheetDialogTheme)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_add_or_edit_room_info, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        wireListeners()
        wireObservers()
    }

    private fun wireListeners() {
        add_details.setOnClickListener {
            val roomName = arguments?.getString(ROOM_NAME)
            val roomId = arguments?.getString(ROOM_ID)
//            val prizeMoney =   prize_value.toString().toInt()
            if (validateInput() && !roomName.isNullOrEmpty() && roomId != null) {
                val roomDetails = RoomDetails(
                    description_et.text.toString(),
                    time_value.text.toString(),
                    2
                )
                val editRoomInfoRequest = AddOrEditRoomInfo("Room", roomName, roomDetails)
                addOrEditRoomInfoViewModel.addOrEditRoomInfo(
                    EditRoomInfoRequest(editRoomInfoRequest),
                    roomId
                )
            }
        }

        add_details_later.setOnClickListener {
            dismiss()
        }
        event_time_container.setOnClickListener {
          openDatePickerDialog()
        }
        event_prize_container.setOnClickListener {

        }
    }

    private fun openDatePickerDialog() {
        val c: Calendar = Calendar.getInstance()
        val mYear = c.get(Calendar.YEAR)
        val mMonth = c.get(Calendar.MONTH)
        val mDay = c.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(
            requireContext(),
            { _, year, month, day ->
                Log.d("Time Picker","$year $month $day")
                openTimePickerDialog()
            },
            mYear,
            mMonth,
            mDay
        )
        datePickerDialog.show()
    }

    private fun openTimePickerDialog() {
        val calendar = Calendar.getInstance();
        val mHour = calendar.get(Calendar.HOUR_OF_DAY);
        val mMinute = calendar.get(Calendar.MINUTE);
        val timePickerDialog = TimePickerDialog(
            requireContext(),
            { view, hourOfDay, minute ->
                Log.d("Time Picker","$hourOfDay:$minute")
            }, mHour, mMinute, false
        )
        timePickerDialog.show()
    }

    private fun validateInput(): Boolean {
        return description_et.text?.isNotEmpty() ?: false
    }

    private fun wireObservers() {
        addOrEditRoomInfoViewModel.addOrEditRoomInfo.observe(
            viewLifecycleOwner,
            Observer<StatefulResult<Any>> { state ->
                when (state) {
                    is Loading -> {

                    }
                    is Success<Any> -> {
                        dismiss()
                    }
                }
            })
    }

    companion object {
        fun newInstance(roomName: String?, id: String?): AddOrEditRoomInfoDialogFragment =
            AddOrEditRoomInfoDialogFragment().apply {
                arguments = Bundle().apply {
                    putString(ROOM_NAME, roomName)
                    putString(ROOM_ID, id)
                }
            }
    }


}