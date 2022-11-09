package com.rooms.ui.zap.widgets

import android.animation.Animator
import android.animation.AnimatorSet
import android.animation.ValueAnimator
import android.content.Context
import android.content.res.Resources
import android.graphics.Point
import android.os.Build
import android.util.AttributeSet
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.ImageView
import androidx.core.view.ViewCompat
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.Fragment
import androidx.viewpager.widget.PagerAdapter
import androidx.viewpager.widget.ViewPager
import androidx.viewpager.widget.ViewPager.OnPageChangeListener
import com.bumptech.glide.Glide
import com.bumptech.glide.Priority
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.TurnipZapBackViewBinding
import com.google.android.exoplayer2.*
import com.google.android.exoplayer2.source.TrackGroupArray
import com.google.android.exoplayer2.trackselection.TrackSelectionArray
import com.google.android.exoplayer2.ui.PlayerView
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.database.DataSnapshot
import com.rooms.network.data.zap.*
import com.rooms.ui.views.carousel.CoverFlow
import com.rooms.ui.views.listeners.SwipeListener
import com.rooms.util.DateTimeUtil
import com.rooms.util.ZapReactionUtil
import gg.turnip.chat.ui.adapter.EmojiReactionListAdapter
import gg.turnip.chat.ui.interfaces.OnItemClickListener
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.realtime.TurnipRealTimeApi
import gg.turnip.streamer.utils.Constants.USER_ID
import gg.turnip.streamer.utils.Prefs
import jp.wasabeef.glide.transformations.BlurTransformation
import kotlinx.android.synthetic.main.fragment_overlap.view.*
import kotlinx.android.synthetic.main.turnip_zap_back_view.view.*

class TurnipZapbackView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = gg.turnip.chat.ui.R.attr.sb_message_user_style
) : TurnipZapBaseView(context, attrs, defStyle), SwipeListener {


    private var viewZapBackClickListener: com.rooms.ui.zap.adapter.OnItemClickListener<ZapDetails>? =
        null
    private var zapReactionClickListener: OnItemClickListener<String>? = null
    private var originalZapVideoPlayer: SimpleExoPlayer? = null
    private var zapBackVideoPlayer: SimpleExoPlayer? = null
    private var selectedZapView: Int = 0
    private var pagerAdapter: MyFragmentPagerAdapter? = null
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
        binding.name.text = "${zapBackDetails.userUsername}"
        binding.date.text = DateTimeUtil.getFormattedDateAndTimeAsHoursAgo(zapBackDetails.timestamp)
        Glide.with(context).load(zapBackDetails.userProfilePic)
            .circleCrop()
            .into(binding.userImage)
        zapBackDetails.parents?.let {
            binding.zappedUsername.text = zapBackDetails.parents?.get(0)?.userUsername
            Glide.with(context).load(zapBackDetails.parents?.get(0)?.userProfilePic)
                .circleCrop()
                .into(binding.zappedUserImage)
        }

        if (zapBackDetails.userId == Prefs.getString(USER_ID))
            binding.zapOptions.visibility = View.VISIBLE
        else {
            binding.zapOptions.visibility = View.GONE
        }


        setZapBackViewContinerDimension()
        wireClickListener(zapBackDetails)
        drawZapBackCarouselView(zapBackDetails)
//        drawOriginalZap(zapBackDetails)
//        drawZapBack(zapBackDetails)

        binding.zapBackCount.visibility = View.GONE
        fetchZapBackCounts(zapBackDetails)
    }

    private fun setZapBackViewContinerDimension() {
        val density = Resources.getSystem().displayMetrics.density
        val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager

        val display = windowManager.getDefaultDisplay();
        val size = Point();
        display.getSize(size);
        var width = size.x
        width = (width - 32 * density).toInt()

        val initialZapBackWidth = (width * .75).toInt()
        val initialOriginalZapWidth = (width * .36).toInt()

        zapImageContainer.layoutParams.height = (initialZapBackWidth * 1.25).toInt()
//            view.cardview.layoutParams.height = (initialZapBackWidth * 1.25).toInt()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
//            VideoZapBackView.clipToOutline = true
//            VideoZapBackView.outlineProvider = object : ViewOutlineProvider() {
//                override fun getOutline(view: View, outline: Outline) {
//                    outline.setRoundRect(0, 0, view.width, view.height, 50f)
//                }
//            }
        }
