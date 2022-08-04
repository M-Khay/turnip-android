package gg.turnip.android.ui.home

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.rooms.ui.home.HomeAllZapListFragment
import com.rooms.ui.navcontainer.RoomContainerFragment
import com.rooms.ui.navcontainer.ZapContainerFragment
import gg.turnip.streamer.StreamerNavHostFragment
import gg.turnip.streamer.ui.streamSetup.gameStart.StreamGameStartFragment

class HomeActivityAdapter(fragmentActivity: FragmentActivity) : FragmentStateAdapter(fragmentActivity) {

    private  val CARD_ITEM_SIZE = 4

    private val roomContainerFragment  =  lazy { RoomContainerFragment() }
    private val streamerNavHostFragment = lazy { StreamerNavHostFragment() }
    private val zapContainerFragment = lazy { ZapContainerFragment.getInstance("60a6485b5464c1001a577e99") }
    private val zapExploreContainerFragment = lazy { ZapContainerFragment.getInstance("62e3cdfe070c2400077b55ae") }

    override fun getItemCount(): Int {
        return CARD_ITEM_SIZE
    }

    override fun createFragment(position: Int): Fragment {
        when (position) {
            0 -> return zapContainerFragment.value
            1 -> return zapExploreContainerFragment.value
            2 -> return roomContainerFragment.value
            3 -> return streamerNavHostFragment.value
        }
        return streamerNavHostFragment.value
    }
}