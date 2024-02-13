package com.rooms.ui.room.registration

import android.os.Bundle
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.navArgs
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.FragmentRoomRegistrationBinding
import com.google.android.material.textfield.TextInputEditText
import com.rooms.network.data.registration.DoRegistrationResponse
import com.rooms.network.data.registration.DoRoomRegistrationRequest
import com.rooms.network.data.registration.RegistrationFields
import com.rooms.network.data.registration.RegistrationResponseData
import com.rooms.network.data.registration.UserRegistrationDetails
import com.rooms.network.data.roomdetails.FieldName
import com.rooms.network.data.roomdetails.FieldType
import com.rooms.network.data.roomdetails.Fields
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.bottomSheetDialog.RegistrationSelectValueDialogFragment
import com.rooms.util.RoomPaymentsUtil
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.Log

class RoomRegistrationFragment : BaseNavFragment(R.layout.fragment_room_registration) {
    private val REGISTRATION_REQUEST_CODE = 10000

    val arguments: RoomRegistrationFragmentArgs by navArgs()
    private val registrationFieldViewList = mutableListOf<View>()
    private var registrationFields: MutableList<Fields>? = null
    var itemId: String? = null
    val viewModel: RoomRegistrationViewModel by viewModels({ requireParentFragment() })

    private val userEnteredFields = mutableListOf<RegistrationFields>()

    private lateinit var binding : FragmentRoomRegistrationBinding


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = DataBindingUtil.inflate(inflater,R.layout.fragment_room_registration,container,false)
        val view = binding.root

        registrationFields = arguments.registrationDetails?.registrationTemplate?.fields
        itemId = arguments.registrationDetails?._id


        registrationFields?.forEachIndexed { index, field ->

            when (field.inputType) {
                FieldType.TEXT.value -> {
                    val view = inflater.inflate(
                        R.layout.room_registration_item_view_text,
                        container,
                        false
                    )
                    view.tag = FieldType.TEXT

                    registrationFieldViewList.add(view)
                    bindView(view, field)
                }
                FieldType.TEXT_AREA.value -> {
                    val view = inflater.inflate(
                        R.layout.room_registration_item_view_long,
                        container,
                        false
                    )
                    view.tag = FieldType.TEXT_AREA

                    registrationFieldViewList.add(view)
                    bindView(view, field)
                }
                FieldType.SELECT.value -> {
                    val view = inflater.inflate(
                        R.layout.room_registration_item_view_select,
                        container,
                        false
                    )
                    view.tag = FieldType.SELECT

                    registrationFieldViewList.add(view)
                    bindSelectTypeView(view, field)
                }


            }
            binding.fieldContainer.addView(registrationFieldViewList[index])
        }

        if (arguments.registrationDetails?.registrationRequired == false) {
            doRoomRegistration()
        }

