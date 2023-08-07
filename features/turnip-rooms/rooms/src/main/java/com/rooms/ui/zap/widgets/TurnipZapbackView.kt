package com.rooms.ui.zap.widgets

import android.animation.Animator
import android.content.Context
import android.content.res.Resources
import android.graphics.Color
import android.graphics.Point
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.annotation.ColorInt
import androidx.databinding.DataBindingUtil
import androidx.viewpager.widget.PagerAdapter
import androidx.viewpager.widget.ViewPager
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
import com.google.gson.Gson
import com.rooms.database.zapReaction.ZapReactionItem
import com.rooms.network.data.zap.*
import com.rooms.network.data.zap.reaction.ZapEmojiReactionListView
import com.rooms.ui.views.carousel.CoverFlow
import com.rooms.ui.zap.ZapEventTrackerHelper
import com.rooms.util.AudioRoomCommonUtils
import com.rooms.util.ClubCommonUtil
import com.rooms.util.DateTimeUtil
import com.rooms.util.ZapReactionUtil
import gg.turnip.auth.util.AuthPrefsUtil
import gg.turnip.chat.ui.adapter.EmojiReactionListAdapter
import gg.turnip.chat.ui.interfaces.OnItemClickListener
import jp.wasabeef.glide.transformations.BlurTransformation
import kotlinx.android.synthetic.main.fragment_overlap.view.*
import kotlinx.android.synthetic.main.fragment_overlap.view.date
import kotlinx.android.synthetic.main.fragment_overlap.view.deleteZapContainer
import kotlinx.android.synthetic.main.fragment_overlap.view.name
import kotlinx.android.synthetic.main.fragment_overlap.view.privateZapView
import kotlinx.android.synthetic.main.fragment_overlap.view.sub_text
import kotlinx.android.synthetic.main.fragment_overlap.view.subtext_container
import kotlinx.android.synthetic.main.fragment_overlap.view.userImage
import kotlinx.android.synthetic.main.fragment_overlap.view.zapBackCount
import kotlinx.android.synthetic.main.fragment_overlap.view.zap_options
import kotlinx.android.synthetic.main.fragment_overlap.view.zap_recommend_less
import kotlinx.android.synthetic.main.recommend_less_zap_view.view.*

import kotlinx.android.synthetic.main.turnip_zap_back_view.view.*
import kotlinx.android.synthetic.main.turnip_zap_back_view.view.rvZapEmojiReactionList
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlin.coroutines.CoroutineContext

