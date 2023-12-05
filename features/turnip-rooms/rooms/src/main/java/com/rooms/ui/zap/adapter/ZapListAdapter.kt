package com.rooms.ui.zap.adapter

import android.annotation.SuppressLint
import android.util.Log
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.rooms.database.zapReaction.ZapReactionItem
import com.rooms.network.data.zap.*
import com.rooms.ui.navcontainer.ZapContainerFragment
import com.rooms.ui.zap.viewHolder.*
import gg.turnip.auth.network.data.UserInterestObject
import kotlin.math.abs

class ZapListAdapter(
    var zapList: MutableList<BaseFeedObject>,
    var reactionList: List<ZapReactionItem>,
    val feedType: String
) : RecyclerView.Adapter<BaseViewHolder>() {


    private var zapBackClickListener: OnZapClickListener<ZapDetails>? = null
    private var viewOriginalZapListener: OnItemClickListener<ZapDetails>? = null
    private var viewZapBackClickListener: OnItemClickListener<ZapDetails>? = null
    private var viewZapOptionsClickListener: OnItemClickListener<ZapDetails>? = null
    private var viewZapDepthClickListener: OnItemClickListener<ZapDetails>? = null
    private var zapReactionClickListener: OnZapReactionClickListener<ZapDetails>? = null
    private var zapReactionCountClickListener: OnZapReactionClickListener<ZapDetails>? = null
    private var openProfileClickListener: OnItemClickListener<ZapDetails>? = null
    private var onZapPageChangeListener: OnZapScrollListener<ZapDetails>? = null
    private var onTagClickListener: OnItemClickListener<TaggingStickerSprites>? = null
    private var onLinkClickListener: OnItemClickListener<LinkStickerSprites>? = null
    private var ctaActionClickListener: OnZapCTAActionClickListener? = null
    private var recommendationCtaClickListener: OnFeedItemClickListener<Profile>? = null
    private var removeRecommendationClickListener: OnItemClickListener<Profile>? = null
    private var onRecommendedUserProfileClickListener: OnItemClickListener<Profile>? = null
    private var onSeeAllRecommendedProfileClickListener: OnItemClickListener<Any>? = null
    private var onViewExploreClickListener: OnItemClickListener<Any>? = null
    private var onAddInterestViewDoneClickListener: OnItemClickListener<Any>? = null
    private var recommendLessClickListener: OnItemClickListener<ZapFeedChainItem>? = null
    private var undoRecommendLessClickListener: OnItemClickListener<ZapFeedChainItem>? = null
    private var onUserInterestItemClickListener: OnItemClickListener<UserInterestObject>? = null
    private var seeAllInterestItemClickListener: OnItemClickListener<Any>? = null

//  private val zapReactionsDataMap: MutableMap<String, ZapReactionsData> = mutableMapOf()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BaseViewHolder {
        Log.d(TAG, "onCreateViewHolder: ")
        val inflater = LayoutInflater.from(parent.context)
        val viewHolderOriginal: BaseViewHolder = ZapViewHolderFactory.createViewHolder(
            inflater, parent, ZapType.from(viewType), reactionList, feedType
        )
        val views = viewHolderOriginal.clickableViewMap

        if (viewHolderOriginal is TurnipZapBackViewHolder) {

            // apply zapBackClick listener on ViewPager items
            viewHolderOriginal.setZapBackClickListenerOnViewPager(
                viewZapBackClickListener,
                openProfileClickListener,
                viewZapBackClickListener,
                viewZapOptionsClickListener,
                recommendLessClickListener,
                undoRecommendLessClickListener,
                onZapPageChangeListener
            )
        }
        if (viewHolderOriginal is ZapBaseViewHolder) {
            onTagClickListener?.let {
                viewHolderOriginal.setOnTagClickListener(it)
            }

            onLinkClickListener?.let {
                viewHolderOriginal.setOnLinkClickListener(it)
            }

            ctaActionClickListener?.let {
                viewHolderOriginal.setOnZapActionClickListener(it)
            }
        }

        for ((identifier, value) in views) {
            if (value is View) {
                setClickListenerForViewItem(value, viewHolderOriginal, identifier)
            } else if (value is List<*>) {
                value.forEach { listItem ->
                    if (listItem is View) {
                        setClickListenerForViewItem(listItem, viewHolderOriginal, identifier)
                    }
                }
            }
        }
        return viewHolderOriginal
    }

    private fun setClickListenerForViewItem(
        value: View, viewHolderOriginal: BaseViewHolder, identifier: String
    ) {
        if (viewHolderOriginal is TurnipParentZapViewHolder && viewZapBackClickListener != null && identifier == ZapViewClickableIdentifiers.ViewZapBack.name) {
            value.setOnTouchListener(object : View.OnTouchListener {
                private var x1 = 0f
                private var y1 = 0f
                private var t1 = 0L
                private var x2 = 0f
                private var y2 = 0f
                private var t2 = 0L
                private val MIN_SWIPE_THRESHOLD = 80

                override fun onTouch(view: View?, event: MotionEvent?): Boolean {
                    when (event?.action) {
                        MotionEvent.ACTION_DOWN -> {
                            x1 = event.getX();
                            y1 = event.getY();
                            t1 = System.currentTimeMillis();
                            true;
                        }
                        MotionEvent.ACTION_UP -> {
                            x2 = event.getX();
                            y2 = event.getY();
                            t2 = System.currentTimeMillis();
                            val zapPosition = viewHolderOriginal.adapterPosition
                            val swipeDistance = abs(x2 - x1)
                            if (swipeDistance < MIN_SWIPE_THRESHOLD && (t2 - t1) < 1000) {
                                viewZapBackClickListener?.onItemClick(
                                    view,
                                    zapPosition,
                                    ((getItem(zapPosition) as ZapFeedChainItem).zaps?.get(0))
                                )
                            }
                            true
                        }
                        else -> {
                            true
                        }
                    }

                    return false;
                }

            })

        }
        value.setOnClickListener { view ->
            val zapPosition = viewHolderOriginal.adapterPosition
            if (zapPosition != RecyclerView.NO_POSITION) {
                if (zapBackClickListener != null && identifier == ZapViewClickableIdentifiers.PostZapBack.name) {
                    if (viewHolderOriginal is TurnipZapBackViewHolder) {
                        zapBackClickListener?.onItemClick(
                            view,
                            zapPosition,
                            viewHolderOriginal.getCurrentlyFocusedZapOnCorousal()!!,
                            viewHolderOriginal.getItemXPosition(),
                            viewHolderOriginal.getZapChainLength()
                        )
                    } else {
                        zapBackClickListener?.onItemClick(
                            view,
                            zapPosition,
                            (getItem(zapPosition) as ZapFeedChainItem).zaps.get(0),
                            0,
                            1
                        )
                    }
                }
                if (viewHolderOriginal is TurnipZapBackViewHolder && viewZapBackClickListener != null && identifier == ZapViewClickableIdentifiers.ViewZapBack.name) {
                    viewZapBackClickListener?.onItemClick(
                        view, zapPosition, viewHolderOriginal.getCurrentlyFocusedZapOnCorousal()!!
                    )
                }
                if (viewOriginalZapListener != null && identifier == ZapViewClickableIdentifiers.ViewOriginal.name) {
                    val item = (getItem(zapPosition) as ZapBackDetails).parents?.get(0)
                    item?.let {
                        viewOriginalZapListener?.onItemClick(
                            view, zapPosition, item
                        )
                    }
                }
                if (viewZapOptionsClickListener != null && identifier == ZapViewClickableIdentifiers.ViewZapOptions.name) {
                    viewZapOptionsClickListener?.onItemClick(
                        view, zapPosition, (getItem(zapPosition) as ZapFeedChainItem).zaps.get(0)
                    )
                }
                if (recommendLessClickListener != null && identifier == ZapViewClickableIdentifiers.RECOMMEND_LESS.name) {
                    recommendLessClickListener?.onItemClick(
                        view, zapPosition, (getItem(zapPosition) as ZapFeedChainItem)
                    )
                }
                if (undoRecommendLessClickListener != null && identifier == ZapViewClickableIdentifiers.UNDO_RECOMMEND_LESS.name) {
                    (getItem(zapPosition) as ZapFeedChainItem).let {
                        undoRecommendLessClickListener?.onItemClick(
                            view, zapPosition, it
                        )
                    }

                }
                if (viewZapDepthClickListener != null && identifier == ZapViewClickableIdentifiers.ViewZapDepth.name) {
                    viewZapDepthClickListener?.onItemClick(
                        view, zapPosition, (getItem(zapPosition) as ZapFeedChainItem).zaps.get(0)
                    )
                }
                if (openProfileClickListener != null && identifier == ZapViewClickableIdentifiers.ViewProfile.name) {
                    val zap = if (viewHolderOriginal is TurnipZapBackViewHolder) {
                        viewHolderOriginal.getCurrentlyFocusedZapOnCorousal()
                    } else {
                        (getItem(zapPosition) as ZapFeedChainItem).zaps.get(0)
                    }
                    openProfileClickListener?.onItemClick(
                        view, zapPosition, zap!!
                    )
                }
                if (openProfileClickListener != null && identifier == ZapViewClickableIdentifiers.ViewParentProfile.name) {
                    val zap = if (viewHolderOriginal is TurnipZapBackViewHolder) {
                        viewHolderOriginal.getCurrentlyFocusedZapOnCorousal()
                    } else {
                        (getItem(zapPosition) as ZapFeedChainItem).zaps.get(0)
                    }
                    zap?.let {
                        openProfileClickListener?.onItemClick(view, zapPosition, it)
                    }
                }
                if (onSeeAllRecommendedProfileClickListener != null && identifier == ZapViewClickableIdentifiers.VIEW_ALL_RECOMMENDED_ITEM.name) {
                    val item = getItem(zapPosition)
                    onSeeAllRecommendedProfileClickListener?.onItemClick(view, zapPosition, item)
                }
                if (onViewExploreClickListener != null && identifier == ZapViewClickableIdentifiers.VIEW_EXPLORE_FEED.name) {
                    val item = getItem(zapPosition)
                    onViewExploreClickListener?.onItemClick(view, zapPosition, item)
                }
                if (seeAllInterestItemClickListener != null && identifier == ZapViewClickableIdentifiers.VIEW_ALL_INTEREST_ITEM.name) {
                    val item = getItem(zapPosition)
                    seeAllInterestItemClickListener?.onItemClick(view, zapPosition, item)
                }
                if (onAddInterestViewDoneClickListener != null && identifier == ZapViewClickableIdentifiers.INTEREST_ADDING_DONE.name) {
                    val item = getItem(zapPosition)
                    onAddInterestViewDoneClickListener?.onItemClick(view, zapPosition, item)
                }

            }
        }
    }


    override fun onBindViewHolder(
        holderOriginal: BaseViewHolder, position: Int, payloads: MutableList<Any>
    ) {
        Log.d(TAG, "onBindViewHolder: $position")
        if (payloads.isNotEmpty()) {
            when (payloads[0]) {
                VIEW_UPDATE_TPYE.REACTIONS_ON_ZAP_BACK -> {
                    (holderOriginal as ZapBaseViewHolder).updateReactionList(
                        (zapList.elementAt(position) as ZapFeedChainItem).zaps
                    )
                }
                VIEW_UPDATE_TPYE.REACTIONS_ON_ORIGINAL_ZAP -> {
                    (holderOriginal as ZapBaseViewHolder).updateReactionList(
                        (zapList.elementAt(position) as ZapFeedChainItem).zaps
                    )
                }
                VIEW_UPDATE_TPYE.UNDO_REMOVE_RECOMMENDED_ZAP -> {
                    (holderOriginal as ZapBaseViewHolder).showUndoRemovingRecommendedZapView(
                        (zapList.elementAt(position) as ZapFeedChainItem)
                    )
                }
                VIEW_UPDATE_TPYE.RECOMMENDED_PROFILE_FOLLOW_STATE -> {
                    (holderOriginal as RecommendationBaseViewHolder).updateRecommendedProfileFollowState(
                        zapList.elementAt(
                            position
                        ) as RecommendedProfileList
                    )
                }
                VIEW_UPDATE_TPYE.REMOVE_RECOMMENDED_PROFILE -> {
                    (holderOriginal as RecommendationBaseViewHolder).removeRecommendedItem(
                        zapList.elementAt(
                            position
                        ) as RecommendedProfileList
                    )
                }
            }
        } else {
            if (holderOriginal !is ZapHeaderViewHolder && holderOriginal is ZapBaseViewHolder) {
                val emptyZapReactions = ZapReactions().apply {
                    this.count = 0
                    this.topReactions = emptyList()
                    this.userReaction = UserZapReaction()
                }
                holderOriginal.setEmojiReaction((zapList.elementAt(position) as? ZapFeedChainItem)?.zaps?.get(
                    0
                )?.viewable?.not()
                    ?: false,
                    (zapList.elementAt(position) as ZapFeedChainItem).zaps?.get(0)?.reactions
                        ?: emptyZapReactions,

                    { view, reactionPosition, reactionKey ->
                        val zapPosition = holderOriginal.bindingAdapterPosition
                        val userReactionId: String? =
                            (getItem(zapPosition) as ZapFeedChainItem).zaps.get(0).reactions?.userReaction?.reactionId
                        if (userReactionId != reactionKey) {
                            if (zapPosition != RecyclerView.NO_POSITION) {
                                if (holderOriginal is TurnipZapBackViewHolder) {
                                    this.zapReactionClickListener?.onZapReactionClick(
                                        view,
                                        zapPosition,
                                        holderOriginal.getCurrentlyFocusedZapOnCorousal()!!,
                                        reactionList.firstOrNull { it.id == reactionKey },
                                        holderOriginal.getItemXPosition(),
                                        holderOriginal.getZapChainLength()
                                    )
                                } else {
                                    this.zapReactionClickListener?.onZapReactionClick(
                                        view,
                                        zapPosition,
                                        (getItem(zapPosition) as ZapFeedChainItem).zaps.get(0),
                                        reactionList.firstOrNull { it.id == reactionKey },
                                        0,
                                        1
                                    )
                                }
                            }
                            holderOriginal.playReactionAnimation(
                                reactionKey, view, zapPosition
                            )
                            return@setEmojiReaction
                        }

                        if (zapPosition != RecyclerView.NO_POSITION) {
                            if (holderOriginal is TurnipZapBackViewHolder) {
                                this.zapReactionClickListener?.onZapReactionClick(
                                    view,
                                    zapPosition,
                                    holderOriginal.getCurrentlyFocusedZapOnCorousal()!!,
                                    reactionList.firstOrNull { it.id == reactionKey }!!,
                                    holderOriginal.getItemXPosition(),
                                    holderOriginal.getZapChainLength()
                                )
                            } else {
                                this.zapReactionClickListener?.onZapReactionClick(
                                    view,
                                    zapPosition,
                                    (getItem(zapPosition) as ZapFeedChainItem).zaps.get(0),
                                    reactionList.firstOrNull { it.id == reactionKey },
                                    0,
                                    1
                                )
                            }
                        }
                    },
                    { _, _, _ ->

                    },
                    { view ->
                        val zapPosition = holderOriginal.bindingAdapterPosition
                        // reaction count click listener
                        if (zapPosition != RecyclerView.NO_POSITION) {
                            if (holderOriginal is TurnipZapBackViewHolder) {
                                this.zapReactionCountClickListener?.onZapReactionClick(
                                    view,
                                    zapPosition,
                                    holderOriginal.getCurrentlyFocusedZapOnCorousal()!!,
                                    null,
                                    holderOriginal.getItemXPosition(),
                                    holderOriginal.getZapChainLength()
                                )
                            } else {
                                this.zapReactionCountClickListener?.onZapReactionClick(
                                    view,
                                    zapPosition,
                                    (getItem(zapPosition) as ZapFeedChainItem).zaps.get(0),
                                    null,
                                    0,
                                    1

                                )
                            }
                        }
                    },
                    { view, reactionPosition, reactionKey ->
                        val zapPosition = holderOriginal.bindingAdapterPosition
                        if (zapPosition != RecyclerView.NO_POSITION) {
                            if (holderOriginal is TurnipZapBackViewHolder) {
                                this.zapReactionCountClickListener?.onZapReactionClick(
                                    view,
                                    zapPosition,
                                    holderOriginal.getCurrentlyFocusedZapOnCorousal()!!,
                                    reactionList.firstOrNull { it.id == reactionKey },
                                    holderOriginal.getItemXPosition(),
                                    holderOriginal.getZapChainLength()
                                )
                            } else {
                                this.zapReactionCountClickListener?.onZapReactionClick(
                                    view,
                                    zapPosition,
                                    (getItem(zapPosition) as ZapFeedChainItem).zaps.get(0),
                                    reactionList.firstOrNull { it.id == reactionKey },
                                    0,
                                    1
                                )
                            }
                        }
                    })

            }
            if (holderOriginal !is ZapHeaderViewHolder && holderOriginal is RecommendationBaseViewHolder) {
                holderOriginal.setOnRecommendationClickListener(
                    recommendationCtaClickListener,
                    removeRecommendationClickListener,
                    onRecommendedUserProfileClickListener,
                    onSeeAllRecommendedProfileClickListener,
                )
            }
            if (holderOriginal is UserInterestWidgetViewHolder) {
                holderOriginal.setOnInterestItemClickListener(onUserInterestItemClickListener)
            }
            holderOriginal.bind(zapList.elementAt(position), position)
        }
    }

    override fun onBindViewHolder(holderOriginal: BaseViewHolder, position: Int) {

    }

    override fun getItemCount(): Int {
        return zapList.size
    }


    @SuppressLint("NotifyDataSetChanged")
    // Returns true if newly fetched zaplist is being shown to user, otherwise false.
    // Everytime we come to zaps home page we make api call but its not necessary that newly fetched zap list will be shown to user, for example
    // if the user goes inside some zaps to view zapbacks and come back to home page, older zap list will be shown.
    fun setFreshZapList(zapList: MutableList<BaseFeedObject>): Boolean {
        this.zapList.clear()
        this.zapList.addAll(zapList)
        notifyDataSetChanged()
        Log.d(TAG, "setFreshZapList: ${zapList.size}")
        if (zapList.size > 0) {
            val firstZap = zapList[0]
            if (firstZap is ZapFeedChainItem) {
                firstZap.zaps?.firstOrNull { it.keyZap == true }?.let { zapDetail ->
                    onZapPageChangeListener?.onZapFocusChanged(0, 0, zapDetail, firstZap.zaps.size, "", firstZap.chainId)
                }
            }
        }
        return true
    }

    fun addRecommendedProfilesToZapList(profileList: List<Profile>, indexes: List<Int>?): Boolean {
        val isPresent = this.zapList.findLast { it.type == ZapType.SUGGESTED_PROFILE.type }
        // only add recommended profile list to the Zap list if,
        // its not already present and feedType is friends
        if (isPresent == null && this.zapList.size > 0 && profileList.isNotEmpty() && feedType == ZapContainerFragment.Companion.ZapFeedType.HOME.feedType) {
            val recommendedProfileList = RecommendedProfileList()
            recommendedProfileList.profileList = profileList
            recommendedProfileList._id = System.currentTimeMillis().toString()
            recommendedProfileList.type = ZapType.SUGGESTED_PROFILE.type
            //TODO done, removed indexes , jusst do find all
//            indexes?.forEach { index ->
//                // just a check if in case total size of list is 4 but RemoteConfig
//                // tells to add recommended profile at position 6 then we should not do it otherwise app will crash.
//                if (this.zapList.size > index - 1) {
//                    this.zapList.add(index - 1, recommendedProfileList)
//                    notifyItemInserted(index)
//                }
//            }
            zapList.forEachIndexed { index, it ->
                if (it.type == "widget" && it is ZapFeedChainItem && it.name == "FollowRecommendation") {
                    zapList[index] = recommendedProfileList
                    notifyItemChanged(index)
                }
            }
            return true
        }
        return false
    }

    fun addExploreWidgetOnZapList(index: Int?): Boolean {

        index?.let {
            val isPresent = this.zapList.findLast { it.type == ZapType.EXPLORE_REDIRECT.type }
            // only add recommended profile list to the Zap list if,
            // it's not already present and feedType is friends
            if (isPresent == null && this.zapList.size > 0 && feedType == ZapContainerFragment.Companion.ZapFeedType.HOME.feedType) {
                val exploreWidgetObject = ExploreWidgetObject()
                exploreWidgetObject._id = System.currentTimeMillis().toString()
                exploreWidgetObject.type = ZapType.EXPLORE_REDIRECT.type
                if (this.zapList.size > index - 1) {
                    this.zapList.add(index - 1, exploreWidgetObject)
                    notifyItemInserted(index)
                }
                return true

            }
        }

        return false
    }

    fun addFooterItemOnZapList(): Boolean {
        val isPresent = this.zapList.findLast { it.type == ZapType.FRIENDS_FEED_FOOTER.type }
        // only add recommended profile list to the Zap list if,
        // it's not already present and feedType is friends
        if (isPresent == null && this.zapList.size > 0 && feedType == ZapContainerFragment.Companion.ZapFeedType.HOME.feedType) {
            val exploreWidgetObject = ExploreWidgetObject()
            exploreWidgetObject._id = System.currentTimeMillis().toString()
            exploreWidgetObject.type = ZapType.FRIENDS_FEED_FOOTER.type
//                if (this.zapList.size > index ) {
            this.zapList.add(zapList.size, exploreWidgetObject)
            notifyItemInserted(zapList.size)
//                }
            return true
        }

        return false
    }

    fun addHeaderOnExploreFeed(topics: AllTopicsList?): Boolean {
        val userInterestFeedObject = UserInterestFeedObject()
        userInterestFeedObject.data = topics
        val isPresent = this.zapList.findLast { it.type == ZapType.EXPLORE_FEED_HEADER.type || (it is ZapFeedChainItem &&  it.widgetType == "UserTopicFirst")}
        // only add recommended profile list to the Zap list if,
        // its not already present and feedType is friends
        if (isPresent == null && this.zapList.size > 0) {
            userInterestFeedObject?._id = System.currentTimeMillis().toString()
            userInterestFeedObject?.type = ZapType.EXPLORE_FEED_HEADER.type
            this.zapList.add(0, userInterestFeedObject)
            notifyItemInserted(0)
            return true
        }
        return false
    }


    fun addPostInterestAddedCardOnExploreFeed(topics: AllTopicsList?): Boolean {
        val userInterestFeedObject = UserInterestFeedObject()
        userInterestFeedObject.data = topics
        userInterestFeedObject.hasCompletedSelectingInterest = true
        val isPresent = this.zapList.findLast { it.type == ZapType.EXPLORE_FEED_HEADER.type }
        // only add recommended profile list to the Zap list if,
        // its not already present
        if (isPresent == null && this.zapList.size > 0) {
            userInterestFeedObject?._id = System.currentTimeMillis().toString()
            userInterestFeedObject?.type = ZapType.EXPLORE_FEED_HEADER.type
            this.zapList.add(0, userInterestFeedObject!!)
            notifyItemInserted(0)
            return true
        }
        return false
    }

    fun adduserInterestWidgetOnZapList(topics: AllTopicsList?, index: Int?): Boolean {
        val userInterestFeedObject = UserInterestFeedObject()
        userInterestFeedObject.data = topics
        index?.let {
            val isPresent = this.zapList.findLast { it.type == ZapType.USER_INTEREST_WIDGET.type }
            // only add recommended profile list to the Zap list if,
            // its not already present and feedType is friends
            if (isPresent == null && this.zapList.size > 0 && this.zapList.size > index && feedType == ZapContainerFragment.Companion.ZapFeedType.EXPLORE.feedType) {
                userInterestFeedObject._id = System.currentTimeMillis().toString()
                userInterestFeedObject.type = ZapType.USER_INTEREST_WIDGET.type
                this.zapList.add(index, userInterestFeedObject)
                notifyItemInserted(index)
                return true
            }
        }
        return false
    }

    fun updateUserInterestWidgetOnZapList(index: Int) {
        this.zapList.get(index).apply {
            if (this.type == ZapType.USER_INTEREST_WIDGET.type || this.type == ZapType.EXPLORE_FEED_HEADER.type || this is ZapFeedChainItem && this.widgetType == "UserTopicFirst") {
                (this as? UserInterestFeedObject)?.let {
                    hasCompletedSelectingInterest = true
                    notifyItemChanged(index)
                }
            }
        }
    }

    fun refreshUserInterestWidget() {
        this.zapList.forEachIndexed { index, item ->
            if (item.type == ZapType.USER_INTEREST_WIDGET.type || item.type == ZapType.EXPLORE_FEED_HEADER.type) {
                notifyItemChanged(index)
            }
        }
    }

    fun updateUserInterestList(list: List<UserInterestObject>?) {

        this.zapList.forEach {
            if (it.type == ZapType.USER_INTEREST_WIDGET.type || it.type == ZapType.EXPLORE_FEED_HEADER.type) {
                (it as UserInterestFeedObject).data.topics.forEach { userInterestObjectItem ->
//                    if(list?.find { userInterestObjectItem._id== it._id}!=null){
                    userInterestObjectItem.isSelected =
                        list?.find { userInterestObjectItem._id == it._id } != null
//                    }
                }
            }
        }
    }

    fun removeUserInterestWidgetOnZapList(index: Int) {
        this.zapList.get(index).apply {
            if (this.type == ZapType.USER_INTEREST_WIDGET.type || this.type == ZapType.EXPLORE_FEED_HEADER.type) {
                (this as UserInterestFeedObject).hasCompletedSelectingInterest = true
                zapList.removeAt(index)
                notifyItemRemoved(index)
            }
        }
    }

    fun updateReactionList(reactions: List<ZapReactionItem>) {
        Log.d(TAG, "updateReactionList: ${reactions.size}")
        this.reactionList = reactions
        notifyDataSetChanged()
    }


    fun addLoadingIndicator() {
        val loadingMoreZapFeedObject = LoadingMoreZapFeedObject()
        loadingMoreZapFeedObject.type = ZapType.LOADING_MORE_ZAPS.type
        loadingMoreZapFeedObject._id = System.currentTimeMillis().toString()
        val loadingMoreZapObject =
            this.zapList.findLast { it.type == ZapType.LOADING_MORE_ZAPS.type }
        val index = this.zapList.indexOf(loadingMoreZapObject)
        if (index == -1) {
            this.zapList.add(loadingMoreZapFeedObject)
            notifyItemInserted(this.zapList.size - 1)
        }
    }

    fun removeLoadingIndicator() {
        val loadingMoreZapObject =
            this.zapList.findLast { it.type == ZapType.LOADING_MORE_ZAPS.type }
        val index = this.zapList.indexOf(loadingMoreZapObject)
        if (index != -1) {
            this.zapList.removeAt(index)
            notifyItemRemoved(index)
        }
    }

    fun addNextPageZapList(zapList: List<BaseFeedObject>) {
        Log.d(TAG, "addNextPageZapList: ")
        this.zapList.addAll(zapList)
        notifyItemInserted(this.zapList.size - zapList.size)
    }

    fun removeRecommendedProfileFromList(profile: Profile) {
        val recommendedProfileList =
            this.zapList.findLast { it.type == ZapType.SUGGESTED_PROFILE.type }
        val index = this.zapList.indexOf(recommendedProfileList)
        val currentProfileList = (recommendedProfileList as RecommendedProfileList).profileList

        currentProfileList.remove(profile)
        // remove the entire recommended profile view if there are no more profiles left in the recommendation list..
        if (currentProfileList.size == 0) {
            this.zapList.removeAt(index)
            notifyItemRemoved(index)
        } else {
            notifyItemChanged(index, VIEW_UPDATE_TPYE.REMOVE_RECOMMENDED_PROFILE)
        }
    }

    fun updateRecommendedProfileOnProfileList(profileList: List<Profile>) {
        this.zapList.forEachIndexed { index, baseFeedObject ->
            if (baseFeedObject.type == ZapType.SUGGESTED_PROFILE.type) {
                (baseFeedObject as RecommendedProfileList).profileList = profileList
                notifyItemChanged(
                    index,
                    VIEW_UPDATE_TPYE.RECOMMENDED_PROFILE_FOLLOW_STATE
                )
            }
        }
    }

    fun removeZapFromList(zapDetails: ZapDetails) {

        var selectedZapIndex: Int? = null
        zapList.forEachIndexed { index, item ->
            if (item is ZapBackDetails) {
                if (item._id == zapDetails._id) {
                    selectedZapIndex = index
                }
                item.parents?.forEachIndexed { innerIndex, innerItem ->
                    if (innerItem._id == zapDetails._id) {
                        selectedZapIndex = index
                    }
                }
            } else if (item._id == zapDetails._id) {
                selectedZapIndex = index
            }

        }

        selectedZapIndex?.let {
            zapList.removeAt(it)
            notifyItemRemoved(it)
        }
    }

    fun updateReactionOnZap(zap: ZapDetails) {
        zapList.forEachIndexed { index, item ->
            if (item is ZapFeedChainItem) {
                if (item.zaps.size > 1) {
                    item.zaps.forEachIndexed { innerIndex, innerItem ->
                        if (innerItem._id == zap._id) {
                            innerItem.reactions = zap.reactions
                            notifyItemChanged(index, VIEW_UPDATE_TPYE.REACTIONS_ON_ZAP_BACK)
                        }
                    }
                } else {
                    if (item.zaps[0]._id == zap._id) {
                        item.zaps.get(0).reactions = zap.reactions
                        notifyItemChanged(index, VIEW_UPDATE_TPYE.REACTIONS_ON_ORIGINAL_ZAP)
                    }
                }
            }
        }
    }

    fun updateViewOnZap(zap: ZapFeedChainItem) {
        val index = zapList.indexOfFirst { it == zap }
        if (index > -1) {
            (zapList.elementAt(index) as ZapFeedChainItem).showUndoRemovingRecommendedZapView =
                zap.showUndoRemovingRecommendedZapView
            notifyItemChanged(index, VIEW_UPDATE_TPYE.UNDO_REMOVE_RECOMMENDED_ZAP)
        }
    }


    override fun getItemViewType(position: Int): Int {
        return ZapViewHolderFactory.getViewType(zapList.elementAt(position))
    }

    fun getItem(position: Int): BaseFeedObject {
        return zapList.elementAt(position)
    }

    fun setOnZapBackClickListener(zapBackClickListener: OnZapClickListener<ZapDetails>) {
        this.zapBackClickListener = zapBackClickListener
    }

    fun setViewOriginalZapListener(viewOriginalZapListener: OnItemClickListener<ZapDetails>) {
        this.viewOriginalZapListener = viewOriginalZapListener
    }

    fun setOpenProfileClickListener(profileClickListener: OnItemClickListener<ZapDetails>) {
        this.openProfileClickListener = profileClickListener
    }

    fun setViewZapBackClickListener(viewZapBackClickListener: OnItemClickListener<ZapDetails>) {
        this.viewZapBackClickListener = viewZapBackClickListener
    }

    fun setOnZapOptionsClickListener(viewZapOptionsClickListener: OnItemClickListener<ZapDetails>) {
        this.viewZapOptionsClickListener = viewZapOptionsClickListener
    }

    fun setOnRecommendLessClickListener(recommendLessClickListener: OnItemClickListener<ZapFeedChainItem>) {
        this.recommendLessClickListener = recommendLessClickListener
    }

    fun setOnUndoRecommendLessClickListener(undoRecommendLessClickListener: OnItemClickListener<ZapFeedChainItem>) {
        this.undoRecommendLessClickListener = undoRecommendLessClickListener
    }

    fun setOnZapDepthClickListener(viewZapDepthClickListener: OnItemClickListener<ZapDetails>) {
        this.viewZapDepthClickListener = viewZapDepthClickListener
    }

    fun setOnZapReactionClickListener(zapReactionClickListener: OnZapReactionClickListener<ZapDetails>) {
        this.zapReactionClickListener = zapReactionClickListener
    }

    fun setOnRecommendationCtaClickListener(recommendationCtaClickListener: OnFeedItemClickListener<Profile>) {
        this.recommendationCtaClickListener = recommendationCtaClickListener
    }

    fun setOnRemoveRecommendationClickListener(removeRecommendationClickListener: OnItemClickListener<Profile>) {
        this.removeRecommendationClickListener = removeRecommendationClickListener
    }

    fun setOnUserProfileClickListener(onRecommendedUserProfileClickListener: OnItemClickListener<Profile>) {
        this.onRecommendedUserProfileClickListener = onRecommendedUserProfileClickListener
    }

    fun setOnSeeAllRecommendedProfileClickListener(onSeeAllRecommendedProfileClickListener: OnItemClickListener<Any>) {
        this.onSeeAllRecommendedProfileClickListener = onSeeAllRecommendedProfileClickListener
    }

    fun setOnViewExploreClickListener(onViewExploreClickListener: OnItemClickListener<Any>) {
        this.onViewExploreClickListener = onViewExploreClickListener
    }

    fun setOnAddInterestViewDoneClickListener(onAddInterestViewDoneClickListener: OnItemClickListener<Any>) {
        this.onAddInterestViewDoneClickListener = onAddInterestViewDoneClickListener
    }

    fun setOnZapReactionCountzClickListener(zapReactionCountClickListener: OnZapReactionClickListener<ZapDetails>) {
        this.zapReactionCountClickListener = zapReactionCountClickListener
    }

    fun setZapPageChangeListener(zapPageChangeListener: OnZapScrollListener<ZapDetails>) {
        this.onZapPageChangeListener = zapPageChangeListener
    }

    fun setOnTagClickListener(onTagClickListener: OnItemClickListener<TaggingStickerSprites>) {
        this.onTagClickListener = onTagClickListener
    }

    fun setOnLinkClickListener(onLinkClickListener: OnItemClickListener<LinkStickerSprites>) {
        this.onLinkClickListener = onLinkClickListener
    }

    fun setCTAActionClickListener(actionClickListener: OnZapCTAActionClickListener) {
        ctaActionClickListener = actionClickListener
    }

    fun setOnUserInterestItemClickListener(onUserInterestItemClickListener: OnItemClickListener<UserInterestObject>) {
        this.onUserInterestItemClickListener = onUserInterestItemClickListener
    }

    fun setSeeAllInterestItemClickListener(seeAllInterestItemClickListener: OnItemClickListener<Any>) {
        this.seeAllInterestItemClickListener = seeAllInterestItemClickListener
    }


    fun onZapUploaded(postedZap: ZapDetails) {
        Log.d(TAG, "onZapUploaded: $postedZap")

        val zapPresent =
            zapList.firstOrNull { it is ZapFeedChainItem && it.zaps.get(0)._id == postedZap._id }
        //upload thing
//        if (zapPresent == null) {
//            zapList.add(0, ZapFeedChainItem(listOf(postedZap)))
//            notifyItemInserted(0)
//        }

    }


    //
    fun getZapInFocus(itemPosition: Int, viewHolder: RecyclerView.ViewHolder?): BaseFeedObject? {
        val viewType = getItemViewType(itemPosition)
        val zap = zapList.elementAt(itemPosition)
        return if (viewType == ZapType.ORIGINAL.value && zap is ZapFeedChainItem) {
            val zapItem = zap.zaps[0]
            zapItem.chainId = zap.chainId
            zapItem
        } else if (viewType == ZapType.ZAPBACK.value && viewHolder is TurnipZapBackViewHolder) {
            viewHolder.getCurrentlyFocusedZapOnCorousal()
        } else if (viewType == ZapType.EXPLORE_REDIRECT.value) {
            zap
        } else if (viewType == ZapType.USER_INTEREST_WIDGET.value || (viewType == ZapType.EXPLORE_FEED_HEADER.value)) {
            zap
        } else {
            null
        }
    }

    fun removeDuplicateForId(id: String, yPosition: Int) {
        try {
            for (i in yPosition..(zapList.size - 2)) {
                (zapList[i] as? ZapFeedChainItem)?.let {
                    if (i == yPosition) {
                        it.zaps.forEach { z ->
                            z.keyZap = z._id == id
                        }
                        //logKeyZapChanged(yPosition,(zapList[yPosition] as ZapFeedChainItem).zaps.indexOfFirst { it._id == id })
                    } else {
                        val index =
                            it.zaps?.indexOfFirst { zapDetails -> zapDetails._id == id && zapDetails.keyZap == true } ?: -1
                        if (index > -1) {
                            it.zaps[index].keyZap = false
                            var isKeyZapFound = false
                            for (x in (index + 1)..(it.zaps.size - 1)) {
                                if (it.zaps[x].keyZappable == true) {
                                    it.zaps[x].keyZap = true
                                    isKeyZapFound = true
                                    //todo
                                    removeDuplicateForId(it.zaps[x]._id, i)
                                    break
                                }
                            }
                            if (isKeyZapFound.not()) {
                                Log.d(TAG, "removeDuplicateForId: remove at $yPosition")
                                zapList.removeAt(i)
                                notifyItemRemoved(i)
                            }
                        }
                    }
                }
            }


        } catch (e: Exception) {
            Log.e(TAG, "removeDuplicateForId: ", e)
        }
    }

    private fun logKeyZapChanged(yPosition: Int, indexOfFirst: Int) {
        Log.d(TAG, "logKeyZapChanged: position : $yPosition index : $indexOfFirst")
    }

    fun findProfilesForId(followedProfileIds: List<String>): MutableList<Profile> {
        val profiles = mutableListOf<Profile>()
        this.zapList.findLast { it.type == ZapType.SUGGESTED_PROFILE.type }?.let {
            if (it is RecommendedProfileList) {
                followedProfileIds.forEach { id ->
                    it.profileList.firstOrNull { it.profileId == id }?.let { profile: Profile ->
                        profiles.add(profile)
                    }
                }
            }
        }
        return profiles
    }

    fun removeChain(chainId: String) {
        val index = zapList.indexOfFirst { it is ZapFeedChainItem && it.chainId == chainId }
        if (index > -1) {
            zapList.removeAt(index)
            notifyItemRemoved(index)
        }
    }


