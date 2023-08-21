package com.rooms.ui.zap.viewHolder

import android.view.View
import androidx.databinding.ViewDataBinding
import androidx.recyclerview.widget.RecyclerView
import com.rooms.network.data.zap.LinkStickerSprites
import com.rooms.network.data.zap.TaggingStickerSprites
import com.rooms.network.data.zap.ZapDetails
import com.rooms.network.data.zap.ZapReactions
import com.rooms.ui.zap.adapter.OnZapCTAActionClickListener
import gg.turnip.chat.ui.interfaces.OnItemClickListener
import gg.turnip.chat.ui.interfaces.OnItemLongClickListener
import java.util.concurrent.ConcurrentHashMap

abstract class ZapBaseViewHolder(viewDataBinding: ViewDataBinding) :
    RecyclerView.ViewHolder(viewDataBinding.root) {

    //list for multiple views to have same listener/action
    var clickableViewMap: MutableMap<String, Any> = ConcurrentHashMap()

    abstract fun getZapView(): View
    abstract fun pauseVideo()
    abstract fun bind(data: List<ZapDetails>, position : Int)
    abstract fun showAllReactionsList(zapReactionClickListener: OnItemClickListener<String>)
    abstract fun playReactionAnimation(reactionId: String,view:View,reactionPosition:Int)
    abstract fun setEmojiReaction(
        isReactionsDisabled:Boolean,
        reactionList: ZapReactions,
        zapReactionClickListener: OnItemClickListener<String>,
        zapReactionLongClickListener: OnItemLongClickListener<String>,
        zapReactionCountClickListener: View.OnClickListener,
        zapUserReactionClickListener: OnItemClickListener<String>
    )
    abstract fun updateReactionList(zapDetails: List<ZapDetails>)
    abstract fun showUndoRemovingRecommendedZapView(zapDetails: List<ZapDetails>)
    abstract fun closeAllOpenFloatingViews()

    abstract fun setOnTagClickListener( onTagClickListener: com.rooms.ui.zap.adapter.OnItemClickListener<TaggingStickerSprites>)
    abstract fun setOnLinkClickListener(onLinkClickListener: com.rooms.ui.zap.adapter.OnItemClickListener<LinkStickerSprites>)

    abstract fun setOnZapActionClickListener(listener: OnZapCTAActionClickListener)
}