        return view
    }

    private fun bindSelectTypeView(view: View?, field: Fields) {
        val titleField = view?.findViewById<TextView>(R.id.field_title)
        val valueField = view?.findViewById<TextView>(R.id.field_value)
        titleField?.text =
            if (field.isRequired) {
                field.name
            } else {
                field.name + " (optional)"
            }

        if (field.placeholder.isNullOrEmpty().not()) {
            valueField?.hint = field.placeholder
        }

        if (field.lastUsedValue.isNullOrEmpty().not()) {
            valueField?.setText(field.lastUsedValue)
        }

        valueField?.setOnClickListener { view ->
            val selectedValue = field.values.indexOf(valueField.text.toString())
            RegistrationSelectValueDialogFragment.newInstance(field, selectedValue, object :
                RegistrationSelectValueDialogFragment.RegistrationValueListener {
                override fun registrationValueSelected(valueSelected: String?) {
                    valueField.setText(valueSelected)
                }

            }).show(childFragmentManager, tag)
        }
    }

    private fun bindView(view: View?, field: Fields) {
        val titleField = view?.findViewById<TextView>(R.id.field_title)
        val valueField = view?.findViewById<TextInputEditText>(R.id.field_value)
        titleField?.text =
            if (field.isRequired) {
                field.name
            } else {
                field.name + " (optional)"
            }

        if (field.placeholder.isNullOrEmpty().not()) {
            valueField?.hint = field.placeholder
        }

        if (field.lastUsedValue.isNullOrEmpty().not()) {
            valueField?.setText(field.lastUsedValue)
        }

        valueField?.setOnTouchListener(object : View.OnTouchListener {
            override fun onTouch(v: View?, event: MotionEvent?): Boolean {
                event?.let {
                    if (valueField.hasFocus()) {
                        v?.parent?.requestDisallowInterceptTouchEvent(true)
                        when (event.action and MotionEvent.ACTION_MASK) {
                            MotionEvent.ACTION_SCROLL -> {
                                v?.getParent()
                                    ?.requestDisallowInterceptTouchEvent(false)
                                return true
                            }
                        }
                    }
                }
                return false;
            }
        })
    }


    private fun wireListener() {
        binding.root.findViewById<View>(R.id.proceedToPay).setOnClickListener {
            if (validateInput() && itemId.isNullOrEmpty().not()) {
                doRoomRegistration()
            }
        }

        binding.backIcon.setOnClickListener {
            onBackPressed()

        }
    }

    private fun doRoomRegistration() {
        val doRoomRegistrationRequest = DoRoomRegistrationRequest(
            itemId
                ?: "", // since itemId check is already done before entering this block.
            UserRegistrationDetails(userEnteredFields)
        )
        viewModel.doRoomRegistration(doRoomRegistrationRequest, requireContext())
    }

    private fun validateInput(): Boolean {
        userEnteredFields.clear()
        registrationFieldViewList.forEachIndexed { index, view ->
            val field = registrationFields?.get(index)

            val enteredValue =
                when (view.tag) {
                    FieldType.SELECT -> {
                        view.findViewById<TextView>(R.id.field_value).text.toString()
                    }
                    FieldType.TEXT_AREA -> {
                        view.findViewById<TextInputEditText>(R.id.field_value).text.toString()
                    }
                    FieldType.TEXT -> {
                        view.findViewById<TextInputEditText>(R.id.field_value).text.toString()
                    }
                    else -> {
                        view.findViewById<TextInputEditText>(R.id.field_value).text.toString()

                    }

                }
            if (field?.name == FieldName.EMAIL.value) {
                if (enteredValue.isNotEmpty() && !enteredValue.isEmailValid()) {
                    Toast.makeText(
                        requireContext(),
                        "Please enter a valid Email",
                        Toast.LENGTH_SHORT
                    ).show()
                    return false
                }
            }
            if (field?.name == FieldName.PHONE.value) {
                if (enteredValue.isNotEmpty() && !enteredValue.isValidPhoneNumber()) {
                    Toast.makeText(
                        requireContext(),
                        "Please enter a valid Phone number",
                        Toast.LENGTH_SHORT
                    ).show()
                    return false
                }
            }
            if (field?.isRequired == true && enteredValue.isEmpty()) {
                Toast.makeText(requireContext(), "Please enter ${field.name}", Toast.LENGTH_SHORT)
                    .show()
                return false
            }
            userEnteredFields.add(RegistrationFields(field?.name, enteredValue))
        }
        return true
    }

    private fun wireObserver() {
        viewModel.roomRegistrationResponse.observe(viewLifecycleOwner, Observer {
            when (it) {
                is Success<DoRegistrationResponse> -> {
                    Log.d("RoomRegistration", "success")
                    if (it != null) {
                        binding.loadingView.rootView.visibility = View.GONE

                        onBackPressed()

                        if (!it.data.data.isComplete) {
                            launchPayments(it.data.data)
                        }
                        viewModel._roomRegistrationResponse.value = null
                    }
                }
                is Loading -> {
                    binding.loadingView.rootView.visibility = View.VISIBLE
                    Log.d("RoomRegistration", "Loading")
                }
                is Failed -> {
                    binding.loadingView.rootView.visibility = View.GONE
                    Toast.makeText(
                        requireContext(),
                        "Something went wrong, try again later",
                        Toast.LENGTH_SHORT
                    ).show()
                    Log.d("RoomRegistration", "Failed")
                }

                else -> {}
            }
        })
    }

    private fun launchPayments(data: RegistrationResponseData) {
        data.payment?.let {
            RoomPaymentsUtil.initiatePayments(
                this,
                it.razorpayOrderId,
                data.price,
                it.razorPayApiKey,
                REGISTRATION_REQUEST_CODE
            )
            return
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        wireObserver()
        wireListener()
        if (arguments.registrationDetails?.price?.toInt() == 0) {
            binding.root.findViewById<TextView>(R.id.proceedToPay).text = "Register"
            binding.root.findViewById<View>(R.id.payment_subtitle).visibility = View.GONE
            binding.paymentWarning.visibility = View.GONE

        }

    }

    fun String.isEmailValid(): Boolean {
        return !TextUtils.isEmpty(this) && android.util.Patterns.EMAIL_ADDRESS.matcher(this)
            .matches()
    }

    fun String.isValidPhoneNumber(): Boolean {
        return !TextUtils.isEmpty(this) && android.util.Patterns.PHONE.matcher(this)
            .matches() && this.length == 10
    }
}