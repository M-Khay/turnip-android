package com.rooms.ui.room.container

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.rooms.ui.room.details.RoomDetailsArgs
import com.rooms.ui.room.details.RoomAudioLobbyFragment
import com.rooms.ui.room.chat.RoomChatFragment
import com.rooms.ui.room.donation.RoomDonationFragment
import com.rooms.ui.room.info.RoomInfoFragment

class ContainerFragmentPagerAdapter(fragment: Fragment) : FragmentStateAdapter(fragment) {

    private val CARD_ITEM_SIZE = 4

    override fun getItemCount(): Int {
        return CARD_ITEM_SIZE
    }

    var mRoomDetailsArgs: RoomDetailsArgs? = null
    var mRoomInfoArgs: Boolean? = null

    override fun createFragment(position: Int): Fragment {
        when (position) {
            0 -> return RoomInfoFragment.newInstance(mRoomInfoArgs ?: false)
            1 -> return RoomAudioLobbyFragment.newInstance(mRoomDetailsArgs)
            2 -> return RoomChatFragment.newInstance(mRoomDetailsArgs)
            3 -> return RoomDonationFragment.newInstance(mRoomDetailsArgs)
        }
        return RoomAudioLobbyFragment()
    }


    fun setRoomDetailsArgs(roomDetailsArgs: RoomDetailsArgs) {
        mRoomDetailsArgs = roomDetailsArgs
    }

    fun setRoomInfoArgs(isNewleyCreatedRoom: Boolean) {
        mRoomInfoArgs = isNewleyCreatedRoom
    }
}