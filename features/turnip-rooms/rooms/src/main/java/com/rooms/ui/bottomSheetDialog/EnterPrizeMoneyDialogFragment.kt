package com.rooms.ui.bottomSheetDialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.rooms_ui.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class EnterPrizeMoneyDialogFragment : BottomSheetDialogFragment() {

    var mListener : PrizeMoneyDialogFragmentListener? = null
    interface PrizeMoneyDialogFragmentListener {
        fun enteredAmount(amount: Int)
    }

    companion object {
        fun newInstance(listener: PrizeMoneyDialogFragmentListener) = EnterPrizeMoneyDialogFragment().apply {
            mListener = listener
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.MyBottomSheetDialogTheme)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_enter_prize_amount, container, false)

    }


}
