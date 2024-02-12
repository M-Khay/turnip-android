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
import com.example.rooms_ui.databinding.BottomsheetRoomInfoContainerBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.rooms.network.data.roomdetails.RoomInfo
import com.rooms.ui.room.info.AddOrEditRoomInfoFragment
import com.rooms.ui.room.info.AddOrEditRoomRegistrationFragment
import com.rooms.ui.room.info.AddRoomPaymentFragment
import com.rooms.ui.room.info.ContainerFragmentListener
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding
import gg.turnip.auth.util.Constants.FEATURE_REGISTRATION
import gg.turnip.auth.util.Prefs

class RoomInfoContainerDialogFragment() : BottomSheetDialogFragment(),
    ContainerFragmentListener {

    private val highlighterList = mutableListOf<ImageView>()
    private val iconList = mutableListOf<ImageView>()
    private val textList = mutableListOf<TextView>()
    var roomInfo: RoomInfo? = null
    var registrationFeature = false

    val mBinding : BottomsheetRoomInfoContainerBinding by viewBinding(
        BottomsheetRoomInfoContainerBinding::bind)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.TurnipTransparentBottomSheetDialogTheme)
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
        mBinding.viewPager.adapter = adapter
        mBinding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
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
            mBinding.registration.visibility = View.VISIBLE
            mBinding.payments.visibility = View.VISIBLE
        } else {
            mBinding.registration.visibility = View.GONE
            mBinding.payments.visibility = View.GONE
        }
        mBinding.basicInfo.setOnClickListener {
            mBinding.viewPager.currentItem = 0
        }

        mBinding.registration.setOnClickListener {
            mBinding.viewPager.currentItem = 1
        }

        mBinding.payments.setOnClickListener {
            mBinding.viewPager.currentItem = 2
        }

        highlighterList.add(0, mBinding.basicInfoHighlighter)
        highlighterList.add(1, mBinding.registrationHighlighter)
        highlighterList.add(2, mBinding.paymentsHighlighter)

        iconList.add(0, mBinding.titleIv)
        iconList.add(1, mBinding.registrationIv)
        iconList.add(2, mBinding.paymentsIv)

        textList.add(0, mBinding.basicInfoText)
        textList.add(1, mBinding.registrationText)
        textList.add(2, mBinding.paymentsText)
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