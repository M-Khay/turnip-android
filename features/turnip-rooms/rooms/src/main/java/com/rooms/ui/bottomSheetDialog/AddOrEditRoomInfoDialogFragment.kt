package com.rooms.ui.bottomSheetDialog

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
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
import com.rooms.network.data.roomdetails.RoomDetailsResponse
import com.rooms.network.data.roomdetails.RoomInfo
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.Log
import kotlinx.android.synthetic.main.bottomsheet_add_or_edit_room_info.*
import java.text.SimpleDateFormat
import java.util.*


class AddOrEditRoomInfoDialogFragment : BottomSheetDialogFragment(),
    EnterPrizeMoneyDialogFragment.PrizeMoneyDialogFragmentListener {
    val ROOM_INFO = "room_info"
    val addOrEditRoomInfoViewModel: AddOrEditRoomInfoViewModel by viewModels({ requireParentFragment() })

    var selectedMonth = 0
    var selectedYear = 0
    var selectedDay = 0
    var selectedDate: String? = null

    var roomInfo: RoomInfo? = null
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
        roomInfo = arguments?.getParcelable<RoomInfo>(ROOM_INFO)
        setupView()
        wireListeners()
        wireObservers()
    }

    private fun setupView() {
        roomInfo?.details?.description?.let {
            description_et.setText(it)
        }

        roomInfo?.details?.eventTime?.let {
            selectedDate = DateTimeUtil.getDateTimeInUTC(it)
            time_value.isSelected = true
            time_value.text = DateTimeUtil.getFormattedDateTime(it) ?: "Add"
        }


        roomInfo?.details?.prizeMoney?.let {
            prize_value.text = it.toString()
            prize_value.isSelected = true
        }

    }

    private fun wireListeners() {
        add_details.setOnClickListener {
            val roomName = roomInfo?.name
            val roomId = roomInfo?._id
            var prizeMoney: Int? = null
            if (prize_value.text.toString().equals("Add").not()) {
                prizeMoney = prize_value.text.toString().toInt()
            }
            if (!roomName.isNullOrEmpty() && roomId != null) {
                val roomDetails = RoomDetails(
                    description_et?.text?.toString(),
                    selectedDate,
                    prizeMoney
                )
                val editRoomInfoRequest = AddOrEditRoomInfo("Room", roomName, roomDetails)
                addOrEditRoomInfoViewModel.addOrEditRoomInfo(
                    EditRoomInfoRequest(editRoomInfoRequest),
                    roomId
                )
                dismiss()
            }
        }

        add_details_later.setOnClickListener {
            dismiss()
        }
        event_time_container.setOnClickListener {
            openDatePickerDialog()
        }
        event_prize_container.setOnClickListener {
            openPrizeMoneyDialog()
        }
        time_value.addTextChangedListener(textWatcher)
        prize_value.addTextChangedListener(textWatcher)
        description_et.addTextChangedListener(textWatcher)
    }

    private fun openPrizeMoneyDialog() {
        EnterPrizeMoneyDialogFragment.newInstance(this)
            .show(childFragmentManager, tag)
    }

    private fun openDatePickerDialog() {
        val c: Calendar = Calendar.getInstance()
        val mYear = c.get(Calendar.YEAR)
        val mMonth = c.get(Calendar.MONTH)
        val mDay = c.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(
            requireContext(),
            { _, year, month, day ->
                Log.d("Time Picker", "$month $day")
                selectedMonth = month
                selectedDay = day
                selectedYear = year
                openTimePickerDialog()
            },
            mYear,
            mMonth,
            mDay
        )
        datePickerDialog.datePicker.minDate = System.currentTimeMillis()
        datePickerDialog.show()
    }
    // yyyy-MM-dd'T'HH:mm:ssZZZZZ

    private fun openTimePickerDialog() {
        val calendar = Calendar.getInstance();
        val mHour = calendar.get(Calendar.HOUR_OF_DAY);
        val mMinute = calendar.get(Calendar.MINUTE);
        val timePickerDialog = TimePickerDialog(
            requireContext(),
            { _, hourOfDay, minute ->
                Log.d("Time Picker", "$hourOfDay:$minute")
                val date = DateTimeUtil.date[selectedDay]
                val month = DateTimeUtil.month[selectedMonth]
                val time: String =
                    if (minute > 9) {
                        if (hourOfDay < 12) "$hourOfDay:$minute am" else if (hourOfDay == 12) "${hourOfDay}:$minute pm" else "${hourOfDay - 12}:$minute pm"
                    } else if (minute > 0) {
                        if (hourOfDay < 12) "$hourOfDay:0$minute am" else if (hourOfDay == 12) "${hourOfDay}:0$minute pm" else "${hourOfDay - 12}:0$minute pm"
                    } else {
                        if (hourOfDay <= 12) "$hourOfDay am" else "${hourOfDay - 12} pm"
                    }
                time_value.text = " $date $month | $time"
                time_value.isSelected = true

                val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssZ", Locale.UK)
                val cal = Calendar.getInstance()

                cal.set(2021, selectedMonth, selectedDay, hourOfDay, minute, 0)
                selectedDate = sdf.format(
                    cal.time
                )

            }, mHour, mMinute, false
        )
        timePickerDialog.show()
    }

//    private fun validateInput(): Boolean {
//        return description_et.text?.isNotEmpty() ?: false
//    }

    private fun wireObservers() {
        addOrEditRoomInfoViewModel.addOrEditRoomInfo.observe(
            viewLifecycleOwner,
            Observer<StatefulResult<RoomDetailsResponse>> { state ->
                when (state) {
                    is Loading -> {

                    }
                    is Success<RoomDetailsResponse> -> {

                    }
                }
            })
    }

    companion object {
        fun newInstance(roomInfo: RoomInfo?): AddOrEditRoomInfoDialogFragment =
            AddOrEditRoomInfoDialogFragment().apply {
                arguments = Bundle().apply {
                    putSerializable(ROOM_INFO, roomInfo)
                }
            }
    }

    override fun enteredAmount(amount: String) {
        prize_value.text = amount
        prize_value.isSelected = true

    }

    private val textWatcher = object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
        }

        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            add_details.isSelected =
                (roomInfo?.details?.description != description_et.text.toString() ||
                        roomInfo?.details?.prizeMoney.toString() != prize_value.text.toString() ||
                        DateTimeUtil.getFormattedDateTime(roomInfo?.details?.eventTime) != time_value.text.toString()
                        )
            add_details.isClickable = add_details.isSelected
        }

        override fun afterTextChanged(s: Editable?) {

        }

    }


}