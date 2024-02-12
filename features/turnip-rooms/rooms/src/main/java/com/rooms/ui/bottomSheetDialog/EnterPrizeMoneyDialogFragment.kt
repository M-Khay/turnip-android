package com.rooms.ui.bottomSheetDialog

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.BottomsheetEnterPrizeAmountBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.textfield.TextInputEditText
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding

class EnterPrizeMoneyDialogFragment : BottomSheetDialogFragment() {

    var mListener : PrizeMoneyDialogFragmentListener? = null

    val mBinding : BottomsheetEnterPrizeAmountBinding by viewBinding(
        BottomsheetEnterPrizeAmountBinding::bind)
    interface PrizeMoneyDialogFragmentListener {
        fun enteredAmount(amount: String)
    }

    companion object {
        fun newInstance(listener: PrizeMoneyDialogFragmentListener) = EnterPrizeMoneyDialogFragment().apply {
            mListener = listener
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.TurnipTransparentBottomSheetDialogTheme)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_enter_prize_amount, container, false)

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        context?.showKeyboard(mBinding.priceEt)
        mBinding.save.setOnClickListener {
            if(mBinding.priceEt.text.isNullOrEmpty().not()){
                mListener?.enteredAmount(mBinding.priceEt.text.toString())
            }
            dismiss()
        }
    }

    private fun Context.showKeyboard(editText: TextInputEditText) {
        val inputMethodManager: InputMethodManager =
            getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        inputMethodManager.toggleSoftInputFromWindow(
            editText.applicationWindowToken,
            InputMethodManager.SHOW_IMPLICIT, 0
        )
        editText.requestFocus()
    }




}
