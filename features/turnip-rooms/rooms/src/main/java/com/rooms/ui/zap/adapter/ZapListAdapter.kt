package com.rooms.ui.zap.adapter

import android.annotation.SuppressLint
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.rooms.network.data.zap.ParentZapDetails
import com.rooms.network.data.zap.ZapBackDetails
import com.rooms.network.data.zap.ZapDetails
import com.rooms.network.data.zap.ZapReactions
import com.rooms.ui.zap.viewHolder.TurnipZapBackViewHolder
import com.rooms.ui.zap.viewHolder.ZapBaseViewHolder
import com.rooms.ui.zap.viewHolder.ZapHeaderViewHolder
import com.rooms.ui.zap.viewHolder.ZapViewHolderFactory

class ZapListAdapter : RecyclerView.Adapter<ZapBaseViewHolder>() {

    private val zapList: MutableList<ZapDetails> = mutableListOf()

    private var zapBackClickListener: OnItemClickListener<ZapDetails>? = null
    private var viewOriginalZapListener: OnItemClickListener<ZapDetails>? = null
    private var viewZapBackClickListener: OnItemClickListener<ZapDetails>? = null
    private var viewZapOptionsClickListener: OnItemClickListener<ZapDetails>? = null
    private var viewZapDepthClickListener: OnItemClickListener<ZapDetails>? = null
    private var zapReactionClickListener: OnZapReactionClickListener<ZapDetails>? = null
    private var zapReactionCountClickListener: OnZapReactionClickListener<ZapDetails>? = null
    private var openProfileClickListener: OnItemClickListener<String>? = null

//  private val zapReactionsDataMap: MutableMap<String, ZapReactionsData> = mutableMapOf()

