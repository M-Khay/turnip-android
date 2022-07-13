package com.rooms.ui.room.video

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.DialogFragment
import androidx.navigation.fragment.navArgs
import com.example.rooms_ui.R
import com.google.android.exoplayer2.SimpleExoPlayer
import com.google.android.exoplayer2.source.MediaSource
import com.google.android.exoplayer2.source.ProgressiveMediaSource
import com.google.android.exoplayer2.upstream.DefaultDataSourceFactory
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.database.DataSnapshot
import gg.turnip.chat.ui.data.RoomChatMessage
import gg.turnip.chat.util.DateTimeUtil
import gg.turnip.streamer.utils.Log
import kotlinx.android.synthetic.main.fragment_video_player.*
import kotlinx.android.synthetic.main.fragment_video_player.view.*


class VideoPlayerFragment : DialogFragment() {
    private val videoPlayerFragmentArgs: VideoPlayerFragmentArgs by navArgs()
    private var videoPlayer: SimpleExoPlayer? = null
    var mView: View? = null


    var roomChatMessage: RoomChatMessage? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        roomChatMessage = arguments?.getSerializable(ROOM_CHAT_MESSAGE) as RoomChatMessage
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.BLACK));

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        mView = inflater.inflate(R.layout.fragment_video_player, container, false)
        mView?.back_icon?.setOnClickListener {
            dismiss()
        }
        mView?.sender_name?.text = roomChatMessage?.sender
        mView?.timestamp?.text =
            DateTimeUtil.getChatMessageTimeStamp(roomChatMessage?.serverTimestamp ?: 0)

        return mView
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        (activity as AppCompatActivity?)?.supportActionBar?.hide()
        if (roomChatMessage?.message?.isNullOrEmpty() == false) {
            mView?.message?.text = roomChatMessage?.message
            mView?.message?.visibility = View.VISIBLE

        }

    }

    private val videoChatMessageData: OnCompleteListener<DataSnapshot?> =
        OnCompleteListener<DataSnapshot?> { snapshot ->
            try {
                val data: RoomChatMessage? =
                    snapshot.result?.getValue(RoomChatMessage::class.java)

                if (data?.message?.isEmpty() == false) {
                    mView?.message?.text = data.message
                    mView?.message?.visibility = View.VISIBLE

                }

            } catch (e: Exception) {

            }
        }

    private fun initializePlayer() {
        videoPlayer = SimpleExoPlayer.Builder(requireContext()).build()
        video_player_view?.player = videoPlayer
        buildMediaSource()?.let {
            videoPlayer?.prepare(it)
        }

    }


    private fun buildMediaSource(): MediaSource? {
        var fileUri = roomChatMessage?.download?.fileSavedUri
        if (fileUri == null) {
            fileUri = roomChatMessage?.objectProperties?.localUri
        }
        val dataSourceFactory = DefaultDataSourceFactory(requireContext(), "turnip")
        video_player_view.setControllerVisibilityListener {
            header.visibility = it
            message.visibility = it
        }

        return ProgressiveMediaSource.Factory(dataSourceFactory)
            .createMediaSource(Uri.parse(fileUri))
    }


    override fun onResume() {
        super.onResume()
        initializePlayer()
        videoPlayer?.playWhenReady = true
    }

    override fun onStop() {
        super.onStop()
        videoPlayer?.playWhenReady = false
        releasePlayer()
    }

    private fun releasePlayer() {
        videoPlayer?.release()
    }

    companion object {
        val ROOM_CHAT_MESSAGE = "room_chat_message"

        @JvmStatic
        fun newInstance(roomChatMessage: RoomChatMessage) =
            VideoPlayerFragment().apply {
                arguments = Bundle().apply {
                    putSerializable(ROOM_CHAT_MESSAGE, roomChatMessage)
                }

            }
    }
}