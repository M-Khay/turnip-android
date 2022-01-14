package gg.turnip.android.ui.home

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.rooms.ui.navcontainer.RoomContainerFragment
import gg.turnip.streamer.StreamerNavHostFragment
import gg.turnip.streamer.ui.streamSetup.gameStart.StreamGameStartFragment

class HomeActivityAdapter(fragmentActivity: FragmentActivity) : FragmentStateAdapter(fragmentActivity) {

    private  val CARD_ITEM_SIZE = 2

    private val roomContainerFragment  =  lazy { RoomContainerFragment() }
    private val streamerNavHostFragment = lazy { StreamerNavHostFragment() }

    override fun getItemCount(): Int {
        return CARD_ITEM_SIZE
    }

    override fun createFragment(position: Int): Fragment {
        when (position) {
            0 -> return roomContainerFragment.value
            1 -> return streamerNavHostFragment.value
        }
        return streamerNavHostFragment.value
    }
}