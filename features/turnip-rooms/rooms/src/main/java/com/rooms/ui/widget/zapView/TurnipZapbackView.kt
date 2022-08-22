package com.rooms.ui.widget.zapView

import android.animation.AnimatorSet
import android.animation.ValueAnimator
import android.content.Context
import android.content.res.Resources
import android.graphics.Outline
import android.graphics.Point
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewOutlineProvider
import android.view.WindowManager
import android.view.animation.AccelerateDecelerateInterpolator
import androidx.databinding.DataBindingUtil
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.TurnipZapBackViewBinding
import com.google.android.exoplayer2.*
import com.google.android.exoplayer2.source.ProgressiveMediaSource
import com.google.android.exoplayer2.source.TrackGroupArray
import com.google.android.exoplayer2.trackselection.TrackSelectionArray
import com.google.android.exoplayer2.ui.PlayerView
import com.google.android.exoplayer2.upstream.DefaultDataSourceFactory
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.database.DataSnapshot
import com.rooms.network.data.zap2.ZapBackCountDetails
import com.rooms.network.data.zap2.ZapBackDetails
import com.rooms.network.data.zap2.ZapDetails
import com.rooms.ui.views.listeners.SwipeGestureListener
import com.rooms.ui.views.listeners.SwipeListener
import com.rooms.ui.zap.AllZapListFragment
import com.rooms.util.DateTimeUtil
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.realtime.TurnipRealTimeApi
import gg.turnip.streamer.utils.Constants.USER_ID
import gg.turnip.streamer.utils.Prefs
import kotlinx.android.synthetic.main.turnip_zap_back_view.view.*

