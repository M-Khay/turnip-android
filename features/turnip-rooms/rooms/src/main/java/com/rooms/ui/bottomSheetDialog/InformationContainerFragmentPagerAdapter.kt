package com.rooms.ui.bottomSheetDialog

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.rooms.ui.room.info.AddOrEditRoomInfoFragment
import com.rooms.ui.room.info.RoomRegistrationDetailsFragment

class InformationContainerFragmentPagerAdapter(fragment: Fragment) : FragmentStateAdapter(fragment) {
    private val ITEM_SIZE = 3

    override fun getItemCount(): Int {
        return ITEM_SIZE
    }

    override fun createFragment(position: Int): Fragment {
        when (position) {
            0 -> return AddOrEditRoomInfoFragment.newInstance(null)
            1 -> return RoomRegistrationDetailsFragment()
        }
        return AddOrEditRoomInfoFragment.newInstance(null)
    }



}