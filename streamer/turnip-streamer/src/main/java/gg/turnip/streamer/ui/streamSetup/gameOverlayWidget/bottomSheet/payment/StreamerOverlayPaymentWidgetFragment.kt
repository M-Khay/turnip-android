package gg.turnip.streamer.ui.streamSetup.gameOverlayWidget.bottomSheet.payment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.ViewModelProviders
import androidx.navigation.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import gg.turnip.streamer.R
import gg.turnip.streamer.ui.streamSetup.gameOverlayWidget.InfoBarType
import gg.turnip.streamer.ui.streamSetup.gameOverlayWidget.bottomSheet.StreamOverlayWidgetHomeViewModel
import kotlinx.android.synthetic.main.fragment_streamer_overlay_donation.*


class StreamerOverlayPaymentWidgetFragment : Fragment(),
    StreamerOverlayPaymentWidgetListAdapter.PaymentWidgetSelectionListener {

    companion object {
        fun newInstance() = StreamerOverlayPaymentWidgetFragment()
    }

    private val viewModel: StreamerOverlayPaymentWidgetViewModel by viewModels()
    private lateinit var sharedViewModel: StreamOverlayWidgetHomeViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_streamer_overlay_payment_widget, container, false)
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        sharedViewModel =
            ViewModelProviders.of(requireParentFragment().requireParentFragment())[StreamOverlayWidgetHomeViewModel::class.java]
        widget_list.layoutManager =
            LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
        widget_list.adapter = StreamerOverlayPaymentWidgetListAdapter(
            requireContext(),
            viewModel.listOfInfoBarBanner,
            this
        )
    }

    override fun paymentWidgetSelected(widget: InfoBarBanner) {
        //TODO: add widget to bottom of the screen
        //TODO: prepare bitmap of the same and keep it
        //TODO: Open payment details screen
        sharedViewModel.selectedInfoBarBanner = widget.copy()
        view?.let {
            it.findNavController().navigate(R.id.action_StreamOverlayWidgetHomeFragment_to_StreamerOverlayPaymentDetailsFragment)
        }
    }
}
