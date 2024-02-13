package com.rooms.ui.zap.viewHolder

import android.util.Log
import android.view.View
import androidx.databinding.ViewDataBinding
import androidx.databinding.library.baseAdapters.BR
import androidx.viewpager.widget.ViewPager
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.TurnipZapBackViewBinding
import com.example.rooms_ui.databinding.ZapBackListItemViewBinding
import com.google.android.exoplayer2.SimpleExoPlayer
import com.google.android.exoplayer2.ui.PlayerView
import com.rooms.database.zapReaction.ZapReactionItem
import com.rooms.network.data.zap.LinkStickerSprites
import com.rooms.network.data.zap.TaggingStickerSprites
import com.rooms.network.data.zap.ZapDetails
import com.rooms.network.data.zap.ZapFeedChainItem
import com.rooms.network.data.zap.ZapReactions
import com.rooms.network.data.zap.reaction.ZapEmojiReactionListView
import com.rooms.ui.zap.adapter.OnZapCTAActionClickListener
import com.rooms.ui.zap.adapter.OnZapScrollListener
import com.rooms.ui.zap.adapter.ZapViewClickableIdentifiers
import com.turnipstyle.UiUtil.isVisible
import gg.turnip.auth.util.AuthUtils
import gg.turnip.chat.ui.adapter.EmojiReactionListAdapter
import gg.turnip.chat.ui.interfaces.OnItemClickListener
import gg.turnip.chat.ui.interfaces.OnItemLongClickListener


