package com.rooms.ui.bottomSheetDialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.viewModels
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.BottomsheetRoomStatsBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.rooms.network.data.roomdetails.RoomInfo
import com.rooms.network.data.roomdetails.RoomStats
import com.rooms.network.data.roomdetails.RoomStatsResponse
import com.rooms.ui.room.container.RoomDetailsContainerViewModel
import com.turnipstyle.UiUtil.getPresentationStringForCount
import com.turnipstyle.UiUtil.setGradientTextToTextView
import com.zhuinden.fragmentviewbindingdelegatekt.viewBinding
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.Success

class RoomStatsBottomsheet(val roomInfo: RoomInfo?) : BottomSheetDialogFragment() {

    constructor() : this(null)

    val viewModel : RoomDetailsContainerViewModel by viewModels()

    val mBinding : BottomsheetRoomStatsBinding by viewBinding(
        BottomsheetRoomStatsBinding::bind)


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.TurnipTransparentBottomSheetDialogTheme)
        roomInfo?.let {
            viewModel.getRoomStats(it._id,requireContext())
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottomsheet_room_stats, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        wireObservers()
        initView()
    }

    private fun initView() {
        roomInfo?.let {

        Glide.with(requireContext()).load(it.thumbnailUrl)
            .transform(CenterCrop(), RoundedCorners(48))
            .error(
                Glide.with(requireContext()).load(R.drawable.ic_placeholder_room_club)
                    .transform(CenterCrop(), RoundedCorners(48))
            )
            .into(mBinding.roomImage)
            mBinding.roomName.text = it.name

            mBinding.closeButton.setOnClickListener {
            dismiss()
        }

        }

    }

    private fun wireObservers() {
        viewModel.getRoomStatsResponse.observe(viewLifecycleOwner) {
            when(it) {
                is Success<RoomStatsResponse> -> {
                    populateData(it.data.data)
                }
                is Failed -> {
                    Toast.makeText(requireContext(), getString(R.string.error), Toast.LENGTH_SHORT).show()
                }
                is Loading -> {
                }

                else -> {}
            }
        }
    }

    private fun populateData(data: RoomStats) {
        setGradientTextToTextView(requireContext(),mBinding.visitorCount,getPresentationStringForCount(data.totalVisitors),R.color.gradient_color_1,R.color.gradient_end_blue)
        setGradientTextToTextView(requireContext(),mBinding.totalVisitorCount,getPresentationStringForCount(data.totalVisits),R.color.gradient_color_2,R.color.gradient_color_3)
        if (roomInfo?.isChatRoom() == true) {
            mBinding.maxConcurrentCount.visibility = View.GONE
            mBinding.maxConcurrentDesc.visibility = View.GONE
        } else {
            setGradientTextToTextView(requireContext(),mBinding.maxConcurrentCount,getPresentationStringForCount(data.peakUserCount),R.color.gradient_color_3,R.color.gradient_color_4)
        }
        setGradientTextToTextView(requireContext(),mBinding.chatCount,getPresentationStringForCount(data.totalChats),R.color.gradient_color_5,R.color.gradient_color_6)
    }

    companion object  {
        fun newInstance(roomInfo: RoomInfo): RoomStatsBottomsheet{
            return RoomStatsBottomsheet(roomInfo)
        }
    }

}