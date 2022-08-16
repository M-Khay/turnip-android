package com.rooms.ui.widget.zapView

import android.content.Context
import android.util.AttributeSet
import android.view.View
import android.widget.FrameLayout
import androidx.databinding.BindingAdapter
import androidx.databinding.ViewDataBinding
import com.google.android.exoplayer2.SimpleExoPlayer
import com.rooms.network.data.zap2.ZapDetails

abstract class TurnipZapBaseView(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int
) : FrameLayout(context, attrs, defStyle) {

    abstract fun getLayout(): View?

    abstract fun getBinding(): ViewDataBinding?

    abstract fun drawZap(zapDetails: ZapDetails)


//    fun getOriginalZapVideoPlayer(): SimpleExoPlayer {
//        if (originalZapVideoPlayer == null) {
//            originalZapVideoPlayer = SimpleExoPlayer.Builder(this.context).build()
//            return originalZapVideoPlayer as SimpleExoPlayer
//        }
//        return originalZapVideoPlayer as SimpleExoPlayer
//    }
//
//    fun getZapBackZapVideoPlayer(): SimpleExoPlayer {
//        if (zapBackZapVideoPlayer == null) {
//            zapBackZapVideoPlayer = SimpleExoPlayer.Builder(this.context).build()
//            return zapBackZapVideoPlayer as SimpleExoPlayer
//        }
//        return zapBackZapVideoPlayer as SimpleExoPlayer
//    }
//
//    fun getZapBackOriginalZapVideoPlayer(): SimpleExoPlayer {
//        if (zapBackOriginalZapVideoPlayer == null) {
//            zapBackOriginalZapVideoPlayer = SimpleExoPlayer.Builder(this.context).build()
//            return zapBackOriginalZapVideoPlayer as SimpleExoPlayer
//        }
//        return zapBackOriginalZapVideoPlayer as SimpleExoPlayer
//    }

    companion object {
//
//       private var originalZapVideoPlayer: SimpleExoPlayer? = null
//        private var zapBackZapVideoPlayer: SimpleExoPlayer? = null
//        private var zapBackOriginalZapVideoPlayer: SimpleExoPlayer? = null

        @JvmStatic
        @BindingAdapter("zapDetails")
        fun draw(turnipZapBaseView: TurnipZapBaseView, zapDetails: ZapDetails) {
            turnipZapBaseView.drawZap(zapDetails)
        }

    }


}