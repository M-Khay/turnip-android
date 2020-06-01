package gg.turnip.streamer.ui.streamSetup.gameOverlayWidget

import android.annotation.SuppressLint
import android.content.pm.ActivityInfo
import androidx.lifecycle.ViewModelProviders
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController

import gg.turnip.streamer.R
import gg.turnip.streamer.StreamerSharedViewModel
import kotlinx.android.synthetic.main.fragment_streamer_overlay_widget.*

class StreamerOverlayWidgetFragment : Fragment() {

    companion object {
        fun newInstance() = StreamerOverlayWidgetFragment()
    }

    private val viewModel: StreamerOverlayWidgetViewModel by viewModels()
    private val sharedViewModel: StreamerSharedViewModel by activityViewModels()

    @SuppressLint("SourceLockedOrientationActivity")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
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
        widget.setOnClickListener {
            findNavController().navigate(R.id.action_StreamerOverlayWidgetFragment_to_StreamOverlayWidgetBottomSheetFragment)
//            StreamOverlayWidgetBottomSheetFragment.newInstance().show(childFragmentManager, "Wigets")
        }

        btn_back.setOnClickListener {

        }

        btn_start_stream.setOnClickListener {
            sharedViewModel.startStream()
        }

        sharedViewModel.showLoader.observe(viewLifecycleOwner, Observer {
            loading_view.visibility = if(it) View.VISIBLE else View.GONE
        })


    }

}
