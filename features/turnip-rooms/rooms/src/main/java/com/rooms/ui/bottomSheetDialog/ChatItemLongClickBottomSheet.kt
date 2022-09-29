package com.rooms.ui.bottomSheetDialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.rooms_ui.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import gg.turnip.chat.ui.data.RoomChatMessage
import gg.turnip.realtime.firebaseDatabase.data.ChatMessageType
import kotlinx.android.synthetic.main.bottomsheet_chat_item_long_click.*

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

        ic_reaction_like.setOnClickListener(reactionLikeClickListener)
        tv_reaction_like.setOnClickListener(reactionLikeClickListener)

        ic_reply_to_chat.setOnClickListener(replyToChatClickListener)
        tv_reply_to_chat.setOnClickListener(replyToChatClickListener)

        ic_copy.setOnClickListener(copyClickListener)
        tv_copy.setOnClickListener(copyClickListener)

        ic_delete.setOnClickListener(deleteClickListener)
        tv_delete.setOnClickListener(deleteClickListener)

        ic_download.setOnClickListener(downloadClickListener)
        tv_download.setOnClickListener(downloadClickListener)
    }

    private fun setupView() {
        when(message?.type){
            ChatMessageType.IMAGE.value,ChatMessageType.FILE.value->{
                ic_copy.visibility = View.GONE
                tv_copy.visibility = View.GONE
            }
            ChatMessageType.CHAT.value->{
                ic_download.visibility = View.GONE
                tv_download.visibility = View.GONE
            }
        }

        if(showDelete == true){
            ic_delete.visibility = View.VISIBLE
            tv_delete.visibility = View.VISIBLE
        }

        if(message?.userReaction!=null){
            ic_reaction_like.setImageResource(R.drawable.ic_emoji_like)
            tv_reaction_like.text = "Unlike"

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