//        originalZapWidth = binding.imageOriginalZap.layoutParams.width
//            zapBackWidth = ImageZapBackView.layoutParams.width
    }

    /*  private fun drawZapBack(zapBackDetails: ZapBackDetails) {
          if (zapBackDetails.deleted == true) {
              Glide.with(context).load(R.drawable.ic_deleted_zap_back)
                  .transform(RoundedCorners(40))
                  .into(binding.ImageZapBackView)
              binding.postZapBack.visibility = View.GONE

          } else {
              when (zapBackDetails.contentType) {
                  ZapContentType.IMAGE.value -> {
                      binding.ImageZapBackView.visibility = View.VISIBLE
                      binding.VideoZapBackView.visibility = View.GONE
                      binding.ThumbnailImageZapBackView.visibility = View.GONE
                      Glide.with(context).load(zapBackDetails.fileUrl)
                          .transform( RoundedCorners(40))
                          .thumbnail(
                              Glide.with(context).load(zapBackDetails.fileThumbnailUrl)
                                  .priority(Priority.IMMEDIATE)
                                  .transform(BlurTransformation(25), CenterCrop(), RoundedCorners(40))
                          )

                          .into(binding.ImageZapBackView)
                  }
                  ZapContentType.VIDEO.value -> {
                      binding.VideoZapBackView.visibility = View.GONE
                      binding.ImageZapBackView.visibility = View.GONE
                      binding.ThumbnailImageZapBackView.visibility = View.VISIBLE
                      Glide.with(context).load(zapBackDetails.fileUrl)
                          .transform(CenterCrop(), RoundedCorners(40))
                          .into(binding.ThumbnailImageZapBackView)
                  }
              }

              binding.postZapBack.visibility = View.VISIBLE
          }
      }

      private fun drawOriginalZap(zapBackDetails: ZapBackDetails) {
          if (zapBackDetails.parents?.get(0)?.deleted == true) {
              Glide.with(context).load(R.drawable.ic_deleted_zap_back)
                  .transform(RoundedCorners(40))
                  .into(binding.imageOriginalZap)
          } else {
              when (zapBackDetails.parents?.get(0)?.contentType) {
                  ZapContentType.IMAGE.value -> {
                      binding.VideoOriginalView.visibility = View.GONE
                      binding.ThumbnailImageOriginalZapView.visibility = View.GONE
                      binding.imageOriginalZap.visibility = View.VISIBLE
                      Glide.with(context).load(zapBackDetails.parents?.get(0)?.fileUrl)
                          .transform( RoundedCorners(40))
                          .thumbnail(
                              Glide.with(context)
                                  .load(zapBackDetails.parents?.get(0)?.fileThumbnailUrl)
                                  .priority(Priority.IMMEDIATE)
                                  .transform(BlurTransformation(22), CenterCrop(), RoundedCorners(40))
                          )
                          .into(binding.imageOriginalZap)
                  }
                  ZapContentType.VIDEO.value -> {
                      Glide.with(context).load(zapBackDetails.parents?.get(0)?.fileUrl)
                          .transform(CenterCrop(), RoundedCorners(40))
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

  */
    private fun drawZapBackCarouselView(zapBackDetails: ZapBackDetails) {
        zapBackCarouselPagerContainer.isOverlapEnabled = true
        val viewPager: ViewPager = zapBackCarouselPagerContainer.viewPager
        pagerAdapter =
            MyFragmentPagerAdapter(
                context, zapBackDetails, viewZapBackClickListener
            )
//        var viewPager2Adapter: ViewPager2Adapter? = ViewPager2Adapter(context)
        pagerAdapter?.let {

            viewPager.offscreenPageLimit = it.count
            viewPager.adapter = it
            viewPager.clipChildren = false
        }

//        zapBackViewPager.isUserInputEnabled = true
//        zapBackViewPager.setOnTouchListener { view, motionEvent ->
//            Log.d("Hello","World")
//            zapBackViewPager.currentItem= 1
//             true
//        }

        //Manually setting the first View to be elevated
        viewPager.post { //        Fragment fragment = (Fragment) viewPager.getAdapter().instantiateItem(viewPager, 0);
            val `object` = (viewPager.adapter!! as MyFragmentPagerAdapter).getItemAt(viewPager, 0)
            if (`object` is Fragment) {
                val fragment: Fragment = `object` as Fragment
                fragment.getView()?.let { ViewCompat.setElevation(it, 8.0f) }
            } else {
                val view = viewPager.getChildAt(0)
                view.elevation = 8.0f
                val PAGER_LOOP_THRESHOLD = 3

                val totalItemCount = viewPager.adapter!!.count
                var loopCounter = 0
                do {
                    if (loopCounter < viewPager.adapter?.count!!) {
                        if (loopCounter == 0) {
                            val view = viewPager.getChildAt(loopCounter)
                            view.elevation = (loopCounter + 1) * 8.0f
                        }
                        // Dont need this condition, since all child will be at position 1,2...
                        // else if (loopCounter < position) {
//                        val view = mPager.getChildAt(loopCounter)
//                        view.elevation = (totalItemCount - loopCounter) * -8.0f
                        //}
                        else {
                            val view = viewPager.getChildAt(loopCounter)
                            view.elevation = (loopCounter + 1) * -8.0f
                        }
                    }
                    loopCounter++
                } while (loopCounter < PAGER_LOOP_THRESHOLD)
            }
        }
        CoverFlow.Builder().with(
            viewPager
        )
            .scale(.4f)
            .pagerMargin(resources.getDimensionPixelSize(R.dimen.overlap_pager_margin).toFloat())
            .spaceSize(0f)
            .build()

    }

    private fun wireClickListener(zapBackDetails: ZapBackDetails) {
        // by default only the zapback image should be clickable and original image should be not.
//        binding.originZapContainer.isEnabled = false
//        binding.zapBackContainer.isEnabled = true
//        zapImageContainer.setOnTouchListener(SwipeGestureListener(this))
//        zapBackContainer.setOnTouchListener(SwipeGestureListener(this))
//        originZapContainer.setOnTouchListener(SwipeGestureListener(this))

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
        if (data.profileId != null && data._id != null)
            TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)?.getZapBackCounts(
                clubId = data.profileId, zapId = data._id,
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
                        binding.zapBackCount.text = " ${info.zapBackCount}"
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
            .setDuration(200);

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
//        originalZapVideoPlayer = originalVideoPlayer
//        this.zapBackVideoPlayer = zapBackVideoPlayer
//
////        binding.VideoOriginalView.addView(originalPlayerView)
////        binding.VideoZapBackView.addView(zapBackPlayerView)
//
//        originalPlayerView.player = originalVideoPlayer
//        zapBackPlayerView.player = zapBackVideoPlayer
//
//        val originalDataSourceFactory =
//            DefaultDataSourceFactory(this.context, "originaZap")
//        val zapBackDataSourceFactory =
//            DefaultDataSourceFactory(this.context, "zapBackZap")
//        val originalZapFileUrl = zapBackDetails?.parents?.get(0)?.fileUrl
//        val zapBackFileUrl = zapBackDetails?.fileUrl
//        zapBackFileUrl?.let {
//            val zapBackVideoSource =
//                ProgressiveMediaSource.Factory(zapBackDataSourceFactory)
//                    .createMediaSource(Uri.parse(zapBackFileUrl))
//            this.zapBackVideoPlayer?.prepare(zapBackVideoSource)
//            zapBackVideoPlayer?.addListener(zapBackPlayerEventListener)
//        }
//
//        originalZapFileUrl?.let {
//            val originalZapVideoSource =
//                ProgressiveMediaSource.Factory(originalDataSourceFactory)
//                    .createMediaSource(Uri.parse(originalZapFileUrl))
//            originalZapVideoPlayer?.prepare(originalZapVideoSource)
//            originalZapVideoPlayer?.addListener(originalZapPlayerEventListener)
//        }
//
//        if (selectedZapView == ZAP_BACK_SELECTED)
//            this.zapBackVideoPlayer?.playWhenReady = true
//        else
//            originalZapVideoPlayer?.playWhenReady = true
    }

    fun removeVideoView(
        originalPlayerView: PlayerView,
        zapBackPlayerView: PlayerView
    ) {
//        zapBackVideoPlayer?.removeListener(zapBackPlayerEventListener)
//        originalZapVideoPlayer?.removeListener(originalZapPlayerEventListener)
//        binding.VideoZapBackView.removeView(zapBackPlayerView)
//        binding.VideoOriginalView.removeView(originalPlayerView)
//        binding.VideoZapBackView.visibility = View.GONE
//        binding.ThumbnailImageZapBackView.visibility = View.VISIBLE
//        binding.VideoOriginalView.visibility = View.GONE
//        binding.ThumbnailImageOriginalZapView.visibility = View.VISIBLE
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

    fun setZapBackClickListenerOnViewPager(viewZapBackClickListener: com.rooms.ui.zap.adapter.OnItemClickListener<ZapDetails>) {
        this.viewZapBackClickListener = viewZapBackClickListener
        pagerAdapter?.setViewZapBackClickListener(viewZapBackClickListener)
    }

    fun startShowingVideo() {
        /* if (selectedZapView == ZAP_BACK_SELECTED) {
             if (zapBackDetails?.contentType == "video") {
                 binding.VideoZapBackView.visibility = View.VISIBLE
                 binding.ThumbnailImageZapBackView.visibility = View.GONE
             } else {
                 binding.ImageZapBackView.visibility = View.VISIBLE
 //                binding.ThumbnailImageZapBackView.visibility = View.GONE
             }

         } else {
             if (zapBackDetails?.parents?.get(0)?.contentType == "video") {
                 binding.VideoOriginalView.visibility = View.VISIBLE
                 binding.ThumbnailImageOriginalZapView.visibility = View.GONE
             }
         }*/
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

    }

    override fun onSwipeLeft() {
        /* binding.originZapContainer.isEnabled = true
         binding.zapBackContainer.isEnabled = false
 //        binding.originZapContainer.  = false
         pauseVideo()
         selectedZapView = ORIGINAL_ZAP_SELECTED
         playVideo()
         val zapBackNewlength = zapBackWidth
         val zapNewlength = originalZapWidth

         slideView(
             ThumbnailImageOriginalZapView,
             ThumbnailImageOriginalZapView.layoutParams.width,
             zapBackNewlength.toInt()
         )
         slideView(imageOriginalZap, imageOriginalZap.layoutParams.width, zapBackNewlength.toInt())
         slideView(VideoOriginalView, VideoOriginalView.layoutParams.width, zapBackNewlength.toInt())

         slideView(
             ThumbnailImageZapBackView,
             ThumbnailImageZapBackView.layoutParams.width,
             zapNewlength.toInt()
         )
         slideView(ImageZapBackView, ImageZapBackView.layoutParams.width, zapNewlength.toInt())
         slideView(VideoZapBackView, VideoZapBackView.layoutParams.width, zapNewlength.toInt())
         if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
             originZapContainer.elevation = 2f
             zapBackContainer.elevation = 1f
         }*/
    }

    override fun onSwipeRight() {
        /*  binding.originZapContainer.isEnabled = false
          binding.zapBackContainer.isEnabled = true
          pauseVideo()
          selectedZapView = ZAP_BACK_SELECTED
          playVideo()
          val zapBackNewlength = zapBackWidth
          val zapNewlength = originalZapWidth

          slideView(
              ImageZapBackView,
              ThumbnailImageZapBackView.layoutParams.width,
              zapBackNewlength.toInt()
          )
          slideView(
              ThumbnailImageZapBackView,
              ThumbnailImageZapBackView.layoutParams.width,
              zapBackNewlength.toInt()
          )
          slideView(VideoZapBackView, VideoZapBackView.layoutParams.width, zapBackNewlength.toInt())

          slideView(imageOriginalZap, imageOriginalZap.layoutParams.width, zapNewlength.toInt())
          slideView(
              ThumbnailImageOriginalZapView,
              ThumbnailImageOriginalZapView.layoutParams.width,
              zapNewlength.toInt()
          )
          slideView(VideoOriginalView, VideoOriginalView.layoutParams.width, zapNewlength.toInt())
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
              zapBackContainer.elevation = 2f
              originZapContainer.elevation = 1f
          }
  */
    }

    fun toggleAllReactionsList(zapReactionClickListener: OnItemClickListener<String>) {
        if (binding.rvAllEmojiReactionList.visibility == View.VISIBLE) {
            binding.rvAllEmojiReactionList.visibility = View.GONE
            binding.allReactionListContainer.visibility = View.GONE

        } else {
            val allReactionsCount =
                ZapReactionUtil.ZapReactionMap.toList().size
            val zapAllReactions =
                ZapReactionUtil.ZapReactionMap.toList().map { TopZapReactions(it.first) }
            val zapReactions = ZapReactions()
            zapReactions.count = allReactionsCount
            zapReactions.topReactions = zapAllReactions.toMutableList()
//            val allReactions =
//                ZapReactionUtil.ZapReactionMap.toList().map { Reactions(it.first, 0) }
            this.zapReactionClickListener = zapReactionClickListener
            binding.rvAllEmojiReactionList.setMaxSpanSize(3)

            binding.rvAllEmojiReactionList.setReactionList(zapReactions)
            binding.rvAllEmojiReactionList.visibility = View.VISIBLE
            binding.allReactionListContainer.visibility = View.VISIBLE
            binding.rvAllEmojiReactionList.setEmojiReactionClickListener(reactionClickListener)
            binding.rvAllEmojiReactionList.setReactionViewType(EmojiReactionListAdapter.VIEW_ZAP_ALL_EMOJI_REACTION)
        }
    }

    val reactionClickListener =
        OnItemClickListener<String> { view, position, reactionId ->
            binding.rvAllEmojiReactionList.visibility = View.GONE
            binding.allReactionListContainer.visibility = View.GONE

            zapReactionClickListener?.onItemClick(view, position, reactionId)
        }

    fun playReactionAnimation(
        reactionId: String,
        view: View,
        position: Int,
        onReactionClickListener: OnItemClickListener<String>
    ) {
        val zapReactionInfo = ZapReactionUtil.ZapReactionMap[reactionId]
        zapReactionInfo?.let {
            binding.reactionLottieAnimationView.visibility = View.VISIBLE
            binding.reactionLottieAnimationView.setAnimation(zapReactionInfo.reactionAnimationResource)
            binding.reactionLottieAnimationView.playAnimation()
            binding.reactionLottieAnimationView.addAnimatorListener(object :
                Animator.AnimatorListener {
                override fun onAnimationStart(animation: Animator) {
                }

                override fun onAnimationEnd(animation: Animator) {
                    binding.reactionLottieAnimationView.visibility = View.GONE
                    binding.reactionLottieAnimationView.removeAllAnimatorListeners()
                    onReactionClickListener.onItemClick(view, position, reactionId)

                }

                override fun onAnimationCancel(animation: Animator) {
                }

                override fun onAnimationRepeat(animation: Animator) {
                }
            })
        }
    }

    fun closeAllOpenFloatingViews() {
        binding.deleteZapContainer.visibility = View.GONE
        binding.rvAllEmojiReactionList.visibility = View.GONE
        binding.allReactionListContainer.visibility = View.GONE
    }

    public class MyFragmentPagerAdapter(
        val mContext: Context,
        val zapBackDetails: ZapBackDetails,
        val viewZapBackClickListener: com.rooms.ui.zap.adapter.OnItemClickListener<ZapDetails>?

    ) :
        PagerAdapter() {
        private var zapBackImageView: ImageView? = null
        override fun instantiateItem(container: ViewGroup, position: Int): Any {

            val inflater = LayoutInflater.from(mContext)
            val layout =
                inflater.inflate(R.layout.fragment_overlap, container, false) as View
            when (position) {

                0 -> {
                    Glide.with(mContext).load(zapBackDetails.fileUrl)
                        .transform(RoundedCorners(40))
                        .diskCacheStrategy(DiskCacheStrategy.ALL)
                        .thumbnail(
                            Glide.with(mContext).load(zapBackDetails.fileThumbnailUrl)
                                .priority(Priority.IMMEDIATE)
                                .transform(BlurTransformation(25), CenterCrop(), RoundedCorners(40))
                        )
                        .into(layout.ImageZapBackView)
                }
                else -> {
                    Glide.with(mContext).load(zapBackDetails.parents[position - 1].fileUrl)
                        .transform(RoundedCorners(40))
                        .diskCacheStrategy(DiskCacheStrategy.ALL)
                        .thumbnail(
                            Glide.with(mContext)
                                .load(zapBackDetails.parents[position - 1].fileThumbnailUrl)
                                .priority(Priority.IMMEDIATE)
                                .transform(BlurTransformation(25), CenterCrop(), RoundedCorners(40))
                        )

                        .into(layout.ImageZapBackView)
                }
            }
            zapBackImageView = layout.ImageZapBackView
            layout.ImageZapBackView.setOnClickListener {
                var finalPosition = position
                if (position != 0) {
                    finalPosition = position - 1
                }
                val result = zapBackDetails.parents[finalPosition]
                viewZapBackClickListener?.let { at ->
                    Log.d("Helllll", "ooooo")
                    if (position == 0) {
                        at.onItemClick(it, finalPosition, zapBackDetails)
                    } else {
                        at.onItemClick(it, finalPosition, zapBackDetails.parents[finalPosition])
                    }
                }
            }
//            layout.elevation = ((count-position)*2).toFloat()
//            layout.ImageZapBackView.setImageResource(parents[position].fileUrl)
//            layout.invalidate()
            container.addView(layout)
            setZapBackViewContinerDimension(layout)
            return layout
        }

        fun applyElevationToItem(container: ViewGroup, position: Int, elevation: Float) {
            val view = container.getChildAt(position)
            view.elevation = elevation
            view.invalidate()
            container.addView(view)
        }

        override fun isViewFromObject(view: View, `object`: Any): Boolean {
            return view === `object`
        }

//        override fun getItem(position: Int): Fragment {
//            return OverlapFragment.newInstance(DemoData.covers[position])
//        }

        override fun getCount(): Int {
            return zapBackDetails.parents.size + 1
        }

        override fun destroyItem(container: ViewGroup, position: Int, `object`: Any) {
            (container as ViewPager).removeView(`object` as View)
//            super.destroyItem(container, position, `object`)
        }

        fun getItemAt(container: ViewGroup, loopCounter: Int): View {
            val view = container.getChildAt(loopCounter)
            return view
        }


        private fun setZapBackViewContinerDimension(view: View) {
            val density = Resources.getSystem().displayMetrics.density
            val windowManager = mContext.getSystemService(Context.WINDOW_SERVICE) as WindowManager

            val display = windowManager.getDefaultDisplay();
            val size = Point();
            display.getSize(size);
            var width = size.x
            width = (width - 32 * density).toInt()

            val initialZapBackWidth = (width * .75).toInt()
            val initialOriginalZapWidth = (width * .36).toInt()
            view.ImageZapBackView.layoutParams.width = initialZapBackWidth
            view.ImageZapBackView.layoutParams.height = (initialZapBackWidth * 1.25).toInt()
//        ImageZapBackView.layoutParams.height = initialZapBackWidth
//        VideoZapBackView.layoutParams.width = initialZapBackWidth
//        VideoZapBackView.layoutParams.height = initialZapBackWidth
            view.ThumbnailImageZapBackView.layoutParams.width = initialZapBackWidth
//        ThumbnailImageZapBackView.layoutParams.height = initialZapBackWidth
//        imageOriginalZap.layoutParams.width = initialOriginalZapWidth
//        imageOriginalZap.layoutParams.height = initialOriginalZapWidth
//        VideoOriginalView.layoutParams.width = initialOriginalZapWidth
//        VideoOriginalView.layoutParams.height = initialOriginalZapWidth
//        ThumbnailImageOriginalZapView.layoutParams.width = initialOriginalZapWidth
//        ThumbnailImageOriginalZapView.layoutParams.height = initialOriginalZapWidth
            view.zapBackContainer.layoutParams.height = (initialZapBackWidth * 1.25).toInt()
//            view.zapImageContainer.layoutParams.height = (initialZapBackWidth * 1.25).toInt()
//            view.cardview.layoutParams.height = (initialZapBackWidth * 1.25).toInt()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
//            VideoZapBackView.clipToOutline = true
//            VideoZapBackView.outlineProvider = object : ViewOutlineProvider() {
//                override fun getOutline(view: View, outline: Outline) {
//                    outline.setRoundRect(0, 0, view.width, view.height, 50f)
//                }
//            }
            }
//        originalZapWidth = binding.imageOriginalZap.layoutParams.width
//            zapBackWidth = ImageZapBackView.layoutParams.width
        }


        fun setViewZapBackClickListener(viewZapBackClickListener: com.rooms.ui.zap.adapter.OnItemClickListener<ZapDetails>) {
//            this.viewZapBackClickListener = viewZapBackClickListener
        }

    }

}