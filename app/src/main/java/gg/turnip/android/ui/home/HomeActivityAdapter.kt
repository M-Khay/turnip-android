package gg.turnip.android.ui.home

import androidx.annotation.Keep
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.rooms.ui.navcontainer.RoomContainerFragment
import com.rooms.ui.navcontainer.ZapContainerFragment
import com.rooms.ui.navcontainer.ZapContainerFragment.Companion.StartDestination.DEFAULT
import com.rooms.ui.navcontainer.ZapContainerFragment.Companion.StartDestination.NOTIFICATION
import com.rooms.ui.navcontainer.ZapContainerFragment.Companion.ZapFeedType.EXPLORE
import com.rooms.ui.navcontainer.ZapContainerFragment.Companion.ZapFeedType.HOME
import gg.turnip.streamer.StreamerNavHostFragment

class HomeActivityAdapter(fragmentActivity: FragmentActivity) : FragmentStateAdapter(fragmentActivity) {

    private  val CARD_ITEM_SIZE = 5

    private val zapContainerFragment = lazy { ZapContainerFragment.getInstance(HOME, DEFAULT) }
    private val zapExploreContainerFragment = lazy { ZapContainerFragment.getInstance(EXPLORE,DEFAULT) }
    private val zapNotificationContainerFragment = lazy { ZapContainerFragment.getInstance(null, NOTIFICATION) }
    private val roomContainerFragment  =  lazy { RoomContainerFragment() }
    private val streamerNavHostFragment = lazy { StreamerNavHostFragment() }

    override fun getItemCount(): Int {
        return CARD_ITEM_SIZE
    }

    override fun createFragment(position: Int): Fragment {
        when (position) {
            0 -> return zapContainerFragment.value
            1 -> return zapExploreContainerFragment.value
            2 -> return zapNotificationContainerFragment.value
            3 -> return roomContainerFragment.value
            4 -> return streamerNavHostFragment.value
        }
        return streamerNavHostFragment.value
    }

    fun refreshPageOnSameTabClick(tab: TabName) {
        if (tab == TabName.ZAP_FRIEND_FEED) {
            zapContainerFragment.value.scrollUserTop(true)
        } else if (tab == TabName.ZAP_EXPLORE_FEED) {
            zapExploreContainerFragment.value.scrollUserTop(false)
        }
    }


    @Keep
    enum class TabName(val value:Int){
        ZAP_FRIEND_FEED(0),
        ZAP_EXPLORE_FEED(1),
        NOTIFICATION(2),
        ROOM(3),
        STREAMING(4);

        companion object {
            fun getTabNameForPosition(position: Int): TabName {
                when (position) {
                    0 -> {
                        return ZAP_FRIEND_FEED
                    }
                    1 -> {
                        return ZAP_EXPLORE_FEED
                    }
                    2 -> {
                        return NOTIFICATION
                    }
                    3 -> {
                        return ROOM
                    }
                    4 -> {
                        return STREAMING
                    }
                    else -> {
                        return ZAP_FRIEND_FEED

                    }
                }
            }
        }
    }
}