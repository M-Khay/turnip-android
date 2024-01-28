package com.example.turnip_media_creator.view.bottomsheet

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.databinding.BottomsheetSelectRemoveOptionBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class SelectRemoveOptionBottomsheet(val listener : OnRemoveOptionClickListener) : BottomSheetDialogFragment() {

    lateinit var mBinding : BottomsheetSelectRemoveOptionBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.MyBottomSheetDialogTheme)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        mBinding = DataBindingUtil.inflate(inflater,R.layout.bottomsheet_select_remove_option,container,false)
        return mBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        wireListeners()
    }

    private fun wireListeners() {
        mBinding.remove.setOnClickListener {
            listener.onRemoveImage()
            dismiss()
        }

        mBinding.changePhoto.setOnClickListener {
            listener.onSelectNewImage()
            dismiss()
        }

        mBinding.changeUser.setOnClickListener {
            listener.onChangeUser()
            dismiss()
        }
    }
    interface OnRemoveOptionClickListener {
        fun onRemoveImage()
        fun onSelectNewImage()
        fun onChangeUser()
    }


    companion object {
        const val TAG: String = "SelectRemoveOptionBottomsheet"
    }


}