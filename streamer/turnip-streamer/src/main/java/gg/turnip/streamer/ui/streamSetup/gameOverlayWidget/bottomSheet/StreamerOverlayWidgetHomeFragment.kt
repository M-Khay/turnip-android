package gg.turnip.streamer.ui.streamSetup.gameOverlayWidget.bottomSheet

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import com.google.android.material.tabs.TabLayoutMediator
import gg.turnip.streamer.R
import kotlinx.android.synthetic.main.fragment_stream_overlay_widget_home.view.*

class StreamOverlayWidgetHomeFragment : Fragment() {
    private lateinit var viewModel: StreamOverlayWidgetHomeViewModel
    private lateinit var sharedViewModel: StreamOverlayWidgetBottomSheetViewModel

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
        viewModel = ViewModelProviders.of(requireParentFragment())[StreamOverlayWidgetHomeViewModel::class.java]
        sharedViewModel = ViewModelProviders.of(requireParentFragment().requireParentFragment())[StreamOverlayWidgetBottomSheetViewModel::class.java]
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

        wireObserver()
    }

    private fun wireObserver() {
        viewModel.infoBarSelected.observe(viewLifecycleOwner, Observer { inforBar ->
            sharedViewModel.setSelectedInfoBar(inforBar)
        })
    }

    companion object {
        fun newInstance(): StreamOverlayWidgetHomeFragment =
            StreamOverlayWidgetHomeFragment()

    }
}
