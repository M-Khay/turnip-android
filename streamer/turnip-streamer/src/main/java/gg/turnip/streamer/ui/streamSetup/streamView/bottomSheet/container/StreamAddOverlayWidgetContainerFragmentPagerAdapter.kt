package gg.turnip.streamer.ui.streamSetup.streamView.bottomSheet.container

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import gg.turnip.streamer.ui.streamSetup.streamView.bottomSheet.container.donation.StreamerOverlayDonationWidgetFragment
import gg.turnip.streamer.ui.streamSetup.streamView.bottomSheet.container.infobar.StreamerAddOverlayWidgetFragment

class StreamAddOverlayWidgetContainerFragmentPagerAdapter(fragment: Fragment) : FragmentStateAdapter(fragment) {
    private val pageCount = 1
    override fun getItemCount(): Int = pageCount

    override fun createFragment(position: Int): Fragment {
        return when(position) {
            0 -> StreamerAddOverlayWidgetFragment.newInstance()
            else -> StreamerOverlayDonationWidgetFragment.newInstance()
        }
    }
}