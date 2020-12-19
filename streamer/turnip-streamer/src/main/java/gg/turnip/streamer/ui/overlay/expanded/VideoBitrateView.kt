package gg.turnip.streamer.ui.overlay.expanded

import android.view.View
import kotlinx.android.synthetic.main.current_bitrate_indicator.view.*

class VideoBitrateView(
    val view: View,
    val currentVideoBitrate: Long?) {

    init{
        initializeView(currentVideoBitrate)
    }

    private fun initializeView(currentVideoBitrate: Long?) {
        val bitrateInMbps =( currentVideoBitrate!!.toFloat() / (1024 *1024) )

        view.tvBitrate.text = "${String.format("%.2f", bitrateInMbps)} Mbps"
    }
}