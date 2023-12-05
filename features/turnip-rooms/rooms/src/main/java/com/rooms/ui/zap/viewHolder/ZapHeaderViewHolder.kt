package com.rooms.ui.zap.viewHolder

import android.view.View
import androidx.databinding.ViewDataBinding
import androidx.databinding.library.baseAdapters.BR
import com.rooms.network.data.zap.*
import com.rooms.ui.zap.adapter.OnZapCTAActionClickListener
import gg.turnip.chat.ui.interfaces.OnItemClickListener
import gg.turnip.chat.ui.interfaces.OnItemLongClickListener

class ZapHeaderViewHolder (viewDataBinding: ViewDataBinding) :
    ZapBaseViewHolder(viewDataBinding) {

    val binding: ViewDataBinding = viewDataBinding

    override fun bind(data: BaseFeedObject, position: Int) {
            binding.setVariable(BR.feedItem, ZapFeedChainItem(listOf(ZapDetails().also { it.subText = (data as ZapHeaderDetails).headerTitle }),0,"",null,false, name = null, widgetType = "header"))
    }

    override fun showAllReactionsList(zapReactionClickListener: OnItemClickListener<String>,
    ) {
       // NA
    }

    override fun playReactionAnimation(
        reactionId: String,
        view: View,
        reactionPosition: Int,
    ) {
        // NA
    }

    override fun setEmojiReaction(
        isReactionsDisabled:Boolean,
        zapReactions: ZapReactions,
        zapReactionClickListener: OnItemClickListener<String>,
        zapReactionLongClickListener: OnItemLongClickListener<String>,
        zapReactionCountClickListener: View.OnClickListener,
        zapUserReactionCountClickListener: OnItemClickListener<String>


    ) {
    }

    override fun updateReactionList(zapDetails: List<ZapDetails>) {
        TODO("Not yet implemented")
    }

    override fun showUndoRemovingRecommendedZapView(zapDetails: ZapFeedChainItem) {
        TODO("Not yet implemented")
    }


    override fun closeAllOpenFloatingViews() {
        // NA
    }

    override fun setOnTagClickListener(onTagClickListener: com.rooms.ui.zap.adapter.OnItemClickListener<TaggingStickerSprites>) {

    }

    override fun setOnLinkClickListener(onLinkClickListener: com.rooms.ui.zap.adapter.OnItemClickListener<LinkStickerSprites>) {
    }

    override fun setOnZapActionClickListener(listener: OnZapCTAActionClickListener) {
    }

    override fun getZapView(): View {
        return binding.root
    }



    override fun pauseVideo() {
    }



}