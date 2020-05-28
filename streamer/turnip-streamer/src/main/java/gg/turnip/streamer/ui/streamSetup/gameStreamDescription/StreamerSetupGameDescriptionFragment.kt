package gg.turnip.streamer.ui.streamSetup.gameStreamDescription

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import gg.turnip.streamer.R
import gg.turnip.streamer.StreamerSharedViewModel
import gg.turnip.streamer.ui.streamSetup.gameSelect.StreamerGameSelectViewModel
import kotlinx.android.synthetic.main.fragment_streamer_setup_game_description.*

/**
 * A simple [Fragment] subclass.
 */
class StreamerSetupGameDescriptionFragment : Fragment() {
    /**
     * Expect {
    "game": "PubG",
    "language": "Hindi",
    "team": "Solo",
    "mood": "Relaxed"
    } from -  prv frag
     * */
    private lateinit var viewModel: StreamerSetupGameDescriptionViewModel

    private val sharedViewModel: StreamerSharedViewModel by activityViewModels()


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_streamer_setup_game_description, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel = ViewModelProvider(this).get(StreamerSetupGameDescriptionViewModel::class.java)

        sharedViewModel.streamDescParam.observe(viewLifecycleOwner, Observer {
            if (it != null)
                Log.e("StreamerSetupGameDesc", "" + it)
            viewModel.gameDescription(it)
        })

        viewModel.gameDesc.observe(viewLifecycleOwner, Observer {
            edStreamTitle.setText(it.data.attributes.title)
            edStreamDesc.setText(it.data.attributes.description)
        })


        btnBack.setOnClickListener {
            findNavController().navigate(R.id.action_StreamGameDescFragment_to_StreamSelectFragment)

        }

        btnNext.setOnClickListener {
            findNavController().navigate(R.id.action_StreamGameDescFragment_to_StreamSetupFragment)
        }


    }

}
