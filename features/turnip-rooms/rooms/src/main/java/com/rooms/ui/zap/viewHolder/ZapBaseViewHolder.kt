package com.rooms.ui.zap.viewHolder

import android.view.View
import androidx.databinding.ViewDataBinding
import androidx.recyclerview.widget.RecyclerView
import com.rooms.network.data.zap2.ZapDetails
import com.rooms.network.data.zap2.ZapReactions
import com.rooms.ui.zap.adapter.OnZapReactionClickListener
import gg.turnip.chat.ui.data.Reactions
import gg.turnip.chat.ui.interfaces.OnItemClickListener
import gg.turnip.chat.ui.interfaces.OnItemLongClickListener
import java.util.concurrent.ConcurrentHashMap

abstract class ZapBaseViewHolder(viewDataBinding: ViewDataBinding) :
    RecyclerView.ViewHolder(viewDataBinding.root) {

    var clickableViewMap: MutableMap<String, View> = ConcurrentHashMap()
    abstract fun getZapView(): View
    abstract fun pauseVideo()
    abstract fun bind(data: ZapDetails)
    abstract fun showAllReactionsList(zapReactionClickListener: OnItemClickListener<String>)
    abstract fun playReactionAnimation(reactionId: String,view:View,reactionPosition:Int, reactionClickListener:OnItemClickListener<String>)
    abstract fun setEmojiReaction(
        reactionList: ZapReactions,
        zapReactionClickListener: OnItemClickListener<String>,
        zapReactionLongClickListener: OnItemLongClickListener<String>,
        zapReactionCountClickListener: View.OnClickListener,
        zapUserReactionClickListener: OnItemClickListener<String>


    )
}

