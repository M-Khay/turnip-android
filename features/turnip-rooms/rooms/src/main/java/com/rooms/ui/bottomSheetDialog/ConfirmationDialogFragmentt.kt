package com.rooms.ui.bottomSheetDialog

import android.os.Bundle
import android.os.Parcelable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.rooms_ui.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlinx.android.parcel.Parcelize
import kotlinx.android.synthetic.main.bottomsheet_confirmation_fragment.*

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
        positive_tv.setOnClickListener {
            listener?.onPositiveButtonClicked()
            dismiss()
        }

        negative_tv.setOnClickListener {
            listener?.onNegativeButtonClicked()
            dismiss()
        }
    }

    private fun initView(data: ConfirmationDialogData?) {
        data?.let {
            userRegisteredStatetitle.text = data.title
            description.text = data.description
            positive_tv.text = data.positiveButtonText
            negative_tv.text = data.negativeButtonText
        }
    }


}