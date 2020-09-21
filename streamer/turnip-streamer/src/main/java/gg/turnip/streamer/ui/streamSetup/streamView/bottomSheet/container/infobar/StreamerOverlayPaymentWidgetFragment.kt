package gg.turnip.streamer.ui.streamSetup.streamView.bottomSheet.container.infobar

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.findNavController
import androidx.navigation.navGraphViewModels
import androidx.recyclerview.widget.LinearLayoutManager
import gg.turnip.streamer.R
import gg.turnip.streamer.StreamerSharedViewModel
import gg.turnip.streamer.db.InfoBar
import gg.turnip.streamer.ui.streamSetup.streamView.bottomSheet.container.StreamOverlayWidgetContainerViewModel
import gg.turnip.streamer.ui.streamSetup.streamView.bottomSheet.container.infobar.details.StreamerOverlayPaymentDetailsFragmentViewModel
import gg.turnip.streamer.ui.streamSetup.streamView.bottomSheet.container.infobar.details.WidgetInfoType
import kotlinx.android.synthetic.main.fragment_streamer_overlay_donation.*


class StreamerOverlayPaymentWidgetFragment : Fragment(),
    StreamerOverlayPaymentWidgetListAdapter.PaymentWidgetSelectionListener {

    companion object {
        fun newInstance() = StreamerOverlayPaymentWidgetFragment()
    }

    private val viewModel: StreamerOverlayPaymentWidgetViewModel by viewModels()
    private val sharedViewModel: StreamOverlayWidgetContainerViewModel by navGraphViewModels(R.id.streamer_widget_setup_nav_graph)
    private val streamerSharedViewModel: StreamerSharedViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_streamer_overlay_payment_widget, container, false)
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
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
        streamerSharedViewModel.infoBarId = widget.infoBar.type.toString()
        view?.let {
            it.findNavController().navigate(R.id.action_StreamOverlayWidgetContainerFragment_to_StreamerOverlayPaymentDetailsFragment)
        }
    }
}
