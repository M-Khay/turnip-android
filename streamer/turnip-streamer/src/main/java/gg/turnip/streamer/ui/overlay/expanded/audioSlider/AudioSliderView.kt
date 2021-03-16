package gg.turnip.streamer.ui.overlay.expanded.audioSlider

import android.view.MotionEvent
import android.view.View
import android.widget.SeekBar
import androidx.lifecycle.LifecycleOwner
import gg.turnip.streamer.service.DEFAULT_INTERNAL_AUDIO_PERCENTAGE
import gg.turnip.streamer.ui.overlay.expanded.footer.OverlayFooterPanelViewModel
import kotlinx.android.synthetic.main.streamer_overlay_expanded_footer_ui.view.*
import kotlinx.android.synthetic.main.streamer_overlay_expanded_slider.view.*

class AudioSliderView(val view : View,
                      val viewModel : OverlayFooterPanelViewModel) {

    init {
        setupView()
        wireListener()
    }

    private fun wireListener() {
        view.audio_slider.seekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                viewModel.setInternalSoundFactor(progress)
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {
                // do nothing
            }

            override fun onStopTrackingTouch(seekBar: SeekBar?) {
                // do nothing
            }
        })

        view.audio_slider.audioSwitch.setOnCheckedChangeListener { _, _ -> viewModel.toggleMic() }
        view.audio_slider.setOnClickListener(View.OnClickListener { return@OnClickListener; })
    }

    private fun setupView() {
        view.audioSwitch.isChecked = viewModel.micOn
        view.seekBar.progress = viewModel.getInternalAudioPercentage().value?.content ?: DEFAULT_INTERNAL_AUDIO_PERCENTAGE
    }
    fun updateAudioPercentage() {
        view.seekBar.progress = viewModel.getInternalAudioPercentage().value?.content ?: DEFAULT_INTERNAL_AUDIO_PERCENTAGE
    }
}