package com.rooms.ui.zap.viewHolder

import android.view.View
import androidx.databinding.ViewDataBinding
import androidx.databinding.library.baseAdapters.BR
import com.google.android.exoplayer2.SimpleExoPlayer
import com.google.android.exoplayer2.ui.PlayerView
import com.rooms.network.data.zap.ZapDetails
import com.rooms.network.data.zap.ZapReactions
import com.rooms.network.data.zap.reaction.ZapEmojiReactionListView
import com.rooms.ui.zap.widgets.TurnipZapbackView
import com.rooms.ui.zap.adapter.ZapViewClickableIdentifiers
import gg.turnip.auth.util.AuthUtils
import gg.turnip.chat.ui.adapter.EmojiReactionListAdapter
import gg.turnip.chat.ui.interfaces.OnItemClickListener
import gg.turnip.chat.ui.interfaces.OnItemLongClickListener
import kotlinx.android.synthetic.main.turnip_grand_parent_zap_view.view.*
import kotlinx.android.synthetic.main.turnip_zap_back_view.view.*
import kotlinx.android.synthetic.main.turnip_zap_back_view.view.name
import kotlinx.android.synthetic.main.turnip_zap_back_view.view.userImage


class TurnipZapBackViewHolder(viewDataBinding: ViewDataBinding) :
    ZapBaseViewHolder(viewDataBinding) {

    private val emojiReactionListView: ZapEmojiReactionListView?
    val binding: ViewDataBinding = viewDataBinding
    val rootView: TurnipZapbackView = binding.root as TurnipZapbackView

    init {
        clickableViewMap[ZapViewClickableIdentifiers.PostZapBack.name] = rootView.postZapBack
        clickableViewMap[ZapViewClickableIdentifiers.ViewZapBack.name] = rootView.zapBackViewPager
////        clickableViewMap[ZapViewClickableIdentifiers.ViewOriginal.name] =
////            rootView.originZapContainer
        clickableViewMap[ZapViewClickableIdentifiers.ViewZapOptions.name] =
            rootView.deleteZapContainer
        emojiReactionListView = rootView.rvZapEmojiReactionList
        clickableViewMap[ZapViewClickableIdentifiers.ViewProfile.name] = listOf(rootView.userImage,rootView.name)
        clickableViewMap[ZapViewClickableIdentifiers.ViewParentProfile.name] = listOf(rootView.zappedUserImage,rootView.zappedUsername)
//        clickableViewMap[ZapViewClickableIdentifiers.ViewZapDepth.name] = rootView.zapDepth
    }


    override fun bind(data: ZapDetails) {
        binding.setVariable(BR.zapDetails, data)
    }

    override fun showAllReactionsList(
        zapReactionClickListener: OnItemClickListener<String>,
    ) {
        rootView.toggleAllReactionsList(zapReactionClickListener)
    }

    override fun playReactionAnimation(
        reactionId: String,
        view: View,
        reactionPosition: Int,
        reactionClickListener: OnItemClickListener<String>
    ) {
        rootView.playReactionAnimation(reactionId,view,reactionPosition,reactionClickListener)

    }

    override fun setEmojiReaction(
        zapReactions: ZapReactions,
        zapReactionClickListener: OnItemClickListener<String>,
        zapReactionLongClickListener: OnItemLongClickListener<String>,
        zapReactionCountClickListener: View.OnClickListener,
        zapUserReactionClickListener: OnItemClickListener<String>

    ) {
        emojiReactionListView?.setUseMoreButton(true)
        emojiReactionListView?.setShowTotalReactionCount(true)
        emojiReactionListView?.setReactionList(zapReactions)
        emojiReactionListView?.setEmojiReactionClickListener(zapUserReactionClickListener)
        emojiReactionListView?.setMoreButtonClickListener {
            // if user is not logged In, don't let him open the all reaction list view.
            // and open signup bottom sheet.
            if(AuthUtils.isUserLoggedIn().not()){
                zapReactionCountClickListener.onClick(it)
                return@setMoreButtonClickListener
            }
            rootView.toggleAllReactionsList(zapReactionClickListener)
        }
        emojiReactionListView?.setReactionCountButtonClickListener {
            zapReactionCountClickListener.onClick(it)
        }
        emojiReactionListView?.setEmojiReactionLongClickListener(zapReactionLongClickListener)
        emojiReactionListView?.setReactionViewType(EmojiReactionListAdapter.VIEW_ZAP_EMOJI_REACTION)

    }

    override fun closeAllOpenFloatingViews() {
        rootView.closeAllOpenFloatingViews()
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

    fun swipeRight() {
        rootView.onSwipeRight()
    }

    fun swipeLeft() {
        rootView.onSwipeLeft()
    }

    fun setZapBackClickListenerOnViewPager(viewZapBackClickListener: com.rooms.ui.zap.adapter.OnItemClickListener<ZapDetails>) {
        rootView.setZapBackClickListenerOnViewPager(viewZapBackClickListener)
    }
}