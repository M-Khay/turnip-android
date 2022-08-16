package com.rooms.ui.zap.adapter

import android.view.View
import androidx.databinding.ViewDataBinding
import androidx.databinding.library.baseAdapters.BR
import com.google.android.exoplayer2.SimpleExoPlayer
import com.google.android.exoplayer2.ui.PlayerView
import com.rooms.network.data.zap2.ZapDetails

class ZapHeaderViewHolder (viewDataBinding: ViewDataBinding) :
    ZapBaseViewHolder(viewDataBinding) {

    val binding: ViewDataBinding = viewDataBinding

    override fun bind(data: ZapDetails) {
        binding.setVariable(BR.zapDetails, data)
    }

    override fun getZapView(): View {
        return binding.root
    }

    override fun playVideo(data: ZapDetails) {
    }

    override fun pauseVideo() {
    }

    override fun removeOriginalVideoView(playerView: PlayerView) {
        TODO("Not yet implemented")
    }

    override fun addOriginalVideoView(playerView: PlayerView, videoPlayer: SimpleExoPlayer) {
        TODO("Not yet implemented")
    }

    override fun removeZapBackVideoView(
        originalPlayerView: PlayerView,
        zapBackPlayerView: PlayerView
    ) {
        TODO("Not yet implemented")
    }

    override fun addZapBackVideoView(
        originalPlayerView: PlayerView,
        zapBackPlayerView: PlayerView,
        originalVideoPlayer: SimpleExoPlayer,
        zapBackVideoPlayer: SimpleExoPlayer
    ) {
        TODO("Not yet implemented")
    }
}