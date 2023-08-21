package com.rooms.ui.zap.viewHolder

import android.view.View
import androidx.databinding.ViewDataBinding
import androidx.databinding.library.baseAdapters.BR
import com.rooms.database.zapReaction.ZapReactionItem
import com.rooms.network.data.zap.LinkStickerSprites
import com.rooms.network.data.zap.TaggingStickerSprites
import com.rooms.network.data.zap.ZapDetails
import com.rooms.network.data.zap.ZapReactions
import com.rooms.ui.zap.adapter.OnZapCTAActionClickListener
import com.rooms.ui.zap.widgets.TurnipGrandParentZapView
import com.rooms.ui.zap.adapter.ZapViewClickableIdentifiers
import gg.turnip.chat.ui.interfaces.OnItemClickListener
import gg.turnip.chat.ui.interfaces.OnItemLongClickListener
import kotlinx.android.synthetic.main.turnip_grand_parent_zap_view.view.*
import kotlinx.android.synthetic.main.turnip_grand_parent_zap_view.view.userImage

class GrandParentZapViewHolder(
    viewDataBinding: ViewDataBinding,
    reactionList: List<ZapReactionItem>,
    feedType: String
) :
    ZapBaseViewHolder(viewDataBinding) {

    val binding: ViewDataBinding = viewDataBinding
    val rootView: TurnipGrandParentZapView = binding.root as TurnipGrandParentZapView

    init {
        clickableViewMap[ZapViewClickableIdentifiers.ViewZapBack.name] = rootView.parentZapContainer
        clickableViewMap[ZapViewClickableIdentifiers.ViewProfile.name] = listOf(rootView.userImage,rootView.name)
    }


    override fun bind(data: List<ZapDetails>, position: Int) {
        binding.setVariable(BR.zapDetails, data)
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

    override fun showUndoRemovingRecommendedZapView(zapDetails: List<ZapDetails>) {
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