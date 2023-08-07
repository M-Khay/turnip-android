package com.rooms.ui.zap.viewHolder

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.util.Log
import android.view.View
import android.widget.FrameLayout
import androidx.databinding.ViewDataBinding
import androidx.databinding.library.baseAdapters.BR
import androidx.viewpager.widget.ViewPager
import com.bumptech.glide.Glide
import com.example.rooms_ui.databinding.TurnipZapBackViewBinding
import com.google.android.exoplayer2.SimpleExoPlayer
import com.google.android.exoplayer2.ui.PlayerView
import com.rooms.database.zapReaction.ZapReactionItem
import com.rooms.network.data.zap.*
import com.rooms.network.data.zap.reaction.ZapEmojiReactionListView
import com.rooms.ui.zap.adapter.OnZapCTAActionClickListener
import com.rooms.ui.zap.adapter.OnZapScrollListener
import com.rooms.ui.zap.adapter.ZapViewClickableIdentifiers
import com.rooms.ui.zap.widgets.TurnipZapbackView
import com.rooms.util.AudioRoomCommonUtils
import gg.turnip.auth.util.AuthUtils
import gg.turnip.chat.ui.adapter.EmojiReactionListAdapter
import gg.turnip.chat.ui.interfaces.OnItemClickListener
import gg.turnip.chat.ui.interfaces.OnItemLongClickListener
import kotlinx.android.synthetic.main.recommend_less_zap_view.view.*
import kotlinx.android.synthetic.main.turnip_zap_back_view.view.*


