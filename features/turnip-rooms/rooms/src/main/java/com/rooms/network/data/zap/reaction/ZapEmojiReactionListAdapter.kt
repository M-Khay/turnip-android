package com.rooms.network.data.zap.reaction

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.rooms.network.data.zap.TopZapReactions
import com.rooms.ui.zap.ZapEventTrackerHelper
import com.rooms.database.zapReaction.ZapReactionItem
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.RecyclerView
import com.example.rooms_ui.R
import com.rooms.network.data.zap.ZapReactions
import gg.turnip.chat.ui.interfaces.OnItemClickListener
import gg.turnip.chat.ui.interfaces.OnItemLongClickListener
import gg.turnip.chat.ui.viewholder.BaseViewHolder
import java.util.ArrayList

class ZapEmojiReactionListAdapter(val context: Context) :
    BaseAdapter<TopZapReactions?, BaseViewHolder<TopZapReactions?>?>() {
    private val reactionList: MutableList<TopZapReactions> = ArrayList()
    private var emojiReactionClickListener: OnItemClickListener<String>? = null
    private var emojiReactionLongClickListener: OnItemLongClickListener<String>? = null
    private var moreReactionsButtonClickListener: View.OnClickListener? = null
    private var totalReactionsButtonClickListener: View.OnClickListener? = null
    private var useMoreButton = false
    private var showTotalReactionCount = false
    var reactionViewType = 0
    private var totalReactionCount = 0
    private var clickable = true
    private var longClickable = true
    private var zapEventTrackerHelper: ZapEventTrackerHelper? = null
    private var isReactionsDisabled: Boolean = false

    override fun onAttachedToRecyclerView(recyclerView: RecyclerView) {
        super.onAttachedToRecyclerView(recyclerView)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): BaseViewHolder<TopZapReactions?> {
        val inflater = LayoutInflater.from(parent.context)
        when (viewType) {
            VIEW_ZAP_EMOJI_REACTION -> {
                return ZapEmojiReactionViewHolder(
                    DataBindingUtil.inflate(
                        inflater,
                        R.layout.zap_emoji_reaction_view, parent, false
                    )
                )
            }
            VIEW_ZAP_ALL_EMOJI_REACTION -> {
                return ZapAllEmojiReactionViewHolder(
                    DataBindingUtil.inflate(
                        inflater,
                        R.layout.zap_all_emoji_reaction_view, parent, false
                    )
                )
            }
            VIEW_EMOJI_REACTION_MORE -> {
                return EmojiReactionMoreViewHolder(
                    inflater.inflate(
                        R.layout.zap_more_emoji_reaction_view,
                        parent,
                        false
                    )
                )
            }
            VIEW_EMOJI_REACTION_MORE_DISABLED -> {
                return EmojiReactionMoreDisabledViewHolder(
                    inflater.inflate(
                        R.layout.zap_more_emoji_reaction_disabled_view,
                        parent,
                        false
                    )
                )
            }
            VIEW_ZAP_EMOJI_REACTION_COUNT -> {
                return ZapEmojiReactionCountViewHolder(
                    DataBindingUtil.inflate(
                        inflater,
                        R.layout.zap_emoji_reaction_count_view, parent, false
                    )
                )
            }
        }
        return ZapEmojiReactionViewHolder(
            DataBindingUtil.inflate(
                inflater,
                gg.turnip.chat.ui.R.layout.sb_view_emoji_reaction, parent, false
            )
        )
    }

    override fun onBindViewHolder(holder: BaseViewHolder<TopZapReactions?>, position: Int) {
        val type = getItemViewType(position)
        when (type) {
            VIEW_EMOJI_REACTION_MORE -> {
                holder.itemView.setOnClickListener { v: View? ->
                    val reactionPosition = holder.adapterPosition
                    if (reactionPosition != RecyclerView.NO_POSITION && moreReactionsButtonClickListener != null) {
                        moreReactionsButtonClickListener!!.onClick(v)
                    }
                }
            }
            VIEW_EMOJI_REACTION_MORE_DISABLED -> {
                holder.itemView.setOnClickListener { v: View? ->

                }
            }
            VIEW_ZAP_EMOJI_REACTION_COUNT -> {
                holder.itemView.setOnClickListener { v: View? ->
                    val reactionPosition = holder.adapterPosition
                    if (reactionPosition != RecyclerView.NO_POSITION && totalReactionsButtonClickListener != null) {
                        totalReactionsButtonClickListener!!.onClick(v)
                    }
                }
                (holder as ZapEmojiReactionCountViewHolder).bindCountData(totalReactionCount - MAX_REACTION_SHOWN_WITH_REACTION_COUNT)
            }
            else -> {
                val current = getItem(position)
//                if (type == VIEW_ZAP_ALL_EMOJI_REACTION) {
//                     allReactions?.firstOrNull { it.id == current?._id }?.let { item ->
//                         current?.reactionUrl = item.thumbnailUrl
//                     }
//                }
                if (clickable) {
                    holder.itemView.setOnClickListener { v: View? ->
                        val reactionPosition = holder.adapterPosition
                        if (reactionPosition != RecyclerView.NO_POSITION && emojiReactionClickListener != null) {
                            emojiReactionClickListener!!.onItemClick(
                                v,
                                reactionPosition,
                                getItem(reactionPosition)?._id
                            )
                        }
                    }
                } else {
                    holder.itemView.setOnClickListener(null)
                }
                if (longClickable) {
                    holder.itemView.setOnLongClickListener { v: View? ->
                        val reactionPosition = holder.adapterPosition
                        if (reactionPosition != RecyclerView.NO_POSITION && emojiReactionLongClickListener != null) {
                            emojiReactionLongClickListener!!.onItemLongClick(
                                v,
                                reactionPosition,
                                if (getItem(reactionPosition) != null) getItem(reactionPosition)?._id else ""
                            )
                            return@setOnLongClickListener true
                        }
                        false
                    }
                } else {
                    holder.itemView.setOnLongClickListener(null)
                }
                holder.bind(current)
            }
        }
    }

    override fun getItemCount(): Int {
        if (showTotalReactionCount) {
            //show max 3 emojis, plus count emoji, and use more emoji if applicable.
            if (totalReactionCount > MAX_REACTION_SHOWN_WITH_REACTION_COUNT) {
                return MAX_REACTION_SHOWN_WITH_REACTION_COUNT + (if (showTotalReactionCount) 1 else 0) + if (useMoreButton) 1 else 0
            }
        }
        return reactionList.size + if (useMoreButton) 1 else 0
    }

    override fun getItem(position: Int): TopZapReactions? {
        return if (useMoreButton && position <= 0 || showTotalReactionCount && position - 2 >= itemCount) {
            null
        } else reactionList[if (useMoreButton) position - 1 else position]
    }

    override fun getItems(): List<TopZapReactions> {
        return reactionList
    }

    override fun getItemViewType(position: Int): Int {
        if (useMoreButton && position == 0) {
            return if(isReactionsDisabled){
                VIEW_EMOJI_REACTION_MORE_DISABLED
            }else {
                VIEW_EMOJI_REACTION_MORE
            }
        }
        return if (showTotalReactionCount && position == MAX_REACTION_SHOWN_WITH_REACTION_COUNT + 1) {
            VIEW_ZAP_EMOJI_REACTION_COUNT
        } else reactionViewType
    }

    fun setReactionList(zapReactions: ZapReactions) {
        reactionList.clear()
        if (zapReactions.allReactions != null) {
            zapReactions.allReactions?.forEach {
                reactionList.add(TopZapReactions(it.reactionId,it.reactionIconResource))
            }
            totalReactionCount = reactionList.size
        } else {
            reactionList.addAll(zapReactions.topReactions?.toList() ?: emptyList())
            totalReactionCount = zapReactions.count
        }
        notifyDataSetChanged()
    }

    fun setEmojiReactionClickListener(emojiReactionClickListener: OnItemClickListener<String>?) {
        this.emojiReactionClickListener = emojiReactionClickListener
    }

    fun setEmojiReactionLongClickListener(emojiReactionLongClickListener: OnItemLongClickListener<String>?) {
        this.emojiReactionLongClickListener = emojiReactionLongClickListener
    }

    fun setMoreReactionsButtonClickListener(moreReactionsButtonClickListener: View.OnClickListener?) {
        this.moreReactionsButtonClickListener = moreReactionsButtonClickListener
    }

    fun setTotalReactionsButtonClickListener(totalReactionsButtonClickListener: View.OnClickListener?) {
        this.totalReactionsButtonClickListener = totalReactionsButtonClickListener
    }

    fun setZapEventTracker(zapEventTrackerHelper: ZapEventTrackerHelper?) {
        this.zapEventTrackerHelper = zapEventTrackerHelper
    }

    fun setUseMoreButton(useMoreButton: Boolean) {
        this.useMoreButton = useMoreButton
    }

    fun useMoreButton(): Boolean {
        return useMoreButton
    }

    fun setShowTotalReactionCount(showTotalReactionCount: Boolean) {
        this.showTotalReactionCount = showTotalReactionCount
    }

    fun showTotalReactionCount(): Boolean {
        return showTotalReactionCount
    }

    fun setClickable(clickable: Boolean) {
        this.clickable = clickable
    }

    fun setLongClickable(longClickable: Boolean) {
        this.longClickable = longClickable
    }

    fun setIsReactionsDisabled(isReactionsDisabled:Boolean){
        this.isReactionsDisabled = isReactionsDisabled
        notifyDataSetChanged()
    }
    companion object {
        const val VIEW_ZAP_EMOJI_REACTION = 1
        const val VIEW_ZAP_ALL_EMOJI_REACTION = 2
        const val VIEW_EMOJI_REACTION_MORE = 3
        const val VIEW_EMOJI_REACTION_MORE_DISABLED = 4
        const val VIEW_ZAP_EMOJI_REACTION_COUNT = 5
        const val MAX_REACTION_SHOWN_WITH_REACTION_COUNT = 3
    }
}