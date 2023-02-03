package gg.turnip.android.ui.home

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.rooms.ui.inAppNotifications.InAppNotificationsFragment
import com.rooms.ui.navcontainer.RoomContainerFragment
import com.rooms.ui.navcontainer.ZapContainerFragment
import com.rooms.ui.navcontainer.ZapContainerFragment.Companion.StartDestination.DEFAULT
import com.rooms.ui.navcontainer.ZapContainerFragment.Companion.StartDestination.NOTIFICATION
import com.rooms.ui.navcontainer.ZapContainerFragment.Companion.ZapFeedType.EXPLORE
import com.rooms.ui.navcontainer.ZapContainerFragment.Companion.ZapFeedType.HOME
import gg.turnip.streamer.StreamerNavHostFragment

class HomeActivityAdapter(fragmentActivity: FragmentActivity) : FragmentStateAdapter(fragmentActivity) {

    private  val CARD_ITEM_SIZE = 2

    // TODO
    // uncomment when merging feature/zap branch into development
//    private val zapContainerFragment = lazy { ZapContainerFragment.getInstance(HOME, DEFAULT) }
//    private val zapExploreContainerFragment = lazy { ZapContainerFragment.getInstance(EXPLORE,DEFAULT) }
//    private val zapNotificationContainerFragment = lazy { ZapContainerFragment.getInstance(HOME, NOTIFICATION) }
//    private val roomContainerFragment  =  lazy { RoomContainerFragment() }
//    private val streamerNavHostFragment = lazy { StreamerNavHostFragment() }

//    private val zapContainerFragment =  lazy { RoomContainerFragment() }
//    private val zapExploreContainerFragment =  lazy { RoomContainerFragment() }
//    private val zapNotificationContainerFragment = lazy { RoomContainerFragment() }
    private val roomContainerFragment  =  lazy { RoomContainerFragment() }
    private val streamerNavHostFragment = lazy { StreamerNavHostFragment() }

    override fun getItemCount(): Int {
        return CARD_ITEM_SIZE
    }

    override fun createFragment(position: Int): Fragment {
        when (position) {
//            0 -> return zapContainerFragment.value
//            1 -> return zapExploreContainerFragment.value
//            2 -> return zapNotificationContainerFragment.value
            0 -> return roomContainerFragment.value
            1 -> return streamerNavHostFragment.value
        }
        return streamerNavHostFragment.value
    }
}