package gg.turnip.streamer.ui.screenRecorder

import android.Manifest
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import gg.turnip.streamer.BaseNavFragment
import gg.turnip.streamer.R
import gg.turnip.streamer.StreamerSharedViewModel
import gg.turnip.streamer.screenCapture.PermissionConfirmationDialog
import gg.turnip.streamer.screenCapture.ScreenCaptureManager
import gg.turnip.streamer.ui.overlay.OverlayManager
import gg.turnip.streamer.ui.streamSetup.bottomSheet.PermissionDescriptionBottomSheet
import gg.turnip.streamer.utils.PermissionHelper
import kotlinx.android.synthetic.main.fragment_screen_recorder.*

class ScreenRecorderFragment : BaseNavFragment() {

    private val sharedViewModel: StreamerSharedViewModel by activityViewModels()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_screen_recorder, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
            btnStartRecording.setOnClickListener {

                if (PermissionHelper.shouldAskPermission() && !PermissionHelper.hasPermissionsGranted(
                        requireContext(),
                        PermissionHelper.RECORDER_PERMISSIONS
                    )
                ) {
                    sharedViewModel.permissionRequested.clear()
                    sharedViewModel.permissionRequested.addAll( PermissionHelper.RECORDER_PERMISSIONS)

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

    }

    fun onStartRecordingClicked(){
        if (OverlayManager.requireDrawOverlaysPermission(
                requireContext()
            )
        ) {
            OverlayManager.requestOverlayPermission(requireParentFragment().requireParentFragment())
        } else {
            startScreenCapture()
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