//    private fun List<BaseFeedObject>.elementAt(position: Int): ZapDetails {
//        return zapList.get(position) as ZapDetails
//    }

    companion object {
        const val TAG = "ZapListAdapter"
    }
}

interface OnItemClickListener<T> {
    /**
     * Called when a view has been clicked.
     *
     * @param view The view that was clicked.
     * @param position The position that was clicked.
     * @param data The data that was clicked.
     */
    fun onItemClick(view: View?, position: Int, data: T)
}

interface OnFeedItemClickListener<T> {
    /**
     * Called when a view has been clicked.
     *
     * @param view The view that was clicked.
     * @param position The position that was clicked.
     * @param data The data that was clicked.
     */
    fun onItemClick(view: View?, position: Int, feedPosition : Int, data: T)
}

interface OnZapClickListener<T> {
    fun onItemClick(view: View?, position: Int, data: T, xPosition: Int, chainLength: Int)
}

interface OnZapReactionClickListener<T> {
    /**
     * Called when a reaction has been clicked.
     *
     * @param view The view that was clicked.
     * @param position The position that was clicked.
     * @param data The data that was clicked.
     */
    fun onZapReactionClick(
        view: View?,
        position: Int,
        data: T,
        reaction: ZapReactionItem?,
        xPosition: Int,
        chainLength: Int
    )
}

interface OnZapScrollListener<T> {
    fun onZapFocusChanged(
        yPosition: Int,
        xPosition: Int,
        data: T,
        chainLength: Int,
        swipeFromZapId: String,
        chainId: String
    )
}

interface OnZapCTAActionClickListener {
    fun openZapCreation(data: ZapDetails, pageType: String)

    fun openDeeplink(data: ZapDetails, pageType: String)
}

enum class VIEW_UPDATE_TPYE {
    REACTIONS_ON_ZAP_BACK, REACTIONS_ON_ORIGINAL_ZAP, UNDO_REMOVE_RECOMMENDED_ZAP, RECOMMENDED_PROFILE_FOLLOW_STATE, REMOVE_RECOMMENDED_PROFILE

}