package gg.turnip.streamer.ui.overlay.expanded.bitrateSlider

import android.util.Log
import android.view.View
import android.widget.SeekBar
import androidx.lifecycle.LifecycleOwner
import gg.turnip.streamer.encoder.video.Resolution
import gg.turnip.streamer.service.DEFAULT_INTERNAL_AUDIO_PERCENTAGE
import gg.turnip.streamer.ui.overlay.expanded.footer.OverlayFooterPanelViewModel
import kotlinx.android.synthetic.main.bitrate_slider_view.view.*
import kotlinx.android.synthetic.main.streamer_overlay_expanded_footer_ui.view.*
import kotlinx.android.synthetic.main.streamer_overlay_expanded_slider.view.*
import kotlin.math.pow

const val DEFAULT_SELECTED_BITRATE = 5

// 1024 * 1024 = 10,48,576
const val BITRATE_MB_TO_BITS_CONVERTOR = 1048576

class BitrateSliderView(
    val view: View,
    val viewModel: OverlayFooterPanelViewModel,
    val selectedResolution: Resolution.ResolutionValue?
) {
    init {
        setupView()
        wireListener()
    }


    private fun wireListener() {
        view.bitrate_slider.bitrateSeekbar.setOnSeekBarChangeListener(object :
            SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                selectedResolution?.let {
                    val multiplyFactor = (it.maxBitRate - it.minBitRate) / 4
                    val newBitrate =
                        (it.minBitRate + (multiplyFactor * progress)) * BITRATE_MB_TO_BITS_CONVERTOR
                    viewModel.setNewSelectedBitRate(newBitrate.toInt())
                    val selectedBitrateInMbps = (newBitrate/ BITRATE_MB_TO_BITS_CONVERTOR)
                    view.selectedBitrate.text =
                        "${String.format("%.2f", selectedBitrateInMbps)} Mbps"

                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {
                // do nothing
            }

            override fun onStopTrackingTouch(seekBar: SeekBar?) {
                // do nothing
            }
        })
    }

    private fun setupView() {
        view.minBitrate.text = "${selectedResolution?.minBitRate.toString()} Mbps"
        view.maxBitrate.text = "${selectedResolution?.maxBitRate.toString()} Mbps"

        view.bitrateSeekbar.progress =
            if (viewModel.getSelectedBitrate().value == DEFAULT_SELECTED_BITRATE) {
                view.selectedBitrate.text =   "${String.format("%.2f",  selectedResolution?.maxBitRate)} Mbps"
                DEFAULT_SELECTED_BITRATE
            } else {
                view.selectedBitrate.text =
                    viewModel.getSelectedBitrate().value?.run {
                        "${String.format("%.2f",   (this/ BITRATE_MB_TO_BITS_CONVERTOR).toFloat())} Mbps"
                    }
                val multiplyFactor =
                    (selectedResolution!!.maxBitRate - selectedResolution.minBitRate) / 4
                val selectedFactor =
                    viewModel.getSelectedBitrate().value?.run {
                        (((this / BITRATE_MB_TO_BITS_CONVERTOR) - selectedResolution.minBitRate) / multiplyFactor) + 1
                    }?.run {
                        toInt()
                    }

                selectedFactor ?: DEFAULT_SELECTED_BITRATE
            }
    }

}