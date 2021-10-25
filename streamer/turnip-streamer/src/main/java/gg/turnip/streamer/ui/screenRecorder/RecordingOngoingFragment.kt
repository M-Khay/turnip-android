package gg.turnip.streamer.ui.screenRecorder

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import gg.turnip.streamer.BaseNavFragment
import gg.turnip.streamer.R

class RecordingOngoingFragment : BaseNavFragment() {



    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_recording_ongoing, container, false)
    }

    companion object {

        @JvmStatic
        fun newInstance() =
            RecordingOngoingFragment()
    }
}