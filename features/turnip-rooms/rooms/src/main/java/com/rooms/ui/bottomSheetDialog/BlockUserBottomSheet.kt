package com.rooms.ui.bottomSheetDialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.BottomsheetBlockUserBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding

const val USER_NAME= "user_name"
class BlockUserBottomSheet : BottomSheetDialogFragment() {

    val mBinding : BottomsheetBlockUserBinding by viewBinding(
        BottomsheetBlockUserBinding::bind)


    var listener : BlockUSerBottomSheetListener? = null
    interface BlockUSerBottomSheetListener{
        fun showBlockUserNotification(userName: String?)
    }

    companion object{
        fun newInstance(userName : String, listener: BlockUSerBottomSheetListener) = BlockUserBottomSheet().apply {
            arguments = Bundle().apply {
                putString(USER_NAME,userName)
            }
            this.listener = listener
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
        return mBinding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupView()
    }

    private fun setupView() {
        val userName = arguments?.getString(USER_NAME)

        mBinding.tvTitle.text = "Block $userName"


        mBinding.blockConfirm.setOnClickListener {
            listener?.showBlockUserNotification(userName)
            dismiss()
        }

        mBinding.blockCancel.setOnClickListener {
            dismiss()
        }
    }

}