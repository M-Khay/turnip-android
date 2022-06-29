package com.rooms.ui.room.video

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Looper
import android.util.Log
import android.view.*
import android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.DialogFragment
import androidx.navigation.fragment.navArgs
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import com.example.rooms_ui.R
import com.google.android.exoplayer2.SimpleExoPlayer
import com.google.android.exoplayer2.source.MediaSource
import com.google.android.exoplayer2.source.ProgressiveMediaSource
import com.google.android.exoplayer2.upstream.DefaultDataSourceFactory
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import gg.turnip.chat.ui.data.RoomChatMessage
import gg.turnip.chat.util.DateTimeUtil
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.realtime.TurnipRealTimeApi
import gg.turnip.realtime.firebaseDatabase.data.ImageChatMessageData
import gg.turnip.realtime.firebaseDatabase.data.VideoChatMessageData
import kotlinx.android.synthetic.main.fragment_full_screen_image_preview.view.*
import kotlinx.android.synthetic.main.fragment_video_player.*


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
        initializePlayer()
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
            ?.getVideoFileMessageData(
                roomChatMessage?.roomId,
                roomChatMessage?.clubId,
                roomChatMessage?.objectKey,
                imageDataValueEventListener
            )
    }

    private val imageDataValueEventListener: ValueEventListener = object : ValueEventListener {
        override fun onDataChange(snapshot: DataSnapshot) {
            try {
                val data: VideoChatMessageData? =
                    snapshot.getValue(VideoChatMessageData::class.java)

                if(data?.caption?.isNullOrEmpty()==false) {
                    mView?.message?.text = data?.caption
                    mView?.message?.visibility = View.VISIBLE

                }


            } catch (e: Exception) {

            }
        }

        override fun onCancelled(error: DatabaseError) {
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
//            if(it==0){
//                showSystemUi()
//            }else{
                hideSystemUi()
//            }
        }
        return ProgressiveMediaSource.Factory(dataSourceFactory)
            .createMediaSource(Uri.parse(fileUri))
    }

    private fun hideSystemUi() {

//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
//            activity?.window?.setDecorFitsSystemWindows(true)
//        } else {
            // hide status bar
//            activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
//            activity?.window?.decorView?.systemUiVisibility =
//                View.SYSTEM_UI_FLAG_IMMERSIVE or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
//        }

        // Hide the status bar.
        activity?.window?.decorView?.systemUiVisibility = View.SYSTEM_UI_FLAG_FULLSCREEN
// Remember that you should never show the action bar if the
// status bar is hidden, so hide that too if necessary.
        activity?.actionBar?.hide()


    }

    private fun showSystemUi() {

//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
//            activity?.window?.setDecorFitsSystemWindows(false)
//        } else {
            // Show status bar
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
            activity?.window?.decorView?.systemUiVisibility = SYSTEM_UI_FLAG_LAYOUT_STABLE
//        }

    }

    override fun onResume() {
        super.onResume()
        videoPlayer?.playWhenReady = true
    }

    override fun onStop() {
        super.onStop()
        videoPlayer?.playWhenReady = false
        if (requireActivity().isFinishing) {
            releasePlayer()
        }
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