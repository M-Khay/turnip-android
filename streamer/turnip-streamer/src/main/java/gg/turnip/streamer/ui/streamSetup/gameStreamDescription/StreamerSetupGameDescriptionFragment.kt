package gg.turnip.streamer.ui.streamSetup.gameStreamDescription

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.View.OnTouchListener
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.streamer.R
import gg.turnip.streamer.StreamerSharedViewModel
import gg.turnip.streamer.utils.Constants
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

    @SuppressLint("ClickableViewAccessibility")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        AnalyticsApiImpl.setScreen(
            requireContext(),
            Constants.STREAM_SETUP,
            Constants.PROP_STREAM_DESCRIPTION
        )



        showLoadingUI(true)//loader

        viewModel = ViewModelProvider(this).get(StreamerSetupGameDescriptionViewModel::class.java)

        sharedViewModel.streamDescParam.observe(viewLifecycleOwner, Observer {
            if (it != null) {
                viewModel.gameDescription(it)
            }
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
            AnalyticsApiImpl.track(
                requireContext(),
                Constants.TRACK_CLICK_BACK + Constants.TRACK_STREAM_DESCRIPTION
            )
            requireActivity().onBackPressed()
        }

        btnNext.setOnClickListener {

            AnalyticsApiImpl.track(
                requireContext(),
                Constants.TRACK_CLICK_NEXT + Constants.TRACK_STREAM_DESCRIPTION
            )

            if (viewModel.gameDesc.value!!.data.title != edStreamTitle.text.toString()) AnalyticsApiImpl.track(
                requireContext(),
                Constants.TRACK_EDIT_STREAM_TITLE
            )
            if (viewModel.gameDesc.value!!.data.description != edStreamDesc.text.toString()) AnalyticsApiImpl.track(
                requireContext(),
                Constants.TRACK_EDIT_STREAM_DESCRIPTION
            )

            sharedViewModel.clearSelectedStreamAccount()
            sharedViewModel.streamTitle = edStreamTitle.text.toString()
            sharedViewModel.streamDescription = edStreamDesc.text.toString()
            sharedViewModel.isYtSelected.postValue(false)
            sharedViewModel.isFbSelected.postValue(false)
            sharedViewModel.isStreamPrivate = false
            sharedViewModel.selectedStreamingPlatform.clear()
            if (findNavController().currentDestination?.id == R.id.StreamGameDescFragment)
                findNavController().navigate(R.id.action_StreamGameDescFragment_to_StreamSetupFragment)
        }


        //scrollable editext
        edStreamDesc.setOnTouchListener(OnTouchListener { v, event ->
            if (v.id == R.id.edStreamDesc) {
                v.parent.requestDisallowInterceptTouchEvent(true)
                when (event.action and MotionEvent.ACTION_MASK) {
                    MotionEvent.ACTION_UP -> v.parent
                        .requestDisallowInterceptTouchEvent(false)
                }
            }
            false
        })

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
