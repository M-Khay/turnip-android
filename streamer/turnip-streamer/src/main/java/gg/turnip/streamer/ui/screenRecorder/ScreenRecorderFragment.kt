package gg.turnip.streamer.ui.screenRecorder

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.SeekBar
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Observer
import com.facebook.appevents.AppEventsConstants
import by.kirich1409.viewbindingdelegate.viewBinding
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.streamer.BaseNavFragment
import gg.turnip.streamer.R
import gg.turnip.streamer.RecorderSharedViewModel
import gg.turnip.streamer.StreamerSharedViewModel
import gg.turnip.streamer.databinding.FragmentScreenRecorderBinding
import gg.turnip.streamer.screenCapture.PermissionConfirmationDialog
import gg.turnip.streamer.screenCapture.ScreenCaptureManager
import gg.turnip.streamer.ui.overlay.OverlayManager
import gg.turnip.streamer.ui.screenRecorder.bottomsheet.recorderFrameRate.RecorderFrameRateDialog
import gg.turnip.streamer.ui.screenRecorder.bottomsheet.recorderQuality.RecorderQualityDialog
import gg.turnip.streamer.ui.screenRecorder.bottomsheet.reocrderBitrate.RecorderBitrateDialog
import gg.turnip.streamer.utils.PermissionHelper

class ScreenRecorderFragment : BaseNavFragment(R.layout.fragment_screen_recorder) {

    private val streamerSharedViewModel: StreamerSharedViewModel by activityViewModels()
    private val recorderSharedViewModel: RecorderSharedViewModel by activityViewModels()

    val mBinding : FragmentScreenRecorderBinding by viewBinding(FragmentScreenRecorderBinding::bind)

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_screen_recorder, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
            mBinding.btnStartRecording.setOnClickListener {

                if (PermissionHelper.shouldAskPermission() && !PermissionHelper.hasPermissionsGranted(
                        requireContext(),
                        PermissionHelper.RECORDER_PERMISSIONS
                    )
                ) {
                    streamerSharedViewModel.permissionRequested.clear()
                    streamerSharedViewModel.permissionRequested.addAll( PermissionHelper.RECORDER_PERMISSIONS)

                    PermissionHelper.requestPermissions(
                        requireParentFragment().requireParentFragment(),
                        PermissionHelper.RECORDER_PERMISSIONS, PermissionHelper.REQUEST_CODE_PERMISSION
                    ) {
                        //TODO: need to handle it properly
                        PermissionConfirmationDialog.getInstance(
                            "Require these permission to stream",
                            it
                        ).show(
                            requireParentFragment().requireParentFragment().childFragmentManager,
                            "Permission Dialog"
                        )
                    }
                } else {
                    onStartRecordingClicked()

                }
//                if (!PermissionHelper.hasPermissionsGranted(requireContext(), listOf(Manifest.permission.RECORD_AUDIO))) {
//                    val dialog = PermissionDescriptionBottomSheet.newInstance()
//                    dialog.show(childFragmentManager, "request_audio_bottom_sheet")
//                } else {
//                    onStartRecordingClicked()
//                }
            }

        reactToUIStates()
        initializeState()
        wireListeners()
        wireObservers()

    }

    private fun initializeState() {
        with(mBinding) {
            recordAudioSwitch.isChecked = recorderSharedViewModel.recordAudio
            mircophoneSelector.isChecked = recorderSharedViewModel.recordMicAudio
            internalAudioSelector.isChecked = recorderSharedViewModel.recordInternalAudio
            seekBarAudioSlider.progress =
                (recorderSharedViewModel.internalAudioFactor * 100).toInt()
        }
        recorderSharedViewModel.recorderAudioStateUpdate()
    }

    private fun wireObservers() {
        recorderSharedViewModel.selectedRecordQuality.observe(viewLifecycleOwner, Observer {
            mBinding.streamQualitySelector.text = it.quality
        })
        recorderSharedViewModel.selectedBitrate.observe(viewLifecycleOwner, Observer {
            mBinding.streamBitrateSelector.text = it.bitrateText
        })

        recorderSharedViewModel.selectedFrameRate.observe(viewLifecycleOwner, Observer {
            mBinding.frameRateSelector.text = it.frameRateText
        })
    }

    private fun reactToUIStates() {
        recorderSharedViewModel.stateEvent.observe(viewLifecycleOwner, { uiState ->
            when(uiState) {
                RecorderSharedViewModel.ScreenRecorderStateEvent.RecordingAudioStateUpdate -> {
                    mBinding.audioSettings.visibility = if(mBinding.recordAudioSwitch.isChecked) View.VISIBLE else View.GONE
                }
                RecorderSharedViewModel.ScreenRecorderStateEvent.DefaultState -> { }
            }
        })
    }

    private fun wireListeners() {
        mBinding.btnBack.setOnClickListener {
            requireActivity().onBackPressed()
        }

        mBinding.rlResolutionSetting.setOnClickListener {
            val dialog =
                RecorderQualityDialog()
            dialog.show(
                requireParentFragment().requireParentFragment().childFragmentManager,
                dialog.tag
            )
        }

        mBinding.rlbitrateSettings.setOnClickListener {
            val dialog =
                RecorderBitrateDialog()
            dialog.show(
                requireParentFragment().requireParentFragment().childFragmentManager,
                dialog.tag
            )
        }

        mBinding.rlFrameRateSettings.setOnClickListener {
            val dialog =
                RecorderFrameRateDialog()
            dialog.show(
                requireParentFragment().requireParentFragment().childFragmentManager,
                dialog.tag
            )
        }
        mBinding.recordAudioSwitch.setOnCheckedChangeListener { buttonView, isChecked ->
            recorderSharedViewModel.recordAudio = isChecked
        }


        mBinding.mircophoneSelector.setOnCheckedChangeListener { buttonView, isChecked ->
            recorderSharedViewModel.recordMicAudio = isChecked

        }

        mBinding.internalAudioSelector.setOnCheckedChangeListener { buttonView, isChecked ->
            recorderSharedViewModel.recordInternalAudio = isChecked

        }

        mBinding.seekBarAudioSlider.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                recorderSharedViewModel.internalAudioFactor = progress.toFloat()/100
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {

            }

            override fun onStopTrackingTouch(seekBar: SeekBar?) {
            }

        })


    }

    fun onStartRecordingClicked(){
        if (OverlayManager.requireDrawOverlaysPermission(
                requireContext()
            )
        ) {
            OverlayManager.requestOverlayPermission(requireParentFragment().requireParentFragment())
        } else {

            with(mBinding) {
                recorderSharedViewModel.recordAudio = recordAudioSwitch.isChecked
                recorderSharedViewModel.recordInternalAudio = internalAudioSelector.isChecked
                recorderSharedViewModel.recordMicAudio = mircophoneSelector.isChecked
            }
            startScreenCapture()

            //AnalyticsApiImpl.trackOnFacebook(requireContext(), AppEventsConstants.EVENT_NAME_START_TRIAL)
        }
    }

    private fun startScreenCapture() {
        ScreenCaptureManager.requestPermission(
            requireParentFragment().requireParentFragment(),
            PermissionHelper.REQUEST_CODE_SCREEN_CAPTURE_FOR_RECORDING
        )
    }

    companion object {

        @JvmStatic
        fun newInstance() =
            ScreenRecorderFragment()
    }
}