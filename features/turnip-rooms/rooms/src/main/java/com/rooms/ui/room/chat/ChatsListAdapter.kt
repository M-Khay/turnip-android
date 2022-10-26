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
import gg.turnip.chat.ui.data.UserReactionValue
import gg.turnip.chat.ui.interfaces.OnEmojiReactionClickListener
import gg.turnip.chat.ui.interfaces.OnEmojiReactionLongClickListener
import gg.turnip.chat.ui.interfaces.OnItemClickListener
import gg.turnip.chat.ui.interfaces.OnItemLongClickListener
import gg.turnip.chat.ui.viewholder.GroupChannelMessageViewHolder
import gg.turnip.chat.ui.viewholder.MessageType
import gg.turnip.chat.ui.viewholder.MessageViewHolder
import gg.turnip.chat.ui.viewholder.MessageViewHolderFactory
import java.util.*

class ChatsListAdapter :
    BaseMessageAdapter<RoomChatMessage, MessageViewHolder>() {
    private val messageList: MutableList<RoomChatMessage> = mutableListOf<RoomChatMessage>()
    private var profileClickListener: OnItemClickListener<RoomChatMessage>? = null
    private var retryClickListener: OnItemClickListener<RoomChatMessage>? = null
    private var downloadClickListener: OnItemClickListener<RoomChatMessage>? = null
    private var listener: OnItemClickListener<RoomChatMessage>? = null
    private var longClickListener: OnItemLongClickListener<RoomChatMessage>? = null
    private var emojiReactionClickListener: OnEmojiReactionClickListener? = null
    private var emojiReactionLongClickListener: OnEmojiReactionLongClickListener? = null
    private var viewOriginalMessageClickListener: OnItemClickListener<String?>? = null

    private val viewUpdateQueue = mutableListOf<PendingViewUpdateRequest>()
    private var recyclerView: RecyclerView? = null

    override fun onAttachedToRecyclerView(recyclerView: RecyclerView) {
        super.onAttachedToRecyclerView(recyclerView)
        this.recyclerView = recyclerView
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MessageViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val viewHolder: MessageViewHolder = MessageViewHolderFactory.createViewHolder(
            inflater,
            parent,
            MessageType.from(viewType),
        )

        val views = viewHolder.clickableViewMap
        if (views != null) {
            for ((identifier, value) in views) {
                value.setOnClickListener { v: View? ->
                    val messagePosition = viewHolder.adapterPosition
                    if (messagePosition != RecyclerView.NO_POSITION) {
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
        //reset the highlight flag to avoid animation being triggered multiple time for same message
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
                    recyclerView?.post {
                        notifyItemChanged(findIndexOfMessage(request.messageId))
                    }
                }
            }
        }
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

    override fun getItemViewType(position: Int): Int {
        val message: RoomChatMessage = getItem(position)
        return MessageViewHolderFactory.getViewType(message)
    }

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