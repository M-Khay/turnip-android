package com.rooms.ui.zap.adapter

import android.view.View
import androidx.databinding.ViewDataBinding
import androidx.databinding.library.baseAdapters.BR
import com.google.android.exoplayer2.SimpleExoPlayer
import com.google.android.exoplayer2.ui.PlayerView
import com.rooms.network.data.zap2.ZapDetails
import gg.turnip.chat.ui.data.Reactions
import gg.turnip.chat.ui.interfaces.OnItemClickListener
import gg.turnip.chat.ui.interfaces.OnItemLongClickListener

class ZapHeaderViewHolder (viewDataBinding: ViewDataBinding) :
    ZapBaseViewHolder(viewDataBinding) {

    val binding: ViewDataBinding = viewDataBinding

    override fun bind(data: ZapDetails) {
        binding.setVariable(BR.zapDetails, data)
    }

    override fun showAllReactionsList() {
        TODO("Not yet implemented")
    }

    override fun setEmojiReaction(
        reactionList: List<Reactions>,
        emojiReactionClickListener: OnItemClickListener<String>,
        emojiReactionLongClickListener: OnItemLongClickListener<String>
    ) {
        TODO("Not yet implemented")
    }

    override fun getZapView(): View {
        return binding.root
    }



    override fun pauseVideo() {
    }



}