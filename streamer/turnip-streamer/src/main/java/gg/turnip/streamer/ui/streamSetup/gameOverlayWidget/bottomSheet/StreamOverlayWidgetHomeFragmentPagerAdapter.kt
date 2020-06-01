package gg.turnip.streamer.ui.streamSetup.gameOverlayWidget.bottomSheet

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import gg.turnip.streamer.ui.streamSetup.gameOverlayWidget.bottomSheet.donation.StreamerOverlayDonationWidgetFragment
import gg.turnip.streamer.ui.streamSetup.gameOverlayWidget.bottomSheet.payment.StreamerOverlayPaymentWidgetFragment

class StreamOverlayWidgetHomeFragmentPagerAdapter(fragment: Fragment) : FragmentStateAdapter(fragment) {
    private val pageCount = 2
    override fun getItemCount(): Int = pageCount

    override fun createFragment(position: Int): Fragment {
        return when(position) {
            0 -> StreamerOverlayPaymentWidgetFragment.newInstance()
            else -> StreamerOverlayDonationWidgetFragment.newInstance()
        }
    }
}