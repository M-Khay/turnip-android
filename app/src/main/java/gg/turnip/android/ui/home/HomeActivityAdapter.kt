package gg.turnip.android.ui.home

import androidx.annotation.Keep
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.rooms.ui.navcontainer.RoomContainerFragment
import gg.turnip.streamer.StreamerNavHostFragment

class HomeActivityAdapter(fragmentActivity: FragmentActivity) : FragmentStateAdapter(fragmentActivity) {

    private  val CARD_ITEM_SIZE = 2

    val roomContainerFragment  =  lazy { RoomContainerFragment() }
    val streamerNavHostFragment = lazy { StreamerNavHostFragment() }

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

    fun refreshPageOnSameTabClick(tab: TabName) {

    }


    @Keep
    enum class TabName(val value:Int){
        ROOM(0),
        STREAMING(1);

        companion object {
            fun getTabNameForPosition(position: Int): TabName {
                when (position) {

                    0 -> {
                        return ROOM
                    }
                    1 -> {
                        return STREAMING
                    }
                    else -> {
                        return STREAMING
                    }
                }
            }
        }
    }
}