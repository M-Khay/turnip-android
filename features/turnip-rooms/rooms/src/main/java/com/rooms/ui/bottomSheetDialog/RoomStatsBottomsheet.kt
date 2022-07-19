package com.rooms.ui.bottomSheetDialog

import android.content.Context
import android.graphics.LinearGradient
import android.graphics.Shader
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.rooms_ui.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.rooms.network.data.roomdetails.RoomInfo
import com.rooms.network.data.roomdetails.RoomStats
import com.rooms.network.data.roomdetails.RoomStatsResponse
import com.rooms.ui.room.container.RoomDetailsContainerViewModel
import com.turnipstyle.UiUtil.setGradientTextToTextView
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.Success
import kotlinx.android.synthetic.main.bottomsheet_room_stats.*

class RoomStatsBottomsheet(val roomInfo: RoomInfo) : BottomSheetDialogFragment() {

    val viewModel : RoomDetailsContainerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.MyBottomSheetDialogTheme)
        viewModel.getRoomStats(roomInfo._id,requireContext())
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
        Glide.with(requireContext()).load(roomInfo.thumbnailUrl)
            .transform(CenterCrop(), RoundedCorners(48))
            .error(
                Glide.with(requireContext()).load(R.drawable.ic_placeholder_room_club)
                    .transform(CenterCrop(), RoundedCorners(48))
            )
            .into(room_image)
        room_name.text = roomInfo.name

        close_button.setOnClickListener {
            dismiss()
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
            }
        }
    }

    private fun populateData(data: RoomStats) {
        setGradientTextToTextView(requireContext(),visitor_count,data.totalVisitors,R.color.gradient_color_1,R.color.gradient_end_blue)
        setGradientTextToTextView(requireContext(),total_visitor_count,data.totalVisits,R.color.gradient_color_2,R.color.gradient_color_3)
        setGradientTextToTextView(requireContext(),max_concurrent_count,data.peakUserCount,R.color.gradient_color_3,R.color.gradient_color_4)
    }

    companion object  {
        fun newInstance(roomInfo: RoomInfo): RoomStatsBottomsheet{
            return RoomStatsBottomsheet(roomInfo)
        }
    }

}