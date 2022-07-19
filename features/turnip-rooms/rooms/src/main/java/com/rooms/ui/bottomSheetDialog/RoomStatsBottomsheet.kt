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
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.rooms.network.data.roomdetails.RoomInfo
import com.rooms.network.data.roomdetails.RoomStats
import com.rooms.network.data.roomdetails.RoomStatsResponse
import com.rooms.ui.room.container.RoomDetailsContainerViewModel
import gg.turnip.streamer.network.remote.Failed
import gg.turnip.streamer.network.remote.Loading
import gg.turnip.streamer.network.remote.Success
import kotlinx.android.synthetic.main.bottomsheet_room_stats.*
import kotlinx.android.synthetic.main.fragment_room_list_my_room_item.view.*
import java.lang.Error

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
        visitor_count.text = data.totalVisitors
        total_visitor_count.text = data.totalVisits
        max_concurrent_count.text = data.peakUserCount
    }

    companion object  {
        fun newInstance(roomInfo: RoomInfo): RoomStatsBottomsheet{
            return RoomStatsBottomsheet(roomInfo)
        }
    }

}