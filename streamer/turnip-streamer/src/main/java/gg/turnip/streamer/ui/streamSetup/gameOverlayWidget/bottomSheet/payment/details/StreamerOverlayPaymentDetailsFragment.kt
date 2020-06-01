package gg.turnip.streamer.ui.streamSetup.gameOverlayWidget.bottomSheet.payment.details

import androidx.lifecycle.ViewModelProviders
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.StaggeredGridLayoutManager

import gg.turnip.streamer.R
import kotlinx.android.synthetic.main.fragment_streamer_overlay_payment_details.*

class StreamerOverlayPaymentDetailsFragment : Fragment() {

    companion object {
        fun newInstance() = StreamerOverlayPaymentDetailsFragment()
    }

    private val viewModel: StreamerOverlayPaymentDetailsFragmentViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_streamer_overlay_payment_details, container, false)
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        payment_and_social_detail_list.layoutManager = StaggeredGridLayoutManager(3, StaggeredGridLayoutManager.VERTICAL)
        payment_and_social_detail_list.adapter = StreamerOverlayPaymentDetailsListAdapter(requireContext(), viewModel.infoWidgetList)

        btnBack.setOnClickListener {
            findNavController().navigate(R.id.action_StreamerOverlayPaymentDetailsFragment_to_StreamOverlayWidgetHomeFragment)
        }
    }

}
