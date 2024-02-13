package com.rooms.ui.zap.viewHolder

import android.view.View
import androidx.databinding.library.baseAdapters.BR
import com.example.rooms_ui.R
import com.example.rooms_ui.databinding.TurnipParentZapViewBinding
import com.example.rooms_ui.databinding.ZapListViewItemBinding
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
import com.rooms.ui.zap.adapter.ZapViewClickableIdentifiers
import gg.turnip.auth.util.AuthUtils
import gg.turnip.chat.ui.adapter.EmojiReactionListAdapter
import gg.turnip.chat.ui.interfaces.OnItemClickListener
import gg.turnip.chat.ui.interfaces.OnItemLongClickListener

class TurnipParentZapViewHolder(
    val parentDataBinding: ZapListViewItemBinding,
    val reactionList: List<ZapReactionItem>,
    val feedType: String
) :
    ZapBaseViewHolder(parentDataBinding) {

    private val emojiReactionListView: ZapEmojiReactionListView
    val rootView: TurnipParentZapViewBinding = parentDataBinding.turnipZapView.getBinding()

    init {
        clickableViewMap[ZapViewClickableIdentifiers.PostZapBack.name] = rootView.zapBack
        clickableViewMap[ZapViewClickableIdentifiers.ViewZapBack.name] =
            listOf(rootView.zapContainer, rootView.zapBackCount)
        clickableViewMap[ZapViewClickableIdentifiers.ViewProfile.name] =
            listOf(rootView.userImage, rootView.name)
        clickableViewMap[ZapViewClickableIdentifiers.ZapOptionsShare.name] =
            rootView.zapOptionContainer.tvShare
        clickableViewMap[ZapViewClickableIdentifiers.ZapOptionsDelete.name] =
            rootView.zapOptionContainer.tvDelete
        clickableViewMap[ZapViewClickableIdentifiers.UNDO_RECOMMEND_LESS.name] =
            rootView.recommendLessZapContainer.undoRecommendLessButton
        clickableViewMap[ZapViewClickableIdentifiers.RECOMMEND_LESS.name] =
            rootView.root.findViewById(R.id.hide_button)
        emojiReactionListView = rootView.rvZapEmojiReactionList
    }

    var positionInView = 0

    override fun bind(data: ZapFeedChainItem, position: Int) {

            positionInView = position
            parentDataBinding.setVariable(BR.feedItem, data)
            rootView.recommendLessZapContainer.tvZapRecommendLessSubTitle.text = data.chainHeader?.undoText
    }

    override fun showAllReactionsList(
        zapReactionClickListener: OnItemClickListener<String>
    ) {
        parentDataBinding.turnipZapView.toggleAllReactionsList(
            zapReactionClickListener,
            reactionList,
            feedType = feedType,
            positionInView
        )
    }

    override fun playReactionAnimation(
        reactionId: String,
        view: View,
        reactionPosition: Int,
    ) {
        parentDataBinding.turnipZapView.playReactionAnimation(reactionId, view, reactionPosition, reactionList)
    }

    override fun setEmojiReaction(
        isReactionsDisabled: Boolean,
        reactionList: ZapReactions,
        zapReactionClickListener: OnItemClickListener<String>,
        zapReactionLongClickListener: OnItemLongClickListener<String>,
        zapReactionCountClickListener: View.OnClickListener,
        zapUserReactionClickListener: OnItemClickListener<String>

    ) {
        emojiReactionListView.disableZapReactions(isReactionsDisabled)
        emojiReactionListView.setUseMoreButton(true)
        emojiReactionListView.setShowTotalReactionCount(true)
        emojiReactionListView.setReactionList(
            reactionList,
            ZapEmojiReactionListView.REACTION_LIST_STYLE.HORIZONTAL
        )
        emojiReactionListView.setEmojiReactionClickListener(zapUserReactionClickListener)
        emojiReactionListView.setMoreButtonClickListener {
            // if user is not logged In, don't let him open the all reaction list view.
            // and open signup bottom sheet.
            if(AuthUtils.isUserLoggedIn().not()){
                zapReactionCountClickListener.onClick(it)
                return@setMoreButtonClickListener
            }
            parentDataBinding.turnipZapView.toggleAllReactionsList(
                zapReactionClickListener,
                this.reactionList,
                feedType,
                positionInView
            )
        }
        emojiReactionListView.setReactionCountButtonClickListener {
            zapReactionCountClickListener.onClick(it)
        }
        emojiReactionListView.setEmojiReactionLongClickListener(zapReactionLongClickListener)
        emojiReactionListView.setReactionViewType(EmojiReactionListAdapter.VIEW_ZAP_EMOJI_REACTION)
    }

    override fun updateReactionList(zapDetails: List<ZapDetails>) {
        emojiReactionListView.setReactionList(
            zapDetails[0].reactions,
            ZapEmojiReactionListView.REACTION_LIST_STYLE.HORIZONTAL
        )
    }

    override fun showUndoRemovingRecommendedZapView(zapDetails: ZapFeedChainItem) {
        parentDataBinding.turnipZapView.showUndoRemovingRecommendZapView(zapDetails)
        rootView.recommendLessZapContainer.root.setOnClickListener {
            //do nothing on background click
        }
    }

    override fun closeAllOpenFloatingViews() {
        parentDataBinding.turnipZapView.closeAllOpenFloatingViews()
    }

    override fun setOnTagClickListener(onTagClickListener: com.rooms.ui.zap.adapter.OnItemClickListener<TaggingStickerSprites>) {
        parentDataBinding.turnipZapView.setOnTagClickListener(onTagClickListener)
    }

    override fun setOnLinkClickListener(onLinkClickListener: com.rooms.ui.zap.adapter.OnItemClickListener<LinkStickerSprites>) {
        parentDataBinding.turnipZapView.setOnLinkClickListener(onLinkClickListener)
    }

    override fun setOnZapActionClickListener(listener: OnZapCTAActionClickListener) {
        rootView.zapLevelCta.setOnClickListener {
            val ctaType = parentDataBinding.turnipZapView.parentZapDetails?.ctaDetails?.type
            if (ctaType == "zap") {
                parentDataBinding.turnipZapView.parentZapDetails?.let {
                    it.ctaDetails?.sourceZapId = it._id
                    listener.openZapCreation(it, pageType = feedType)
                }
            } else if (ctaType == "link") {
                parentDataBinding.turnipZapView.parentZapDetails?.let {
                    listener.openDeeplink(it, pageType = feedType)
                }
            } else {

            }
        }
    }

    override fun getZapView(): View {
        return rootView.root
    }

    override fun pauseVideo() {
        parentDataBinding.turnipZapView.pauseVideo()
    }

    fun removeOriginalVideoView(playerView: PlayerView) {
        parentDataBinding.turnipZapView.removeVideoView(playerView)
    }

    fun addOriginalVideoView(playerView: PlayerView, videoPlayer: SimpleExoPlayer) {
        parentDataBinding.turnipZapView.addVideoView(playerView, videoPlayer)
    }


}