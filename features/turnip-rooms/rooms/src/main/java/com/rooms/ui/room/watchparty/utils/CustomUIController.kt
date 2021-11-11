package com.rooms.ui.room.watchparty.utils

import android.annotation.SuppressLint
import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import com.example.rooms_ui.R
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.PlayerConstants.PlayerState
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.YouTubePlayerFullScreenListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.utils.YouTubePlayerTracker
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView

internal class CustomUIController(
    private val context: Context,
    private val playerUi: View,
    private val youTubePlayer: YouTubePlayer,
    private val youTubePlayerView: YouTubePlayerView
) :
    AbstractYouTubePlayerListener(), YouTubePlayerFullScreenListener {
    // panel is used to intercept clicks on the WebView, I don't want the user to be able to click the WebView directly.
    private var panel: View? = null
    private var progressbar: View? = null
    private var playPauseButton: ImageView? = null
    private var videoCurrentTimeTextView: TextView? = null
    private val playerTracker: YouTubePlayerTracker = YouTubePlayerTracker()
    private var fullscreen = false

    private var videoDuration : String? = null


    private fun initViews(playerUi: View) {
        panel = playerUi.findViewById(R.id.panel)
        progressbar = playerUi.findViewById(R.id.progressbar)
        videoCurrentTimeTextView = playerUi.findViewById(R.id.video_current_progress)
        playPauseButton = playerUi.findViewById(R.id.toggle_play_pause)
        val enterExitFullscreenButton = playerUi.findViewById<ImageView>(R.id.full_screen_toggle)
        playPauseButton?.setOnClickListener { onPlayToggle() }
        enterExitFullscreenButton.setOnClickListener { toggleFullScreen() }
    }

    private fun toggleFullScreen() {
        if (fullscreen) youTubePlayerView.exitFullScreen() else youTubePlayerView.enterFullScreen()
        fullscreen = !fullscreen
    }

    private fun onPlayToggle() {
        if (playerTracker.state == PlayerState.PLAYING)  {
            youTubePlayer.pause()
        } else  {
            youTubePlayer.play()
        }
    }

    override fun onReady(youTubePlayer: YouTubePlayer) {
        progressbar?.visibility = View.GONE
    }

    override fun onStateChange(youTubePlayer: YouTubePlayer, state: PlayerState) {
        //panel?.setBackgroundColor(ContextCompat.getColor(context, R.color.transparent))

        when (state) {
             PlayerState.BUFFERING -> {
                 //progressbar?.visibility = View.VISIBLE
             }
            PlayerState.ENDED -> {
            }
            PlayerState.PLAYING -> {
                progressbar?.visibility = View.GONE
                playPauseButton?.isSelected = false
            }
            PlayerState.PAUSED -> {
                playPauseButton?.isSelected = true
            }
            PlayerState.UNKNOWN -> {

            }
            PlayerState.UNSTARTED -> {

            }
            PlayerState.VIDEO_CUED -> {

            }
        }
    }

    @SuppressLint("SetTextI18n")
    override fun onCurrentSecond(youTubePlayer: YouTubePlayer, second: Float) {
        videoCurrentTimeTextView!!.text = context.getString(R.string.video_progress,String.format("%.02f", second/60),videoDuration)
    }

    @SuppressLint("SetTextI18n")
    override fun onVideoDuration(youTubePlayer: YouTubePlayer, duration: Float) {
        videoDuration = String.format("%.02f", duration/60)
    }

    override fun onYouTubePlayerEnterFullScreen() {
        val viewParams = playerUi.layoutParams
        viewParams.height = ViewGroup.LayoutParams.MATCH_PARENT
        viewParams.width = ViewGroup.LayoutParams.MATCH_PARENT
        playerUi.layoutParams = viewParams
    }

    override fun onYouTubePlayerExitFullScreen() {
        val viewParams = playerUi.layoutParams
        viewParams.height = ViewGroup.LayoutParams.WRAP_CONTENT
        viewParams.width = ViewGroup.LayoutParams.MATCH_PARENT
        playerUi.layoutParams = viewParams
    }

    init {
        youTubePlayer.addListener(playerTracker)
        initViews(playerUi)
    }
}