    var zapRecyclerView: RecyclerView? = null
    override fun onAttachedToRecyclerView(recyclerView: RecyclerView) {
        super.onAttachedToRecyclerView(recyclerView)
        zapRecyclerView = recyclerView
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ZapBaseViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val viewHolderOriginal: ZapBaseViewHolder = ZapViewHolderFactory.createViewHolder(
            inflater,
            parent,
            ZapType.from(viewType)
        )
        val views = viewHolderOriginal.clickableViewMap
        if (viewHolderOriginal is TurnipZapBackViewHolder) {
            // apply zapBackClick listener on ViewPager items
            (viewHolderOriginal as TurnipZapBackViewHolder).setZapBackClickListenerOnViewPager(
                viewZapBackClickListener!!, openProfileClickListener!!, viewZapBackClickListener!!,viewZapOptionsClickListener!!
            )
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
        value: View,
        viewHolderOriginal: ZapBaseViewHolder,
        identifier: String
    ) {
        value.setOnClickListener { view ->
            val zapPosition = viewHolderOriginal.adapterPosition
            if (zapPosition != RecyclerView.NO_POSITION) {
                if (zapBackClickListener != null && identifier == ZapViewClickableIdentifiers.PostZapBack.name) {
                    if (viewHolderOriginal is TurnipZapBackViewHolder) {
                        zapBackClickListener?.onItemClick(
                            view,
                            zapPosition,
                            (viewHolderOriginal as TurnipZapBackViewHolder).getCurrentlyFocusedZapOnCorousal()!!
                        )
                    }else{

                        zapBackClickListener?.onItemClick(
                            view,
                            zapPosition,
                            getItem(zapPosition)
                        )
                    }
                }
                if (viewZapBackClickListener != null && identifier == ZapViewClickableIdentifiers.ViewZapBack.name) {
                    viewZapBackClickListener?.onItemClick(
                        view,
                        zapPosition,
                        getItem(zapPosition)
                    )
                }
                if (viewOriginalZapListener != null && identifier == ZapViewClickableIdentifiers.ViewOriginal.name) {
                    if (getItem(zapPosition) is ZapBackDetails) {
                        val item = (getItem(zapPosition) as ZapBackDetails).parents?.get(0)
                        item?.let {
                            viewOriginalZapListener?.onItemClick(
                                view,
                                zapPosition,
                                item
                            )
                        }
                    }
                }
                if (viewZapOptionsClickListener != null && identifier == ZapViewClickableIdentifiers.ViewZapOptions.name) {
                    viewZapOptionsClickListener?.onItemClick(
                        view,
                        zapPosition,
                        getItem(zapPosition)
                    )
                }
                if (viewZapDepthClickListener != null && identifier == ZapViewClickableIdentifiers.ViewZapDepth.name) {
                    viewZapDepthClickListener?.onItemClick(
                        view,
                        zapPosition,
                        getItem(zapPosition)
                    )
                }
                if (viewZapDepthClickListener != null && identifier == ZapViewClickableIdentifiers.ViewProfile.name) {
                    openProfileClickListener?.onItemClick(
                        view,
                        zapPosition,
                        getItem(zapPosition).profileId
                    )
                }
                if (viewZapDepthClickListener != null && identifier == ZapViewClickableIdentifiers.ViewParentProfile.name) {
                    val item = getItem(zapPosition)
                    (item as? ZapBackDetails)?.parents?.get(0)?.profileId?.let {
                        openProfileClickListener?.onItemClick(view, zapPosition, it)
                    }
                }
            }
        }
    }


    override fun onDetachedFromRecyclerView(recyclerView: RecyclerView) {
        super.onDetachedFromRecyclerView(recyclerView)
    }

    override fun onBindViewHolder(
        holderOriginal: ZapBaseViewHolder,
        position: Int,
        payloads: MutableList<Any>
    ) {
        if (payloads.isNotEmpty()) {
            when (payloads[0]) {
                VIEW_UPDATE_TPYE.REACTIONS_ON_ZAP_BACK -> {
                    (holderOriginal).updateReactionList(
                        zapList.elementAt(
                            position
                        )
                    )
                }
                VIEW_UPDATE_TPYE.REACTIONS_ON_ORIGINAL_ZAP -> {
                    (holderOriginal).updateReactionList(
                        zapList.elementAt(position)
                    )
                }
            }
        } else {
            if (holderOriginal !is ZapHeaderViewHolder) {
                val emptyZapReactions = ZapReactions().apply {
                    this.count = 0
                    this.topReactions = emptyList()
                    this.userReaction = UserZapReaction()
                }
                holderOriginal.setEmojiReaction(zapList.elementAt(position)?.reactions
                    ?: emptyZapReactions,
                    { view, reactionPosition, reactionKey ->
                        val zapPosition = holderOriginal.bindingAdapterPosition
                        val userReactionId: String? =
                            getItem(zapPosition)?.reactions?.userReaction?.reactionId
                        if (userReactionId != reactionKey) {
                            holderOriginal.playReactionAnimation(
                                reactionKey,
                                view,
                                reactionPosition
                            ) { view, reactionPosition, reactionKey ->
                                if (zapPosition != RecyclerView.NO_POSITION) {
                                    if (holderOriginal is TurnipZapBackViewHolder) {
                                        this.zapReactionClickListener?.onZapReactionClick(
                                            view,
                                            reactionPosition,
                                            (holderOriginal as TurnipZapBackViewHolder).getCurrentlyFocusedZapOnCorousal()!!,
                                            reactionKey
                                        )
                                    } else {
                                        this.zapReactionClickListener?.onZapReactionClick(
                                            view,
                                            reactionPosition,
                                            getItem(zapPosition),
                                            reactionKey
                                        )
                                    }
                                }
                            }
                            return@setEmojiReaction
                        }

                        if (zapPosition != RecyclerView.NO_POSITION) {
                            if (holderOriginal is TurnipZapBackViewHolder) {
                                this.zapReactionClickListener?.onZapReactionClick(
                                    view,
                                    reactionPosition,
                                    (holderOriginal as TurnipZapBackViewHolder).getCurrentlyFocusedZapOnCorousal()!!,
                                    reactionKey
                                )
                            } else {
                                this.zapReactionClickListener?.onZapReactionClick(
                                    view,
                                    reactionPosition,
                                    getItem(zapPosition),
                                    reactionKey
                                )
                            }
                        }
                    }, { _, _, _ ->

                    }, { view ->
                        val zapPosition = holderOriginal.bindingAdapterPosition
                        // reaction count click listener
                        if (zapPosition != RecyclerView.NO_POSITION) {
                            if (holderOriginal is TurnipZapBackViewHolder) {
                                this.zapReactionCountClickListener?.onZapReactionClick(
                                    view,
                                    -1,
                                    (holderOriginal as TurnipZapBackViewHolder).getCurrentlyFocusedZapOnCorousal()!!,
                                    ""
                                )
                            } else {
                                this.zapReactionCountClickListener?.onZapReactionClick(
                                    view,
                                    -1,
                                    getItem(zapPosition),
                                    ""
                                )
                            }
                        }
                    }, { view, reactionPosition, reactionKey ->
                        val zapPosition = holderOriginal.bindingAdapterPosition
                        if (zapPosition != RecyclerView.NO_POSITION) {
                            if (holderOriginal is TurnipZapBackViewHolder) {
                                this.zapReactionCountClickListener?.onZapReactionClick(
                                    view,
                                    reactionPosition,
                                    (holderOriginal as TurnipZapBackViewHolder).getCurrentlyFocusedZapOnCorousal()!!,
                                    reactionKey
                                )
                            } else {
                                this.zapReactionCountClickListener?.onZapReactionClick(
                                    view,
                                    reactionPosition,
                                    getItem(zapPosition),
                                    reactionKey
                                )
                            }
                        }
                    }
                )

            }
            holderOriginal.bind(zapList.elementAt(position))
        }
    }

    override fun onBindViewHolder(holderOriginal: ZapBaseViewHolder, position: Int) {

    }

    override fun getItemCount(): Int {
        return zapList.size
    }


    @SuppressLint("NotifyDataSetChanged")
    // Returns true if newly fetched zaplist is being shown to user, otherwise false.
    // Everytime we come to zaps home page we make api call but its not necessary that newly fetched zap list will be shown to user, for example
    // if the user goes inside some zaps to view zapbacks and come back to home page, older zap list will be shown.
    fun setFreshZapList(zapList: List<ZapDetails>, forceRefresh: Boolean = false): Boolean {
        this.zapList.clear()
        this.zapList.addAll(zapList)
        notifyDataSetChanged()
        return true
    }


    fun addNextPageZapList(zapList: List<ZapDetails>) {
        this.zapList.addAll(zapList)
        notifyItemInserted(this.zapList.size - zapList.size)
    }

    fun updateZap(zap: ZapDetails) {
        if (zap is ParentZapDetails) {
            val index = zapList.indexOfFirst { it._id == zap._id }
            if (index > -1) {
                zapList.elementAt(index).reactions = zap.reactions

                notifyItemChanged(index)
            }
        } else {
            zapList.forEachIndexed { index, item ->
                if (item is ZapBackDetails) {
                    if (item._id == zap._id) {
                        zapList.elementAt(index).reactions = zap.reactions
                        notifyItemChanged(index)
                    }
                    item.parents.forEachIndexed { innerIndex, innerItem ->
                        if (innerItem._id == zap._id) {
                            innerItem.reactions = zap.reactions
                            notifyItemChanged(index)
                        }
                    }
                }
            }
        }
    }

    fun updateReactionOnZap(zap: ZapDetails) {
//        if (zap is ParentZapDetails) {
//            val index = zapList.indexOfFirst { it._id == zap._id }
//            if (index > -1) {
//                zapList.elementAt(index).reactions = zap.reactions
//                notifyItemChanged(index,VIEW_UPDATE_TPYE.REACTIONS)
//            }
//        } else {
        zapList.forEachIndexed { index, item ->
            if (item is ZapBackDetails) {
                if (item._id == zap._id) {
                    item.reactions = zap.reactions
//                        (zapRecyclerView?.findViewHolderForAdapterPosition(index) as  TurnipZapBackViewHolder).updateReactionList(zap.reactions!!)
                    notifyItemChanged(index, VIEW_UPDATE_TPYE.REACTIONS_ON_ZAP_BACK)
                }
                item.parents.forEachIndexed { innerIndex, innerItem ->
                    if (innerItem._id == zap._id) {
//                        (zapRecyclerView?.findViewHolderForAdapterPosition(index) as  TurnipZapBackViewHolder).updateReactionList(zap.reactions!!)
                        innerItem.reactions = zap.reactions
                        notifyItemChanged(index, VIEW_UPDATE_TPYE.REACTIONS_ON_ZAP_BACK)
                    }
                }
            } else {
                val index = zapList.indexOfFirst { it._id == zap._id }
                if (index > -1) {
                    zapList.elementAt(index).reactions = zap.reactions
                    notifyItemChanged(index, VIEW_UPDATE_TPYE.REACTIONS_ON_ORIGINAL_ZAP)
                }
            }
        }
    }

    override fun getItemViewType(position: Int): Int {
        return ZapViewHolderFactory.getViewType(zapList.elementAt(position))
    }

    fun getItem(position: Int): ZapDetails {
        return zapList.elementAt(position)
    }

    fun setOnZapBackClickListener(zapBackClickListener: OnItemClickListener<ZapDetails>) {
        this.zapBackClickListener = zapBackClickListener
    }

    fun setViewOriginalZapListener(viewOriginalZapListener: OnItemClickListener<ZapDetails>) {
        this.viewOriginalZapListener = viewOriginalZapListener
    }

    fun setOpenProfileClickListener(profileClickListener: OnItemClickListener<String>) {
        this.openProfileClickListener = profileClickListener
    }

    fun setViewZapBackClickListener(viewZapBackClickListener: OnItemClickListener<ZapDetails>) {
        this.viewZapBackClickListener = viewZapBackClickListener
    }

    fun setOnZapOptionsClickListener(viewZapOptionsClickListener: OnItemClickListener<ZapDetails>) {
        this.viewZapOptionsClickListener = viewZapOptionsClickListener
    }

    fun setOnZapDepthClickListener(viewZapDepthClickListener: OnItemClickListener<ZapDetails>) {
        this.viewZapDepthClickListener = viewZapDepthClickListener
    }

    fun setOnZapReactionClickListener(zapReactionClickListener: OnZapReactionClickListener<ZapDetails>) {
        this.zapReactionClickListener = zapReactionClickListener
    }

    fun setOnZapReactionCountzClickListener(zapReactionCountClickListener: OnZapReactionClickListener<ZapDetails>) {
        this.zapReactionCountClickListener = zapReactionCountClickListener
    }

    fun onZapUploaded(postedZap: ZapDetails) {
        Log.d(TAG, "onZapUploaded: $postedZap")
        val zapPresent = zapList.firstOrNull { it._id == postedZap._id }
        if (zapPresent == null) {
            zapList.add(0,postedZap)
            notifyItemInserted(0)
        }

    }

    private val onZapReactionItemCLickListener =
        object : OnZapReactionClickListener<ZapDetails> {
            override fun onZapReactionClick(
                view: View?,
                position: Int,
                data: ZapDetails,
                reactionId: String
            ) {
                zapReactionClickListener?.onZapReactionClick(view, position, data, reactionId)
            }

    }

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

interface OnZapReactionClickListener<T> {
    /**
     * Called when a reaction has been clicked.
     *
     * @param view The view that was clicked.
     * @param position The position that was clicked.
     * @param data The data that was clicked.
     */
    fun onZapReactionClick(view: View?, position: Int, data: T, reactionId: String)
}

enum class VIEW_UPDATE_TPYE {
    REACTIONS_ON_ZAP_BACK,
    REACTIONS_ON_ORIGINAL_ZAP
}