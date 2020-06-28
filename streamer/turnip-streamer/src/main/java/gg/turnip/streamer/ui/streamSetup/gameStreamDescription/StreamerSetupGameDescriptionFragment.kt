package gg.turnip.streamer.ui.streamSetup.gameStreamDescription

import android.os.Bundle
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
import kotlinx.android.synthetic.main.bottom_buttons_layout.*
import kotlinx.android.synthetic.main.fragment_streamer_setup_game_description.*

/**
 * A simple [Fragment] subclass.
 */
class StreamerSetupGameDescriptionFragment : Fragment() {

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
        showLoadingUI(true)//loader

        viewModel = ViewModelProvider(this).get(StreamerSetupGameDescriptionViewModel::class.java)

        sharedViewModel.streamDescParam.observe(viewLifecycleOwner, Observer {
            if (it != null)
                viewModel.gameDescription(it)
        })

        viewModel.gameDesc.observe(viewLifecycleOwner, Observer {
            showLoadingUI(false)
            when {
                it != null -> when {
                        sharedViewModel.streamTitle != null -> {
                            edStreamTitle.setText(sharedViewModel.streamTitle)
                            edStreamDesc.setText(sharedViewModel.streamDescription)
                        }
                        else -> {
                            edStreamTitle.setText(it.data.title)
                            edStreamDesc.setText(it.data.description)
                        }
                    }
            }
        })

        btnBack.setOnClickListener {
            requireActivity().onBackPressed()
        }

        btnNext.setOnClickListener {
            sharedViewModel.clearSelectedStreamAccount()
            sharedViewModel.streamTitle = edStreamTitle.text.toString()
            sharedViewModel.streamDescription = edStreamDesc.text.toString()
            findNavController().navigate(R.id.action_StreamGameDescFragment_to_StreamSetupFragment)
        }


    }

    private fun showLoadingUI(isLoading: Boolean) {
        if (isLoading) {
            llProgressBar.visibility = View.VISIBLE
            nestedScrollView.visibility = View.GONE
            btnNext.visibility = View.GONE
            btnBack.visibility = View.GONE
        } else {
            llProgressBar.visibility = View.GONE
            nestedScrollView.visibility = View.VISIBLE
            btnNext.visibility = View.VISIBLE
            btnBack.visibility = View.VISIBLE

        }

    }
}
