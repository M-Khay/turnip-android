package com.rooms.ui.bottomSheetDialog

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.viewpager2.widget.ViewPager2
import com.example.rooms_ui.R
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.rooms.network.data.roomdetails.RoomDetailsResponse
import com.rooms.network.data.roomdetails.RoomInfo
import com.rooms.ui.room.container.RoomDetailsContainerViewModel
import com.rooms.ui.room.info.AddOrEditRoomInfoFragment
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.StatefulResult
import gg.turnip.streamer.network.remote.Success
import kotlinx.android.synthetic.main.bottomsheet_room_info_container.*
import kotlinx.android.synthetic.main.bottomsheet_room_info_container.basic_info
import kotlinx.android.synthetic.main.bottomsheet_room_info_container.basic_info_text
import kotlinx.android.synthetic.main.bottomsheet_room_info_container.payments
import kotlinx.android.synthetic.main.bottomsheet_room_info_container.payments_highlighter
import kotlinx.android.synthetic.main.bottomsheet_room_info_container.payments_text
import kotlinx.android.synthetic.main.bottomsheet_room_info_container.registration
import kotlinx.android.synthetic.main.bottomsheet_room_info_container.registration_highlighter
import kotlinx.android.synthetic.main.bottomsheet_room_info_container.registration_text
import kotlinx.android.synthetic.main.bottomsheet_room_info_container.viewPager
import kotlinx.android.synthetic.main.fragment_room_info.*
import kotlinx.android.synthetic.main.room_info_actions_view.*

class RoomInformationContainerDialogFragment : BottomSheetDialogFragment() {

    private val highlighterList = mutableListOf<ImageView>()
    private val textList = mutableListOf<TextView>()
    var roomInfo: RoomInfo? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.MyBottomSheetDialogTheme)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_room_info_container, container, false)
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        roomInfo = arguments?.getParcelable<RoomInfo>(ROOM_INFO)
        val adapter = InformationContainerFragmentPagerAdapter(this, arguments?.getParcelable<RoomInfo>(ROOM_INFO))
        viewPager.adapter = adapter
        viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                when (position) {
                    0 -> highlightSelectedPageHeader(0)
                    1 -> highlightSelectedPageHeader(1)
                    2 -> highlightSelectedPageHeader(2)
                }
            }
        })
        setupNavigatonHeaderWithViewPager()
    }




    fun setupNavigatonHeaderWithViewPager() {
        payments.setOnClickListener {
            viewPager.currentItem = 2

        }
        registration.setOnClickListener {
            viewPager.currentItem = 1
        }

        basic_info.setOnClickListener {
            viewPager.currentItem = 0
        }
        highlighterList.add(0, basic_info_highlighter)
        highlighterList.add(1, registration_highlighter)
        highlighterList.add(2, payments_highlighter)

        textList.add(0, basic_info_text)
        textList.add(1, registration_text)
        textList.add(2, payments_text)
    }

    fun highlightSelectedPageHeader(selectedPage: Int) {
        for (i in 0..2) {
            if (i == selectedPage) {
                highlighterList[i].isEnabled = true
                textList[i].isSelected = true
            } else {
                highlighterList[i].isEnabled = false
                textList[i].isSelected = false
            }
        }
    }
    val ROOM_INFO = "room_info"

    companion object {
        fun newInstance(roomInfo: RoomInfo?): RoomInformationContainerDialogFragment =
            RoomInformationContainerDialogFragment().apply {
                arguments = Bundle().apply {
                    putSerializable(ROOM_INFO, roomInfo)
                }
            }
    }
}