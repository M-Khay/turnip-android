package com.rooms.ui.zap.viewHolder

import android.view.View
import androidx.databinding.library.baseAdapters.BR
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.GrandParentListItemViewBinding
import com.rooms.database.zapReaction.ZapReactionItem
import com.rooms.network.data.zap.LinkStickerSprites
import com.rooms.network.data.zap.TaggingStickerSprites
import com.rooms.network.data.zap.ZapDetails
import com.rooms.network.data.zap.ZapFeedChainItem
import com.rooms.network.data.zap.ZapReactions
import com.rooms.ui.zap.adapter.OnZapCTAActionClickListener
import com.rooms.ui.zap.adapter.ZapViewClickableIdentifiers
import com.rooms.ui.zap.widgets.TurnipGrandParentZapView
import gg.turnip.chat.ui.interfaces.OnItemClickListener
import gg.turnip.chat.ui.interfaces.OnItemLongClickListener

class GrandParentZapViewHolder(
    val viewHolderBinding: GrandParentListItemViewBinding,
    reactionList: List<ZapReactionItem>,
    feedType: String
) :
    ZapBaseViewHolder(viewHolderBinding) {

    val rootView: TurnipGrandParentZapView = viewHolderBinding.turnipZapView

    init {
        clickableViewMap[ZapViewClickableIdentifiers.ViewZapBack.name] = rootView.findViewById(R.id.parentZapContainer)
        clickableViewMap[ZapViewClickableIdentifiers.ViewProfile.name] = listOf(rootView.findViewById<View>(R.id.userImage),rootView.findViewById(R.id.name))
    }


    override fun bind(data: ZapFeedChainItem, position: Int) {
        viewHolderBinding.setVariable(BR.feedItem, data)
    }

    override fun showAllReactionsList(
        zapReactionClickListener: OnItemClickListener<String>,
    ) {
       rootView.showAllReactions(zapReactionClickListener)
    }

    override fun playReactionAnimation(
        reactionId: String,
        view: View,
        reactionPosition: Int,
    ) {
        TODO("Not yet implemented")
    }

    override fun setEmojiReaction(
        isReactionsDisabled:Boolean,

        zapReactions: ZapReactions,
        zapReactionClickListener: OnItemClickListener<String>,
        zapReactionLongClickListener: OnItemLongClickListener<String>,
        zapReactionCountClickListener: View.OnClickListener,
        zapUserReactionClickListener: OnItemClickListener<String>

    ) {
    }

    override fun updateReactionList(zapDetails: List<ZapDetails>) {
        TODO("Not yet implemented")
    }

    override fun showUndoRemovingRecommendedZapView(zapDetails: ZapFeedChainItem) {
        TODO("Not yet implemented")
    }

    override fun closeAllOpenFloatingViews() {
        rootView.closeAllOpenFloatingViews()
    }

    override fun setOnTagClickListener(onTagClickListener: com.rooms.ui.zap.adapter.OnItemClickListener<TaggingStickerSprites>) {

    }

    override fun setOnLinkClickListener(onLinkClickListener: com.rooms.ui.zap.adapter.OnItemClickListener<LinkStickerSprites>) {

    }

    override fun setOnZapActionClickListener(listener: OnZapCTAActionClickListener) {

    }

    override fun getZapView(): View {
        return rootView
    }

    override fun pauseVideo() {
    }


}