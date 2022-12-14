package com.rooms.ui.zap.viewHolder

import android.view.View
import androidx.databinding.ViewDataBinding
import androidx.databinding.library.baseAdapters.BR
import com.rooms.network.data.zap.ZapDetails
import com.rooms.network.data.zap.ZapReactions
import gg.turnip.chat.ui.interfaces.OnItemClickListener
import gg.turnip.chat.ui.interfaces.OnItemLongClickListener

class ZapHeaderViewHolder (viewDataBinding: ViewDataBinding) :
    ZapBaseViewHolder(viewDataBinding) {

    val binding: ViewDataBinding = viewDataBinding

    override fun bind(data: ZapDetails) {
        binding.setVariable(BR.zapDetails, data)
    }

    override fun showAllReactionsList(zapReactionClickListener: OnItemClickListener<String>,
    ) {
       // NA
    }

    override fun playReactionAnimation(
        reactionId: String,
        view: View,
        reactionPosition: Int,
        reactionClickListener: OnItemClickListener<String>
    ) {
        // NA
    }

    override fun setEmojiReaction(
        zapReactions: ZapReactions,
        zapReactionClickListener: OnItemClickListener<String>,
        zapReactionLongClickListener: OnItemLongClickListener<String>,
        zapReactionCountClickListener: View.OnClickListener,
        zapUserReactionCountClickListener: OnItemClickListener<String>


    ) {
    }

    override fun updateReactionList(zapDetails: ZapDetails) {

    }

    override fun closeAllOpenFloatingViews() {
        // NA
    }

    override fun getZapView(): View {
        return binding.root
    }



    override fun pauseVideo() {
    }



}