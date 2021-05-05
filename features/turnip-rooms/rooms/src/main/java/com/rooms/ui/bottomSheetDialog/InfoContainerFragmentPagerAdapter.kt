package com.rooms.ui.bottomSheetDialog

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.rooms.network.data.roomdetails.RoomInfo
import com.rooms.ui.room.info.AddOrEditRoomInfoFragment
import com.rooms.ui.room.info.AddOrEditRoomRegistrationFragment
import com.rooms.ui.room.info.AddRoomPaymentFragment
import com.rooms.ui.room.info.ContainerFragmentListener

class InfoContainerFragmentPagerAdapter(fragment: Fragment, val fragmentList: List<Fragment>) :
    FragmentStateAdapter(fragment) {

    override fun getItemCount(): Int {
        return fragmentList.size
    }

    override fun createFragment(position: Int): Fragment {
        when (position) {
            0 -> return fragmentList[position]
            1 -> return fragmentList[position]
            2 -> return fragmentList[position]
        }
        return fragmentList[0]
    }


}