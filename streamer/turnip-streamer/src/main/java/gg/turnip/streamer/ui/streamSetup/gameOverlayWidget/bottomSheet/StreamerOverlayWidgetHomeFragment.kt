package gg.turnip.streamer.ui.streamSetup.gameOverlayWidget.bottomSheet

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.google.android.material.tabs.TabLayoutMediator
import gg.turnip.streamer.R
import kotlinx.android.synthetic.main.fragment_stream_overlay_widget_home.view.*

class StreamOverlayWidgetHomeFragment : Fragment() {
    private val viewModel: StreamOverlayWidgetHomeViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view  = inflater.inflate(
            R.layout.fragment_stream_overlay_widget_home,
            container,
            false
        )
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        view.view_pager.adapter =
            StreamOverlayWidgetHomeFragmentPagerAdapter(
                this
            )
        TabLayoutMediator(view.tab_layout, view.view_pager) { tab, position ->
            tab.text = when (position) {
                0 -> "Info Bar"
                else -> "Widgets"
            }
        }.attach()
    }

    companion object {
        fun newInstance(): StreamOverlayWidgetHomeFragment =
            StreamOverlayWidgetHomeFragment()

    }
}
