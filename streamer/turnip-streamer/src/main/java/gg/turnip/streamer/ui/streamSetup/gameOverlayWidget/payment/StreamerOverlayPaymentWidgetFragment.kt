package gg.turnip.streamer.ui.streamSetup.gameOverlayWidget.payment

import androidx.lifecycle.ViewModelProviders
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager

import gg.turnip.streamer.R
import kotlinx.android.synthetic.main.fragment_streamer_overlay_donation.*

class StreamerOverlayPaymentWidgetFragment : Fragment() {

    companion object {
        fun newInstance() = StreamerOverlayPaymentWidgetFragment()
    }

    private lateinit var viewModel: StreamerOverlayPaymentWidgetViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_streamer_overlay_payment_widget, container, false)
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        viewModel =
            ViewModelProviders.of(this).get(StreamerOverlayPaymentWidgetViewModel::class.java)
        widget_list.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
        widget_list.adapter = StreamerOverlayPaymentWidgetListAdapter(
            requireContext(),
            listOf(
                PaymentWidget(R.drawable.payment_widget_1),
                PaymentWidget(R.drawable.payment_widget_2),
                PaymentWidget(R.drawable.payment_widget_2),
                PaymentWidget(R.drawable.payment_widget_2),
                PaymentWidget(R.drawable.payment_widget_2),
                PaymentWidget(R.drawable.payment_widget_1),
                PaymentWidget(R.drawable.payment_widget_1),
                PaymentWidget(R.drawable.payment_widget_1),
                PaymentWidget(R.drawable.payment_widget_1),
                PaymentWidget(R.drawable.payment_widget_1),
                PaymentWidget(R.drawable.payment_widget_1)
            )
        )
    }

}
