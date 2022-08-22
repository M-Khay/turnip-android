package com.rooms.ui.zap.adapter

import android.view.View
import androidx.databinding.ViewDataBinding
import androidx.databinding.library.baseAdapters.BR
import com.google.android.exoplayer2.SimpleExoPlayer
import com.google.android.exoplayer2.ui.PlayerView
import com.rooms.network.data.zap2.ZapDetails
import com.rooms.ui.widget.zapView.TurnipParentZapView
import kotlinx.android.synthetic.main.tp_parent_zap_view.view.*

class ParentZapViewHolder(viewDataBinding: ViewDataBinding) :
    ZapBaseViewHolder(viewDataBinding) {

    val binding: ViewDataBinding = viewDataBinding
    val rootView: TurnipParentZapView = binding.root as TurnipParentZapView

    init {
//        clickableViewMap.
        clickableViewMap[ZapViewClickableIdentifiers.PostZapBack.name] = rootView.zap_back
        clickableViewMap[ZapViewClickableIdentifiers.ViewZapBack.name] = rootView.zapContainer
        clickableViewMap[ZapViewClickableIdentifiers.ViewZapOptions.name] =
            rootView.deleteZapContainer
//        clickableViewMap[ZapViewClickableIdentifiers.ViewZapDepth.name] = rootView.zapDepth
    }


    override fun bind(data: ZapDetails) {
        binding.setVariable(BR.zapDetails, data)
    }


    override fun getZapView(): View {
        return rootView
    }

    override fun playVideo(data: ZapDetails) {
        rootView.playVideo()
    }

    override fun pauseVideo() {
        rootView.pauseVideo()
    }

    override fun removeOriginalVideoView(playerView: PlayerView) {
        rootView.removeVideoView(playerView)
    }

    override fun addOriginalVideoView(playerView: PlayerView, videoPlayer:SimpleExoPlayer) {
        rootView.addVideoView(playerView,videoPlayer)
    }

    override fun removeZapBackVideoView(
        originalPlayerView: PlayerView,
        zapBackPlayerView: PlayerView
    ) {
    }

    override fun addZapBackVideoView(
        originalPlayerView: PlayerView,
        zapBackPlayerView: PlayerView,
        originalVideoPlayer: SimpleExoPlayer,
        zapBackVideoPlayer: SimpleExoPlayer
    ) {
    }
}