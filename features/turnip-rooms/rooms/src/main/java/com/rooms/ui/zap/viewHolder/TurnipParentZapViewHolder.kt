package com.rooms.ui.zap.viewHolder

import android.view.View
import androidx.databinding.ViewDataBinding
import androidx.databinding.library.baseAdapters.BR
import com.example.rooms_ui.R
import com.google.android.exoplayer2.SimpleExoPlayer
import com.google.android.exoplayer2.ui.PlayerView
import com.rooms.database.zapReaction.ZapReactionItem
import com.rooms.network.data.zap.*
import com.rooms.network.data.zap.reaction.ZapEmojiReactionListView
import com.rooms.ui.zap.adapter.OnZapCTAActionClickListener
import com.rooms.ui.zap.adapter.ZapViewClickableIdentifiers
import com.rooms.ui.zap.widgets.TurnipParentZapView
import gg.turnip.auth.util.AuthUtils
import gg.turnip.chat.ui.adapter.EmojiReactionListAdapter
import gg.turnip.chat.ui.interfaces.OnItemClickListener
import gg.turnip.chat.ui.interfaces.OnItemLongClickListener
import kotlinx.android.synthetic.main.recommend_less_zap_view.view.*
import kotlinx.android.synthetic.main.turnip_parent_zap_view.view.*
import kotlinx.android.synthetic.main.turnip_parent_zap_view.view.name
import kotlinx.android.synthetic.main.turnip_parent_zap_view.view.userImage
import kotlinx.android.synthetic.main.zap_options_layout.view.*

class TurnipParentZapViewHolder(
    viewDataBinding: ViewDataBinding,
    val reactionList: List<ZapReactionItem>,
    val feedType: String
) :
    ZapBaseViewHolder(viewDataBinding) {

    private val emojiReactionListView: ZapEmojiReactionListView
    val binding: ViewDataBinding = viewDataBinding
    val rootView: TurnipParentZapView = binding.root as TurnipParentZapView

    init {
        clickableViewMap[ZapViewClickableIdentifiers.PostZapBack.name] = rootView.zap_back
        clickableViewMap[ZapViewClickableIdentifiers.ViewZapBack.name] =
            listOf(rootView.zapContainer, rootView.zapBackCount)
        clickableViewMap[ZapViewClickableIdentifiers.ViewProfile.name] =
            listOf(rootView.userImage, rootView.name)
        clickableViewMap[ZapViewClickableIdentifiers.ZapOptionsShare.name] =
            rootView.zapOptionContainer.rootView.tv_share
        clickableViewMap[ZapViewClickableIdentifiers.ZapOptionsDelete.name] =
            rootView.zapOptionContainer.rootView.tv_delete
        clickableViewMap[ZapViewClickableIdentifiers.UNDO_RECOMMEND_LESS.name] =
            rootView.recommendLessZapContainer.rootView.undoRecommendLessButton
        clickableViewMap[ZapViewClickableIdentifiers.RECOMMEND_LESS.name] =
            rootView.findViewById(R.id.hide_button)
        emojiReactionListView = rootView.rvZapEmojiReactionList
    }

    var positionInView = 0

    override fun bind(data: ZapFeedChainItem, position: Int) {

            positionInView = position
            binding.setVariable(BR.feedItem, data)
            rootView.tvZapRecommendLessSubTitle.text = data.chainHeader?.undoText
    }

    override fun showAllReactionsList(
        zapReactionClickListener: OnItemClickListener<String>
    ) {
        rootView.toggleAllReactionsList(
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
            rootView.toggleAllReactionsList(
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
        rootView.showUndoRemovingRecommendZapView(zapDetails)
        rootView.findViewById<View>(R.id.recommendLessZapContainer)?.setOnClickListener {
            //do nothing on background click
        }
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
        rootView.getBinding().zapLevelCta.setOnClickListener {
            val ctaType = rootView.parentZapDetails?.ctaDetails?.type
            if (ctaType == "zap") {
                rootView.parentZapDetails?.let {
                    it.ctaDetails?.sourceZapId = it._id
                    listener.openZapCreation(it, pageType = feedType)
                }
            } else if (ctaType == "link") {
                rootView.parentZapDetails?.let {
                    listener.openDeeplink(it, pageType = feedType)
                }
            } else {

            }
        }
    }

    override fun getZapView(): View {
        return rootView
    }

    override fun pauseVideo() {
        rootView.pauseVideo()
    }

    fun removeOriginalVideoView(playerView: PlayerView) {
        rootView.removeVideoView(playerView)
    }

    fun addOriginalVideoView(playerView: PlayerView, videoPlayer: SimpleExoPlayer) {
        rootView.addVideoView(playerView, videoPlayer)
    }


}