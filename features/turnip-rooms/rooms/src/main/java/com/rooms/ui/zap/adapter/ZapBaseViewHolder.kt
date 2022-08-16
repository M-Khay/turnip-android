package com.rooms.ui.zap.adapter

import android.view.View
import androidx.databinding.ViewDataBinding
import androidx.recyclerview.widget.RecyclerView
import com.google.android.exoplayer2.SimpleExoPlayer
import com.google.android.exoplayer2.ui.PlayerView
import com.rooms.network.data.zap2.ZapDetails
import java.util.concurrent.ConcurrentHashMap

abstract class ZapBaseViewHolder(viewDataBinding: ViewDataBinding) :
    RecyclerView.ViewHolder(viewDataBinding.root) {

    var clickableViewMap: MutableMap<String, View> = ConcurrentHashMap()

    abstract fun bind(data: ZapDetails)
    abstract fun getZapView(): View
    abstract fun playVideo(data: ZapDetails)
    abstract fun pauseVideo()
    abstract fun removeOriginalVideoView(playerView: PlayerView)
    abstract fun addOriginalVideoView(playerView: PlayerView, videoPlayer: SimpleExoPlayer)
    abstract fun removeZapBackVideoView(originalPlayerView: PlayerView,zapBackPlayerView: PlayerView)
    abstract fun addZapBackVideoView(originalPlayerView: PlayerView,zapBackPlayerView: PlayerView, originalVideoPlayer: SimpleExoPlayer,zapBackVideoPlayer: SimpleExoPlayer)
}

