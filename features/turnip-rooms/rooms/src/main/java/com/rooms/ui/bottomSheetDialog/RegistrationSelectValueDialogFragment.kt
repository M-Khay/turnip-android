package com.rooms.ui.bottomSheetDialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.BottomsheetRegistrationSelectValueBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.rooms.network.data.roomdetails.Fields
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding

class RegistrationSelectValueDialogFragment :  BottomSheetDialogFragment() {

    interface RegistrationValueListener{
        fun registrationValueSelected(string: String?)
    }
    private var filed : Fields?= null
    private var selectedValue : Int? = null
    private var listener : RegistrationValueListener? = null

    val mBinding : BottomsheetRegistrationSelectValueBinding by viewBinding(
        BottomsheetRegistrationSelectValueBinding::bind)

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

        mBinding.title.setText(filed?.name)
        mBinding.subtitle.setText(filed?.placeholder)
        showAllValues(filed?.values)
    }

    private fun showAllValues(list: List<String>?) {
        if (mBinding.selectValues.adapter == null) {
            mBinding.selectValues.layoutManager = LinearLayoutManager(
                requireContext()
            )
            mBinding.selectValues.itemAnimator = null

            mBinding.selectValues.adapter =
                RegistrationSelectValueAdapter(
                    list,
                    requireContext(),
                   selectedValue?: -1
                ) {
                    listener?.registrationValueSelected(it)
                    dismiss()
                }
            mBinding.selectValues.isNestedScrollingEnabled = true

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