package com.rooms.ui.widget.zapView

import android.content.Context
import android.net.Uri
import android.os.Build
import android.util.AttributeSet
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import androidx.databinding.DataBindingUtil
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.TpParentZapViewBinding
import com.google.android.exoplayer2.*
import com.google.android.exoplayer2.source.ProgressiveMediaSource
import com.google.android.exoplayer2.source.TrackGroupArray
import com.google.android.exoplayer2.trackselection.TrackSelectionArray
import com.google.android.exoplayer2.ui.PlayerView
import com.google.android.exoplayer2.upstream.DefaultDataSourceFactory
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.database.DataSnapshot
import com.rooms.network.data.zap2.ParentZapDetails
import com.rooms.network.data.zap2.ZapBackCountDetails
import com.rooms.network.data.zap2.ZapDetails
import com.rooms.util.DateTimeUtil
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.realtime.TurnipRealTimeApi
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Prefs
import kotlinx.android.synthetic.main.tp_parent_zap_view.view.*

class TurnipParentZapView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = gg.turnip.chat.ui.R.attr.sb_message_user_style
) : TurnipZapBaseView(context, attrs, defStyle) {

    private val binding: TpParentZapViewBinding
    private var parentZapDetails : ParentZapDetails? = null
    private var originalZapVideoPlayer: SimpleExoPlayer? = null

    val originalPlayerEventListener =  object : Player.EventListener {
        override fun onTimelineChanged(timeline: Timeline, manifest: Any?, reason: Int) {}
        override fun onTracksChanged(
            trackGroups: TrackGroupArray,
            trackSelections: TrackSelectionArray
        ) {
        }

        override fun onLoadingChanged(isLoading: Boolean) {}
        override fun onPlayerStateChanged(playWhenReady: Boolean, playbackState: Int) {
            when (playbackState) {
                Player.STATE_BUFFERING -> {
//                    if (progressBar != null) {
//                        progressBar.setVisibility(VISIBLE)
//                    }
                }
                Player.STATE_ENDED -> {
//                    Log.d(
//                        com.example.exoplayer.utils.ExoPlayerRecyclerView.TAG,
//                        "onPlayerStateChanged: Video ended."
//                    )
                    originalZapVideoPlayer?.seekTo(0)
                }
                Player.STATE_IDLE -> {}
                Player.STATE_READY -> {
                    Log.e(
                        "VideoPlayer",
                        "OriginalZapVideo onPlayerStateChanged: Ready to play."
                    )
//                    if (progressBar != null) {
//                        progressBar.setVisibility(GONE)
//                    }
//                    if (!isVideoViewAdded) {
                    startShowingVideo()
//                    }
                }
                else -> {}
            }
        }

        override fun onRepeatModeChanged(repeatMode: Int) {}
        override fun onShuffleModeEnabledChanged(shuffleModeEnabled: Boolean) {}
        override fun onPlayerError(error: ExoPlaybackException) {}
        override fun onPositionDiscontinuity(reason: Int) {}
        override fun onPlaybackParametersChanged(playbackParameters: PlaybackParameters) {}
        override fun onSeekProcessed() {}
    }

    init {
        binding = DataBindingUtil.inflate(
            LayoutInflater.from(getContext()),
            R.layout.tp_parent_zap_view,
            this,
            true
        )

    }


    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
//        originalZapVideoPlayer?.playWhenReady = false
        destroyVideoPlayer()
    }


    override fun getBinding(): TpParentZapViewBinding {
        return binding
    }

    override fun getLayout(): View {
        return binding.root
    }

    private fun destroyVideoPlayer(){
//        originalZapVideoPlayer?.stop()
//        originalZapVideoPlayer?.release()
//        originalZapVideoPlayer = null
    }

    override fun drawZap(zapDetails: ZapDetails) {
        val parentZapDetails = zapDetails as ParentZapDetails
        this.parentZapDetails = parentZapDetails
        binding.name.text = parentZapDetails.userUsername
        binding.date.text =
            DateTimeUtil.getFormattedDateAndTimeAsHoursAgo(parentZapDetails.timestamp)
        Glide.with(context).load(parentZapDetails.userProfilePic)
            .circleCrop()
            .into(binding.userImage)
        if (zapDetails.userId == Prefs.getString(Constants.USER_ID))
            binding.zapOptions.visibility = View.VISIBLE
        else {
            binding.zapOptions.visibility = View.GONE
        }
        binding.zapBackCount.visibility = View.GONE
        drawOriginalZap(parentZapDetails)
        wireListeners()
        fetchZapBackCounts(zapDetails)
    }


    private fun drawOriginalZap(zapDetails: ParentZapDetails) {
        if (zapDetails.deleted == true) {
            Glide.with(context).load(R.drawable.ic_deleted_parent_zap)
                .transform(RoundedCorners(48))
                .into(binding.deletedZapView)
            binding.deletedZapView.visibility = View.VISIBLE
            binding.imageOriginalZap.visibility = View.GONE
//            binding.videoOriginalZapView.visibility = View.GONE
            binding.ThumbnailImageOriginalZapView.visibility = View.GONE
            binding.mediaContainer.visibility = View.GONE
            binding.zapBack.visibility = View.GONE
        } else {
            binding.zapBack.visibility = View.VISIBLE
            binding.deletedZapView.visibility = View.GONE
            when (zapDetails.contentType) {
                ZapContentType.IMAGE.value -> {
                    Glide.with(context).load(zapDetails.fileUrl)
                        .transform(CenterCrop(), RoundedCorners(48))
                        .into(binding.imageOriginalZap)
                    binding.imageOriginalZap.visibility = View.VISIBLE
//                    binding.videoOriginalZapView.visibility = View.GONE
                    binding.mediaContainer.visibility = View.GONE
                    binding.ThumbnailImageOriginalZapView.visibility = View.GONE
                }
                ZapContentType.VIDEO.value -> {
                    binding.ThumbnailImageOriginalZapView.visibility = View.VISIBLE
                    Glide.with(context).load(zapDetails.fileUrl)
                        .transform(CenterCrop(), RoundedCorners(48))
                        .into(binding.ThumbnailImageOriginalZapView)
//                    binding.videoOriginalZapView.visibility = View.VISIBLE
                    binding.mediaContainer.visibility = View.GONE
                    binding.ThumbnailImageOriginalZapView.visibility = View.VISIBLE
                    binding.imageOriginalZap.visibility = View.GONE
//                    initializeOriginalZapPlayer(zapDetails.fileUrl)
                }
            }

        }

    }