class TurnipZapbackView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = gg.turnip.chat.ui.R.attr.sb_message_user_style
) : TurnipZapBaseView(context, attrs, defStyle), SwipeListener {


    private var originalZapVideoPlayer: SimpleExoPlayer? = null
    private var zapBackVideoPlayer: SimpleExoPlayer? = null
    private var selectedZapView: Int = 0

    private var zapBackDetails: ZapBackDetails? = null
    private val binding: TurnipZapBackViewBinding = DataBindingUtil.inflate(
        LayoutInflater.from(getContext()),
        R.layout.turnip_zap_back_view,
        this,
        true
    )

    private var zapBackWidth: Int = 0
    private var originalZapWidth: Int = 0

    override fun getBinding(): TurnipZapBackViewBinding {
        return binding
    }

    override fun getLayout(): View {
        return binding.root
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
//        zapBackVideoPlayer?.playWhenReady = false
//        originalZapVideoPlayer?.playWhenReady = false
    }

    override fun drawZap(zapDetails: ZapDetails) {
        val zapBackDetails = zapDetails as ZapBackDetails
        this.zapBackDetails = zapBackDetails
        binding.name.text = zapBackDetails.userUsername
        binding.date.text = DateTimeUtil.getFormattedDateAndTimeAsHoursAgo(zapBackDetails.timestamp)
        Glide.with(context).load(zapBackDetails.userProfilePic)
            .circleCrop()
            .into(binding.userImage)
        zapBackDetails.parentZapDetails?.let {
            binding.zappedUsername.text = zapBackDetails.parentZapDetails.userUsername
            Glide.with(context).load(zapBackDetails.parentZapDetails.userProfilePic)
                .circleCrop()
                .into(binding.zappedUserImage)
        }

        if (zapBackDetails.userId == Prefs.getString(USER_ID))
            binding.zapOptions.visibility = View.VISIBLE
        else {
            binding.zapOptions.visibility = View.GONE
        }

        drawOriginalZap(zapBackDetails)
        setZapBackViewContinerDimension()
        wireClickListener(zapBackDetails)
        drawZapBack(zapBackDetails)

        binding.zapBackCount.visibility = View.GONE
        fetchZapBackCounts(zapBackDetails)
    }

    private fun drawZapBack(zapBackDetails: ZapBackDetails) {
        if (zapBackDetails.deleted == true) {
            Glide.with(context).load(R.drawable.ic_deleted_zap_back)
                .transform(RoundedCorners(48))
                .into(binding.ImageZapBackView)
            binding.postZapBack.visibility = View.GONE

        } else {
            when (zapBackDetails.contentType) {
                ZapContentType.IMAGE.value -> {
                    binding.ImageZapBackView.visibility = View.VISIBLE
                    binding.VideoZapBackView.visibility = View.GONE
                    binding.ThumbnailImageZapBackView.visibility = View.GONE
                    Glide.with(context).load(zapBackDetails.fileThumbnailUrl)
                        .transform(CenterCrop(), RoundedCorners(48))
                        .into(binding.ImageZapBackView)

                    Glide.with(context).load(zapBackDetails.fileUrl)
                        .transform(CenterCrop(), RoundedCorners(48))
                        .into(binding.ImageZapBackView)
                }
                ZapContentType.VIDEO.value -> {
                    binding.VideoZapBackView.visibility = View.GONE
                    binding.ImageZapBackView.visibility = View.GONE
                    binding.ThumbnailImageZapBackView.visibility = View.VISIBLE
                    Glide.with(context).load(zapBackDetails.fileUrl)
                        .transform(CenterCrop(), RoundedCorners(48))
                        .into(binding.ThumbnailImageZapBackView)
//                    initializeZapBackPlayer(zapBackDetails.fileUrl)
//                    zapBackVideoPlayer?.playWhenReady = true
                }
            }

            binding.postZapBack.visibility = View.VISIBLE
        }
    }

    private fun drawOriginalZap(zapBackDetails: ZapBackDetails) {
        if (zapBackDetails.parentZapDetails.deleted == true) {
            Glide.with(context).load(R.drawable.ic_deleted_zap_back)
                .transform(RoundedCorners(48))
                .into(binding.imageOriginalZap)
        } else {
            when (zapBackDetails.parentZapDetails.contentType) {
                ZapContentType.IMAGE.value -> {
                    binding.VideoOriginalView.visibility = View.GONE
                    binding.ThumbnailImageOriginalZapView.visibility = View.GONE
                    binding.imageOriginalZap.visibility = View.VISIBLE
                    Glide.with(context).load(zapBackDetails.parentZapDetails.fileUrl)
                        .transform(CenterCrop(), RoundedCorners(48))
                        .into(binding.imageOriginalZap)
                }
                ZapContentType.VIDEO.value -> {
                    Glide.with(context).load(zapBackDetails.parentZapDetails.fileUrl)
                        .transform(CenterCrop(), RoundedCorners(48))
                        .into(binding.ThumbnailImageOriginalZapView)
                    binding.ThumbnailImageOriginalZapView.visibility = View.VISIBLE
                    binding.VideoOriginalView.visibility = View.GONE
                    binding.imageOriginalZap.visibility = View.GONE
//                    initializeOriginalZapPlayer(zapBackDetails.parentZapDetails.fileUrl)
//                        originalZapVideoPlayer?.playWhenReady = true
                }
            }

        }
    }

    private fun wireClickListener(zapBackDetails: ZapBackDetails) {
        zapImageContainer.setOnTouchListener(SwipeGestureListener(this))
        zapBackContainer.setOnTouchListener(SwipeGestureListener(this))
        originZapContainer.setOnTouchListener(SwipeGestureListener(this))

//        ThumbnailImageZapBackView.setOnClickListener {
//            pauseVideo()
//            selectedZapView = ZAP_BACK_SELECTED
//            playVideo()
//            val zapBackNewlength = zapBackWidth
//            val zapNewlength = originalZapWidth
//
//            slideView(it, it.layoutParams.width, zapBackNewlength.toInt())
//            slideView(VideoZapBackView, VideoZapBackView.layoutParams.width, zapBackNewlength.toInt())
//
//            slideView(imageOriginalZap, imageOriginalZap.layoutParams.width, zapNewlength.toInt())
//            slideView(ThumbnailImageOriginalZapView, ThumbnailImageOriginalZapView.layoutParams.width, zapNewlength.toInt())
//            slideView(VideoOriginalView, VideoOriginalView.layoutParams.width, zapNewlength.toInt())
//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
//                zapBackContainer.elevation = 2f
//                originZapContainer.elevation = 1f
//            }
//            binding.viewOriginalZap.visibility = View.GONE
//        }
//
//        ThumbnailImageOriginalZapView.setOnClickListener {
//            pauseVideo()
//            selectedZapView = ORIGINAL_ZAP_SELECTED
//            playVideo()
//            Handler(
//                Looper.getMainLooper()
//            ).postDelayed({
//                if (it.layoutParams.height > originalZapWidth - 10 && zapBackDetails.parentZapDetails.deleted == false) {
//                    binding.viewOriginalZap.visibility = View.VISIBLE
//                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
//                        binding.viewOriginalZap.elevation = 5f
//                    }
//                }
//            }, 1000)
//            val zapBackNewlength = zapBackWidth
//            val zapNewlength = originalZapWidth
//
//            slideView(it, it.layoutParams.width, zapBackNewlength.toInt())
//            slideView(VideoOriginalView, VideoOriginalView.layoutParams.width, zapBackNewlength.toInt())
//
//            slideView(ImageZapBackView, ImageZapBackView.layoutParams.width, zapNewlength.toInt())
//            slideView(ThumbnailImageZapBackView, ThumbnailImageZapBackView.layoutParams.width, zapNewlength.toInt())
//            slideView(VideoZapBackView, VideoZapBackView.layoutParams.width, zapNewlength.toInt())
//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
//                originZapContainer.elevation = 2f
//                zapBackContainer.elevation = 1f
//            }
//        }
//        ImageZapBackView.setOnClickListener {
//            pauseVideo()
//            selectedZapView = ZAP_BACK_SELECTED
//            val zapBackNewlength = zapBackWidth
//            val zapNewlength = originalZapWidth
//
//            slideView(it, it.layoutParams.width, zapBackNewlength.toInt())
//
//            slideView(imageOriginalZap, imageOriginalZap.layoutParams.width, zapNewlength.toInt())
//            slideView(VideoOriginalView, VideoOriginalView.layoutParams.width, zapNewlength.toInt())
//            slideView(ThumbnailImageOriginalZapView, VideoOriginalView.layoutParams.width, zapNewlength.toInt())
//
//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
//                zapBackContainer.elevation = 2f
//                originZapContainer.elevation = 1f
//            }
//            binding.viewOriginalZap.visibility = View.GONE
//        }
//
//        VideoZapBackView.setOnClickListener {
//            pauseVideo()
//            selectedZapView = ZAP_BACK_SELECTED
//            playVideo()
//            val zapBackNewlength = zapBackWidth
//            val zapNewlength = originalZapWidth
//            slideView(it, it.layoutParams.width, zapBackNewlength.toInt())
//            slideView(ThumbnailImageZapBackView, ThumbnailImageZapBackView.layoutParams.width, zapBackNewlength.toInt())
//
//            slideView(imageOriginalZap, imageOriginalZap.layoutParams.width, zapNewlength.toInt())
//            slideView(ThumbnailImageOriginalZapView, imageOriginalZap.layoutParams.width, zapNewlength.toInt())
//            slideView(VideoOriginalView, VideoOriginalView.layoutParams.width, zapNewlength.toInt())
//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
//                zapBackContainer.elevation = 2f
//                originZapContainer.elevation = 1f
//            }
//            binding.viewOriginalZap.visibility = View.GONE
//        }
//
//        imageOriginalZap.setOnClickListener {
//            pauseVideo()
//            selectedZapView = ORIGINAL_ZAP_SELECTED
//            Handler(
//                Looper.getMainLooper()
//            ).postDelayed({
//                if (it.layoutParams.height > originalZapWidth - 10 && zapBackDetails.parentZapDetails.deleted == false) {
//                    binding.viewOriginalZap.visibility = View.VISIBLE
//                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
//                        binding.viewOriginalZap.elevation = 5f
//                    }
//                }
//            }, 1000)
//            val zapBackNewlength = zapBackWidth
//            val zapNewlength = originalZapWidth
//
//            slideView(it, it.layoutParams.width, zapBackNewlength.toInt())
//
//            slideView(ThumbnailImageZapBackView, ThumbnailImageZapBackView.layoutParams.width, zapNewlength.toInt())
//            slideView(ImageZapBackView, ImageZapBackView.layoutParams.width, zapNewlength.toInt())
//            slideView(VideoZapBackView, VideoZapBackView.layoutParams.width, zapNewlength.toInt())
//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
//                originZapContainer.elevation = 2f
//                zapBackContainer.elevation = 1f
//            }
//        }
//
//
//        VideoOriginalView.setOnClickListener {
//            pauseVideo()
//            selectedZapView = ORIGINAL_ZAP_SELECTED
//            playVideo()
//            Handler(
//                Looper.getMainLooper()
//            ).postDelayed({
//                if (it.layoutParams.height > originalZapWidth - 10 && zapBackDetails.parentZapDetails.deleted == false) {
//                    binding.viewOriginalZap.visibility = View.VISIBLE
//                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
//                        binding.viewOriginalZap.elevation = 5f
//                    }
//                }
//            }, 1000)
//            val zapBackNewlength = zapBackWidth
//            val zapNewlength = originalZapWidth
//
//            slideView(it, it.layoutParams.width, zapBackNewlength.toInt())
//            slideView(ThumbnailImageOriginalZapView, ThumbnailImageOriginalZapView.layoutParams.width, zapBackNewlength.toInt())
////            slideView(imageOriginalZap, imageOriginalZap.layoutParams.width, zapBackNewlength.toInt())
//
//            slideView(ThumbnailImageZapBackView, ThumbnailImageZapBackView.layoutParams.width, zapNewlength.toInt())
//            slideView(ImageZapBackView, ImageZapBackView.layoutParams.width, zapNewlength.toInt())
//            slideView(VideoZapBackView, VideoZapBackView.layoutParams.width, zapNewlength.toInt())
//
//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
//                originZapContainer.elevation = 2f
//                zapBackContainer.elevation = 1f
//            }
//        }

        binding.zapOptions.setOnClickListener {
            if (deleteZapContainer.visibility == View.VISIBLE) {
                deleteZapContainer.visibility = View.GONE
            } else {
                deleteZapContainer.visibility = View.VISIBLE
            }
        }

    }

    override fun onViewAdded(child: View?) {
        super.onViewAdded(child)
    }

    private fun setZapBackViewContinerDimension() {
        val density = Resources.getSystem().displayMetrics.density
        val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager

        val display = windowManager.getDefaultDisplay();
        val size = Point();
        display.getSize(size);
        var width = size.x
        width = (width - 32 * density).toInt()

        val initialZapBackWidth = (width * .70).toInt()
        val initialOriginalZapWidth = (width * .36).toInt()
        ImageZapBackView.layoutParams.width = initialZapBackWidth
//        ImageZapBackView.layoutParams.height = initialZapBackWidth
        VideoZapBackView.layoutParams.width = initialZapBackWidth
//        VideoZapBackView.layoutParams.height = initialZapBackWidth
        ThumbnailImageZapBackView.layoutParams.width = initialZapBackWidth
//        ThumbnailImageZapBackView.layoutParams.height = initialZapBackWidth
        imageOriginalZap.layoutParams.width = initialOriginalZapWidth
//        imageOriginalZap.layoutParams.height = initialOriginalZapWidth
        VideoOriginalView.layoutParams.width = initialOriginalZapWidth
//        VideoOriginalView.layoutParams.height = initialOriginalZapWidth
        ThumbnailImageOriginalZapView.layoutParams.width = initialOriginalZapWidth
//        ThumbnailImageOriginalZapView.layoutParams.height = initialOriginalZapWidth
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            VideoZapBackView.clipToOutline = true
            VideoZapBackView.outlineProvider = object : ViewOutlineProvider() {
                override fun getOutline(view: View, outline: Outline) {
                    outline.setRoundRect(0, 0, view.width, view.height, 50f)
                }
            }
        }
        originalZapWidth = binding.imageOriginalZap.layoutParams.width
        zapBackWidth = binding.ImageZapBackView.layoutParams.width
    }