class TurnipZapbackView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = gg.turnip.chat.ui.R.attr.sb_message_user_style
) : TurnipZapBaseView(context, attrs, defStyle) {
    private var viewZapBackClickListener: com.rooms.ui.zap.adapter.OnItemClickListener<ZapDetails>? =
        null
    private var viewProfileClickListener: com.rooms.ui.zap.adapter.OnItemClickListener<ZapDetails>? =
        null
    private var viewZappingThisClickListener: com.rooms.ui.zap.adapter.OnItemClickListener<ZapDetails>? =
        null
    private var deleteZapClickListener: com.rooms.ui.zap.adapter.OnItemClickListener<ZapDetails>? =
        null
    private var recommendLessClickListener: com.rooms.ui.zap.adapter.OnItemClickListener<ZapDetails>? =
        null
    private var undoRecommendLessClickListener: com.rooms.ui.zap.adapter.OnItemClickListener<ZapDetails>? =
        null


    private var onTagClickListener: com.rooms.ui.zap.adapter.OnItemClickListener<TaggingStickerSprites>? =
        null

    private var onLinkClickListener: com.rooms.ui.zap.adapter.OnItemClickListener<LinkStickerSprites>? =
        null
    private var currentItem: Int = 0

    private var zapReactionClickListener: OnItemClickListener<String>? = null
    private var originalZapVideoPlayer: SimpleExoPlayer? = null
    private var zapBackVideoPlayer: SimpleExoPlayer? = null
    private var selectedZapView: Int = 0

    var pagerAdapter: MyFragmentPagerAdapter? = null
    private var zapBackDetails: ZapBackDetails? = null

    private val binding: TurnipZapBackViewBinding = DataBindingUtil.inflate(
        LayoutInflater.from(getContext()),
        R.layout.turnip_zap_back_view,
        this,
        true
    )


    override fun getBinding(): TurnipZapBackViewBinding {
        return binding
    }

    override fun getLayout(): View {
        return binding.root
    }

    override fun drawZap(zapDetails: ZapDetails) {
        val zapBackDetails = zapDetails as ZapBackDetails
        try {
//            val imglyPhotoMetadata = zapBackDetails.metadata
//            if (imglyPhotoMetadata?.photoEditModel.isNullOrEmpty().not()) {
//                val data = Gson().fromJson(
//                    imglyPhotoMetadata?.photoEditModel,
//                    ZapImageMetadata::class.java
//                )
//                Log.d("asdg", data.toString())
//            }
        } catch (exception: Exception) {
            // do nothing. Won't show tags
        }
        this.zapBackDetails = zapBackDetails
        binding.recommendLessZapContainer.visibility = View.GONE
        setZapBackViewContinerDimension()
        wireClickListener(zapBackDetails)
        drawZapBackCarouselView(zapBackDetails)

    }


    private fun setZapBackViewContinerDimension() {
        val density = Resources.getSystem().displayMetrics.density
        val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager

        val display = windowManager.getDefaultDisplay();
        val size = Point();
        display.getSize(size);
        var width = size.x
        width = (width - 32 * density).toInt()
        val initialZapBackWidth = (width * zapBackWidthToScreenPercent).toInt()
        zapBackViewPager.layoutParams.height =
            ((initialZapBackWidth + AudioRoomCommonUtils.dpToPixel(
                36,
                context
            )) * zapBackWidthToHeightRation).toInt()
        setZapViewableView(zapBackDetails?.viewable == true)

    }

    fun setZapViewableView(viewable: Boolean) {
        postZapBack.setImageResource(
            if (viewable)
                R.drawable.ic_zap_back_button
            else R.drawable.ic_zap_back_button_disabled
        )
        postZapBack.isEnabled = viewable
        rvZapEmojiReactionList?.disableZapReactions(viewable.not())

    }

    fun updateActionCTA(zapDetails: ZapDetails, context: Context) {
        if (zapDetails.ctaDetails != null && zapDetails.ctaDetails?.textColor != null) {
            zapDetails.ctaDetails?.let {
                binding.zapLevelCta.visibility = VISIBLE
                Glide.with(context).load(it.iconUrl).into(binding.ctaImage)
                binding.ctaText.text = it.text
                binding.ctaText.setTextColor(Color.parseColor(it.textColor))
                val shape = GradientDrawable()
                shape.cornerRadius = AudioRoomCommonUtils.dpToPixel(24, context).toFloat()
                shape.setColor(Color.parseColor(it.backgroundColor))
                binding.zapLevelCta.background = shape
            }
        } else {
            binding.zapLevelCta.visibility = View.GONE
        }
    }

    private fun drawZapBackCarouselView(zapBackDetails: ZapBackDetails) {
        pagerAdapter =
            MyFragmentPagerAdapter(
                context,
                zapBackDetails,
                viewZapBackClickListener,
                viewProfileClickListener,
                viewZappingThisClickListener,
                deleteZapClickListener,
                recommendLessClickListener,
                undoRecommendLessClickListener,
                onTagClickListener,
                onLinkClickListener,
                currentItem = zapBackDetails.currentPosition,
                zapBackViewPager
            )
        pagerAdapter?.let {
            zapBackViewPager.adapter = it
            zapBackViewPager.clipChildren = false
            zapBackViewPager.offscreenPageLimit = it.count
        }


        CoverFlow.Builder().with(zapBackViewPager)
            .scale(.4f)
            .pagerMargin(resources.getDimensionPixelSize(R.dimen.overlap_pager_margin).toFloat())
            .spaceSize(0f)
            .build()

        updateActionCTA(zapBackDetails, context)

    }

    private fun wireClickListener(zapBackDetails: ZapBackDetails) {


    }

    override fun onViewAdded(child: View?) {
        super.onViewAdded(child)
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

    fun setZapBackClickListenerOnViewPager(
        viewZapBackClickListener: com.rooms.ui.zap.adapter.OnItemClickListener<ZapDetails>?,
        viewProfileClickListener: com.rooms.ui.zap.adapter.OnItemClickListener<ZapDetails>?,
        viewZappingThisClickListener: com.rooms.ui.zap.adapter.OnItemClickListener<ZapDetails>?,
        deleteZapClickListener: com.rooms.ui.zap.adapter.OnItemClickListener<ZapDetails>?,
        recommendLessClickListener: com.rooms.ui.zap.adapter.OnItemClickListener<ZapDetails>?,
        undoRecommendLessClickListener: com.rooms.ui.zap.adapter.OnItemClickListener<ZapDetails>?,
    ) {
        this.viewZapBackClickListener = viewZapBackClickListener
        this.viewProfileClickListener = viewProfileClickListener
        this.viewZappingThisClickListener = viewZappingThisClickListener
        this.deleteZapClickListener = deleteZapClickListener
        this.recommendLessClickListener = recommendLessClickListener
        this.undoRecommendLessClickListener = undoRecommendLessClickListener
    }

    fun getCurrentlyFocusedZapOnCorousal(): ZapDetails? {
        return if (zapBackViewPager.currentItem != 0) {
            var finalPosition = zapBackViewPager.currentItem - 1
            zapBackDetails?.parents?.get(finalPosition)
        } else {
            zapBackDetails
        }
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
                }
                Player.STATE_ENDED -> {
                    originalZapVideoPlayer?.seekTo(0)
                }
                Player.STATE_IDLE -> {}
                Player.STATE_READY -> {
                    startShowingVideo()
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
                }
                Player.STATE_ENDED -> {
                    originalZapVideoPlayer?.seekTo(0)
                }
                Player.STATE_IDLE -> {}
                Player.STATE_READY -> {
                    startShowingVideo()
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

        val zapBackWidthToHeightRation = 1.33 // 4:3
        val zapBackWidthToScreenPercent = 0.9 // 83% of screen width.

    }

    fun toggleAllReactionsList(
        zapReactionClickListener: OnItemClickListener<String>,
        reactionList: List<ZapReactionItem>,
        feedType: String,
        positionInView: Int
    ) {
        if (binding.rvAllEmojiReactionList.visibility == View.VISIBLE) {
            binding.rvAllEmojiReactionList.visibility = View.GONE
            binding.allReactionListContainer.visibility = View.GONE
        } else {

            binding.feedRank = positionInView
            if (zapBackDetails?.parentZapDetails == null) {
                ZapEventTrackerHelper(context).trackClickAddZapReaction(
                    zapBackDetails!!,
                    feedType,
                    positionInView,
                    binding.zapBackViewPager.currentItem,
                    pagerAdapter?.count ?: 1
                )
            } else {
                ZapEventTrackerHelper(context).trackClickAddZapReaction(
                    zapBackDetails!!,
                    feedType,
                    positionInView,
                    binding.zapBackViewPager.currentItem,
                    pagerAdapter?.count ?: 1
                )
            }
            val allReactions =
                ZapReactionUtil.getZapReactionsList(reactionList, context)
            val zapReactions = ZapReactions()
            zapReactions.count = allReactions.size
            zapReactions.allReactions = allReactions
            this.zapReactionClickListener = zapReactionClickListener
            binding.rvAllEmojiReactionList.setMaxSpanSize(4)
            binding.rvAllEmojiReactionList.setReactionList(
                zapReactions,
                ZapEmojiReactionListView.REACTION_LIST_STYLE.GRID
            )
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
            zapReactionClickListener?.onItemClick(view, binding.feedRank, reactionId)
        }

    fun playReactionAnimation(
        reactionId: String,
        view: View,
        position: Int,
        reactionList: List<ZapReactionItem>,
    ) {
        val zapReactionInfo: ZapReactionInfo? =
            ZapReactionUtil.getZapReactionsList(reactionList, context)
                .firstOrNull { it.reactionId == reactionId }
        zapReactionInfo?.let {
            binding.reactionLottieAnimationView.visibility = View.VISIBLE
            binding.reactionLottieAnimationView.setAnimation(
                zapReactionInfo.reactionAnimationResource,
                null
            )
            binding.reactionLottieAnimationView.playAnimation()
            binding.reactionLottieAnimationView.addAnimatorListener(object :
                Animator.AnimatorListener {
                override fun onAnimationStart(animation: Animator) {
                }

                override fun onAnimationEnd(animation: Animator) {
                    binding.reactionLottieAnimationView.visibility = View.GONE
                    binding.reactionLottieAnimationView.removeAllAnimatorListeners()

                }

                override fun onAnimationCancel(animation: Animator) {
                }

                override fun onAnimationRepeat(animation: Animator) {
                }
            })
        }
    }

    fun closeAllOpenFloatingViews() {
//        binding.deleteZapContainer.visibility = View.GONE
        binding.rvAllEmojiReactionList.visibility = View.GONE
        binding.allReactionListContainer.visibility = View.GONE
//        binding.allReactionListContainer.visibility = View.GONE
    }


    fun showUndoRemovingRecommendZapView(rootView: TurnipZapBaseView, zapDetails: ZapDetails) {
        binding.recommendLessZapContainer.visibility =
            if (zapDetails.showUndoRemovingRecommendedZapView) View.VISIBLE else View.GONE
    }

    class MyFragmentPagerAdapter(
        val mContext: Context,
        val zapBackDetails: ZapBackDetails,
        val viewZapBackClickListener: com.rooms.ui.zap.adapter.OnItemClickListener<ZapDetails>?,
        val viewProfileClickListener: com.rooms.ui.zap.adapter.OnItemClickListener<ZapDetails>?,
        val viewZappingThisClickListener: com.rooms.ui.zap.adapter.OnItemClickListener<ZapDetails>?,
        val deleteZapClickListener: com.rooms.ui.zap.adapter.OnItemClickListener<ZapDetails>?,
        val recommendLessClickListener: com.rooms.ui.zap.adapter.OnItemClickListener<ZapDetails>?,
        val undoRecommendLessClickListener: com.rooms.ui.zap.adapter.OnItemClickListener<ZapDetails>?,
        val onTagClickListener: com.rooms.ui.zap.adapter.OnItemClickListener<TaggingStickerSprites>?,
        val onLinkClickListener: com.rooms.ui.zap.adapter.OnItemClickListener<LinkStickerSprites>?,
        val currentItem: Int,
        val viewPager: ViewPager
    ) : PagerAdapter() {
        private lateinit var layout: View
        private var zapBackImageView: ImageView? = null

        val parentJob = Job()
        val coroutineContext: CoroutineContext get() = parentJob + Dispatchers.Default
        val scope = CoroutineScope(coroutineContext)

        init {

            viewPager.currentItem = currentItem
        }

        override fun instantiateItem(container: ViewGroup, position: Int): Any {
            val inflater = LayoutInflater.from(mContext)
            var finalPosition = position
            if (position != 0) {
                finalPosition = position - 1
            }

            layout =
                when (position) {
                    0 -> {
                        inflater.inflate(R.layout.fragment_overlap_zero, container, false) as View
                    }
                    count - 1 -> {
                        inflater.inflate(R.layout.fragment_overlap_last, container, false) as View
                    }
                    else -> {
                        inflater.inflate(R.layout.fragment_overlap, container, false) as View
                    }
                }

            setZapBackViewContinerDimension(layout)

            when (position) {
                0 -> {
                    if (zapBackDetails.deleted == false) {
                        Glide.with(mContext).load(zapBackDetails.fileUrl)
                            .transform(RoundedCorners(ZAP_BACK_ROUNDED_CORNER_RADIUS))
                            .diskCacheStrategy(DiskCacheStrategy.ALL)
                            .thumbnail(
                                Glide.with(mContext).load(zapBackDetails.fileThumbnailUrl)
                                    .priority(Priority.IMMEDIATE)
                                    .transform(
                                        BlurTransformation(25),
                                        CenterCrop(),
                                        RoundedCorners(ZAP_BACK_ROUNDED_CORNER_RADIUS)
                                    )
                            )
                            .into(layout.ImageZapBackView)
                        layout.deleteZapContainer.visibility = View.GONE

                        if (zapBackDetails.profileId == AuthPrefsUtil.getPrimaryClubId())
                            layout.zap_options.visibility = View.VISIBLE
                        else {
                            layout.zap_options.visibility = View.GONE
                        }
                        if (zapBackDetails.basis == BaseZapDetails.ZapBasis.RECOMMENDED.value) {
                            layout.zap_recommend_less.visibility = View.VISIBLE
                        } else {
                            layout.zap_recommend_less.visibility = View.GONE
                            layout.zap_recommend_less.visibility = View.VISIBLE
                        }

                        if (zapBackDetails.zapBackCount!! > 0) {
                            layout.zapBackCount.visibility = View.VISIBLE
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                layout.zapBackCount.setTextAppearance(R.style.Rubik14spWhiteNormal)
                            }
                            layout.zapBackCount.text =
                                mContext.resources.getString(
                                    R.string.zapping_this_text,
                                    zapBackDetails.zapBackCount
                                )

                            layout.zapBackCount.setCompoundDrawablesWithIntrinsicBounds(
                                R.drawable.ic_zap_icon_active,
                                0,
                                0,
                                0
                            )

                        }
//                        fetchZapBackCounts(zapBackDetails)
                        if (zapBackDetails?.viewable?.not()) {
                            Glide.with(mContext).load(zapBackDetails.fileUrl)
                                .transform(
                                    BlurTransformation(40),
                                    CenterCrop(),
                                    RoundedCorners(ZAP_BACK_ROUNDED_CORNER_RADIUS)
                                )
                                .diskCacheStrategy(DiskCacheStrategy.ALL)
                                .into(layout.ImageZapBackView)
                            layout.privateZapView.visibility = View.VISIBLE

                        } else {
                            layout.privateZapView.visibility = View.GONE
                        }
                        try {
                            val imglyPhotoMetadata = zapBackDetails.metadata
                            if (imglyPhotoMetadata?.photoEditModel.isNullOrEmpty().not()) {
                                val taggingData = Gson().fromJson(
                                    imglyPhotoMetadata?.photoEditModel,
                                    TaggingStickerMetadata::class.java
                                )

                                val linkData = Gson().fromJson(
                                    imglyPhotoMetadata?.photoEditModel,
                                    LinkStickerMetadata::class.java
                                )


                                taggingData.operations.forEach { operation ->
                                    if (operation.type == ZapImageMetadataOperationsType.SPRITE.type) {
                                        operation.options.sprites.forEach { sprite ->
                                            if (sprite.options.metadata.profileId.isNullOrEmpty()
                                                    .not()
                                            )
                                                drawTagsOnZap(container, sprite)


                                        }
                                    }
                                }

                                linkData.operations.forEach { operation ->
                                    if (operation.type == ZapImageMetadataOperationsType.SPRITE.type) {
                                        operation.options.sprites.forEach { sprite ->
                                            if (sprite.options.metadata.link.isNullOrEmpty()
                                                    .not()
                                            ) {
                                                drawLinksOnZap(sprite)
                                            }
                                        }
                                    }

                                }
                            }

                        } catch (exception: Exception) {
                            // do nothing. Won't show tags
                        }
                    } else {
                        Glide.with(mContext).load(R.drawable.ic_deleted_zap_back)
                            .transform(RoundedCorners(ZAP_BACK_ROUNDED_CORNER_RADIUS))
                            .into(layout.ImageZapBackView)
                    }
                    ClubCommonUtil.setZapDisplayNameZapBack(
                        zapBackDetails,
                        mContext,
                        layout.name
                    )
                    layout.date.text =
                        DateTimeUtil.formattedTimeToTimeAgo(zapBackDetails.timestamp)


                    if (zapBackDetails.subText.isNullOrEmpty().not()) {
                        layout.subtext_container.visibility = VISIBLE
                        layout.sub_text.text = zapBackDetails.subText
                    } else {
                        layout.sub_text.visibility = GONE
                    }

                    Glide.with(mContext).load(zapBackDetails.userProfilePic)
                        .circleCrop()
                        .into(layout.userImage)
                    zapBackDetails.parents?.let {

                        ClubCommonUtil.setZappedUserDisplayName(
                            zapBackDetails.parents?.get(0)!!,
                            mContext,
                            layout.zappedUsername
                        )

                        Glide.with(mContext)
                            .load(zapBackDetails.parents?.get(0)?.userProfilePic)
                            .circleCrop()
                            .into(layout.zappedUserImage)
                    }
                    layout.zapBackHeader.zapHeaderbackgroundGradientDrawable(
                        Color.parseColor(zapBackDetails.dominantDarkColor),
                        Color.parseColor(zapBackDetails.baseGradientColor)
                    )
                    layout.zapBackContainer.zapContainerbackgroundGradientDrawable(
                        Color.parseColor(zapBackDetails.dominantDarkColor),
                        Color.parseColor(zapBackDetails.baseGradientColor)
                    )
                }
                else -> {
                    if (zapBackDetails.parents!![finalPosition].deleted == false) {
                        Glide.with(mContext).load(zapBackDetails.parents!![finalPosition].fileUrl)
                            .transform(RoundedCorners(ZAP_BACK_ROUNDED_CORNER_RADIUS))
                            .diskCacheStrategy(DiskCacheStrategy.ALL)
                            .thumbnail(
                                Glide.with(mContext)
                                    .load(zapBackDetails.parents!![finalPosition].fileThumbnailUrl)
                                    .priority(Priority.IMMEDIATE)
                                    .transform(

                                        BlurTransformation(40),
                                        CenterCrop(),
                                        RoundedCorners(ZAP_BACK_ROUNDED_CORNER_RADIUS)
                                    )
                            )
                            .into(layout.ImageZapBackView)
                        if (zapBackDetails.parents!![finalPosition].zapBackCount!! > 0) {
                            layout.zapBackCount.visibility = View.VISIBLE
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                layout.zapBackCount.setTextAppearance(R.style.Rubik14spWhiteNormal)
                            }
                            layout.zapBackCount.text =
                                mContext.resources.getString(
                                    R.string.zapping_this_text,
                                    zapBackDetails.parents!![finalPosition].zapBackCount
                                )

                            layout.zapBackCount.setCompoundDrawablesWithIntrinsicBounds(
                                R.drawable.ic_zap_icon_active,
                                0,
                                0,
                                0
                            )

                        }
                        layout.deleteZapContainer.visibility = View.GONE

//                        fetchZapBackCounts(zapBackDetails.parents?.get(finalPosition))
                        if (zapBackDetails.parents?.get(finalPosition)?.profileId == AuthPrefsUtil.getPrimaryClubId()) {
                            layout.zap_options.visibility = View.VISIBLE
                        } else {
                            layout.zap_options.visibility = View.GONE
                        }

                        if (zapBackDetails.parents?.get(finalPosition)?.basis == BaseZapDetails.ZapBasis.RECOMMENDED.value) {
                            layout.zap_recommend_less.visibility = View.VISIBLE
                        } else {
                            layout.zap_recommend_less.visibility = View.GONE
                            layout.zap_recommend_less.visibility = View.VISIBLE
                        }
//                        if (zapBackDetails.parents?.get(finalPosition)?.showUndoRemovingRecommendedZapView == true) {
//                            layout.recommendLessZapContainer.visibility = View.VISIBLE
//                        } else {
//                            layout.recommendLessZapContainer.visibility = View.GONE
//                        }
                        if (zapBackDetails.parents!![finalPosition]?.viewable?.not() ?: true) {
                            Glide.with(mContext)
                                .load(zapBackDetails.parents!![finalPosition].fileUrl)
                                .transform(
                                    BlurTransformation(25),
                                    CenterCrop(),
                                    RoundedCorners(ZAP_BACK_ROUNDED_CORNER_RADIUS)
                                )
                                .diskCacheStrategy(DiskCacheStrategy.ALL)
                                .into(layout.ImageZapBackView)
                            layout.privateZapView.visibility = View.VISIBLE
                        } else {
                            layout.privateZapView.visibility = View.GONE
                        }
                        try {
                            val imglyPhotoMetadata =
                                zapBackDetails.parents!![finalPosition]?.metadata
                            if (imglyPhotoMetadata?.photoEditModel.isNullOrEmpty().not()) {
                                val taggingData = Gson().fromJson(
                                    imglyPhotoMetadata?.photoEditModel,
                                    TaggingStickerMetadata::class.java
                                )

                                val linkData = Gson().fromJson(
                                    imglyPhotoMetadata?.photoEditModel,
                                    LinkStickerMetadata::class.java
                                )
                                taggingData.operations.forEach { operation ->
                                    if (operation.type == ZapImageMetadataOperationsType.SPRITE.type) {
                                        operation.options.sprites.forEach { sprite ->
                                            if (sprite.options.metadata.profileId.isNullOrEmpty()
                                                    .not()
                                            )
                                                drawTagsOnZap(container, sprite)

                                        }
                                    }
                                }
                                linkData.operations.forEach { operation ->
                                    if (operation.type == ZapImageMetadataOperationsType.SPRITE.type) {
                                        operation.options.sprites.forEach { sprite ->
                                            if (sprite.options.metadata.link.isNullOrEmpty()
                                                    .not()
                                            ) {
                                                drawLinksOnZap(sprite)
                                            }
                                        }
                                    }

                                }
                            }

                        } catch (exception: Exception) {
                            // do nothing. Won't show tags
                        }
                    } else {
                        Glide.with(mContext).load(R.drawable.ic_deleted_zap_back)
                            .transform(RoundedCorners(ZAP_BACK_ROUNDED_CORNER_RADIUS))
                            .into(layout.ImageZapBackView)
                    }
                    val subtext = zapBackDetails.parents!![finalPosition].subText;

                    if (subtext.isNullOrEmpty().not()) {
                        layout.subtext_container.visibility = VISIBLE
                        layout.sub_text.text = subtext
                    } else {
                        layout.sub_text.visibility = GONE
                    }

                    ClubCommonUtil.setZapDisplayNameZapBack(
                        zapBackDetails.parents!![finalPosition],
                        mContext,
                        layout.name
                    )
                    layout.date.text =
                        DateTimeUtil.formattedTimeToTimeAgo(zapBackDetails.parents!![finalPosition].timestamp)
                    Glide.with(mContext)
                        .load(zapBackDetails.parents!![finalPosition].userProfilePic)
                        .circleCrop()
                        .into(layout.userImage)
                    zapBackDetails.parents?.get(finalPosition)?.parentZapDetails?.let {

                        ClubCommonUtil.setZappedUserDisplayName(
                            it,
                            mContext,
                            layout.zappedUsername
                        )

                        Glide.with(mContext)
                            .load(it.userProfilePic)
                            .circleCrop()
                            .into(layout.zappedUserImage)
                    }
                    layout.zapBackHeader.zapHeaderbackgroundGradientDrawable(
                        Color.parseColor(zapBackDetails.parents?.get(finalPosition)?.dominantDarkColor),
                        Color.parseColor(zapBackDetails.parents?.get(finalPosition)?.baseGradientColor)
                    )
                    layout.zapBackContainer.zapContainerbackgroundGradientDrawable(
                        Color.parseColor(zapBackDetails.parents?.get(finalPosition)?.dominantColor),
                        Color.parseColor(zapBackDetails.parents?.get(finalPosition)?.baseGradientColor)
                    )
                }
            }
            zapBackImageView = layout.ImageZapBackView
            layout.ImageZapBackView.setOnClickListener {
                viewZapBackClickListener?.let { viewZapBackClickListener ->
                    if (viewPager.currentItem == position) {
                        if (position == 0) {
                            viewZapBackClickListener.onItemClick(it, finalPosition, zapBackDetails)
                        } else {
                            viewZapBackClickListener.onItemClick(
                                it,
                                finalPosition,
                                zapBackDetails.parents!![finalPosition]
                            )
                        }
                    }
                }
            }
            layout.name.setOnClickListener {
                viewProfileClickListener?.let { viewProfileClickListener ->
                    if (position == 0) {
                        viewProfileClickListener.onItemClick(
                            it,
                            finalPosition,
                            zapBackDetails
                        )
                    } else {
                        viewProfileClickListener.onItemClick(
                            it,
                            finalPosition,
                            zapBackDetails.parents!![finalPosition]
                        )
                    }
                }
            }
            layout.zap_options.setOnClickListener {
                val parentLayout = getItemAt(container, position)
                if (parentLayout.deleteZapContainer.visibility == View.VISIBLE) {
                    parentLayout.deleteZapContainer.visibility = View.GONE
                } else {
                    parentLayout.deleteZapContainer.visibility = View.VISIBLE
                }
            }
            layout.userImage.setOnClickListener {
                viewProfileClickListener?.let { viewProfileClickListener ->
                    if (position == 0) {
                        viewProfileClickListener.onItemClick(
                            it,
                            finalPosition,
                            zapBackDetails
                        )
                    } else {
                        viewProfileClickListener.onItemClick(
                            it,
                            finalPosition,
                            zapBackDetails.parents!![finalPosition]
                        )
                    }
                }
            }
            layout.zappedUsername.setOnClickListener { view ->
                viewProfileClickListener?.let { viewProfileClickListener ->
                    if (position == 0) {
                        viewProfileClickListener.onItemClick(
                            view,
                            finalPosition,
                            zapBackDetails.parents!![0]
                        )
                    } else {
                        zapBackDetails.parents?.get(finalPosition)?.parentZapDetails?.let { profileId ->
                            viewProfileClickListener.onItemClick(view, finalPosition, profileId)
                        }
                    }
                }
            }
            layout.zappedUserImage.setOnClickListener { view ->
                viewProfileClickListener?.let { viewProfileClickListener ->
                    if (position == 0) {
                        viewProfileClickListener.onItemClick(
                            view,
                            finalPosition,
                            zapBackDetails.parents?.get(0)!!
                        )
                    } else {
                        zapBackDetails.parents?.get(finalPosition)?.parentZapDetails?.let { profileId ->
                            viewProfileClickListener.onItemClick(view, finalPosition, profileId)
                        }
                    }
                }
            }
            layout.zapBackCount.setOnClickListener {
                viewZappingThisClickListener?.let { viewZappingThisClickListener ->
                    if (position == 0) {
                        viewZappingThisClickListener.onItemClick(it, finalPosition, zapBackDetails)
                    } else if (zapBackDetails.parents != null) {
                        viewZappingThisClickListener.onItemClick(
                            it,
                            finalPosition,
                            zapBackDetails.parents!![finalPosition]
                        )
                    }
                }
            }
            layout.zap_recommend_less.setOnClickListener {
                if (position == 0) {
                    zapBackDetails.currentPosition = viewPager.currentItem
                    recommendLessClickListener?.onItemClick(it, finalPosition, zapBackDetails)
                } else if (zapBackDetails.parents != null) {
                    zapBackDetails.parents!![finalPosition].currentPosition = viewPager.currentItem
                    recommendLessClickListener?.onItemClick(
                        it,
                        finalPosition,
                        zapBackDetails.parents!![finalPosition]
                    )
                }
            }
//            layout.recommendLessZapContainer.undoRecommendLessButton.setOnClickListener {
//
//                if (position == 0) {
//                    zapBackDetails.currentPosition = viewPager.currentItem
//                    undoRecommendLessClickListener?.onItemClick(it, finalPosition, zapBackDetails)
//
//                } else if (zapBackDetails.parents != null) {
//                    zapBackDetails.parents!![finalPosition].currentPosition = viewPager.currentItem
//
//                    undoRecommendLessClickListener?.onItemClick(
//                        it,
//                        finalPosition,
//                        zapBackDetails.parents!![finalPosition]
//                    )
//                }
//            }
            layout.deleteZapContainer.setOnClickListener {
                deleteZapClickListener?.let { deleteZapClickListener ->
                    if (position == 0) {
                        deleteZapClickListener.onItemClick(it, finalPosition, zapBackDetails)
                    } else {
                        deleteZapClickListener.onItemClick(
                            it,
                            finalPosition,
                            zapBackDetails.parents!![finalPosition]
                        )
                    }
                }
            }
            container.addView(layout)
            return layout
        }

        override fun isViewFromObject(view: View, `object`: Any): Boolean {
            return view === `object`
        }

        override fun getCount(): Int {
            return (zapBackDetails.parents?.size ?: 0) + 1
        }

        override fun destroyItem(container: ViewGroup, position: Int, `object`: Any) {
            (container as ViewPager).removeView(`object` as View)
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
            val initialZapBackWidth = (width * zapBackWidthToScreenPercent).toInt()
            view.ImageZapBackView.layoutParams.width = initialZapBackWidth
            view.ImageZapBackView.layoutParams.height =
                (initialZapBackWidth * zapBackWidthToHeightRation).toInt()
            view.privateZapView.layoutParams.width = initialZapBackWidth
            view.privateZapView.layoutParams.height =
                (initialZapBackWidth * zapBackWidthToHeightRation).toInt()
//            view.ThumbnailImageZapBackView.layoutParams.width = initialZapBackWidth

//            view.zapBackContainer.layoutParams.height =
//                (initialZapBackWidth  * zapBackWidthToHeightRation).toInt()
        }

        fun View.zapHeaderbackgroundGradientDrawable(
            @ColorInt startColor: Int,
            @ColorInt endColor: Int
        ) {
            val h = this.height.toFloat()
            val shapeDrawable = GradientDrawable()
            shapeDrawable.shape = GradientDrawable.RECTANGLE
//            val roundCornersRadius = FloatArray(8) { ZAP_ORIGINAL_ROUNDED_CORNER_RADIUS_FLOAT }
            shapeDrawable.cornerRadii = floatArrayOf(
                ZAP_ORIGINAL_ROUNDED_CORNER_RADIUS_FLOAT,
                ZAP_ORIGINAL_ROUNDED_CORNER_RADIUS_FLOAT,
                ZAP_ORIGINAL_ROUNDED_CORNER_RADIUS_FLOAT,
                ZAP_ORIGINAL_ROUNDED_CORNER_RADIUS_FLOAT,
                0f,
                0f,
                0f,
                0f
            )
            shapeDrawable.gradientType = GradientDrawable.LINEAR_GRADIENT
            shapeDrawable.gradientType = GradientDrawable.LINEAR_GRADIENT;
            shapeDrawable.colors = intArrayOf(startColor, endColor)
            this.background = shapeDrawable
        }

        fun View.zapContainerbackgroundGradientDrawable(
            @ColorInt startColor: Int,
            @ColorInt endColor: Int
        ) {
            val h = this.height.toFloat()
            val shapeDrawable = GradientDrawable()
            shapeDrawable.shape = GradientDrawable.RECTANGLE
            val roundCornersRadius = FloatArray(8) { ZAP_ORIGINAL_ROUNDED_CORNER_RADIUS_FLOAT }
            shapeDrawable.cornerRadii = roundCornersRadius
            shapeDrawable.gradientType = GradientDrawable.LINEAR_GRADIENT
            shapeDrawable.gradientType = GradientDrawable.LINEAR_GRADIENT;
            shapeDrawable.colors = intArrayOf(startColor, endColor)
            this.background = shapeDrawable
        }

        private fun drawTagsOnZap(currentZapView: ViewGroup, sprite: TaggingStickerSprites) {
//            scope.launch(Dispatchers.IO) {

            val emptyTaggedView =
                LayoutInflater.from(mContext).inflate(R.layout.empty_tagged_view, null)
            emptyTaggedView.tag = "emptyTaggedView"

            layout.zapBackContainer.addView(emptyTaggedView)
            val emptyTaggedViewLayoutParams = emptyTaggedView.layoutParams
            emptyTaggedViewLayoutParams.width =
                (sprite.options.dimensions.x
                        * layout.ImageZapBackView.layoutParams.width).toInt()
            emptyTaggedViewLayoutParams.height =
                (sprite.options.dimensions.y
                        * layout.ImageZapBackView.layoutParams.height).toInt()
            emptyTaggedView.layoutParams = emptyTaggedViewLayoutParams

            val xCoordinate =
                ((sprite.options?.position?.x
                        * (layout.ImageZapBackView.layoutParams.width))
                        - emptyTaggedViewLayoutParams.width / 2)
            val yCoordinate =
                ((sprite.options?.position?.y
                        * (layout.ImageZapBackView.layoutParams.height))
                        - emptyTaggedViewLayoutParams.height / 2)

            emptyTaggedView.translationX = xCoordinate.toFloat()
            emptyTaggedView.translationY = yCoordinate.toFloat()
            emptyTaggedView.rotation =
                (sprite.options?.rotation
                    ?: 0f) * 57.29f
            emptyTaggedView.setOnClickListener {
                onTagClickListener?.onItemClick(it, -1, sprite)
            }
//            }
        }

        private fun drawLinksOnZap(sprite: LinkStickerSprites) {
//            scope.launch(Dispatchers.IO) {

            val emptyTaggedView =
                LayoutInflater.from(mContext).inflate(R.layout.empty_tagged_view, null)
            emptyTaggedView.tag = "emptyTaggedView"

            layout.zapBackContainer.addView(emptyTaggedView)
            val emptyTaggedViewLayoutParams = emptyTaggedView.layoutParams
            emptyTaggedViewLayoutParams.width =
                (sprite.options.dimensions.x
                        * layout.ImageZapBackView.layoutParams.width).toInt()
            emptyTaggedViewLayoutParams.height =
                (sprite.options.dimensions.y
                        * layout.ImageZapBackView.layoutParams.height).toInt()
            emptyTaggedView.layoutParams = emptyTaggedViewLayoutParams

            val xCoordinate =
                ((sprite.options?.position?.x
                        * (layout.ImageZapBackView.layoutParams.width))
                        - emptyTaggedViewLayoutParams.width / 2)
            val yCoordinate =
                ((sprite.options?.position?.y
                        * (layout.ImageZapBackView.layoutParams.height))
                        - emptyTaggedViewLayoutParams.height / 2)

            emptyTaggedView.translationX = xCoordinate.toFloat()
            emptyTaggedView.translationY = yCoordinate.toFloat()
            emptyTaggedView.rotation =
                (sprite.options?.rotation
                    ?: 0f) * 57.29f
            emptyTaggedView.setOnClickListener {
                onLinkClickListener?.onItemClick(it, -1, sprite)
            }
        }


    }

    fun setOnTagClickListener(onTagClickListener: com.rooms.ui.zap.adapter.OnItemClickListener<TaggingStickerSprites>) {
        this.onTagClickListener = onTagClickListener
    }

    fun setOnLinkClickListener(onLinkClickListener: com.rooms.ui.zap.adapter.OnItemClickListener<LinkStickerSprites>) {
        this.onLinkClickListener = onLinkClickListener
    }

}