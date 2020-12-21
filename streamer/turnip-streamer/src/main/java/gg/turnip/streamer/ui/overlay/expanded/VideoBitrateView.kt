package gg.turnip.streamer.ui.overlay.expanded

import android.view.View
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LiveData
import androidx.lifecycle.Observer
import kotlinx.android.synthetic.main.current_bitrate_indicator.view.*

class VideoBitrateView(
    val view: View,
    private val currentVideoBitrate: LiveData<Long?>?,
    private val lifecycleOwner: LifecycleOwner
) {

    init{
        initializeView()
    }

    private fun initializeView() {
        currentVideoBitrate?.let { liveData ->
            liveData.observe(lifecycleOwner, Observer {
                val bitrateInMbps = (it ?: 0).toFloat()/(1024 *1024)
                view.tvBitrate.text = "${String.format("%.2f", bitrateInMbps)} Mbps"
            })
        }

    }
}