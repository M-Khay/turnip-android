package com.rooms.ui.zap.widgets

import android.content.Context
import android.net.Uri
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.core.net.toUri
import androidx.databinding.BindingAdapter
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.ExploreWidgetViewBinding
import com.google.android.exoplayer2.Player
import com.google.android.exoplayer2.SimpleExoPlayer
import com.google.android.exoplayer2.source.MediaSource
import com.google.android.exoplayer2.source.ProgressiveMediaSource
import com.google.android.exoplayer2.upstream.DefaultDataSourceFactory
import com.google.android.exoplayer2.upstream.RawResourceDataSource
import com.rooms.network.data.zap.BaseFeedObject
import kotlinx.android.synthetic.main.explore_widget_view.view.*

class ExploreWidgetInFeedView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = gg.turnip.chat.ui.R.attr.sb_message_user_style
) : TurnipBaseFeedView(context, attrs, defStyle) {

    private val binding: ExploreWidgetViewBinding

    init {
        binding = DataBindingUtil.inflate(
            LayoutInflater.from(getContext()),
            R.layout.explore_widget_view, this, true
        )
    }

    override fun getLayout(): View? {
        return binding.root

    }

    override fun getBinding(): ViewDataBinding? {
        return binding

    }

    private fun drawView(baseFeedObject: BaseFeedObject) {

    }


    companion object {
        @JvmStatic
        @BindingAdapter("exploreWidgetDetails")
        fun draw(exploreWidgetInFeedView: ExploreWidgetInFeedView, baseFeedObject: BaseFeedObject) {
            exploreWidgetInFeedView.drawView(baseFeedObject)
        }

    }


}