//    private fun initializeZapBackPlayer(fileUrl: String) {
//
//        VideoZapBackView?.player = zapBackVideoPlayer
//        buildMediaSource(fileUrl)?.let {
//            zapBackVideoPlayer?.prepare(it)
//        }
//
//    }

//    private fun destroyVideoPlayer() {
//        zapBackVideoPlayer?.stop()
//        originalZapVideoPlayer?.stop()
//        zapBackVideoPlayer?.release()
//        originalZapVideoPlayer?.release()
//        zapBackVideoPlayer = null
//        originalZapVideoPlayer = null
//    }

//    private fun initializeOriginalZapPlayer(fileUrl: String) {
//        VideoOriginalView?.player = originalZapVideoPlayer
//        buildMediaSource(fileUrl)?.let {
//            originalZapVideoPlayer?.prepare(it)
//        }
//    }


//    private fun buildMediaSource(fileUrl: String): MediaSource? {
//        val dataSourceFactory = DefaultDataSourceFactory(this.context, "sample")
//        return ProgressiveMediaSource.Factory(dataSourceFactory)
//            .createMediaSource(Uri.parse(fileUrl))
//    }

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

    fun slideView(
        view: View,
        initialLength: Int,
        finalLength: Int
    ) {

        val slideAnimator = ValueAnimator
            .ofInt(initialLength, finalLength)
            .setDuration(300);

        slideAnimator.addUpdateListener {
            val value = it.getAnimatedValue() as Int
//            view.getLayoutParams().height = value;
            view.getLayoutParams().width = value;
            view.requestLayout();
        }

        val animationSet = AnimatorSet()
        animationSet.setInterpolator(AccelerateDecelerateInterpolator());
        animationSet.play(slideAnimator);
        animationSet.start()
    }


    fun addZapBackVideoView(
        originalPlayerView: PlayerView,
        zapBackPlayerView: PlayerView,
        originalVideoPlayer: SimpleExoPlayer,
        zapBackVideoPlayer: SimpleExoPlayer
    ) {
//        if (zapBackDetails?.contentType == "video") {
//            binding.VideoZapBackView.visibility = View.VISIBLE
//            binding.ThumbnailImageZapBackView.visibility = View.GONE
//        }else{
//            binding.ImageZapBackView.visibility = View.VISIBLE
//            binding.ThumbnailImageZapBackView.visibility = View.GONE
//        }
//        if (zapBackDetails?.parentZapDetails?.contentType == "video") {
//            binding.VideoOriginalView.visibility = View.VISIBLE
//            binding.ThumbnailImageOriginalZapView.visibility = View.GONE
//        }
        originalZapVideoPlayer = originalVideoPlayer
        this.zapBackVideoPlayer = zapBackVideoPlayer

        binding.VideoOriginalView.addView(originalPlayerView)
        binding.VideoZapBackView.addView(zapBackPlayerView)

        originalPlayerView.player = originalVideoPlayer
        zapBackPlayerView.player = zapBackVideoPlayer

        val originalDataSourceFactory =
            DefaultDataSourceFactory(this.context, "originaZap")
        val zapBackDataSourceFactory =
            DefaultDataSourceFactory(this.context, "zapBackZap")
        val originalZapFileUrl = zapBackDetails?.parentZapDetails?.fileUrl
        val zapBackFileUrl = zapBackDetails?.fileUrl
        val originalZapVideoSource =
            ProgressiveMediaSource.Factory(originalDataSourceFactory)
                .createMediaSource(Uri.parse(originalZapFileUrl))
        val zapBackVideoSource =
            ProgressiveMediaSource.Factory(zapBackDataSourceFactory)
                .createMediaSource(Uri.parse(zapBackFileUrl))

        originalZapVideoPlayer?.prepare(originalZapVideoSource)
        this.zapBackVideoPlayer?.prepare(zapBackVideoSource)

        originalZapVideoPlayer?.addListener(originalZapPlayerEventListener)
        zapBackVideoPlayer?.addListener(zapBackPlayerEventListener)

        if (selectedZapView == ZAP_BACK_SELECTED)
            this.zapBackVideoPlayer?.playWhenReady = true
        else
            originalZapVideoPlayer?.playWhenReady = true
    }

    fun removeVideoView(
        originalPlayerView: PlayerView,
        zapBackPlayerView: PlayerView
    ) {
        zapBackVideoPlayer?.removeListener(zapBackPlayerEventListener)
        originalZapVideoPlayer?.removeListener(originalZapPlayerEventListener)
        binding.VideoZapBackView.removeView(zapBackPlayerView)
        binding.VideoOriginalView.removeView(originalPlayerView)
        binding.VideoZapBackView.visibility = View.GONE
        binding.ThumbnailImageZapBackView.visibility = View.VISIBLE
        binding.VideoOriginalView.visibility = View.GONE
        binding.ThumbnailImageOriginalZapView.visibility = View.VISIBLE
    }


    fun pauseVideo() {
        if (selectedZapView == ZAP_BACK_SELECTED)
            zapBackVideoPlayer?.playWhenReady = false
        else
            originalZapVideoPlayer?.playWhenReady = false
    }


    fun playVideo() {
        if (selectedZapView == ZAP_BACK_SELECTED)
            zapBackVideoPlayer?.playWhenReady = true
        else
            originalZapVideoPlayer?.playWhenReady = true
    }

    fun startShowingVideo() {
        if (selectedZapView == ZAP_BACK_SELECTED) {
            if (zapBackDetails?.contentType == "video") {
                binding.VideoZapBackView.visibility = View.VISIBLE
                binding.ThumbnailImageZapBackView.visibility = View.GONE
            } else {
                binding.ImageZapBackView.visibility = View.VISIBLE
                binding.ThumbnailImageZapBackView.visibility = View.GONE
            }

        } else {
            if (zapBackDetails?.parentZapDetails?.contentType == "video") {
                binding.VideoOriginalView.visibility = View.VISIBLE
                binding.ThumbnailImageOriginalZapView.visibility = View.GONE
            }
        }
    }

    val zapBackPlayerEventListener = object : Player.EventListener {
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


    val originalZapPlayerEventListener = object : Player.EventListener {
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

    companion object {
        const val ZAP_BACK_SELECTED = 0
        const val ORIGINAL_ZAP_SELECTED = 1

        @JvmStatic
        fun newInstance() =
            AllZapListFragment().apply {
            }
    }

    override fun onSwipeLeft() {
        pauseVideo()
        selectedZapView = ORIGINAL_ZAP_SELECTED
        playVideo()
        Handler(
            Looper.getMainLooper()
        ).postDelayed({
            if (ThumbnailImageOriginalZapView.layoutParams.height > originalZapWidth - 10 && zapBackDetails?.parentZapDetails?.deleted == false) {
                binding.viewOriginalZap.visibility = View.VISIBLE
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    binding.viewOriginalZap.elevation = 5f
                }
            }
        }, 1000)
        val zapBackNewlength = zapBackWidth
        val zapNewlength = originalZapWidth

        slideView(ThumbnailImageOriginalZapView, ThumbnailImageOriginalZapView.layoutParams.width, zapBackNewlength.toInt())
        slideView(imageOriginalZap, imageOriginalZap.layoutParams.width, zapBackNewlength.toInt())
        slideView(VideoOriginalView, VideoOriginalView.layoutParams.width, zapBackNewlength.toInt())

        slideView(ThumbnailImageZapBackView, ThumbnailImageZapBackView.layoutParams.width, zapNewlength.toInt())
        slideView(ImageZapBackView, ImageZapBackView.layoutParams.width, zapNewlength.toInt())
        slideView(VideoZapBackView, VideoZapBackView.layoutParams.width, zapNewlength.toInt())
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            originZapContainer.elevation = 2f
            zapBackContainer.elevation = 1f
        }
    }

    override fun onSwipeRight() {
        pauseVideo()
        selectedZapView = ZAP_BACK_SELECTED
        playVideo()
        val zapBackNewlength = zapBackWidth
        val zapNewlength = originalZapWidth

        slideView(ImageZapBackView, ThumbnailImageZapBackView.layoutParams.width, zapBackNewlength.toInt())
        slideView(ThumbnailImageZapBackView, ThumbnailImageZapBackView.layoutParams.width, zapBackNewlength.toInt())
        slideView(VideoZapBackView, VideoZapBackView.layoutParams.width, zapBackNewlength.toInt())

        slideView(imageOriginalZap, imageOriginalZap.layoutParams.width, zapNewlength.toInt())
        slideView(ThumbnailImageOriginalZapView, ThumbnailImageOriginalZapView.layoutParams.width, zapNewlength.toInt())
        slideView(VideoOriginalView, VideoOriginalView.layoutParams.width, zapNewlength.toInt())
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            zapBackContainer.elevation = 2f
            originZapContainer.elevation = 1f
        }
        binding.viewOriginalZap.visibility = View.GONE


    }

}