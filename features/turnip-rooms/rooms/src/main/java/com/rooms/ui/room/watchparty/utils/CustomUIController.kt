package com.rooms.ui.room.watchparty.utils

import android.annotation.SuppressLint
import android.content.Context
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.SeekBar
import android.widget.TextView
import androidx.lifecycle.Lifecycle
import com.example.rooms_ui.R
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.PlayerConstants.PlayerState
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.YouTubePlayerFullScreenListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.utils.YouTubePlayerTracker
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.utils.loadOrCueVideo
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView
import gg.turnip.realtime.firebaseDatabase.data.WatchPartyPlayerInfo
import com.turnipstyle.util.RandomUtils.getMinutesFromSeconds
import gg.turnip.realtime.firebaseDatabase.data.PlayerStatus
import kotlin.math.abs
import kotlin.math.max

private const val TOLERANCE_SEEK = 2

class CustomUIController(
    private val context: Context,
    private val playerUi: View,
    private val youTubePlayer: YouTubePlayer,
    private val youTubePlayerView: YouTubePlayerView,
    private val allowUpdate : Boolean,
    private val actions : VideoCustomActions
) :
    AbstractYouTubePlayerListener(), YouTubePlayerFullScreenListener {
    // panel is used to intercept clicks on the WebView, I don't want the user to be able to click the WebView directly.
    private var panel: View? = null
    private var progressbar: View? = null
    private var playPauseButton: ImageView? = null
    private var videoCurrentTimeTextView: TextView? = null
    private var progressSeekbar : SeekBar? = null
    private var audioSeekbar : SeekBar? = null
    private val playerTracker: YouTubePlayerTracker = YouTubePlayerTracker()
    private var fullscreen = false
    private var controlsView : View? = null

    private var forward10 : View? = null
    private var backwards10 : View? = null

    private var videoDuration : String? = null
    private var seekbarActive = false
    private var currentVideo : String? = null

    private var syncedPlayerInfo : WatchPartyPlayerInfo? = null
    private var pendingSyncInfo : WatchPartyPlayerInfo? = null

    private fun initViews(playerUi: View) {
        panel = playerUi.findViewById(R.id.panel)
        progressbar = playerUi.findViewById(R.id.progressbar)
        videoCurrentTimeTextView = playerUi.findViewById(R.id.video_current_progress)
        playPauseButton = playerUi.findViewById(R.id.toggle_play_pause)
        val enterExitFullscreenButton = playerUi.findViewById<ImageView>(R.id.full_screen_toggle)
        playPauseButton?.setOnClickListener { onPlayToggle(playerTracker.state != PlayerState.PLAYING) }
        enterExitFullscreenButton.setOnClickListener { toggleFullScreen() }

        progressSeekbar = playerUi.findViewById(R.id.player_seekbar)
        audioSeekbar = playerUi.findViewById(R.id.audio_seekbar)
        controlsView = playerUi.findViewById(R.id.youtube_controls_container)

        forward10 = playerUi.findViewById(R.id.go_forwards)
        backwards10 = playerUi.findViewById(R.id.go_backwards)
        setUpActions()
        playerUi.findViewById<View>(R.id.speaker_control).setOnClickListener { toggleSpeakerSeekbar() }

        panel?.setOnClickListener {
            controlsView?.let {
                audioSeekbar?.visibility = View.GONE
                it.visibility = if (it.visibility == View.GONE) View.VISIBLE else View.GONE
            }
        }
    }

    private fun setUpActions() {
        setUpSeekBars()
        val closeButton = playerUi.findViewById<View>(R.id.close_video)
        if (allowUpdate) {
            forward10?.setOnClickListener { forward10sec() }
            backwards10?.setOnClickListener { rewind10sec() }
            closeButton.setOnClickListener {
                actions.onCloseVideo()
            }
        } else {
            forward10?.visibility = View.GONE
            backwards10?.visibility = View.GONE
            playPauseButton?.visibility = View.GONE
            closeButton.visibility = View.GONE
        }

    }

    private fun toggleSpeakerSeekbar() {
        audioSeekbar?.let {
            it.visibility = if (it.visibility == View.VISIBLE) View.GONE else View.VISIBLE
        }
    }

    private fun setUpSeekBars() {
        if (allowUpdate) {
            progressSeekbar?.visibility = View.VISIBLE
            progressSeekbar?.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    //
                }

                override fun onStartTrackingTouch(seekBar: SeekBar?) {
                    seekbarActive = true
                }

                override fun onStopTrackingTouch(seekBar: SeekBar?) {
                    val progress = seekBar!!.progress
                    youTubePlayer.seekTo(progress.toFloat())
                    seekbarActive = false

                }
            })
        }

        audioSeekbar?.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                //
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {
                //
            }

            override fun onStopTrackingTouch(seekBar: SeekBar?) {
                val progress = seekBar!!.progress
                youTubePlayer.setVolume(progress)
            }

        })
    }

    private fun rewind10sec() {
        youTubePlayer.seekTo(progressSeekbar!!.progress.toFloat() - 10)
    }

    private fun forward10sec() {
        youTubePlayer.seekTo(progressSeekbar!!.progress.toFloat() + 10)
    }

    private fun toggleFullScreen() {
        if (fullscreen) youTubePlayerView.exitFullScreen() else youTubePlayerView.enterFullScreen()
        fullscreen = !fullscreen
    }

    private fun onPlayToggle(play : Boolean) {
        if(play) {
            youTubePlayer.play()
        } else {
            youTubePlayer.pause()
        }
    }

    private fun onChangeState(watchPartyPlayerInfo: WatchPartyPlayerInfo) {
        if (allowUpdate && shouldSync(watchPartyPlayerInfo)) {
            syncedPlayerInfo = watchPartyPlayerInfo
            actions.onPlayerStateUpdate(watchPartyPlayerInfo)
        }
    }

    private fun shouldSync(watchPartyPlayerInfo: WatchPartyPlayerInfo): Boolean {
        return watchPartyPlayerInfo.status != syncedPlayerInfo?.status ||

                (abs(watchPartyPlayerInfo.seek - syncedPlayerInfo!!.seek)) >
                TOLERANCE_SEEK + (watchPartyPlayerInfo.updateTimeStamp - syncedPlayerInfo!!.updateTimeStamp)/1000
    }

    override fun onReady(youTubePlayer: YouTubePlayer) {
        progressbar?.visibility = View.GONE
    }

    override fun onStateChange(youTubePlayer: YouTubePlayer, state: PlayerState) {
        //panel?.setBackgroundColor(ContextCompat.getColor(context, R.color.transparent))

        Log.d(TAG, "onStateChange: ${state.name}")
        when (state) {
             PlayerState.BUFFERING -> {
                 //progressbar?.visibility = View.VISIBLE
             }
            PlayerState.ENDED -> {
            }
            PlayerState.PLAYING -> {
                progressbar?.visibility = View.GONE
                playPauseButton?.isSelected = false
                checkSyncState()
                onChangeState(WatchPartyPlayerInfo(PlayerStatus.PLAYING.name,playerTracker.currentSecond.toLong() ,System.currentTimeMillis()))
            }
            PlayerState.PAUSED -> {
                playPauseButton?.isSelected = true
                checkSyncState()
                onChangeState(WatchPartyPlayerInfo(PlayerStatus.PAUSED.name,playerTracker.currentSecond.toLong() ,System.currentTimeMillis()))
            }
            PlayerState.UNKNOWN -> {

            }
            PlayerState.UNSTARTED -> {

            }
            PlayerState.VIDEO_CUED -> {

            }
        }
    }

    private fun checkSyncState() {
        pendingSyncInfo?.let {
            if (allowUpdate) {
                if (it.seek > playerTracker.currentSecond) {
                    updateToState(it)
                }
                return
            }
            updateToState(it)
            pendingSyncInfo = null
        }
    }

    @SuppressLint("SetTextI18n")
    override fun onCurrentSecond(youTubePlayer: YouTubePlayer, second: Float) {
        videoCurrentTimeTextView!!.text = context.getString(R.string.video_progress, getMinutesFromSeconds(second),videoDuration)
        if (seekbarActive.not()) {
            progressSeekbar?.progress = second.toInt()
        }
        onChangeState(WatchPartyPlayerInfo(if (isPlaying()) PlayerStatus.PLAYING.name else PlayerStatus.PAUSED.name,
            second.toLong(),System.currentTimeMillis()))
    }

    @SuppressLint("SetTextI18n")
    override fun onVideoDuration(youTubePlayer: YouTubePlayer, duration: Float) {
        if (duration == 3600.0f) {
            videoDuration = ""
            progressSeekbar?.max = duration.toInt()
        } else {
            videoDuration = "/ ${getMinutesFromSeconds(duration)}"
            progressSeekbar?.max = duration.toInt()
        }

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

    fun resumeIfPaused() {
        if (playerTracker.state == PlayerState.PAUSED) {
            youTubePlayer.play()
        }
    }

    fun isPlaying() = playerTracker.state == PlayerState.PLAYING

    fun onVideoEnd() {
        youTubePlayerView.release()
    }

    fun isVideoPlaying() : Boolean = playerTracker.state == PlayerState.PLAYING || playerTracker.state == PlayerState.ENDED

    fun onStreamEnd() {
    }

    fun playVideo(
        lifecycle: Lifecycle,
        videoId: String,
        startSeconds: Float,
        playerInfo: WatchPartyPlayerInfo?
    ) {
        if (playerInfo != null) {
            val sameVideo = currentVideo == videoId
            if (sameVideo.not()) {
                play(videoId, lifecycle, startSeconds)
            }
            if (playerTracker.state == PlayerState.PLAYING || playerTracker.state == PlayerState.PAUSED) {
                updateToState(playerInfo)
            } else {
                pendingSyncInfo = playerInfo
            }
        } else {
            play(videoId, lifecycle, startSeconds)
        }
    }

    private fun play(
        videoId: String,
        lifecycle: Lifecycle,
        startSeconds: Float
    ) {
        currentVideo = videoId
        youTubePlayer.loadOrCueVideo(lifecycle, videoId, startSeconds)
    }

    private fun updateToState(playerInfo: WatchPartyPlayerInfo) {
        val seekTime = playerInfo.seek + (System.currentTimeMillis() - playerInfo.updateTimeStamp)/1000
        if (abs(playerTracker.currentSecond - seekTime) > TOLERANCE_SEEK) {
            youTubePlayer.seekTo(seekTime.toFloat() + 1)
        }

        Log.d(TAG, "updateToState: current = ${playerTracker.state}  infoState = ${playerInfo.status}")
        onPlayToggle(playerInfo.status != PlayerStatus.PAUSED.name)
    }

    init {
        initViews(playerUi)
        youTubePlayer.addListener(playerTracker)
        youTubePlayerView.enableBackgroundPlayback(false)
    }

    companion object {
        const val TAG = "CustomUiController"
    }

    interface VideoCustomActions {
        fun onCloseVideo()
        fun onPlayerStateUpdate(playerInfo : WatchPartyPlayerInfo)
    }
}
