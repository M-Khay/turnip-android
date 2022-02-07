package com.rooms.ui.bottomSheetDialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.rooms_ui.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.rooms.ui.room.details.RoomAudioLobbyFragment
import com.rooms.util.RoomCommonUtils
import kotlinx.android.synthetic.main.bottomsheet_block_user.*

const val USER_NAME= "user_name"
class BlockUserBottomSheet : BottomSheetDialogFragment() {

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
        setStyle(STYLE_NORMAL, R.style.MyBottomSheetDialogTheme)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_block_user, container, false)
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupView()
    }

    private fun setupView() {
        val userName = arguments?.getString(USER_NAME)

        tvTitle.text = "Block $userName"


        block_confirm.setOnClickListener {
            listener?.showBlockUserNotification(userName)
            dismiss()
        }

        block_cancel.setOnClickListener {
            dismiss()
        }
    }

}