class TurnipZapBackViewHolder(
    viewDataBinding: ViewDataBinding,
    val reactionList: List<ZapReactionItem>,
    val feedType: String
) :
    ZapBaseViewHolder(viewDataBinding) {

    private var lastSelectedItem: Int = 0
    private val emojiReactionListView: ZapEmojiReactionListView?
    val binding: ViewDataBinding = viewDataBinding
    val rootView: TurnipZapbackView = binding.root as TurnipZapbackView
    private var zapBackDetails: ZapBackDetails? = null

    private var pageChangeClickListener: OnZapScrollListener<ZapDetails>? = null

    init {
        clickableViewMap[ZapViewClickableIdentifiers.PostZapBack.name] = rootView.postZapBack
        clickableViewMap[ZapViewClickableIdentifiers.ViewZapBack.name] = rootView.zapBackViewPager
        clickableViewMap[ZapViewClickableIdentifiers.UNDO_RECOMMEND_LESS.name] = rootView.recommendLessZapContainer.rootView.undoRecommendLessButton
        emojiReactionListView = rootView.rvZapEmojiReactionList

//        clickableViewMap[ZapViewClickableIdentifiers.ViewOriginal.name] =
//            rootView.originZapContainer
//        clickableViewMap[ZapViewClickableIdentifiers.ViewZapOptions.name] =
//            rootView.deleteZapContainer
//        clickableViewMap[ZapViewClickableIdentifiers.ViewProfile.name] = listOf(rootView.userImage,rootView.name)
//        clickableViewMap[ZapViewClickableIdentifiers.ViewParentProfile.name] = listOf(rootView.zappedUserImage,rootView.zappedUsername)
//        clickableViewMap[ZapViewClickableIdentifiers.ViewZapDepth.name] = rootView.zapDepth
    }

    var positionInView = 0

    override fun bind(data: ZapDetails, position: Int) {
        binding.setVariable(BR.zapDetails, data)
        val zapBackDetails = data as ZapBackDetails
        this.zapBackDetails = zapBackDetails
        positionInView = position
        val currentPosition = rootView.getBinding().zapBackViewPager.currentItem
        if (currentPosition == 0) {
            rootView.updateActionCTA(zapBackDetails,rootView.context)
        } else {
//            zapBackDetails.parents?.get(currentPosition-1)?.let {
//                updateActionCTA(it,rootView.context,rootView.getBinding())
//            }
        }
    }

    override fun showAllReactionsList(
        zapReactionClickListener: OnItemClickListener<String>,
    ) {
        rootView.toggleAllReactionsList(zapReactionClickListener,reactionList,feedType,positionInView)
    }


    override fun playReactionAnimation(
        reactionId: String,
        view: View,
        reactionPosition: Int,
    ) {

        rootView.playReactionAnimation(reactionId, view, reactionPosition, reactionList)

    }

    override fun setEmojiReaction(
        isReactionsDisabled: Boolean,
        reactionList: ZapReactions,
        zapReactionClickListener: OnItemClickListener<String>,
        zapReactionLongClickListener: OnItemLongClickListener<String>,
        zapReactionCountClickListener: View.OnClickListener,
        zapUserReactionClickListener: OnItemClickListener<String>
    ) {
        emojiReactionListView?.disableZapReactions(isReactionsDisabled)
        emojiReactionListView?.setUseMoreButton(true)
        emojiReactionListView?.setShowTotalReactionCount(true)
        emojiReactionListView?.setReactionList(
            reactionList,
            ZapEmojiReactionListView.REACTION_LIST_STYLE.HORIZONTAL
        )
        emojiReactionListView?.setEmojiReactionClickListener(zapUserReactionClickListener)
        emojiReactionListView?.setMoreButtonClickListener {
            // if user is not logged In, don't let him open the all reaction list view.
            // and open signup bottom sheet.
            if (AuthUtils.isUserLoggedIn().not()) {
                zapReactionCountClickListener.onClick(it)
                return@setMoreButtonClickListener
            }
            rootView.toggleAllReactionsList(
                zapReactionClickListener,
                this.reactionList,
                feedType,
                positionInView
            )
        }
        emojiReactionListView?.setReactionCountButtonClickListener {
            zapReactionCountClickListener.onClick(it)
        }
        emojiReactionListView?.setEmojiReactionLongClickListener(zapReactionLongClickListener)
        emojiReactionListView?.setReactionViewType(EmojiReactionListAdapter.VIEW_ZAP_EMOJI_REACTION)
        //rootView.zapBackViewPager.currentItem = lastSelectedItem

        rootView.zapBackViewPager.addOnPageChangeListener(object : ViewPager.OnPageChangeListener {

            override fun onPageScrolled(
                position: Int,
                positionOffset: Float,
                positionOffsetPixels: Int
            ) {
            }

            override fun onPageSelected(position: Int) {
                Log.d(TAG, "onPageSelected: $position")

                if (position == 0) {
                    zapBackDetails?.let {
                        pageChangeClickListener?.onZapFocusChanged(
                            positionInView,
                            position,
                            it,
                            rootView.pagerAdapter!!.count
                        )
                    }
                    emojiReactionListView?.setReactionList(zapBackDetails?.reactions,ZapEmojiReactionListView.REACTION_LIST_STYLE.HORIZONTAL)
                    rootView.setZapViewableView(zapBackDetails?.viewable == true)
                    zapBackDetails?.let { rootView.updateActionCTA(it,rootView.context) }
                } else if (zapBackDetails?.parents != null && (position <= (zapBackDetails!!.parents?.size
                        ?: 0))
                ) {

                    var finalPosition = position - 1

                    zapBackDetails?.parents?.get(finalPosition)?.let {
                        pageChangeClickListener?.onZapFocusChanged(positionInView,position,it,rootView.pagerAdapter!!.count)
                        rootView.updateActionCTA(it,rootView.context)
                    }
                    emojiReactionListView?.setReactionList(zapBackDetails?.parents?.get(finalPosition)?.reactions,ZapEmojiReactionListView.REACTION_LIST_STYLE.HORIZONTAL)
                    rootView.setZapViewableView(
                        zapBackDetails?.parents?.get(
                            finalPosition
                        )?.viewable == true
                    )
                }
                //fire event then change item
                lastSelectedItem = position

            }

            override fun onPageScrollStateChanged(state: Int) {
            }

        })
    }

    override fun closeAllOpenFloatingViews() {
        rootView.closeAllOpenFloatingViews()
    }

    override fun setOnTagClickListener(onTagClickListener: com.rooms.ui.zap.adapter.OnItemClickListener<TaggingStickerSprites>) {
        rootView.setOnTagClickListener(onTagClickListener)
    }

    override fun setOnLinkClickListener(onLinkClickListener: com.rooms.ui.zap.adapter.OnItemClickListener<LinkStickerSprites>) {
        rootView.setOnLinkClickListener(onLinkClickListener)
    }

    override fun setOnZapActionClickListener(listener: OnZapCTAActionClickListener) {
            rootView.getBinding().zapLevelCta.setOnClickListener{
                var ctaType = rootView.getCurrentlyFocusedZapOnCorousal()?.ctaDetails?.type
                if (ctaType == "zap") {
                    rootView.getCurrentlyFocusedZapOnCorousal()?.let {zapDetails ->
                    zapDetails.ctaDetails?.sourceZapId = getCurrentlyFocusedZapOnCorousal()?._id
                    listener.openZapCreation(zapDetails, feedType)
                    }
                } else if (ctaType == "link") {
                    rootView.getCurrentlyFocusedZapOnCorousal()?.let { zapDetails ->
                        listener.openDeeplink(zapDetails,feedType)
                    }
                }
        }
    }

    override fun getZapView(): View {
        return rootView
    }

    override fun pauseVideo() {
    }

    fun removeZapBackVideoView(
        originalPlayerView: PlayerView,
        zapBackPlayerView: PlayerView
    ) {
        rootView.removeVideoView(originalPlayerView, zapBackPlayerView)
    }

    fun addZapBackVideoView(
        originalPlayerView: PlayerView,
        zapBackPlayerView: PlayerView,
        originalVideoPlayer: SimpleExoPlayer,
        zapBackVideoPlayer: SimpleExoPlayer
    ) {
        rootView.addZapBackVideoView(
            originalPlayerView,
            zapBackPlayerView,
            originalVideoPlayer,
            zapBackVideoPlayer
        )
    }

    fun setZapBackClickListenerOnViewPager(
        viewZapBackClickListener: com.rooms.ui.zap.adapter.OnItemClickListener<ZapDetails>?,
        viewProfileClickListener: com.rooms.ui.zap.adapter.OnItemClickListener<ZapDetails>?,
        viewZappingThisClickListener: com.rooms.ui.zap.adapter.OnItemClickListener<ZapDetails>?,
        deleteZapClickListener: com.rooms.ui.zap.adapter.OnItemClickListener<ZapDetails>?,
        recommendLessClickListener: com.rooms.ui.zap.adapter.OnItemClickListener<ZapDetails>?,
        undoRecommendLessClickListener: com.rooms.ui.zap.adapter.OnItemClickListener<ZapDetails>?,
        onZapPageChangeListener: OnZapScrollListener<ZapDetails>?
    ) {
        rootView.setZapBackClickListenerOnViewPager(
            viewZapBackClickListener, viewProfileClickListener,
            viewZappingThisClickListener, deleteZapClickListener,recommendLessClickListener,
            undoRecommendLessClickListener
        )
        this.pageChangeClickListener = onZapPageChangeListener
    }

    fun getCurrentlyFocusedZapOnCorousal(): ZapDetails? {
        return rootView.getCurrentlyFocusedZapOnCorousal()
    }

    fun getZapChainLength(): Int = rootView.pagerAdapter?.count ?: 1

    fun getItemXPosition(): Int {
        return rootView.zapBackViewPager.currentItem
    }


    override fun updateReactionList(zapDetails: ZapDetails) {
        this.zapBackDetails = zapDetails as ZapBackDetails
        var finalPosition = lastSelectedItem
        if (lastSelectedItem == 0) {
            emojiReactionListView?.setReactionList(
                zapDetails.reactions,
                ZapEmojiReactionListView.REACTION_LIST_STYLE.HORIZONTAL
            )
        } else {
            finalPosition -= 1
            emojiReactionListView?.setReactionList(
                zapDetails.parents?.get(finalPosition)?.reactions,
                ZapEmojiReactionListView.REACTION_LIST_STYLE.HORIZONTAL
            )
        }
    }

    override fun showUndoRemovingRecommendedZapView(zapDetails: ZapDetails) {
        this.zapBackDetails = zapDetails as ZapBackDetails
        var finalPosition = lastSelectedItem
        if (lastSelectedItem == 0) {
            rootView.showUndoRemovingRecommendZapView(rootView,zapDetails)
        } else {
            finalPosition -= 1
            rootView.showUndoRemovingRecommendZapView(rootView, zapDetails.parents?.get(finalPosition)!!)
        }
    }


    companion object {
        const val TAG = "TurnipZapBackViewHolder"
    }

}