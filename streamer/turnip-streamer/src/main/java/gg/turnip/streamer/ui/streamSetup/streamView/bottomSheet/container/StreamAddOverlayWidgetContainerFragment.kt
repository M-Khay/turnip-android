package gg.turnip.streamer.ui.streamSetup.streamView.bottomSheet.container

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.navGraphViewModels
import com.google.android.material.tabs.TabLayoutMediator
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding
import gg.turnip.streamer.R
import gg.turnip.streamer.databinding.FragmentStreamOverlayWidgetHomeBinding
import gg.turnip.streamer.ui.streamSetup.streamView.bottomSheet.StreamOverlayWidgetBottomSheetViewModel
import gg.turnip.streamer.ui.streamSetup.streamView.bottomSheet.container.infobar.InfoBarBanner
import gg.turnip.streamer.utils.Constants

class StreamAddOverlayWidgetContainerFragment : Fragment() {

    private val viewModelAdd: StreamAddOverlayWidgetContainerViewModel by navGraphViewModels(R.id.streamer_widget_setup_nav_graph)
    private val sharedViewModel: StreamOverlayWidgetBottomSheetViewModel by viewModels(ownerProducer = { requireParentFragment().requireParentFragment() })

    val mBinding : FragmentStreamOverlayWidgetHomeBinding by viewBinding(FragmentStreamOverlayWidgetHomeBinding::bind)

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return mBinding.root
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val shouldOpenInfoBarSetting = arguments?.run {
            getBoolean(Constants.SHOULD_OPEN_INFOBAR_SETTINGS, false)
        } ?: false
        if (shouldOpenInfoBarSetting) {
            //when user will click setting from the tooltip - infobar details should open
            if (sharedViewModel.tempInfoBar != null) viewModelAdd.selectedInfoBarBanner =
                InfoBarBanner(0, sharedViewModel.tempInfoBar!!)
            val bundle =
                bundleOf(Constants.SHOULD_OPEN_INFOBAR_SETTINGS to shouldOpenInfoBarSetting)
            findNavController().navigate(
                R.id.action_StreamAddOverlayWidgetContainerFragment_to_StreamerOverlayPaymentDetailsFragment,
                bundle
            )
        } else {
            mBinding.viewPager.adapter =
                StreamAddOverlayWidgetContainerFragmentPagerAdapter(
                    this
                )
            TabLayoutMediator(mBinding.tabLayout, mBinding.viewPager) { tab, position ->
                tab.view.isClickable = false
                tab.view.isEnabled = false
                tab.text = when (position) {
                    0 -> resources.getString(R.string.tab_layout_add_overlay_title)
                    else -> resources.getString(R.string.tab_layout_widget_title)
                }
            }.attach()

        }


    }


    companion object {
        fun newInstance(): StreamAddOverlayWidgetContainerFragment =
            StreamAddOverlayWidgetContainerFragment()

    }
}
