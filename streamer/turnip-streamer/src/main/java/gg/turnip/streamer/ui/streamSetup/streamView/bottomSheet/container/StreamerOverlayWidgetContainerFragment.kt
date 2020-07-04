package gg.turnip.streamer.ui.streamSetup.streamView.bottomSheet.container

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.navGraphViewModels
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.tabs.TabLayoutMediator
import gg.turnip.streamer.R
import gg.turnip.streamer.ui.streamSetup.streamView.StreamerOverlayWidgetViewModel
import gg.turnip.streamer.ui.streamSetup.streamView.bottomSheet.StreamOverlayWidgetBottomSheetViewModel
import kotlinx.android.synthetic.main.fragment_stream_overlay_widget_home.view.*

class StreamOverlayWidgetContainerFragment : Fragment() {
    private val viewModel: StreamOverlayWidgetContainerViewModel by navGraphViewModels(R.id.streamer_widget_setup_nav_graph)
    private val sharedViewModel: StreamOverlayWidgetBottomSheetViewModel by viewModels(ownerProducer = { requireParentFragment().requireParentFragment() })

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

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        view.view_pager.adapter =
            StreamOverlayWidgetContainerFragmentPagerAdapter(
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
        fun newInstance(): StreamOverlayWidgetContainerFragment =
            StreamOverlayWidgetContainerFragment()

    }
}
