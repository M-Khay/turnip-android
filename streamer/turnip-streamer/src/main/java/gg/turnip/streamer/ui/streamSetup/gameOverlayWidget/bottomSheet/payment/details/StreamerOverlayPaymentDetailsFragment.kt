package gg.turnip.streamer.ui.streamSetup.gameOverlayWidget.bottomSheet.payment.details

import androidx.lifecycle.ViewModelProviders
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup

import gg.turnip.streamer.R

class StreamerOverlayPaymentDetailsFragment : Fragment() {

    companion object {
        fun newInstance() = StreamerOverlayPaymentDetailsFragment()
    }

    private lateinit var viewModel: StreamerOverlayPaymentDetailsFragmentViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_streamer_overlay_payment_details, container, false)
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        viewModel = ViewModelProviders.of(this).get(StreamerOverlayPaymentDetailsFragmentViewModel::class.java)
        // TODO: Use the ViewModel
    }

}
