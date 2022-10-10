package com.rooms.ui.room.chat

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.rooms.database.ChatFilesSaved
import gg.turnip.chat.ui.ClickableViewIdentifier
import gg.turnip.chat.ui.adapter.BaseMessageAdapter
import gg.turnip.chat.ui.data.Download
import gg.turnip.chat.ui.data.Reactions
import gg.turnip.chat.ui.data.RoomChatMessage
import gg.turnip.chat.ui.interfaces.OnEmojiReactionClickListener
import gg.turnip.chat.ui.interfaces.OnEmojiReactionLongClickListener
import gg.turnip.chat.ui.interfaces.OnItemClickListener
import gg.turnip.chat.ui.interfaces.OnItemLongClickListener
import gg.turnip.chat.ui.viewholder.GroupChannelMessageViewHolder
import gg.turnip.chat.ui.viewholder.MessageType
import gg.turnip.chat.ui.viewholder.MessageViewHolder
import gg.turnip.chat.ui.viewholder.MessageViewHolderFactory
import java.util.*

//class ChatsListAdapter(private val chatMessageList: MutableList<ChatMessages>,val  context: Context, val chatAdapterListener: ChatAdapterListener) :
class ChatsListAdapter :
    BaseMessageAdapter<RoomChatMessage, MessageViewHolder>() {
    private val messageList: MutableList<RoomChatMessage> = mutableListOf<RoomChatMessage>()
    private var profileClickListener: OnItemClickListener<RoomChatMessage>? = null
    private var retryClickListener: OnItemClickListener<RoomChatMessage>? = null
    private var downloadClickListener: OnItemClickListener<RoomChatMessage>? = null
    private var listener: OnItemClickListener<RoomChatMessage>? = null
    private var longClickListener: OnItemLongClickListener<RoomChatMessage>? = null
    private var onItemDoubleTapListener: OnItemClickListener<RoomChatMessage>? = null
    private var emojiReactionClickListener: OnEmojiReactionClickListener? = null
    private var emojiReactionLongClickListener: OnEmojiReactionLongClickListener? = null
    private var viewOriginalMessageClickListener: OnItemClickListener<String?>? = null

    private val viewUpdateQueue = mutableListOf<PendingViewUpdateRequest>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MessageViewHolder {
//        return ChatListItemViewHolder(
//            LayoutInflater.from(parent.context)
//                .inflate(R.layout.fragment_chat_details_list_item_view, parent, false)
//        )

        val inflater = LayoutInflater.from(parent.context)
        val viewHolder: MessageViewHolder = MessageViewHolderFactory.createViewHolder(
            inflater,
            parent,
            MessageType.from(viewType),
        )

        var doubleTap = false
        val views = viewHolder.clickableViewMap
        if (views != null) {
            for ((identifier, value) in views) {
//                value.setOnTouchListener(object : View.OnTouchListener {
//                    val gestureDetector =
//                        GestureDetector(object : GestureDetector.SimpleOnGestureListener() {
//                            override fun onDoubleTap(e: MotionEvent?): Boolean {
//                                //do something here
////                            onItemDoubleTapListener.
////                            return super.onDoubleTap(e)
//                                doubleTap = true
//                                return false
//                            }
//                        })
//
//                    override fun onTouch(v: View?, event: MotionEvent?): Boolean {
////                        Toast.makeText(value.context,"onTouchEvent ",Toast.LENGTH_SHORT).show()
//                        return gestureDetector.onTouchEvent(event)
//                    }
//
//                })
                value.setOnClickListener { v: View? ->
                    val messagePosition = viewHolder.adapterPosition
                    if (messagePosition != RecyclerView.NO_POSITION) {
//                        if (listItemClickListener != null) {
//                            listItemClickListener.onIdentifiableItemClick(
//                                v,
//                                identifier,
//                                messagePosition,
//                                getItem(messagePosition)
//                            )
//                        }

                        if (listener != null && (identifier == ClickableViewIdentifier.Chat.name || identifier == ClickableViewIdentifier.Image.name || identifier == ClickableViewIdentifier.File.name)) {
                            listener?.onItemClick(v, messagePosition, getItem(messagePosition))
                        }
                        if (profileClickListener != null && identifier == ClickableViewIdentifier.Profile.name) {
                            profileClickListener?.onItemClick(
                                v,
                                messagePosition,
                                getItem(messagePosition)
                            )
                        }
                        if (retryClickListener != null && identifier == ClickableViewIdentifier.Retry.name) {
                            retryClickListener?.onItemClick(
                                v,
                                messagePosition,
                                getItem(messagePosition)
                            )
                        }

                        if (downloadClickListener != null && identifier == ClickableViewIdentifier.Download.name) {
                            downloadClickListener?.onItemClick(
                                v,
                                messagePosition,
                                getItem(messagePosition)
                            )
                        }

                        if (viewOriginalMessageClickListener != null && identifier == ClickableViewIdentifier.QuoteReply.name) {
                            val message = getItem(messagePosition)
                            message.replyToMessageId?.let { replyToMessageId ->
                                Log.d(TAG, "set highlight request for messageid: $replyToMessageId")
                                replyToMessageId.takeIf {
                                    //Add only single type update request for specific messageId
                                    viewUpdateQueue.filter { it.messageId == replyToMessageId }
                                        ?.let {
                                            var found: Boolean = false
                                            for (request in it) {
                                                if (request is PendingViewUpdateRequest.HighlightRepliedMessage)
                                                    found = true
                                            }
                                            !found
                                        }
                                }?.let {
                                    viewUpdateQueue.add(
                                        PendingViewUpdateRequest.HighlightRepliedMessage(
                                            it
                                        )
                                    )
                                }


                                if (message.deleted.not()) {
                                    viewOriginalMessageClickListener?.onItemClick(
                                        v,
                                        messagePosition,
                                        replyToMessageId
                                    )
                                }
                            }
                        }


                    }
                }
                value.setOnLongClickListener { v: View? ->
                    val messagePosition = viewHolder.adapterPosition
                    if (messagePosition != RecyclerView.NO_POSITION) {
//                        if (listItemLongClickListener != null) {
//                            listItemLongClickListener.onIdentifiableItemLongClick(
//                                v,
//                                identifier,
//                                messagePosition,
//                                getItem(messagePosition)
//                            )
//                        }

                        // for backward compatibilities
                        longClickListener?.onItemLongClick(
                            v,
                            messagePosition,
                            getItem(messagePosition)
                        )
                        return@setOnLongClickListener true
                    }
                    false
                }
            }
        }
        return viewHolder

    }

    override fun onBindViewHolder(
        holder: MessageViewHolder,
        position: Int,
        payloads: MutableList<Any>
    ) {
        Log.d(TAG, "onBindViewHolder with Payload: ")
        if (payloads.isNotEmpty()) {
            for(payload in payloads) {
                if(payload is PendingViewUpdateRequest) {
                    when(payload) {
                        is PendingViewUpdateRequest.HighlightRepliedMessage -> {
                            if(getItem(position).pushKey == payload.messageId) {
                                Log.d(TAG, "Setting highlight for message id: ${payload.messageId}")
                                holder.setHighlightMessage()
                            }
                        }
                    }
                }
            }
        } else
            super.onBindViewHolder(holder, position, payloads)
    }

    override fun onBindViewHolder(holder: MessageViewHolder, position: Int) {
        var prev: RoomChatMessage? = null
        var next: RoomChatMessage? = null
        val current: RoomChatMessage = getItem(position)

        if (position > 0) {
            prev = getItem(position - 1)
        }
        if (current.reactions != null) {
            val groupChannelHolder: GroupChannelMessageViewHolder =
                holder as GroupChannelMessageViewHolder
            val allReactions = mutableListOf<Reactions>()
            current.reactions?.keys?.forEach {
                val reactionCount: Int = current?.reactions?.get(it) ?: 0
                // only show those reactions in the reaction list whose count is > 0
                if (reactionCount > 0)
                    allReactions.add(Reactions(it, current.reactions?.get(it) ?: 0))
            }

            groupChannelHolder.setEmojiReaction(allReactions,
                { view, reactionPosition, reactionKey ->
                    val messagePosition = holder.getAdapterPosition()
                    if (messagePosition != RecyclerView.NO_POSITION && emojiReactionClickListener != null) {
                        emojiReactionClickListener?.onEmojiReactionClick(
                            view,
                            reactionPosition,
                            getItem(messagePosition),
                            reactionKey
                        )
                    }
                },
                { view, reactionPosition, reactionKey ->
                    val messagePosition = groupChannelHolder.adapterPosition
                    if (messagePosition != RecyclerView.NO_POSITION && emojiReactionLongClickListener != null) {
                        emojiReactionLongClickListener?.onEmojiReactionLongClick(
                            view,
                            reactionPosition,
                            getItem(messagePosition),
                            reactionKey
                        )
                    }
                })

        }

        if (current.replyToMessage != null && current.replyToMessage!!.deleted) {
            current.replyToMessage = RoomChatMessage(sender = "User", message = "This message has been deleted")
        }

        var updateRequest =
            viewUpdateQueue.takeIf { it.isNotEmpty() }?.filter { it.messageId == current.pushKey }
                ?.takeIf { it.isNotEmpty() }?.get(0)
        current.highlightMessage = false
        if (updateRequest is PendingViewUpdateRequest) {
            when (updateRequest) {
                is PendingViewUpdateRequest.HighlightRepliedMessage -> {
                    current.highlightMessage = current.pushKey == updateRequest.messageId
                    if (current.highlightMessage) {
                        viewUpdateQueue.indexOfFirst { current.pushKey == it.messageId }
                            ?.takeIf { it > -1 }?.let {
                            viewUpdateQueue.removeAt(it)
                        }
                    }
                    Log.d(TAG, "Message id: ${current.pushKey} and update request id: ${updateRequest.messageId} highlight set to: ${current.highlightMessage}")
                }
            }
        }

        Log.d(TAG, "Before binding Message id: ${current.pushKey} highlight: ${current.highlightMessage}")
        holder.onBindViewHolder(
            prev,
            current,
            current.replyToMessage
        )
    }

    override fun getItemCount(): Int {
        return messageList.size
    }

    interface ChatAdapterListener {
        fun onLongPress(pushKey: String)
    }

    override fun getItem(position: Int): RoomChatMessage {
        return messageList[position]
    }

    override fun getItems(): MutableList<RoomChatMessage> {
        return Collections.unmodifiableList(messageList)
    }

    fun executePendingViewUpdated() {
        Log.d(TAG, "Execution pending view updates")
        viewUpdateQueue.takeIf { it.isNotEmpty() }?.get(0)?.let { request ->
            when (request) {
                is PendingViewUpdateRequest.HighlightRepliedMessage -> {
                    //Run animation
                    Log.d(TAG, "Notify pending view updates")
                    notifyItemChanged(findIndexOfMessage(request.messageId))
                }
            }
        }
       /* while (viewUpdateQueue.isNotEmpty()) {
            when (val request = viewUpdateQueue.removeAt(0)) {
                is PendingViewUpdateRequest.HighlightRepliedMessage -> {
                    //Run animation
                    Log.d(TAG, "Notify pending view updates")
                    notifyItemChanged(findIndexOfMessage(request.messageId), request)
                }
            }
        }*/
    }

    fun clearPendingViewUpdates() {
        viewUpdateQueue.clear()
    }

    fun onChatAdded(message: RoomChatMessage) {
        Log.d(TAG, "onChatAdded: $message ")
        if (messageList.isEmpty() || messageList[0].serverTimestamp < message.serverTimestamp
        ) {
            messageList.add(message)
            notifyItemInserted(messageList.size)
        }
    }

    fun onChatRemoved(message: RoomChatMessage) {
        Log.d(TAG, "onChatRemoved: $message")
        val index = messageList.indexOfLast { it.pushKey == message.pushKey }
        if (index > -1) {
            // update reply to message if any
            messageList.forEachIndexed { i, roomChatMessage ->
                if (roomChatMessage.replyToMessageId == message.pushKey) {
                    messageList[i].replyToMessage = message
                }
            }

            //remove message from list
            messageList.removeAt(index)
            notifyDataSetChanged()
        }
    }

    fun onChatUpdated(message: RoomChatMessage) {
        val index = messageList.indexOfLast { it.pushKey == message.pushKey }
        if (index > -1) {
            messageList[index] = message
            notifyItemChanged(index)
            Log.d(TAG, "onChatUpdated: $message -1")
        } else {
            Log.d(TAG, "onChatUpdated: $message added")
            onChatAdded(message)
        }
    }


//    override fun getItemId(position: Int): Long {
//        val item: RoomChatMessage = getItem(position)
//
//        // When itemId of the pending message and the sent message are the same,
//        // there is no flickering.
//        // (The hashcode of the message is different from pending and sent)
//
//        // When itemId of the pending message and the sent message are the same,
//        // there is no flickering.
//        // (The hashcode of the message is different from pending and sent)
//        return if (TextUtils.isEmpty(item.id())) {
//            item.getMessageId()
//        } else {
//            try {
//                item.getRequestId().toLong()
//            } catch (e: Exception) {
//                item.getMessageId()
//            }
//        }
//    }

    fun setOnItemClickListener(listener: OnItemClickListener<RoomChatMessage>?) {
        this.listener = listener
    }


    fun setOnProfileClickListener(profileClickListener: OnItemClickListener<RoomChatMessage>?) {
        this.profileClickListener = profileClickListener
    }

    fun setOnRetryClickListener(retryClickListener: OnItemClickListener<RoomChatMessage>?) {
        this.retryClickListener = retryClickListener
    }

    fun setOnDownloadClickListener(downloadClickListener: OnItemClickListener<RoomChatMessage>?) {
        this.downloadClickListener = downloadClickListener
    }

    fun setViewOriginalMessageClickListener(ClickListener: OnItemClickListener<String?>?) {
        this.viewOriginalMessageClickListener = ClickListener
    }

    /**
     * Register a callback to be invoked when the [MessageViewHolder.itemView] is long clicked and held.
     *
     * @param listener The callback that will run
     */
    fun setOnItemLongClickListener(listener: OnItemLongClickListener<RoomChatMessage>?) {
        longClickListener = listener
    }

    fun setOnItemDoubleTapListener(listener: OnItemClickListener<RoomChatMessage>?) {
        onItemDoubleTapListener = listener
    }


    override fun getItemViewType(position: Int): Int {
        val message: RoomChatMessage = getItem(position)
        return MessageViewHolderFactory.getViewType(message)
    }

    //    interface OnItemDoubleTapListener{
//        fun onDoubleTap
//    }
    fun onChatFileStatusUpdated(chatFileSaved: ChatFilesSaved) {
        val index = messageList.indexOfLast { chatFileSaved.pushKey == it.pushKey }
        if (index > -1) {
            val message = messageList[index]
            message.download = Download(chatFileSaved.downloadState, chatFileSaved.localUri)
            notifyItemChanged(index)
        }
    }

    fun onOlderMessagesFetched(list: List<RoomChatMessage>) {
        messageList.addAll(0, list)
        notifyItemRangeInserted(0, list.size)
    }

    fun setOnEmojiReactionLongClickListener(onEmojiReactionLongClickListener: OnEmojiReactionLongClickListener) {
        this.emojiReactionLongClickListener = onEmojiReactionLongClickListener
    }

    fun setOnEmojiReactionClickListener(onEmojiReactionClickListener: OnEmojiReactionClickListener) {
        this.emojiReactionClickListener = onEmojiReactionClickListener
    }

    fun findIndexOfMessage(pushKey: String): Int {
        return messageList.indexOfLast { it.pushKey == pushKey }
    }

    companion object {
        const val TAG = "ChatsListAdapter"

        sealed class PendingViewUpdateRequest(val messageId: String) {
            class HighlightRepliedMessage(messageId: String): PendingViewUpdateRequest(messageId)
        }
    }

}