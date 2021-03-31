package com.rooms.ui.room.container

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.rooms.ui.room.details.RoomDetailsArgs
import com.rooms.ui.room.details.RoomDetailsFragment
import com.rooms.ui.room.discussion.ChatDetailsFragment
import com.rooms.ui.room.info.RoomInfoFragment

class ContainerFragmentPagerAdapter(fragment: Fragment) : FragmentStateAdapter(fragment) {

    private val CARD_ITEM_SIZE = 3

    override fun getItemCount(): Int {
        return CARD_ITEM_SIZE
    }

    var mRoomDetailsArgs: RoomDetailsArgs? = null
    var mRoomInfoArgs: Boolean? = null

    override fun createFragment(position: Int): Fragment {
        when (position) {
            0 -> return RoomInfoFragment.newInstance(mRoomInfoArgs ?: false)
            1 -> return RoomDetailsFragment.newInstance(mRoomDetailsArgs)
            2 -> return ChatDetailsFragment()
        }
        return RoomDetailsFragment()
    }


    fun setRoomDetailsArgs(roomDetailsArgs: RoomDetailsArgs) {
        mRoomDetailsArgs = roomDetailsArgs
    }

    fun setRoomInfoArgs(isNewleyCreatedRoom: Boolean) {
        mRoomInfoArgs = isNewleyCreatedRoom
    }
}