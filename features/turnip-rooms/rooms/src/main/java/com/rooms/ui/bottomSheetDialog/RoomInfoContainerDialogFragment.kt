package com.rooms.ui.bottomSheetDialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.viewpager2.widget.ViewPager2
import com.example.rooms_ui.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.rooms.network.data.roomdetails.RoomInfo
import com.rooms.ui.room.info.AddOrEditRoomInfoFragment
import com.rooms.ui.room.info.AddOrEditRoomRegistrationFragment
import com.rooms.ui.room.info.AddRoomPaymentFragment
import com.rooms.ui.room.info.ContainerFragmentListener
import gg.turnip.auth.util.Constants.FEATURE_REGISTRATION
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Prefs
import kotlinx.android.synthetic.main.bottomsheet_room_info_container.*

class RoomInfoContainerDialogFragment() : BottomSheetDialogFragment(),
    ContainerFragmentListener {

    private val highlighterList = mutableListOf<ImageView>()
    private val iconList = mutableListOf<ImageView>()
    private val textList = mutableListOf<TextView>()
    var roomInfo: RoomInfo? = null
    var registrationFeature = false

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

        roomInfo = arguments?.getSerializable(ROOM_INFO)?.let {
           it as RoomInfo
        }
        registrationFeature = Prefs.getBoolean(FEATURE_REGISTRATION) && roomInfo?.club != null

        val bottomsheetFragmentList = mutableListOf<Fragment>()
        if (registrationFeature) {
            bottomsheetFragmentList.add(AddOrEditRoomInfoFragment.newInstance(roomInfo, this))
            bottomsheetFragmentList.add(
                AddOrEditRoomRegistrationFragment.newInstance(
                    roomInfo,
                    this
                )
            )
            bottomsheetFragmentList.add(AddRoomPaymentFragment.newInstance(roomInfo, this))
        } else {
            bottomsheetFragmentList.add(AddOrEditRoomInfoFragment.newInstance(roomInfo, this))
        }
        val adapter = InfoContainerFragmentPagerAdapter(
            this,
            bottomsheetFragmentList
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
        if (registrationFeature) {
            registration.visibility = View.VISIBLE
            payments.visibility = View.VISIBLE
        } else {
            registration.visibility = View.GONE
            payments.visibility = View.GONE
        }
        basic_info.setOnClickListener {
            viewPager.currentItem = 0
        }

        registration.setOnClickListener {
            viewPager.currentItem = 1
        }

        payments.setOnClickListener {
            viewPager.currentItem = 2
        }

        highlighterList.add(0, basic_info_highlighter)
        highlighterList.add(1, registration_highlighter)
        highlighterList.add(2, payments_highlighter)

        iconList.add(0, title_iv)
        iconList.add(1, registration_iv)
        iconList.add(2, payments_iv)

        textList.add(0, basic_info_text)
        textList.add(1, registration_text)
        textList.add(2, payments_text)
    }

    fun highlightSelectedPageHeader(selectedPage: Int) {
        for (i in 0..2) {
            if (i == selectedPage) {
                iconList[i].isEnabled = true
                highlighterList[i].isEnabled = true
                textList[i].isSelected = true
            } else {
                iconList[i].isEnabled = false
                highlighterList[i].isEnabled = false
                textList[i].isSelected = false
            }
        }
    }

    val ROOM_INFO = "room_info"

    companion object {
        fun newInstance(roomInfo: RoomInfo?): RoomInfoContainerDialogFragment =
            RoomInfoContainerDialogFragment().apply {
                arguments = Bundle().apply {
                    putSerializable(ROOM_INFO, roomInfo)
                }
            }
    }

    override fun onDoneClicked() {
        dismiss()
    }
}