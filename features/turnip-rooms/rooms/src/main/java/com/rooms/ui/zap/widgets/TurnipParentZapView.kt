package com.rooms.ui.zap.widgets

import android.animation.Animator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.databinding.DataBindingUtil
import com.bumptech.glide.Glide
import com.bumptech.glide.Priority
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.TurnipParentZapViewBinding
import com.google.android.exoplayer2.ExoPlaybackException
import com.google.android.exoplayer2.PlaybackParameters
import com.google.android.exoplayer2.Player
import com.google.android.exoplayer2.SimpleExoPlayer
import com.google.android.exoplayer2.Timeline
import com.google.android.exoplayer2.source.ProgressiveMediaSource
import com.google.android.exoplayer2.source.TrackGroupArray
import com.google.android.exoplayer2.trackselection.TrackSelectionArray
import com.google.android.exoplayer2.ui.PlayerView
import com.google.android.exoplayer2.upstream.DefaultDataSourceFactory
import com.google.gson.Gson
import com.rooms.database.zapReaction.ZapReactionItem
import com.rooms.network.data.zap.LinkStickerMetadata
import com.rooms.network.data.zap.LinkStickerSprites
import com.rooms.network.data.zap.TaggingStickerMetadata
import com.rooms.network.data.zap.TaggingStickerSprites
import com.rooms.network.data.zap.ZapDetails
import com.rooms.network.data.zap.ZapFeedChainItem
import com.rooms.network.data.zap.ZapImageMetadataOperationsType
import com.rooms.network.data.zap.ZapReactionInfo
import com.rooms.network.data.zap.ZapReactions
import com.rooms.network.data.zap.reaction.ZapEmojiReactionListView
import com.rooms.ui.zap.ZapEventTrackerHelper
import com.rooms.ui.zap.adapter.ZapContentType
import com.rooms.util.AudioRoomCommonUtils.dpToPixel
import com.rooms.util.ClubCommonUtil.setZapDisplayNameWithZappedText
import com.rooms.util.DateTimeUtil
import com.rooms.util.ZapReactionUtil
import com.turnipstyle.UiUtil
import com.turnipstyle.UiUtil.parseColorNonEmpty
import gg.turnip.auth.util.AuthPrefsUtil
import gg.turnip.chat.ui.adapter.EmojiReactionListAdapter
import gg.turnip.chat.ui.interfaces.OnItemClickListener
import jp.wasabeef.glide.transformations.BlurTransformation
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlin.coroutines.CoroutineContext


