package com.rooms.ui.room.container

import android.os.Bundle
import android.os.Handler
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import androidx.viewpager2.widget.ViewPager2
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.rooms_ui.R
import com.rooms.network.data.roomdetails.RoomInfo
import com.rooms.ui.BaseNavFragment
import com.rooms.ui.room.details.RoomDetailsArgs
import kotlinx.android.synthetic.main.fragment_room_details_container.*

class RoomDetailsContainerFragment : BaseNavFragment() {

    val navArgs: RoomDetailsContainerFragmentArgs by navArgs()

    private val roomContainerViewModel: RoomDetailsContainerViewModel by viewModels(ownerProducer = { this })

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_room_details_container, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        back_icon.setOnClickListener { onBackPressed() }

        val adapter = ContainerFragmentPagerAdapter(this)
        adapter.setRoomDetailsArgs(
            RoomDetailsArgs(
                navArgs.channelName,
                navArgs.channelKey,
                navArgs.roomID,
                navArgs.thumbnail,
                navArgs.token
            )
        )

        viewPager.adapter = adapter
        viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                when (position) {
                    0 -> showAudioLobbyView()
                    1 -> showChatView()
                }

            }

        })
        initHeaderView()

        chat.setOnClickListener {
            viewPager.currentItem = 1

        }
        audio_lobby.setOnClickListener {
            viewPager.currentItem = 0
        }

        fetchRoomDetails()

    }

    private fun initHeaderView() {
        member_count.text = "0"
        channel_name.text = navArgs.channelName
        Glide.with(this).load(navArgs.thumbnail)
            .transform(CenterCrop(), RoundedCorners(28))
            .error(
                Glide.with(this).load(R.drawable.ic_placeholder_room_club)
                    .transform(CenterCrop(), RoundedCorners(28))
            )
            .into(profile_icon)
    }

    private fun fetchRoomDetails() {
        if (isAdded) {
            roomContainerViewModel.getRoomDetails(navArgs.roomID, requireActivity())
        }
    }

    fun updateHeaderView(roomInfo: RoomInfo?) {
        member_count.text =
            roomInfo?.memberCount.toString()
        channel_name.text = roomInfo?.name
        club_name.text = roomInfo?.club?.name
    }

    fun showAudioLobbyView() {
        chat_highlighter.isEnabled = false
        chat_text.isSelected = false
        audio_lobby_highlighter.isEnabled = true
        audio_lobby_text.isSelected = true
    }

    fun showChatView() {
        chat_highlighter.isEnabled = true
        chat_text.isSelected = true
        audio_lobby_highlighter.isEnabled = false
        audio_lobby_text.isSelected = false
    }


}