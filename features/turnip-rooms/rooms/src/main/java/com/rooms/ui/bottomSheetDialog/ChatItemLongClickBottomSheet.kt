package com.rooms.ui.bottomSheetDialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.rooms_ui.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlinx.android.synthetic.main.bottomsheet_chat_item_long_click.*

class ChatItemLongClickBottomSheet : BottomSheetDialogFragment(), View.OnClickListener {

    private var listener: ChatItemBottomSheetListener? = null
    private var pushKey: String? = null
    private var message: String? = null
    private var showDelete: Boolean? = null

    interface ChatItemBottomSheetListener {
        fun onDeleteClicked(pushKey: String?)
        fun onCopyClicked(message: String?)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.BottomSheetDialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_chat_item_long_click, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if(showDelete == true){
            ic_delete.visibility = View.VISIBLE
            tv_delete.visibility = View.VISIBLE
        }
        ic_copy.setOnClickListener {
            listener?.onCopyClicked(message)
            dismiss()
        }
        tv_chat.setOnClickListener {
            listener?.onCopyClicked(message)
            dismiss()
        }
        ic_delete.setOnClickListener {
            listener?.onDeleteClicked(pushKey)
            dismiss()
        }
        tv_delete.setOnClickListener {
            listener?.onDeleteClicked(pushKey)
            dismiss()
        }

    }

    companion object {
        fun newInstance(
            chatItemBottomSheetListener: ChatItemBottomSheetListener,
            pushKey: String?,
            message: String,
            showDelete: Boolean
        ) =
            ChatItemLongClickBottomSheet().apply {
                listener = chatItemBottomSheetListener
                this.pushKey = pushKey
                this.message = message
                this.showDelete = showDelete
            }
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.ic_copy, R.id.tv_chat -> {
                listener?.onCopyClicked(message)
            }
            R.id.ic_delete, R.id.tv_delete -> {
                listener?.onDeleteClicked(pushKey)
            }
        }
    }


}