class TurnipParentZapView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = R.attr.sb_message_user_style
) : TurnipBaseZapView(context, attrs, defStyle) {

    private val binding: TurnipParentZapViewBinding
    var parentZapDetails: ZapDetails? = null
    private var originalZapVideoPlayer: SimpleExoPlayer? = null
    private var zapReactionClickListener: OnItemClickListener<String>? = null

    private var onTagClickListener: com.rooms.ui.zap.adapter.OnItemClickListener<TaggingStickerSprites>? =
        null
    private var onLinkClickListener: com.rooms.ui.zap.adapter.OnItemClickListener<LinkStickerSprites>? =
        null

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
    }

    init {
        binding = DataBindingUtil.inflate(
            LayoutInflater.from(getContext()), R.layout.turnip_parent_zap_view, this, true
        )
    }


    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
    }


    override fun getBinding(): TurnipParentZapViewBinding {
        return binding
    }

    override fun getLayout(): View {
        return binding.root
    }


    override fun drawZap(feedItem: ZapFeedChainItem) {
        if (feedItem.zaps.isNullOrEmpty()) {
            return
        }
        val parentZapDetails = feedItem.zaps.get(0)
        this.parentZapDetails = parentZapDetails
        setZapDisplayNameWithZappedText(parentZapDetails, context, binding.name, binding.zappedtv)
        binding.date.text = DateTimeUtil.formattedTimeToTimeAgo(parentZapDetails.timestamp)
        Glide.with(context).load(parentZapDetails.userProfilePic).circleCrop()
            .into(binding.userImage)

        binding.zapHeader.zapHeaderbackgroundGradientDrawable(
            parseColorNonEmpty(parentZapDetails.dominantDarkColor),
            parseColorNonEmpty(parentZapDetails.baseGradientColor)
        )
        if (parentZapDetails.baseCaption.isNullOrEmpty().not()) {
            binding.zapFooter.visibility = View.VISIBLE
            binding.captionTitle.text = parentZapDetails.footerCaption
            binding.captionSubTitle.text = parentZapDetails.baseCaption
            binding.zapFooter.zapFooterBackgroundGradientDrawable(
                parseColorNonEmpty(parentZapDetails.captionColor),
                parseColorNonEmpty(parentZapDetails.captionDarkColor)
            )
        } else {
            binding.zapFooter.visibility = View.GONE
            // Top margin of EmojiListView  needs to be adjusted if zapfooter is not showing
            val params = binding.rvZapEmojiReactionList.layoutParams as ViewGroup.MarginLayoutParams
            params.topMargin = UiUtil.dpToPx(8f, context)
        }
        binding.zapContainer.zapContainerbackgroundGradientDrawable(
            parseColorNonEmpty(parentZapDetails.dominantColor),
            parseColorNonEmpty(parentZapDetails.baseGradientColor)
        )
        drawOriginalZap(parentZapDetails)

        if (feedItem.showUndoRemovingRecommendedZapView == true) {
            binding.recommendLessZapContainer.root.visibility = View.VISIBLE
        } else {
            binding.recommendLessZapContainer.root.visibility = View.GONE
        }

        wireListeners(parentZapDetails)
        binding.zapContainer.removeAllViews()
        binding.zapContainer.addView(binding.imageOriginalZap)
        binding.zapContainer.addView(binding.privateZapView)

        if (parentZapDetails.subText.isNullOrEmpty().not()) {
            binding.subtextContainer.visibility = VISIBLE
            binding.subText.text = parentZapDetails.subText
        } else {
            binding.subtextContainer.visibility = GONE
            binding.subText.text = null
        }
        if (feedItem.chainHeader != null && feedItem.chainHeader.text?.isNotEmpty() == true) {
            binding.headerTitleView.visibility = View.VISIBLE
            binding.headerTitleView.findViewById<TextView>(R.id.text_desc).text =
                feedItem.chainHeader.text
            if (feedItem.chainHeader.iconUrl.isNullOrEmpty()) {
                binding.headerTitleView.findViewById<ImageView>(R.id.icon).visibility = View.GONE
            } else {
                Glide.with(context).load(feedItem.chainHeader.iconUrl).into(
                    binding.headerTitleView.findViewById(R.id.icon)
                )
            }
        } else {
            binding.headerTitleView.visibility = View.GONE
        }

        try {
            val imglyPhotoMetadata = parentZapDetails.metadata
            if (imglyPhotoMetadata?.photoEditModel.isNullOrEmpty().not()) {
                val taggingData = Gson().fromJson(
                    imglyPhotoMetadata?.photoEditModel, TaggingStickerMetadata::class.java
                )
                val linkData = Gson().fromJson(
                    imglyPhotoMetadata?.photoEditModel, LinkStickerMetadata::class.java
                )

                taggingData.operations.forEach { operation ->
                    if (operation.type == ZapImageMetadataOperationsType.SPRITE.type) {
                        operation.options.sprites.forEach { sprite ->
                            if (sprite.options.metadata.profileId.isNullOrEmpty().not()) {
                                drawTagsOnZap(sprite)
                            }
                        }
                    }

                }
                linkData.operations.forEach { operation ->
                    if (operation.type == ZapImageMetadataOperationsType.SPRITE.type) {
                        operation.options.sprites.forEach { sprite ->
                            if (sprite.options.metadata.link.isNullOrEmpty().not()) {
                                drawLinksOnZap(sprite)
                            }
                        }
                    }

                }
            }

        } catch (exception: Exception) {
            // do nothing. Won't show tags
        }
    }

    private fun drawTagsOnZap(sprite: TaggingStickerSprites) {
        val emptyTaggedView =
            LayoutInflater.from(context).inflate(R.layout.empty_tagged_view, null)
        emptyTaggedView.tag = "emptyTaggedView"
        binding.zapContainer.addView(emptyTaggedView)
        val emptyTaggedViewLayoutParams = emptyTaggedView.layoutParams
        emptyTaggedViewLayoutParams.width =
            ((sprite.options.dimensions.x
                ?: 1).toFloat() * binding.imageOriginalZap.width).toInt()
        emptyTaggedViewLayoutParams.height =
            ((sprite.options.dimensions.y
                ?: 1).toFloat() * binding.imageOriginalZap.height).toInt()
        emptyTaggedView.layoutParams = emptyTaggedViewLayoutParams

        val xCoordinate =
            ((sprite.options.position.x
                    * binding.imageOriginalZap.width)
                    - emptyTaggedViewLayoutParams.width / 2)
        val yCoordinate =
            ((sprite.options.position.y
                    * binding.imageOriginalZap.height)
                    - emptyTaggedViewLayoutParams.height / 2)

        emptyTaggedView.translationX = xCoordinate.toFloat()
        emptyTaggedView.translationY = yCoordinate.toFloat()
        emptyTaggedView.rotation =
            (sprite.options?.rotation
                ?: 0f) * 57.29f
        emptyTaggedView.setOnClickListener {
            sprite.referrerZapID = parentZapDetails?._id
            onTagClickListener?.onItemClick(it, -1, sprite)
        }
    }

    private fun drawLinksOnZap(sprite: LinkStickerSprites) {
        val emptyTaggedView =
            LayoutInflater.from(context).inflate(R.layout.empty_tagged_view, null)
        emptyTaggedView.tag = "emptyTaggedView"
        binding.zapContainer.addView(emptyTaggedView)
        val emptyTaggedViewLayoutParams = emptyTaggedView.layoutParams
        emptyTaggedViewLayoutParams.width =
            ((sprite.options.dimensions.x
                ?: 1).toFloat() * binding.imageOriginalZap.width).toInt()
        emptyTaggedViewLayoutParams.height =
            ((sprite.options.dimensions.y
                ?: 1).toFloat() * binding.imageOriginalZap.height).toInt()
        emptyTaggedView.layoutParams = emptyTaggedViewLayoutParams

        val xCoordinate =
            ((sprite.options.position.x
                    * binding.imageOriginalZap.width)
                    - emptyTaggedViewLayoutParams.width / 2)
        val yCoordinate =
            ((sprite.options.position.y
                    * binding.imageOriginalZap.height)
                    - emptyTaggedViewLayoutParams.height / 2)

        emptyTaggedView.translationX = xCoordinate.toFloat()
        emptyTaggedView.translationY = yCoordinate.toFloat()
        emptyTaggedView.rotation =
            (sprite.options.rotation
                ?: 0f) * 57.29f
        emptyTaggedView.setOnClickListener {
            onLinkClickListener?.onItemClick(it, -1, sprite)
        }
    }

    val parentJob = Job()
    val coroutineContext: CoroutineContext get() = parentJob + Dispatchers.Default
    val scope = CoroutineScope(coroutineContext)
    private fun drawOriginalZap(zapDetails: ZapDetails) {
        if (zapDetails.deleted == true) {
            Glide.with(context).load(R.drawable.ic_deleted_parent_zap).transform(RoundedCorners(50))
                .into(binding.deletedZapView)
            binding.deletedZapView.visibility = View.VISIBLE
            binding.zapContainer.visibility = View.GONE
            binding.zapBack.visibility = View.GONE
        } else {
            binding.zapContainer.visibility = View.VISIBLE
            if (zapDetails.ctaDetails != null && zapDetails.ctaDetails?.textColor != null) {
                zapDetails.ctaDetails?.let {
                    binding.zapLevelCta.visibility = VISIBLE
                    Glide.with(context).load(it.iconUrl).into(binding.ctaImage)
                    binding.ctaText.text = it.text
                    binding.ctaText.setTextColor(Color.parseColor(it.textColor))
                    val shape = GradientDrawable()
                    shape.cornerRadius = dpToPixel(24, context).toFloat()
                    shape.setColor(Color.parseColor(it.backgroundColor))
                    binding.zapLevelCta.background = shape
                }
            } else {
                binding.zapLevelCta.visibility = View.GONE
            }

            binding.zapBackCount.visibility = View.GONE
            binding.zapBack.visibility = View.VISIBLE
            binding.deletedZapView.visibility = View.GONE
            binding.zapOptionContainer.root.visibility = View.GONE
//            if (zapDetails.profileId == AuthPrefsUtil.getPrimaryClubId()) {
            binding.zapOptions.visibility = View.VISIBLE
//            } else {
//                binding.zapOptions.visibility = View.GONE
//            }

            if ((zapDetails.zapBackCount ?: 0) > 0) {
                binding.zapBackCount.visibility = View.VISIBLE
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    binding.zapBackCount.setTextAppearance(R.style.Rubik14spWhiteNormal)
                }
                binding.zapBackCount.text =
                    resources.getString(R.string.zapping_this_text, zapDetails.zapBackCount)
                binding.zapBackCount.setCompoundDrawablesWithIntrinsicBounds(
                    R.drawable.ic_zap_icon_active, 0, 0, 0
                )
            }
            when (zapDetails.contentType) {
                ZapContentType.IMAGE.value -> {
                    Glide.with(context).load(zapDetails.fileUrl)
                        .transform(RoundedCorners(ZAP_ORIGINAL_ROUNDED_CORNER_RADIUS))
                        .diskCacheStrategy(DiskCacheStrategy.ALL).thumbnail(
                            Glide.with(context).load(zapDetails.fileThumbnailUrl)
                                .priority(Priority.IMMEDIATE).transform(
                                    BlurTransformation(25),
                                    CenterCrop(),
                                    RoundedCorners(ZAP_ORIGINAL_ROUNDED_CORNER_RADIUS)
                                ).addListener( object : RequestListener<Drawable> {
                                    override fun onLoadFailed(
                                        e: GlideException?,
                                        model: Any?,
                                        target: Target<Drawable>?,
                                        isFirstResource: Boolean
                                    ): Boolean {
                                        return false
                                    }

                                    override fun onResourceReady(
                                        resource: Drawable?,
                                        model: Any?,
                                        target: Target<Drawable>?,
                                        dataSource: DataSource?,
                                        isFirstResource: Boolean
                                    ): Boolean {
                                        zapDetails.loadState = "thumbnail"
                                        return false
                                    }

                                })
                        ).addListener( object : RequestListener<Drawable> {
                            override fun onLoadFailed(
                                e: GlideException?,
                                model: Any?,
                                target: Target<Drawable>?,
                                isFirstResource: Boolean
                            ): Boolean {
                                return false
                            }

                            override fun onResourceReady(
                                resource: Drawable?,
                                model: Any?,
                                target: Target<Drawable>?,
                                dataSource: DataSource?,
                                isFirstResource: Boolean
                            ): Boolean {
                                zapDetails.loadState = "image"
                                return false
                            }
                        })
                        .into(binding.imageOriginalZap)
//                    binding.ThumbnailImageOriginalZapView.visibility = View.GONE
//                    binding.mediaContainer.visibility = View.GONE
                    binding.imageOriginalZap.visibility = View.VISIBLE
                }
                ZapContentType.VIDEO.value -> {
//                    binding.ThumbnailImageOriginalZapView.visibility = View.VISIBLE
//                    Glide.with(context).load(zapDetails.fileUrl)
//                        .transform(CenterCrop(), RoundedCorners(ZAP_ORIGINAL_ROUNDED_CORNER_RADIUS))
//                        .into(binding.ThumbnailImageOriginalZapView)
//                    binding.mediaContainer.visibility = View.GONE
//                    binding.ThumbnailImageOriginalZapView.visibility = View.VISIBLE
                    binding.imageOriginalZap.visibility = View.GONE
                }
            }

            if (zapDetails.viewable.not()) {
                setZapNotViewable(zapDetails)
            } else {
                setZapViewable()
            }
        }

    }

    fun showUndoRemovingRecommendZapView(feedItem: ZapFeedChainItem) {
//        if(rootView is TurnipParentZapView) {
        if (feedItem.showUndoRemovingRecommendedZapView == true) {
            binding.recommendLessZapContainer.root.visibility = View.VISIBLE
        } else {
            binding.recommendLessZapContainer.root.visibility = View.GONE

        }

//        }

    }

    private fun setZapNotViewable(zapDetails: ZapDetails) {
        Glide.with(context).load(zapDetails.fileUrl).transform(
            BlurTransformation(40),
            CenterCrop(),
            RoundedCorners(ZAP_ORIGINAL_ROUNDED_CORNER_RADIUS)
        ).diskCacheStrategy(DiskCacheStrategy.ALL).into(binding.imageOriginalZap)

        binding.privateZapView.visibility = View.VISIBLE
        binding.zapBack.setImageResource(R.drawable.ic_zap_back_button_disabled)
        binding.zapBack.isEnabled = false
    }

    private fun setZapViewable() {
        binding.privateZapView.visibility = View.GONE
        binding.zapBack.setImageResource(R.drawable.ic_zap_back_button)
        binding.zapBack.isEnabled = true
    }

    private fun wireListeners(parentZapDetails: ZapDetails) {
        binding.zapOptions.setOnClickListener {
            toggleZapOptionsView(parentZapDetails)
        }
        binding.zapOptionContainer.root.setOnClickListener {
            toggleZapOptionsView(parentZapDetails)

        }
//        binding.zapOptionContainer.rootView.zapOptionRootView.setOnClickListener {
//            toggleZapOptionsView(parentZapDetails)
//        }

    }

    private fun toggleZapOptionsView(parentZapDetails: ZapDetails) {
        if (binding.zapOptionContainer.root.visibility == View.VISIBLE) {
            binding.zapOptionContainer.root.visibility = View.GONE

        } else {
            binding.zapOptionContainer.root.visibility = View.VISIBLE
            if (parentZapDetails.profileId == AuthPrefsUtil.getPrimaryClubId()) {
                binding.zapOptionContainer.tvDelete.visibility = View.VISIBLE
            } else {
                binding.zapOptionContainer.tvDelete.visibility = View.GONE
            }
        }
            if (parentZapDetails.viewable) {
                binding.zapOptionContainer.tvShare.visibility = View.VISIBLE
            } else {
                binding.zapOptionContainer.tvShare.visibility = View.GONE
            }
    }


    fun removeVideoView(playerView: PlayerView) {
        originalZapVideoPlayer?.removeListener(originalPlayerEventListener)
//        binding.mediaContainer.removeView(playerView)
//        binding.mediaContainer.visibility = View.GONE
//        binding.ThumbnailImageOriginalZapView.visibility = View.VISIBLE
    }


    fun addVideoView(playerView: PlayerView, videoPlayer: SimpleExoPlayer) {
        originalZapVideoPlayer = videoPlayer
//        binding.mediaContainer.addView(playerView)
        playerView.player = originalZapVideoPlayer
        val dataSourceFactory = DefaultDataSourceFactory(this.context, "sample")
        val fileUrl = parentZapDetails?.fileUrl
        fileUrl?.let {
            val videoSource = ProgressiveMediaSource.Factory(dataSourceFactory)
                .createMediaSource(Uri.parse(fileUrl))
            originalZapVideoPlayer?.prepare(videoSource)
            originalZapVideoPlayer?.addListener(originalPlayerEventListener)
            originalZapVideoPlayer?.playWhenReady = true
        }
    }

    fun playVideo() {
//        originalZapVideoPlayer?.playWhenReady = true
    }

    fun startShowingVideo() {
        if (parentZapDetails?.contentType == "video") {
//            binding.mediaContainer.visibility = View.VISIBLE
//            binding.ThumbnailImageOriginalZapView.visibility = View.GONE
        } else {
//            binding.mediaContainer.visibility = View.GONE
            binding.imageOriginalZap.visibility = View.VISIBLE
//            binding.ThumbnailImageOriginalZapView.visibility = View.GONE
        }
    }

    fun pauseVideo() {
//        originalZapVideoPlayer?.playWhenReady = false
    }

    fun toggleAllReactionsList(
        zapReactionClickListener: OnItemClickListener<String>,
        reactionList: List<ZapReactionItem>,
        feedType: String,
        positionInView: Int
    ) {
        if (binding.rvAllEmojiReactionList.visibility == View.VISIBLE) {
            binding.rvAllEmojiReactionList.visibility = View.GONE
            binding.rvAllEmojiReactionListBackground.visibility = View.GONE
        } else {
            if (parentZapDetails?.parentZapDetails == null) {
                ZapEventTrackerHelper(context).trackClickAddZapReaction(
                    parentZapDetails!!, feedType, positionInView, 0, 1
                )
            } else {
                ZapEventTrackerHelper(context).trackClickAddZapReaction(
                    parentZapDetails!!.parentZapDetails!!, feedType, positionInView, 0, 1
                )
            }
            val allReactions = ZapReactionUtil.getZapReactionsList(reactionList, context)
            val zapReactions = ZapReactions()
            zapReactions.count = allReactions.size
            zapReactions.allReactions = allReactions
            this.zapReactionClickListener = zapReactionClickListener
            binding.rvAllEmojiReactionList.setMaxSpanSize(4)
            binding.rvAllEmojiReactionList.setReactionList(
                zapReactions, ZapEmojiReactionListView.REACTION_LIST_STYLE.GRID
            )
            binding.rvAllEmojiReactionList.visibility = View.VISIBLE
            binding.rvAllEmojiReactionListBackground.visibility = View.VISIBLE
            binding.rvAllEmojiReactionList.setEmojiReactionClickListener(reactionClickListener)
            binding.rvAllEmojiReactionList.setReactionViewType(EmojiReactionListAdapter.VIEW_ZAP_ALL_EMOJI_REACTION)
        }
    }

    val reactionClickListener = OnItemClickListener<String> { view, position, reactionId ->
        binding.rvAllEmojiReactionList?.visibility = View.GONE
        binding.rvAllEmojiReactionListBackground.visibility = View.GONE
        zapReactionClickListener?.onItemClick(view, position, reactionId)
    }

    fun playReactionAnimation(
        reactionId: String, view: View, position: Int, reactionList: List<ZapReactionItem>
    ) {
        val zapReactionInfo: ZapReactionInfo? =
            ZapReactionUtil.getZapReactionsList(reactionList, context)
                .firstOrNull { it.reactionId == reactionId }
        zapReactionInfo?.let {
            binding.reactionLottieAnimationView.setAnimation(
                zapReactionInfo.reactionAnimationResource, null
            )
            binding.reactionLottieAnimationView.visibility = View.VISIBLE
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

    val originalPlayerEventListener = object : Player.EventListener {
        override fun onTimelineChanged(timeline: Timeline, manifest: Any?, reason: Int) {}
        override fun onTracksChanged(
            trackGroups: TrackGroupArray, trackSelections: TrackSelectionArray
        ) {
        }

        override fun onLoadingChanged(isLoading: Boolean) {}
        override fun onPlayerStateChanged(playWhenReady: Boolean, playbackState: Int) {
            when (playbackState) {
                Player.STATE_BUFFERING -> {}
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

    fun closeAllOpenFloatingViews() {
        binding.zapOptionContainer.root.visibility = View.GONE
        binding.rvAllEmojiReactionList.visibility = View.GONE
        binding.rvAllEmojiReactionListBackground.visibility = View.GONE
    }


    fun setOnTagClickListener(onTagClickListener: com.rooms.ui.zap.adapter.OnItemClickListener<TaggingStickerSprites>) {
        this.onTagClickListener = onTagClickListener
    }

    fun setOnLinkClickListener(onLinkClickListener: com.rooms.ui.zap.adapter.OnItemClickListener<LinkStickerSprites>) {
        this.onLinkClickListener = onLinkClickListener
    }
}