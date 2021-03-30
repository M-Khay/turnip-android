package com.rooms.ui.bottomSheetDialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.rooms_ui.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlinx.android.synthetic.main.bottomsheet_add_or_edit_room_info.*
import kotlinx.android.synthetic.main.bottomsheet_enter_prize_amount.*

class EnterPrizeMoneyDialogFragment : BottomSheetDialogFragment() {

    var mListener : PrizeMoneyDialogFragmentListener? = null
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
        setStyle(STYLE_NORMAL, R.style.MyBottomSheetDialogTheme)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_enter_prize_amount, container, false)

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        save.setOnClickListener {
            if(price_et.text.isNullOrEmpty().not()){
                mListener?.enteredAmount(price_et.text.toString())
            }
            dismiss()
        }
    }


}
