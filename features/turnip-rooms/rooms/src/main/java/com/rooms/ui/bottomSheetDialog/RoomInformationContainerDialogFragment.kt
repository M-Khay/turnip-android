package com.rooms.ui.bottomSheetDialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.viewpager2.widget.ViewPager2
import com.example.rooms_ui.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.rooms.network.data.roomdetails.RoomInfo
import com.rooms.ui.room.info.ContainerFragmentListener
import kotlinx.android.synthetic.main.bottomsheet_room_info_container.*

class RoomInformationContainerDialogFragment : BottomSheetDialogFragment(),
    ContainerFragmentListener {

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
        val adapter = InformationContainerFragmentPagerAdapter(
            this,
            arguments?.getParcelable<RoomInfo>(ROOM_INFO),
            this
        )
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

    override fun onDoneClicked() {
        dismiss()
    }
}