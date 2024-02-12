package com.rooms.ui.bottomSheetDialog

import android.os.Bundle
import android.os.Parcelable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.BottomsheetConfirmationFragmentBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding
import kotlinx.parcelize.Parcelize

class ConfirmationDialogFragment : BottomSheetDialogFragment() {
    private val DATA = "data"

    interface PositiveNegativeConfirmationListener {
        fun onPositiveButtonClicked()
        fun onNegativeButtonClicked()
    }

    @Parcelize
    data class ConfirmationDialogData(
        val title: String,
        val description: String,
        val positiveButtonText: String,
        val negativeButtonText: String
    ) : Parcelable

    private var listener: PositiveNegativeConfirmationListener? = null

    val mBinding : BottomsheetConfirmationFragmentBinding by viewBinding(
        BottomsheetConfirmationFragmentBinding::bind)

    companion object {
        fun newInstance(
            listener: PositiveNegativeConfirmationListener?, data: ConfirmationDialogData
        ): ConfirmationDialogFragment =
            ConfirmationDialogFragment().apply {
                this.listener = listener
                arguments = Bundle().apply {
                    putParcelable(DATA, data)
                }
            }
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.TurnipTransparentBottomSheetDialogTheme)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(
            R.layout.bottomsheet_confirmation_fragment,
            container,
            false
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView(arguments?.getParcelable<ConfirmationDialogData>(DATA))
        mBinding.positiveTv.setOnClickListener {
            listener?.onPositiveButtonClicked()
            dismiss()
        }

        mBinding.negativeTv.setOnClickListener {
            listener?.onNegativeButtonClicked()
            dismiss()
        }
    }

    private fun initView(data: ConfirmationDialogData?) {
        data?.let {
            mBinding.userRegisteredStatetitle.text = data.title
            mBinding.description.text = data.description
            mBinding.positiveTv.text = data.positiveButtonText
            mBinding.negativeTv.text = data.negativeButtonText
        }
    }


}