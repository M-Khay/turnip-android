package gg.turnip.streamer.ui.overlay.expanded.audioSlider

import android.util.Log
import android.view.View
import android.widget.CompoundButton
import android.widget.SeekBar
import gg.turnip.streamer.service.DEFAULT_INTERNAL_AUDIO_PERCENTAGE
import gg.turnip.streamer.ui.overlay.OverlaySharedViewModel
import gg.turnip.streamer.ui.overlay.expanded.footer.OverlayFooterPanelViewModel
import kotlinx.android.synthetic.main.streamer_overlay_expanded_footer_ui.view.*
import kotlinx.android.synthetic.main.streamer_overlay_expanded_slider.view.*

class AudioSliderView(
    val view: View,
    val viewModel: OverlayFooterPanelViewModel,
    val sharedViewModel: OverlaySharedViewModel
) {

    val checkChangedListener = CompoundButton.OnCheckedChangeListener { _, _ -> viewModel.toggleMic() }
    val seekBarChangeListener = object : SeekBar.OnSeekBarChangeListener {
        override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
            viewModel.setInternalSoundFactor(progress)
        }

        override fun onStartTrackingTouch(seekBar: SeekBar?) {
            // do nothing
        }

        override fun onStopTrackingTouch(seekBar: SeekBar?) {
            // do nothing
        }
    }

    init {
        Log.d(TAG, "AudioSliderView: created")
        setupView()
        wireListener()
    }

    private fun wireListener() {
        view.audio_slider.seekBar.setOnSeekBarChangeListener(seekBarChangeListener)
        val audioSwitchView = view.audio_slider.audioSwitch

        audioSwitchView.setOnCheckedChangeListener(checkChangedListener)
        view.audio_slider.setOnClickListener(View.OnClickListener { return@OnClickListener; })

        view.addOnLayoutChangeListener { v, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom ->
            if (viewModel.micOn != audioSwitchView.isChecked) {
                audioSwitchView.setOnCheckedChangeListener(null)
                audioSwitchView.isChecked = viewModel.micOn
                audioSwitchView.setOnCheckedChangeListener(checkChangedListener)
            }


            val sliderValue = sharedViewModel.getInternalAudioObservable().value
            val seekbarView = view.seekBar
            if (sliderValue != seekbarView.progress) {
                sliderValue?.let {
                    seekbarView.setOnSeekBarChangeListener(null)
                    seekbarView.progress = it
                    seekbarView.setOnSeekBarChangeListener(seekBarChangeListener)
                }
            }
        }


    }

    private fun setupView() {
        view.audioSwitch.isChecked = viewModel.micOn
        view.seekBar.progress = viewModel.getInternalAudioPercentage().value?.content ?: DEFAULT_INTERNAL_AUDIO_PERCENTAGE
    }
    fun updateAudioPercentage() {
        view.seekBar.progress = viewModel.getInternalAudioPercentage().value?.content ?: DEFAULT_INTERNAL_AUDIO_PERCENTAGE
    }

    companion object {
        const val TAG = "AudioSliderView"
    }
}