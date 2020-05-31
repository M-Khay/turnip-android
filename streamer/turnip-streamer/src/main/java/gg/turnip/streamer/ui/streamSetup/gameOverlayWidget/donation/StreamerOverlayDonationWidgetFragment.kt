package gg.turnip.streamer.ui.streamSetup.gameOverlayWidget.donation

import androidx.lifecycle.ViewModelProviders
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager

import gg.turnip.streamer.R
import kotlinx.android.synthetic.main.fragment_streamer_overlay_donation.*

class StreamerOverlayDonationWidgetFragment : Fragment() {

    companion object {
        fun newInstance() = StreamerOverlayDonationWidgetFragment()
    }

    private lateinit var viewModel: StreamerOverlayDonationWidgetViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_streamer_overlay_donation, container, false)
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        viewModel =
            ViewModelProviders.of(this).get(StreamerOverlayDonationWidgetViewModel::class.java)
        // TODO: Use the ViewModel
        widget_list.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.VERTICAL, false)
        widget_list.adapter = StreamerOverlayDonationWidgetListAdapter(
            requireContext(),
            listOf(
                DonationWidget(R.drawable.payment_widget_1),
                DonationWidget(R.drawable.payment_widget_2),
                DonationWidget(R.drawable.payment_widget_2),
                DonationWidget(R.drawable.payment_widget_2),
                DonationWidget(R.drawable.payment_widget_2),
                DonationWidget(R.drawable.payment_widget_1),
                DonationWidget(R.drawable.payment_widget_1),
                DonationWidget(R.drawable.payment_widget_1),
                DonationWidget(R.drawable.payment_widget_1),
                DonationWidget(R.drawable.payment_widget_1),
                DonationWidget(R.drawable.payment_widget_1)
            )
        )
        widget_list.isNestedScrollingEnabled = true
    }
}
