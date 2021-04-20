package com.rooms.ui.bottomSheetDialog

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.rooms.network.data.roomdetails.RoomInfo
import com.rooms.ui.room.info.AddOrEditRoomInfoFragment
import com.rooms.ui.room.info.AddOrEditRoomRegistrationFragment
import com.rooms.ui.room.info.AddRoomPaymentFragment
import com.rooms.ui.room.info.ContainerFragmentListener

class InformationContainerFragmentPagerAdapter(fragment: Fragment, val roomInfo: RoomInfo?,val  listener: ContainerFragmentListener) :
    FragmentStateAdapter(fragment) {
    private val ITEM_SIZE = 3

    override fun getItemCount(): Int {
        return ITEM_SIZE
    }

    override fun createFragment(position: Int): Fragment {
        when (position) {
            0 -> return AddOrEditRoomInfoFragment.newInstance(roomInfo,listener)
            1 -> return AddOrEditRoomRegistrationFragment.newInstance(roomInfo,listener)
            2 -> return AddRoomPaymentFragment.newInstance(roomInfo,listener)
        }
        return AddOrEditRoomInfoFragment.newInstance(roomInfo,listener)
    }


}