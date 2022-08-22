package com.rooms.ui.zap.adapter

import android.view.View
import androidx.databinding.ViewDataBinding
import androidx.databinding.library.baseAdapters.BR
import com.google.android.exoplayer2.SimpleExoPlayer
import com.google.android.exoplayer2.ui.PlayerView
import com.rooms.network.data.zap2.ZapDetails
import com.rooms.ui.widget.zapView.TurnipZapbackView
import kotlinx.android.synthetic.main.turnip_zap_back_view.view.*


class ZapBackViewHolder(viewDataBinding: ViewDataBinding) :
    ZapBaseViewHolder(viewDataBinding) {

    val binding: ViewDataBinding = viewDataBinding
    val rootView: TurnipZapbackView = binding.root as TurnipZapbackView

    init {
        clickableViewMap[ZapViewClickableIdentifiers.PostZapBack.name] = rootView.postZapBack
        clickableViewMap[ZapViewClickableIdentifiers.ViewZapBack.name] = rootView.zapBackContainer
        clickableViewMap[ZapViewClickableIdentifiers.ViewOriginal.name] =
            rootView.originZapContainer
        clickableViewMap[ZapViewClickableIdentifiers.ViewZapOptions.name] =
            rootView.deleteZapContainer
//        clickableViewMap[ZapViewClickableIdentifiers.ViewZapDepth.name] = rootView.zapDepth
    }


    override fun bind(data: ZapDetails) {
        binding.setVariable(BR.zapDetails, data)
    }

    override fun getZapView(): View {
        return rootView.zapBackContainer
    }

    override fun playVideo(data: ZapDetails) {
//        rootView.playVideo()
    }

    override fun pauseVideo() {
//        rootView.pauseVideo()
    }

    override fun removeOriginalVideoView(playerView: PlayerView) {
    }

    override fun addOriginalVideoView(playerView: PlayerView, videoPlayer: SimpleExoPlayer) {
    }

    override fun removeZapBackVideoView(
        originalPlayerView: PlayerView,
        zapBackPlayerView: PlayerView
    ) {
        rootView.removeVideoView(originalPlayerView, zapBackPlayerView)
    }

    override fun addZapBackVideoView(
        originalPlayerView: PlayerView,
        zapBackPlayerView: PlayerView,
        originalVideoPlayer: SimpleExoPlayer,
        zapBackVideoPlayer: SimpleExoPlayer
    ) {
        rootView.addZapBackVideoView(
            originalPlayerView,
            zapBackPlayerView,
            originalVideoPlayer,
            zapBackVideoPlayer
        )

    }

    fun swipeRight() {
        rootView.onSwipeRight()
    }

    fun swipeLeft() {
        rootView.onSwipeLeft()
    }

}