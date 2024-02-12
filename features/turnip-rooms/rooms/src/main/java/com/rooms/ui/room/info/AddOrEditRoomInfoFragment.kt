package com.rooms.ui.room.info

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import com.example.rooms_ui.databinding.FragmentAddOrEditRoomInfoBinding
import com.rooms.network.data.editroom.AddOrEditRoomInfo
import com.rooms.network.data.editroom.EditRoomInfoRequest
import com.rooms.network.data.roomdetails.RoomDetails
import com.rooms.network.data.roomdetails.RoomInfo
import com.rooms.ui.bottomSheetDialog.EnterPrizeMoneyDialogFragment
import com.rooms.util.DateTimeUtil
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding
import gg.turnip.streamer.utils.Log
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale


class AddOrEditRoomInfoFragment(containerFragmentListener: ContainerFragmentListener?) :
    InfoContainerBaseFragment(containerFragmentListener),
    EnterPrizeMoneyDialogFragment.PrizeMoneyDialogFragmentListener {
    val ROOM_INFO = "room_info"
    val addOrEditRoomInfoViewModel: AddOrEditRoomInfoViewModel by viewModels({ requireParentFragment().requireParentFragment() })

    var selectedMonth = 0
    var selectedYear = 0
    var selectedDay = 0
    var selectedDate: String? = null

    var prizeValueAmount :String? = null

    var roomInfo: RoomInfo? = null

    constructor() : this(null)

    private val mBinding : FragmentAddOrEditRoomInfoBinding by viewBinding(FragmentAddOrEditRoomInfoBinding::bind)


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return mBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        roomInfo = arguments?.getSerializable(ROOM_INFO)?.let {
            it as RoomInfo
        }
        setupView()
        wireListeners()
    }

    private fun setupView() {
        roomInfo?.details?.description?.let {
            mBinding.descriptionEt.setText(it)
        }

        roomInfo?.details?.eventTime?.let {
            selectedDate = DateTimeUtil.getDateTimeInUTC(it)
            mBinding.timeValue.isSelected = true
            mBinding.timeValue.text = DateTimeUtil.getFormattedDateTimeAsDateAndTime(it) ?: "Add"
        }


        roomInfo?.details?.prizeMoney?.let {
            prizeValueAmount = it.toString()
            mBinding.prizeValue.text = it.toString()
            mBinding.prizeValue.isSelected = true
        }

    }

    private fun wireListeners() {
        mBinding.done.setOnClickListener {
            val roomName = roomInfo?.name
            val roomId = roomInfo?._id
            var prizeMoney: Int? = null
            if (prizeValueAmount != null) {
                prizeMoney = mBinding.prizeValue.text.toString().toInt()
            }
            if (!roomName.isNullOrEmpty() && roomId != null) {
                val roomDetails = RoomDetails(
                    mBinding.descriptionEt?.text?.toString(),
                    selectedDate,
                    prizeMoney,
                    null
                )
                val editRoomInfoRequest = AddOrEditRoomInfo("Room", roomName, roomDetails)
                addOrEditRoomInfoViewModel.addOrEditRoomInfo(
                    EditRoomInfoRequest(editRoomInfoRequest),
                    roomId
                )
                mContainerFragmentListener?.onDoneClicked()
            }
        }


        mBinding.eventTimeContainer.setOnClickListener {
            openDatePickerDialog()
        }
        mBinding.eventPrizeContainer.setOnClickListener {
            openPrizeMoneyDialog()
        }
        mBinding.timeValue.addTextChangedListener(textWatcher)
        mBinding.prizeValue.addTextChangedListener(textWatcher)
        mBinding.descriptionEt.addTextChangedListener(textWatcher)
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
                mBinding.timeValue.text = " $date $month | $time"
                mBinding.timeValue.isSelected = true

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


    companion object {
        fun newInstance(
            roomInfo: RoomInfo?,
            containerFragmentListener: ContainerFragmentListener
        ): AddOrEditRoomInfoFragment =
            AddOrEditRoomInfoFragment(containerFragmentListener).apply {
                arguments = Bundle().apply {
                    putSerializable(ROOM_INFO, roomInfo)
                }
            }
    }

    override fun enteredAmount(amount: String) {
        mBinding.prizeValue.text = amount
        mBinding.prizeValue.isSelected = true
        prizeValueAmount = amount

    }

    private val textWatcher = object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
        }

        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            mBinding.done.isSelected =
                (roomInfo?.details?.description != mBinding.descriptionEt.text.toString() ||
                        roomInfo?.details?.prizeMoney.toString() != mBinding.prizeValue.text.toString() ||
                        DateTimeUtil.getFormattedDateTimeAsDateAndTime(roomInfo?.details?.eventTime) != mBinding.timeValue.text.toString()
                        )
            mBinding.done.isClickable = mBinding.done.isSelected
            mBinding.done.visibility = View.VISIBLE
        }

        override fun afterTextChanged(s: Editable?) {

        }

    }


}