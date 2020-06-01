package gg.turnip.streamer.ui.streamSetup.gameOverlayWidget.bottomSheet.payment

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.navigation.findNavController
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager

import gg.turnip.streamer.R
import kotlinx.android.synthetic.main.fragment_streamer_overlay_donation.*

class StreamerOverlayPaymentWidgetFragment : Fragment(),
    StreamerOverlayPaymentWidgetListAdapter.PaymentWidgetSelectionListener {

    companion object {
        fun newInstance() = StreamerOverlayPaymentWidgetFragment()
    }

    private val viewModel: StreamerOverlayPaymentWidgetViewModel by viewModels()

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
            listOf(
                PaymentWidget(R.drawable.payment_widget_1),
                PaymentWidget(R.drawable.payment_widget_2),
                PaymentWidget(R.drawable.payment_widget_2),
                PaymentWidget(R.drawable.payment_widget_2),
                PaymentWidget(R.drawable.payment_widget_2)
            ),
            this
        )
    }

    override fun paymentWidgetSelected(widget: PaymentWidget) {
        //TODO: add widget to bottom of the screen
        //TODO: prepare bitmap of the same and keep it
        //TODO: Open payment details screen
        viewModel.paymentWidgetSelected = widget
        view?.let {
            it.findNavController().navigate(R.id.action_StreamOverlayWidgetHomeFragment_to_StreamerOverlayPaymentDetailsFragment)
        }
    }
}