//    private fun initializeOriginalZapPlayer(fileUrl: String) {
//        if (originalZapVideoPlayer == null) {
//            originalZapVideoPlayer = SimpleExoPlayer.Builder(this.context).build()
//            videoOriginalZapView?.player = originalZapVideoPlayer
//            buildMediaSource(fileUrl)?.let {
//                originalZapVideoPlayer?.prepare(it)
//            }
//        }
//    }
//
//    private fun buildMediaSource(fileUrl: String): MediaSource? {
//        val dataSourceFactory = DefaultDataSourceFactory(this.context, "sample")
//        return ProgressiveMediaSource.Factory(dataSourceFactory)
//            .createMediaSource(Uri.parse(fileUrl))
//    }


    private fun wireListeners() {
        binding.zapOptions.setOnClickListener {
            if (deleteZapContainer.visibility == View.VISIBLE) {
                deleteZapContainer.visibility = View.GONE
            } else {
                deleteZapContainer.visibility = View.VISIBLE
            }
        }
    }


    private fun fetchZapBackCounts(data: ZapDetails) {
        if (data.clubId != null && data._id != null)
            TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)?.getZapBackCounts(
                clubId = data.clubId, zapId = data._id,
                zapBackCountOnCompleteListener
            )
    }

    private val zapBackCountOnCompleteListener: OnCompleteListener<DataSnapshot> =
        OnCompleteListener<DataSnapshot> { zapBackDetails ->
            try {
                zapBackDetails.result?.getValue(ZapBackCountDetails::class.java)?.let { info ->
                    if (info.zapBackCount > 0) {
                        binding.zapBackCount.visibility = View.VISIBLE
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            binding.zapBackCount.setTextAppearance(R.style.Rubik14spWhiteNormal)
                        }
                        if (info.zapBackCount == 1) {
                            binding.zapBackCount.text = " ${info.zapBackCount.toString()} zap "
                        } else {
                            binding.zapBackCount.text = " ${info.zapBackCount.toString()} zaps "
                        }
                        binding.zapBackCount.setCompoundDrawablesWithIntrinsicBounds(
                            R.drawable.ic_zap_icon_active,
                            0,
                            0,
                            0
                        )
                    }
                }
            } catch (e: java.lang.Exception) {
            }
        }

    fun removeVideoView(playerView: PlayerView){
        originalZapVideoPlayer?.removeListener(originalPlayerEventListener)
        binding.mediaContainer.removeView(playerView)
//        originalZapVideoPlayer?.playWhenReady = false
        binding.mediaContainer.visibility = View.GONE
        binding.ThumbnailImageOriginalZapView.visibility = View.VISIBLE
    }


    fun addVideoView(playerView: PlayerView, videoPlayer :SimpleExoPlayer ){
//        if(parentZapDetails?.contentType == "video"){
//            binding.mediaContainer.visibility = View.VISIBLE
//            binding.ThumbnailImageOriginalZapView.visibility = View.GONE
//        }else{
//            binding.mediaContainer.visibility = View.GONE
//            binding.imageOriginalZap.visibility = View.VISIBLE
//            binding.ThumbnailImageOriginalZapView.visibility = View.GONE
//        }
//        binding.mediaContainer.visibility = View.VISIBLE
//        binding.ThumbnailImageOriginalZapView.visibility = View.GONE
        originalZapVideoPlayer = videoPlayer
        binding.mediaContainer.addView(playerView)
        playerView.player = originalZapVideoPlayer
        val dataSourceFactory =
            DefaultDataSourceFactory(this.context, "sample")
        val fileUrl = parentZapDetails?.fileUrl
        val videoSource =
            ProgressiveMediaSource.Factory(dataSourceFactory)
                .createMediaSource(Uri.parse(fileUrl))
        originalZapVideoPlayer?.prepare(videoSource)
        originalZapVideoPlayer?.addListener(originalPlayerEventListener)
        originalZapVideoPlayer?.playWhenReady = true
    }
    fun playVideo() {
//        originalZapVideoPlayer?.playWhenReady = true
    }
     fun startShowingVideo(){
         if(parentZapDetails?.contentType == "video"){
             binding.mediaContainer.visibility = View.VISIBLE
             binding.ThumbnailImageOriginalZapView.visibility = View.GONE
         }else{
             binding.mediaContainer.visibility = View.GONE
             binding.imageOriginalZap.visibility = View.VISIBLE
             binding.ThumbnailImageOriginalZapView.visibility = View.GONE
         }
     }

    fun pauseVideo() {
//        originalZapVideoPlayer?.playWhenReady = false
    }






}