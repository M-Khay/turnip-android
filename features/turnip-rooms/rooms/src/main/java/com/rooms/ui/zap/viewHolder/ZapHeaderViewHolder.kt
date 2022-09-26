package com.rooms.ui.zap.viewHolder

import android.view.View
import androidx.databinding.ViewDataBinding
import androidx.databinding.library.baseAdapters.BR
import com.rooms.network.data.zap2.ZapDetails
import com.rooms.network.data.zap2.ZapReactions
import com.rooms.ui.zap.adapter.OnZapReactionClickListener
import gg.turnip.chat.ui.data.Reactions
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
        TODO("Not yet implemented")
    }

    override fun playReactionAnimation(
        reactionId: String,
        view: View,
        reactionPosition: Int,
        reactionClickListener: OnItemClickListener<String>
    ) {
        TODO("Not yet implemented")
    }

    override fun setEmojiReaction(
        zapReactions: ZapReactions,
        zapReactionClickListener: OnItemClickListener<String>,
        zapReactionLongClickListener: OnItemLongClickListener<String>,
        zapReactionCountClickListener: View.OnClickListener,
        zapUserReactionCountClickListener: OnItemClickListener<String>


    ) {
    }

    override fun getZapView(): View {
        return binding.root
    }



    override fun pauseVideo() {
    }



}