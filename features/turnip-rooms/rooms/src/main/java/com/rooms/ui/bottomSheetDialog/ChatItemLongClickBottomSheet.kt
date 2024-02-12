package com.rooms.ui.bottomSheetDialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.BottomsheetChatItemLongClickBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding
import gg.turnip.chat.ui.data.RoomChatMessage
import gg.turnip.realtime.firebaseDatabase.data.ChatMessageType

class ChatItemLongClickBottomSheet : BottomSheetDialogFragment(), View.OnClickListener {

    private var listener: ChatItemBottomSheetListener? = null
    private var pushKey: String? = null
    private var message: RoomChatMessage? = null
    private var showDelete: Boolean? = null

    private val reactionLikeClickListener = View.OnClickListener {
        listener?.onReactionLikeBottomsheetClicked(message)
        dismiss()
    }

    private val copyClickListener = View.OnClickListener {
        listener?.onCopyClicked(message?.message)
        dismiss()
    }

    private val deleteClickListener = View.OnClickListener {
        listener?.onDeleteClicked(pushKey, message)
        dismiss()
    }

    private val downloadClickListener = View.OnClickListener {
        listener?.onDownloadClicked( message)
        dismiss()
    }

    private val replyToChatClickListener = View.OnClickListener {
        listener?.onReplyToChatIntent(message)
        dismiss()
    }

    interface ChatItemBottomSheetListener {
        fun onDeleteClicked(pushKey: String?,message: RoomChatMessage?)
        fun onCopyClicked(message: String?)
        fun onDownloadClicked(message: RoomChatMessage?)
        fun onReactionLikeBottomsheetClicked(message: RoomChatMessage?)
        fun onReplyToChatIntent(message: RoomChatMessage?)
    }

    val mBinding : BottomsheetChatItemLongClickBinding by viewBinding(
        BottomsheetChatItemLongClickBinding::bind)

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
        setupView()

        mBinding.icReactionLike.setOnClickListener(reactionLikeClickListener)
        mBinding.tvReactionLike.setOnClickListener(reactionLikeClickListener)

        mBinding.icReplyToChat.setOnClickListener(replyToChatClickListener)
        mBinding.tvReplyToChat.setOnClickListener(replyToChatClickListener)

        mBinding.icCopy.setOnClickListener(copyClickListener)
        mBinding.tvCopy.setOnClickListener(copyClickListener)

        mBinding.icDelete.setOnClickListener(deleteClickListener)
        mBinding.tvDelete.setOnClickListener(deleteClickListener)

        mBinding.icDownload.setOnClickListener(downloadClickListener)
        mBinding.tvDownload.setOnClickListener(downloadClickListener)
    }

    private fun setupView() {
        when(message?.type){
            ChatMessageType.IMAGE.value,ChatMessageType.FILE.value->{
                mBinding.icCopy.visibility = View.GONE
                mBinding.tvCopy.visibility = View.GONE
            }
            ChatMessageType.CHAT.value->{
                mBinding.icDownload.visibility = View.GONE
                mBinding.tvDownload.visibility = View.GONE
            }
        }

        if(showDelete == true){
            mBinding.icDelete.visibility = View.VISIBLE
            mBinding.tvDelete.visibility = View.VISIBLE
        }

        if(message?.userReaction!=null){
            mBinding.icReactionLike.setImageResource(R.drawable.ic_emoji_like)
            mBinding.tvReactionLike.text = "Unlike"

        }
    }

    companion object {
        fun newInstance(
            chatItemBottomSheetListener: ChatItemBottomSheetListener,
            pushKey: String?,
            message: RoomChatMessage,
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
            R.id.ic_copy, R.id.tv_copy -> {
                listener?.onCopyClicked(message?.message)
            }
            R.id.ic_delete, R.id.tv_delete -> {
                listener?.onDeleteClicked(pushKey, message)
            }
            R.id.ic_download, R.id.tv_download ->{
                listener?.onDeleteClicked(pushKey, message)

            }
        }
    }


}
