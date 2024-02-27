package gg.turnip.streamer.ui.streamSetup.streamView.bottomSheet.container.donation

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProviders
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import by.kirich1409.viewbindingdelegate.viewBinding
import gg.turnip.streamer.R
import gg.turnip.streamer.databinding.FragmentStreamerOverlayDonationBinding

class StreamerOverlayDonationWidgetFragment : Fragment(R.layout.fragment_streamer_overlay_donation) {

    companion object {
        fun newInstance() = StreamerOverlayDonationWidgetFragment()
    }

    private lateinit var viewModel: StreamerOverlayDonationWidgetViewModel

    val binding : FragmentStreamerOverlayDonationBinding by viewBinding(FragmentStreamerOverlayDonationBinding::bind)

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
        binding.widgetList.layoutManager =
            StaggeredGridLayoutManager(3, StaggeredGridLayoutManager.VERTICAL)
        binding.widgetList.adapter = StreamerOverlayDonationWidgetListAdapter(
            requireContext(),
            listOf(
                DonationWidget(R.drawable.donation_widget_1),
                DonationWidget(R.drawable.subscriber_widget_1),
                DonationWidget(R.drawable.donation_widget_3),
                DonationWidget(R.drawable.donation_widget_4),
                DonationWidget(R.drawable.subscriber_widget_2),
                DonationWidget(R.drawable.donation_widget_2)
            )
        )
        binding.widgetList.isNestedScrollingEnabled = true
    }
}
