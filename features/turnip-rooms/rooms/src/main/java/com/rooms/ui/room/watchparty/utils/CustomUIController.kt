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
import com.rooms.util.AudioRoomCommonUtils.getElapsedSecondsFromEpoc
import gg.turnip.realtime.firebaseDatabase.data.WatchPartyPlayerInfo
import com.turnipstyle.util.RandomUtils.getMinutesFromSeconds
import gg.turnip.realtime.firebaseDatabase.data.PlayerStatus
import kotlin.math.abs

private const val TOLERANCE_SEEK = 2

class CustomUIController(
    private val context: Context,
    private val playerUi: View,
    private val youTubePlayerView: YouTubePlayerView,
    private val allowUpdate : Boolean,
    private val actions : VideoCustomActions,
    private val lifecycle: Lifecycle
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
    private var hostPauseUi : View? = null

    private var forward10 : View? = null
    private var backwards10 : View? = null

    private var videoDuration : String? = null

    //whether user is touching the seekbar
    private var seekbarActive = false
    private var currentVideo : String? = null

    private var syncedPlayerInfo : WatchPartyPlayerInfo? = null
    private var pendingSyncInfo : WatchPartyPlayerInfo? = null

    private var youTubePlayer : YouTubePlayer? = null

    private var isReady = false

    private var toPlayOnReady : (() -> Unit)? = null

    private fun initViews(playerUi: View) {
        panel = playerUi.findViewById(R.id.panel)
        progressbar = playerUi.findViewById(R.id.progressbar)
        videoCurrentTimeTextView = playerUi.findViewById(R.id.video_current_progress)
        playPauseButton = playerUi.findViewById(R.id.toggle_play_pause)
        val enterExitFullscreenButton = playerUi.findViewById<ImageView>(R.id.full_screen_toggle)
        playPauseButton?.setOnClickListener { actionTogglePlay(
            playerTracker.state != PlayerState.PLAYING,
            true
        ) }
        enterExitFullscreenButton.setOnClickListener {
            requestOrientationChange()
        }

        progressSeekbar = playerUi.findViewById(R.id.player_seekbar)
        audioSeekbar = playerUi.findViewById(R.id.audio_seekbar)
        controlsView = playerUi.findViewById(R.id.youtube_controls_container)
        hostPauseUi = playerUi.findViewById(R.id.host_paused_ui)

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

    private fun requestOrientationChange() {
        actions.requestOrientationChange()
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
                    if (progress == 1 && syncedPlayerInfo == null) {
                        onActionChangeState(WatchPartyPlayerInfo(getStatusForUpdate(isPlaying()), progress.toLong(),System.currentTimeMillis()))
                    }
                }

                override fun onStartTrackingTouch(seekBar: SeekBar?) {
                    seekbarActive = true
                }

                override fun onStopTrackingTouch(seekBar: SeekBar?) {
                    val progress = seekBar!!.progress
                    Log.d(TAG, "onStopTrackingTouch: $progress")
                    onActionChangeState(WatchPartyPlayerInfo(getStatusForUpdate(isPlaying()), progress.toLong(),System.currentTimeMillis()))
                    seekbarActive = false
                }
            })
        } else {
            progressSeekbar?.visibility = View.GONE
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
                youTubePlayer?.setVolume(progress)
            }

        })
    }

    private fun rewind10sec() {
        onActionChangeState(WatchPartyPlayerInfo(getStatusForUpdate(isPlaying()),
            (progressSeekbar!!.progress - 10).toLong(),System.currentTimeMillis()))
    }

    private fun forward10sec() {
        onActionChangeState(WatchPartyPlayerInfo(getStatusForUpdate(isPlaying()),
            (progressSeekbar!!.progress + 10).toLong(),System.currentTimeMillis()))
    }

    fun toggleFullScreen() {
        if (fullscreen) youTubePlayerView.exitFullScreen() else youTubePlayerView.enterFullScreen()
        fullscreen = !fullscreen
    }

    private fun actionTogglePlay(play: Boolean, syncToDB: Boolean) {
        Log.d(TAG, "actionTogglePlay: ")
        if (play) {
            youTubePlayer?.play()
        } else {
            youTubePlayer?.pause()
        }
        if (syncToDB) {
            onActionChangeState(WatchPartyPlayerInfo(getStatusForUpdate(play),playerTracker.currentSecond.toLong() ,System.currentTimeMillis()))
        }
    }

    private fun onActionChangeState(watchPartyPlayerInfo: WatchPartyPlayerInfo) {
        Log.d(TAG, "onActionChangeState: $watchPartyPlayerInfo trackerState : ${playerTracker.state}")
        if (allowUpdate && shouldSync(watchPartyPlayerInfo)) {
            syncedPlayerInfo = watchPartyPlayerInfo
            actions.onPlayerStateUpdate(watchPartyPlayerInfo)
        }
    }

    private fun shouldSync(watchPartyPlayerInfo: WatchPartyPlayerInfo): Boolean {
        return watchPartyPlayerInfo.status != syncedPlayerInfo?.status ||
                abs(abs(watchPartyPlayerInfo.seek - syncedPlayerInfo!!.seek) - abs(watchPartyPlayerInfo.updateTimeStamp - syncedPlayerInfo!!.updateTimeStamp)/1000)  > TOLERANCE_SEEK
               
    }

    override fun onReady(youTubePlayer: YouTubePlayer) {
        isReady = true
        Log.d(TAG, "onReady: ")
        this.youTubePlayer = youTubePlayer
        youTubePlayer.addListener(playerTracker)
        youTubePlayerView.addFullScreenListener(this)
        progressbar?.visibility = View.GONE

        toPlayOnReady?.let {
            it()
            toPlayOnReady = null
        }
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
                if (allowUpdate) {
                    playPauseButton?.isSelected = false
                } else {
                    hostPauseUi?.visibility = View.GONE
                }
                checkSyncState()
            }
            PlayerState.PAUSED -> {
                if (allowUpdate) {
                    playPauseButton?.isSelected = true
                } else {
                    hostPauseUi?.visibility = View.VISIBLE
                }
                checkSyncState()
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
        Log.d(TAG, "checkSyncState: ")
        if (pendingSyncInfo != null) {
            updateToState(pendingSyncInfo!!)
            pendingSyncInfo = null
        } else if (syncedPlayerInfo != null){
            syncPlayPause(syncedPlayerInfo!!)
        }

    }

    @SuppressLint("SetTextI18n")
    override fun onCurrentSecond(youTubePlayer: YouTubePlayer, second: Float) {
        videoCurrentTimeTextView!!.text = context.getString(R.string.video_progress, getMinutesFromSeconds(second),videoDuration)
        if (seekbarActive.not()) {
            progressSeekbar?.progress = second.toInt()
        }
    }

    private fun getStatusForUpdate(play: Boolean) = if (play) PlayerStatus.PLAYING.status else PlayerStatus.PAUSED.status

    @SuppressLint("SetTextI18n")
    override fun onVideoDuration(youTubePlayer: YouTubePlayer, duration: Float) {
        videoDuration = if (duration == 3600.0f) {
            ""
        } else {
            "/ ${getMinutesFromSeconds(duration)}"
        }
        progressSeekbar?.max = duration.toInt()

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
        Log.d(TAG, "resumeIfPaused: ")
        if ( currentVideo != null && playerTracker.state == PlayerState.PAUSED) {
            youTubePlayer?.play()
            syncedPlayerInfo?.let {
                updateToState(it)
            }
        }
    }

    fun isPlaying() = playerTracker.state == PlayerState.PLAYING

    fun onVideoEnd() {
        currentVideo = null
        toPlayOnReady = null
        syncedPlayerInfo = null
        youTubePlayer?.pause()
        youTubePlayer?.removeListener(this)
    }

    fun onDestroy() {
        youTubePlayerView.release()
    }

    fun playVideoOnReady(
        videoId: String,
        playerInfo: WatchPartyPlayerInfo?
    ) {
        Log.d(TAG, "playVideoOnReady: $videoId")
        syncedPlayerInfo = playerInfo

        if (isReady) {
            playVideo(videoId, playerInfo)
        } else {
            toPlayOnReady = { playVideo(videoId, playerInfo) }
            youTubePlayerView.initialize(this, true)
            youTubePlayerView
        }
    }

    private fun playVideo(
        videoId: String,
        playerInfo: WatchPartyPlayerInfo?
    ) {
        Log.d(TAG, "playVideo: current state ${lifecycle.currentState} $playerInfo")
        youTubePlayer?.addListener(this)

        if (playerInfo != null) {
            val sameVideo = currentVideo == videoId
            if (sameVideo.not()) {
                play(videoId, playerInfo.seek + getElapsedSecondsFromEpoc(playerInfo.updateTimeStamp))
            }
            if (playerTracker.state == PlayerState.PLAYING || playerTracker.state == PlayerState.PAUSED) {
                updateToState(playerInfo)
            } else {
                pendingSyncInfo = playerInfo
            }
        } else {
            play(videoId,0)
        }
    }

    private fun play(
        videoId: String,
        startWith: Long
    ) {
        Log.d(TAG, "play: start $startWith")
        currentVideo = videoId
        youTubePlayer?.loadOrCueVideo(lifecycle, videoId, startWith.toFloat())
    }

    private fun updateToState(playerInfo: WatchPartyPlayerInfo) {
        Log.d(TAG, "updateToState: current = ${playerTracker.state}  infoState = ${playerInfo.status}")


        val diff =  getElapsedSecondsFromEpoc(playerInfo.updateTimeStamp).toInt()
        val seekTime : Int= playerInfo.seek.toInt() + diff
        if (abs(playerTracker.currentSecond - seekTime) > TOLERANCE_SEEK) {
            Log.d(TAG, "updateToState: seeking $seekTime  elapsed $diff")
            youTubePlayer?.seekTo(seekTime.toFloat() + 1)
        } else {
            Log.d(TAG, "updateToState: not needed $seekTime  elapsed $diff")
        }
        syncPlayPause(playerInfo)
    }

    private fun syncPlayPause(playerInfo: WatchPartyPlayerInfo) {
        if (playerInfo.status == PlayerStatus.PLAYING.status && (playerTracker.state == PlayerState.PAUSED || playerTracker.state == PlayerState.BUFFERING)) {
            actionTogglePlay(play = true, syncToDB = false)
        } else if (playerInfo.status == PlayerStatus.PAUSED.status && (playerTracker.state == PlayerState.PLAYING || playerTracker.state == PlayerState.BUFFERING)) {
            actionTogglePlay(play = false, syncToDB = false)
        }
    }


    init {
        initViews(playerUi)
    }

    companion object {
        const val TAG = "CustomUiController"
    }

    interface VideoCustomActions {
        fun onCloseVideo()
        fun onPlayerStateUpdate(playerInfo : WatchPartyPlayerInfo)
        fun requestOrientationChange()
    }
}
