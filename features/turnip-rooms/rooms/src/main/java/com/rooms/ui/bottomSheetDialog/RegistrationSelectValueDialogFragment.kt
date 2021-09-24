package com.rooms.ui.bottomSheetDialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.rooms_ui.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.rooms.network.data.roomdetails.Fields
import kotlinx.android.synthetic.main.bottomsheet_registration_select_value.*

class RegistrationSelectValueDialogFragment :  BottomSheetDialogFragment() {

    interface RegistrationValueListener{
        fun registrationValueSelected(string: String?)
    }
    private var filed : Fields?= null
    private var selectedValue : Int? = null
    private var listener : RegistrationValueListener? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_registration_select_value, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        filed = arguments?.get(FIELDS)?.let {
         it as Fields
        }

        title.setText(filed?.name)
        subtitle.setText(filed?.placeholder)
        showAllValues(filed?.values)
    }

    private fun showAllValues(list: List<String>?) {
        if (selectValues.adapter == null) {
            selectValues.layoutManager = LinearLayoutManager(
                requireContext()
            )
            selectValues.itemAnimator = null

            selectValues.adapter =
                RegistrationSelectValueAdapter(
                    list,
                    requireContext(),
                   selectedValue?: -1
                ) {
                    listener?.registrationValueSelected(it)
                    dismiss()
                }
            selectValues.isNestedScrollingEnabled = true

        }

    }

    companion object{
        const val FIELDS = "fields"

        fun newInstance(field: Fields, selectedValue: Int?, listener:RegistrationValueListener)=
            RegistrationSelectValueDialogFragment().apply {
               arguments =  Bundle().apply {
                    putSerializable(FIELDS,field)
                }
                this.listener =  listener
                this.selectedValue = selectedValue
            }

    }
}