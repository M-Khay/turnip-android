package gg.turnip.streamer.ui.streamSetup.streamView

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.ActivityInfo
import android.graphics.drawable.BitmapDrawable
import android.os.Build
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.RequiresApi
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import androidx.navigation.navGraphViewModels

import gg.turnip.streamer.R
import gg.turnip.streamer.StreamerActivity
import gg.turnip.streamer.StreamerSharedViewModel
import gg.turnip.streamer.camera.TurnipCameraManager
import kotlinx.android.synthetic.main.fragment_streamer_overlay_widget.*

class StreamerOverlayWidgetFragment : Fragment() {

    companion object {
        fun newInstance() = StreamerOverlayWidgetFragment()
    }

    private val viewModel: StreamerOverlayWidgetViewModel by navGraphViewModels(R.id.nav_graph)
    private val sharedViewModel: StreamerSharedViewModel by activityViewModels()
    private var cameraManager: TurnipCameraManager? = null

    @SuppressLint("SourceLockedOrientationActivity")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sharedViewModel.fetchStreamDetails()
        requireActivity().requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_streamer_overlay_widget, container, false)
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        cameraManager = TurnipCameraManager(requireContext(), camera_preview)
        //Called here in case ViewModel is created before View is created
        showCameraPreview(true)
        requestCameraPermission()
        wireListener()
        wireObserver()
    }

    override fun onDestroyView() {
        super.onDestroyView()
//        cameraManager?.stopCamera()
    }

    @RequiresApi(Build.VERSION_CODES.M)
    private fun requestCameraPermission() {
        (requireActivity() as StreamerActivity).requestVideoPermissions(arrayOf(Manifest.permission.CAMERA))
    }

    private fun wireListener() {
        widget.setOnClickListener {
            findNavController().navigate(R.id.action_StreamerOverlayWidgetFragment_to_StreamOverlayWidgetBottomSheetFragment)
//            StreamOverlayWidgetBottomSheetFragment.newInstance().show(childFragmentManager, "Wigets")
        }

        camera.setOnClickListener {
            viewModel.toggleCamera()
        }

        btn_back.setOnClickListener {

        }

        btn_start_stream.setOnClickListener {
            sharedViewModel.startStream()
        }
    }

    private fun wireObserver() {
        viewModel.drawInfoBarBitmap.observe(viewLifecycleOwner, Observer {
            if (it == true) {
                viewModel.infoBarBitmap?.let { bitmap ->
                    val drawable = BitmapDrawable(requireContext().resources, bitmap)
                    info_bar.background = drawable
                    info_bar.visibility = View.VISIBLE
                }
            }

        })

        viewModel.showCamera.observe(viewLifecycleOwner, Observer {
            showCameraPreview(it)
        })

        sharedViewModel.showLoader.observe(viewLifecycleOwner, Observer {
            btn_start_stream.isEnabled = !it
            if(it) {

            }
        })
    }

    private fun showCameraPreview(show: Boolean) {
        if (show) {
            camera_view_container.visibility = View.VISIBLE
            camera.setImageResource(R.drawable.overlay_widget_screen_camera_on_icon)
            cameraManager?.startCamera()
        } else {
            camera_view_container.visibility = View.INVISIBLE
            camera.setImageResource(R.drawable.ic_overlay_widget_screen_camera_off_icon)
        }
    }

}
