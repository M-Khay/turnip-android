package gg.turnip.streamer.ui.streamSetup.gameStreamDescription

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import gg.turnip.streamer.R
import gg.turnip.streamer.StreamerSharedViewModel


/**
 * A simple [Fragment] subclass.
 */
class StreamerSetupFragment : Fragment() {

    private val sharedViewModel: StreamerSharedViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_stream_setup, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<Button>(R.id.btnBack).setOnClickListener {
            findNavController().navigate(R.id.action_StreamSetupFragment_to_StreamGameSelectFragment)
        }
        view.findViewById<Button>(R.id.btnNext).setOnClickListener {
            findNavController().navigate(R.id.action_StreamSetupFragment_to_StreamOverlayWidgetFragment)
//            sharedViewModel.startStream()
        }
    }
}
