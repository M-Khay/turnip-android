package gg.turnip.streamer.ui.overlay.expanded.bitrateSlider

import android.view.View
import android.widget.SeekBar
import android.widget.TextView
import gg.turnip.streamer.R
import gg.turnip.streamer.encoder.video.Resolution
import gg.turnip.streamer.ui.overlay.expanded.footer.OverlayFooterPanelViewModel
import kotlin.math.ceil

const val DEFAULT_SELECTED_BITRATE_FACTOR = 5

// 1024 * 1024 = 10,48,576
const val BITRATE_MB_TO_BITS_CONVERTOR = 1048576

class BitrateSliderView(
    val view: View,
    val viewModel: OverlayFooterPanelViewModel,
    val selectedResolution: Resolution.ResolutionValue?
) {

    var selectedBitrate : TextView
    init {
        selectedBitrate = view.findViewById(R.id.selectedBitrate)
        setupView()
        wireListener()
    }

    companion object {
        var selectedProgress = DEFAULT_SELECTED_BITRATE_FACTOR
    }


    private fun wireListener() {
        view.findViewById<SeekBar>(R.id.bitrateSeekbar).setOnSeekBarChangeListener(object :
            SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                selectedResolution?.let {
                    selectedProgress = progress
                    val multiplyFactor = (it.maxBitRate - it.minBitRate) / 4
                    val newBitrate =
                        (it.minBitRate + (multiplyFactor * progress)) * BITRATE_MB_TO_BITS_CONVERTOR
                    viewModel.setNewSelectedBitRate(newBitrate.toInt())
                    val selectedBitrateInMbps = (newBitrate / BITRATE_MB_TO_BITS_CONVERTOR)
                    selectedBitrate.text =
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
        view.findViewById<TextView>(R.id.minBitrate).text = "${selectedResolution?.minBitRate.toString()} Mbps"
        view.findViewById<TextView>(R.id.maxBitrate).text = "${selectedResolution?.maxBitRate.toString()} Mbps"

        val multiplyFactor =
            (selectedResolution!!.maxBitRate - selectedResolution.minBitRate) / 4
        view.findViewById<SeekBar>(R.id.bitrateSeekbar).progress =
            if (viewModel.getSelectedBitrateFactor() == DEFAULT_SELECTED_BITRATE_FACTOR && selectedProgress == DEFAULT_SELECTED_BITRATE_FACTOR && viewModel.getSelectedBitrate().value == null) {
                selectedBitrate.text =
                    "${String.format("%.2f", selectedResolution?.maxBitRate)} Mbps"
                DEFAULT_SELECTED_BITRATE_FACTOR
            } else if (selectedProgress != DEFAULT_SELECTED_BITRATE_FACTOR) {
                val newBitrate =
                    (selectedResolution.minBitRate + (multiplyFactor * selectedProgress)) * BITRATE_MB_TO_BITS_CONVERTOR
                val selectedBitrateInMbps = (newBitrate / BITRATE_MB_TO_BITS_CONVERTOR)
                selectedBitrate.text =
                    "${String.format("%.2f", selectedBitrateInMbps)} Mbps"
                selectedProgress
            } else {
                viewModel.getSelectedBitrate().value?.let {
                    selectedProgress =
                        ceil(((it.toFloat() / BITRATE_MB_TO_BITS_CONVERTOR) - selectedResolution.minBitRate) / multiplyFactor).toInt()
                    val selectedBitrateInMbps = (it.toFloat() / BITRATE_MB_TO_BITS_CONVERTOR)
                    selectedBitrate.text =
                        "${String.format("%.2f", selectedBitrateInMbps)} Mbps"
                }
                selectedProgress

            }
    }

    fun resetView() {
        selectedProgress = DEFAULT_SELECTED_BITRATE_FACTOR
    }

}