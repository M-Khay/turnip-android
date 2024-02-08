package gg.turnip.streamer.ui.overlay.expanded.audioSlider

import android.util.Log
import android.view.View
import android.widget.CompoundButton
import android.widget.SeekBar
import androidx.appcompat.widget.SwitchCompat
import gg.turnip.streamer.R
import gg.turnip.streamer.service.DEFAULT_INTERNAL_AUDIO_PERCENTAGE
import gg.turnip.streamer.ui.overlay.OverlaySharedViewModel
import gg.turnip.streamer.ui.overlay.expanded.footer.OverlayFooterPanelViewModel

class AudioSliderView(
    val view: View,
    val viewModel: OverlayFooterPanelViewModel,
    val sharedViewModel: OverlaySharedViewModel
) {

    val checkChangedListener = CompoundButton.OnCheckedChangeListener { _, _ -> viewModel.toggleMic() }
    val seekBarChangeListener = object : SeekBar.OnSeekBarChangeListener {
        override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
            sharedViewModel.getInternalAudioObservable().postValue(progress)
        }

        override fun onStartTrackingTouch(seekBar: SeekBar?) {
            // do nothing
        }

        override fun onStopTrackingTouch(seekBar: SeekBar?) {
            // do nothing
        }
    }

    lateinit var seekbar : SeekBar

    init {
        seekbar = view.findViewById(R.id.seekBar)
        Log.d(TAG, "AudioSliderView: created")
        setupView()
        wireListener()
    }

    private fun wireListener() {
        seekbar.setOnSeekBarChangeListener(seekBarChangeListener)
        val audioSwitchView = view.findViewById<SwitchCompat>(R.id.audioSwitch)

        audioSwitchView.setOnCheckedChangeListener(checkChangedListener)
        view.findViewById<View>(R.id.audio_slider).setOnClickListener(View.OnClickListener { return@OnClickListener; })

        view.addOnLayoutChangeListener { v, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom ->
            if (viewModel.micOn != audioSwitchView.isChecked) {
                audioSwitchView.setOnCheckedChangeListener(null)
                audioSwitchView.isChecked = viewModel.micOn
                audioSwitchView.setOnCheckedChangeListener(checkChangedListener)
            }


            val sliderValue = sharedViewModel.getInternalAudioObservable().value
            if (sliderValue != seekbar.progress) {
                sliderValue?.let {
                    seekbar.setOnSeekBarChangeListener(null)
                    seekbar.progress = it
                    seekbar.setOnSeekBarChangeListener(seekBarChangeListener)
                }
            }
        }


    }

    private fun setupView() {
        view.findViewById<SwitchCompat>(R.id.audioSwitch).isChecked = viewModel.micOn
        updateAudioPercentage()
    }
    fun updateAudioPercentage() {
        seekbar.progress = sharedViewModel.getInternalAudioObservable().value ?: DEFAULT_INTERNAL_AUDIO_PERCENTAGE
    }

    companion object {
        const val TAG = "AudioSliderView"
    }
}