class TurnipZapBackViewHolder(
    val viewDataBinding: ZapBackListItemViewBinding,
    val reactionList: List<ZapReactionItem>,
    val feedType: String
) :
    ZapBaseViewHolder(viewDataBinding) {

    private var lastSelectedItem: Int = 0
    private val emojiReactionListView: ZapEmojiReactionListView?
    val binding: ViewDataBinding = viewDataBinding
    val rootView: TurnipZapBackViewBinding = viewDataBinding.turnipZapView.getBinding()
    private var zapBackDetails: List<ZapDetails>? = null
    private var chainId: String? = null

    private var pageChangeClickListener: OnZapScrollListener<ZapDetails>? = null

    init {
        clickableViewMap[ZapViewClickableIdentifiers.PostZapBack.name] = rootView.postZapBack
        clickableViewMap[ZapViewClickableIdentifiers.ViewZapBack.name] = rootView.zapBackViewPager

        clickableViewMap[ZapViewClickableIdentifiers.UNDO_RECOMMEND_LESS.name] =
            rootView.recommendLessZapContainer.undoRecommendLessButton
        clickableViewMap[ZapViewClickableIdentifiers.RECOMMEND_LESS.name] =
            viewDataBinding.root.findViewById(R.id.hide_button)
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

    override fun bind(data: ZapFeedChainItem, position: Int) {
            binding.setVariable(BR.feedItem, data)
            rootView.recommendLessZapContainer.tvZapRecommendLessSubTitle.text = data.chainHeader?.undoText
            this.zapBackDetails = data.zaps
            this.chainId = data.chainId
            positionInView = position
            viewDataBinding.turnipZapView.updateActionCTA(data.zaps!!, viewDataBinding.turnipZapView.context)
            lastSelectedItem = viewDataBinding.turnipZapView.keyZapIndex
    }

    override fun showAllReactionsList(
        zapReactionClickListener: OnItemClickListener<String>,
    ) {
        viewDataBinding.turnipZapView.toggleAllReactionsList(zapReactionClickListener,reactionList,feedType,positionInView)
    }


    override fun playReactionAnimation(
        reactionId: String,
        view: View,
        reactionPosition: Int,
    ) {

        viewDataBinding.turnipZapView.playReactionAnimation(reactionId, view, reactionPosition, reactionList)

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
            viewDataBinding.turnipZapView.toggleAllReactionsList(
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
                Log.d(TAG, "onPageSelected: $position $lastSelectedItem")

                    zapBackDetails?.get(position)?.let {
                        if (isVisible(rootView.root)) {
                            val swipeFromId = if (lastSelectedItem < zapBackDetails!!.size -1 && lastSelectedItem > -1 ) zapBackDetails!![lastSelectedItem]._id else ""
                            pageChangeClickListener?.onZapFocusChanged(
                                positionInView, position, it, viewDataBinding.turnipZapView.pagerAdapter?.count ?: 1,
                                swipeFromId, chainId!!
                            )
                        }
                        viewDataBinding.turnipZapView.updateActionCTA(zapBackDetails!!,viewDataBinding.turnipZapView.context)
                    }
                    emojiReactionListView?.setReactionList(zapBackDetails?.get(position)?.reactions,ZapEmojiReactionListView.REACTION_LIST_STYLE.HORIZONTAL)
                viewDataBinding.turnipZapView.setZapViewableView(
                        zapBackDetails?.get(
                            position
                        )?.viewable == true
                    )
                //fire event then change item
                lastSelectedItem = position

            }

            override fun onPageScrollStateChanged(state: Int) {
            }

        })
    }

    override fun closeAllOpenFloatingViews() {
        viewDataBinding.turnipZapView.closeAllOpenFloatingViews()
    }

    override fun setOnTagClickListener(onTagClickListener: com.rooms.ui.zap.adapter.OnItemClickListener<TaggingStickerSprites>) {
        viewDataBinding.turnipZapView.setOnTagClickListener(onTagClickListener)
    }

    override fun setOnLinkClickListener(onLinkClickListener: com.rooms.ui.zap.adapter.OnItemClickListener<LinkStickerSprites>) {
        viewDataBinding.turnipZapView.setOnLinkClickListener(onLinkClickListener)
    }

    override fun setOnZapActionClickListener(listener: OnZapCTAActionClickListener) {
            rootView.zapLevelCta.setOnClickListener{
                var ctaType = viewDataBinding.turnipZapView.getCurrentlyFocusedZapOnCorousal()?.ctaDetails?.type
                if (ctaType == "zap") {
                    viewDataBinding.turnipZapView.getCurrentlyFocusedZapOnCorousal()?.let {zapDetails ->
                    zapDetails.ctaDetails?.sourceZapId = getCurrentlyFocusedZapOnCorousal()?._id
                    listener.openZapCreation(zapDetails, feedType)
                    }
                } else if (ctaType == "link") {
                    viewDataBinding.turnipZapView.getCurrentlyFocusedZapOnCorousal()?.let { zapDetails ->
                        listener.openDeeplink(zapDetails,feedType)
                    }
                } else {
                }
        }
    }

    override fun getZapView(): View {
        return rootView.root
    }

    override fun pauseVideo() {
    }

    fun removeZapBackVideoView(
        originalPlayerView: PlayerView,
        zapBackPlayerView: PlayerView
    ) {
        viewDataBinding.turnipZapView.removeVideoView(originalPlayerView, zapBackPlayerView)
    }

    fun addZapBackVideoView(
        originalPlayerView: PlayerView,
        zapBackPlayerView: PlayerView,
        originalVideoPlayer: SimpleExoPlayer,
        zapBackVideoPlayer: SimpleExoPlayer
    ) {
        viewDataBinding.turnipZapView.addZapBackVideoView(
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
        shareZapClickListener: com.rooms.ui.zap.adapter.OnItemClickListener<ZapDetails>?,
        recommendLessClickListener: com.rooms.ui.zap.adapter.OnItemClickListener<ZapFeedChainItem>?,
        undoRecommendLessClickListener: com.rooms.ui.zap.adapter.OnItemClickListener<ZapFeedChainItem>?,
        onZapPageChangeListener: OnZapScrollListener<ZapDetails>?
    ) {
        viewDataBinding.turnipZapView.setZapBackClickListenerOnViewPager(
            viewZapBackClickListener, viewProfileClickListener,
            viewZappingThisClickListener, deleteZapClickListener,shareZapClickListener,recommendLessClickListener,
            undoRecommendLessClickListener
        )
        this.pageChangeClickListener = onZapPageChangeListener
    }

    fun getCurrentlyFocusedZapOnCorousal(): ZapDetails? {
        val zapItem = viewDataBinding.turnipZapView.getCurrentlyFocusedZapOnCorousal()
        zapItem?.chainId = chainId
        return zapItem
    }

    fun getZapChainLength(): Int = viewDataBinding.turnipZapView.pagerAdapter?.count ?: 1

    fun getItemXPosition(): Int {
        return rootView.zapBackViewPager.currentItem
    }


    override fun updateReactionList(zapDetails: List<ZapDetails>) {
        this.zapBackDetails = zapDetails;
        emojiReactionListView?.setReactionList(
            zapDetails[lastSelectedItem].reactions,
            ZapEmojiReactionListView.REACTION_LIST_STYLE.HORIZONTAL
        )
    }

    override fun showUndoRemovingRecommendedZapView(zapDetails: ZapFeedChainItem) {
        viewDataBinding.turnipZapView.showUndoRemovingRecommendZapView(zapDetails)
        rootView.recommendLessZapContainer.root.setOnClickListener {
            //do nothing on background click
        }
    }

    companion object {
        const val TAG = "TurnipZapBackViewHolder"
    }

}