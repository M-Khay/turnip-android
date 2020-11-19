package gg.turnip.streamer.ui.streamEnd

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import gg.turnip.analytics.AnalyticsApiImpl
import gg.turnip.streamer.BaseNavFragment
import gg.turnip.streamer.R
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Prefs
import kotlinx.android.synthetic.main.fragment_stream_end.*


class StreamEndFragment : BaseNavFragment() {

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

        Prefs.putBoolean(Constants.IS_FIRST_TIME_USER, false)

        Glide.with(requireContext()).load(R.drawable.homepage_footer)
            .into(ivBottom)

        btnSetupStream.setOnClickListener {
            if (findNavController().currentDestination?.id == R.id.StreamGameEndFragment)
                findNavController().navigate(R.id.action_StreamGameStartFragment_to_StreamGameSelectFragment)
        }
        ivProfile.setOnClickListener {
            findNavController().navigate(R.id.action_StreamGameStartFragment_to_ProfileFragment)
        }

    }


}