package com.example.turnip_media_creator.view.payments

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import androidx.fragment.app.DialogFragment
import by.kirich1409.viewbindingdelegate.viewBinding
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.data.CustomZapAsset
import com.example.turnip_media_creator.databinding.DialogPaymentStatusBinding
import com.example.turnip_media_creator.view.fragment.CoverBackgroundFragment
import java.io.File

class PaymentStatusDialogFragment(val data: Pair<CustomZapAsset, File>, private val isCancelled : Boolean) : DialogFragment(R.layout.dialog_payment_status) {

    private val mBinding : DialogPaymentStatusBinding by viewBinding(DialogPaymentStatusBinding::bind)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        //dialog?.window?.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog?.window?.setGravity(Gravity.BOTTOM)
        initView()
    }

    private fun initView() {
        mBinding.backButton.setOnClickListener {
            dismiss()
        }

        mBinding.okButton.setOnClickListener {
            dismiss()
            if (isCancelled.not()) {
                (parentFragment as? CoverBackgroundFragment)?.onCoverSelected(data)
            }
        }

        if (isCancelled) {
            mBinding.stateImage.setImageResource(R.drawable.pro_puchase_cancel)
            mBinding.titleText.text = getString(R.string.payment_cancelled)
            mBinding.desc1.text = getString(R.string.having_cold_feet)
            mBinding.desc2.text = getString(R.string.pro_status_cancelled_desc2)
        }
    }

    override fun onStart() {
        super.onStart()
    }
}