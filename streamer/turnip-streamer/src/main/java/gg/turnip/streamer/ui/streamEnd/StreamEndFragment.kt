package gg.turnip.streamer.ui.streamEnd

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.streamer.BaseNavFragment
import gg.turnip.streamer.R
import gg.turnip.streamer.StreamerNavHostFragment
import gg.turnip.streamer.StreamerSharedViewModel
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.Success
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.RandomUtils
import kotlinx.android.synthetic.main.fragment_stream_end.*


class StreamEndFragment : BaseNavFragment() {

    private val viewModel: StreamerSharedViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_stream_end, container, false)
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        AnalyticsApiImpl.setScreen(
            requireContext(), Constants.STREAMING, Constants.PROP_END_STREAMING
        )

        //changing status bar color
        requireActivity().window.statusBarColor =
            ContextCompat.getColor(requireContext(), R.color.color150)


        go_to_home.setOnClickListener {
            findNavController().navigateUp()
        }
/*        ivProfile.setOnClickListener {
            findNavController().navigate(R.id.action_StreamGameStartFragment_to_ProfileFragment)
        }*/

        viewModel.streamEndStat.observe(viewLifecycleOwner, Observer {
            when (it) {
                is Loading -> {
                }
                is Success<StreamStatResponse> -> {
                    updateView(it.data)
                }
                is Error -> {
                }
                else -> {
                }

            }
        })

        requireActivity().intent.getStringExtra(StreamerNavHostFragment.STREAM_ID)?.let {
            viewModel.getStreamHome(it)
        }

    }

    private fun updateView(data: StreamStatResponse) {
        val time = RandomUtils.getHrMinForTimestamp(data.data.streamDuration)

        if (time.first.length > 1) {
            hr_text_first.text = time.first[0].toString()
            hr_text_second.text = time.first[1].toString()
        } else {
            hr_text_first.text = "0"
            hr_text_second.text = time.first[0].toString()
        }

        if (time.second.length > 1) {
            min_text_first.text = time.second[0].toString()
            min_text_second.text = time.second[1].toString()
        } else {
            min_text_first.text = "0"
            min_text_second.text = time.second[0].toString()
        }

         data.data.streamStats?.views?.let {
             val views = getDisplayTextForViews(it)
             if ( views.isNotEmpty()) {
                 val params = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                     setMargins(2,0,2,0)
                 }
                 views_container.visibility = View.VISIBLE
                 view_count.removeAllViews()
                 views.toCharArray().forEach {
                     view_count.addView(getTextViewForNumber(it.toString(),params))
                 }
             }
        }

    }

    private fun getDisplayTextForViews(number: Int): String {
        val text = number.toString()
        return when(text.length) {
            3 -> "0$number"
            2 -> "00$number"
            1 -> "000$number"
            0 -> "0000"
            else -> text
        }
    }

    private fun getTextViewForNumber(number: String, params : LinearLayout.LayoutParams?): View {
        val tv =
            TextView.inflate(requireContext(), R.layout.item_text_views_number, null) as TextView
        tv.text = number
        params?.let {
            tv.layoutParams = it
        }
        return tv
    }


    companion object {
        const val TAG = "StreamEndFragment"
    }


}