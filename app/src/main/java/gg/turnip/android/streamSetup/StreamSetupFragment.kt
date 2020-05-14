package gg.turnip.android.streamSetup

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.SeekBar.OnSeekBarChangeListener
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import gg.turnip.android.R
import kotlinx.android.synthetic.main.fragment_stream_setup.*


/**
 * A simple [Fragment] subclass.
 */
class StreamSetupFragment : Fragment() {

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
            /***/
        }
    }
}
