package com.rooms.ui.bottomSheetDialog

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.rooms.network.data.roomdetails.RoomInfo
import com.rooms.ui.room.info.AddOrEditRoomInfoFragment
import com.rooms.ui.room.info.RoomRegistrationDetailsFragment

class InformationContainerFragmentPagerAdapter(fragment: Fragment,val roomInfo : RoomInfo?) : FragmentStateAdapter(fragment) {
    private val ITEM_SIZE = 3

    override fun getItemCount(): Int {
        return ITEM_SIZE
    }

    override fun createFragment(position: Int): Fragment {
        when (position) {
            0 -> return AddOrEditRoomInfoFragment.newInstance(roomInfo)
            1 -> return RoomRegistrationDetailsFragment.newInstance(roomInfo)
        }
        return AddOrEditRoomInfoFragment.newInstance(roomInfo)
    }




}