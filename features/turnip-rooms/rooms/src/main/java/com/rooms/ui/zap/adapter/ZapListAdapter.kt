package com.rooms.ui.zap.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.rooms.network.data.zap.ZapBackDetails
import com.rooms.network.data.zap.ZapDetails
import com.rooms.network.data.zap.ZapReactions
import com.rooms.ui.zap.viewHolder.TurnipZapBackViewHolder
import com.rooms.ui.zap.viewHolder.ZapBaseViewHolder
import com.rooms.ui.zap.viewHolder.ZapHeaderViewHolder
import com.rooms.ui.zap.viewHolder.ZapViewHolderFactory
import gg.turnip.streamer.utils.Log

class ZapListAdapter : RecyclerView.Adapter<ZapBaseViewHolder>() {

    private val zapList: MutableSet<ZapDetails> = mutableSetOf()

    private var zapBackClickListener: OnItemClickListener<ZapDetails>? = null
    private var viewOriginalZapListener: OnItemClickListener<ZapDetails>? = null
    private var viewZapBackClickListener: OnItemClickListener<ZapDetails>? = null
    private var viewZapOptionsClickListener: OnItemClickListener<ZapDetails>? = null
    private var viewZapDepthClickListener: OnItemClickListener<ZapDetails>? = null
    private var zapReactionClickListener: OnZapReactionClickListener<ZapDetails>? = null
    private var zapReactionCountClickListener: OnZapReactionClickListener<ZapDetails>? = null
    private var openProfileClickListener: OnItemClickListener<String>? = null

//   private val zapReactionsDataMap: MutableMap<String, ZapReactionsData> = mutableMapOf()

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
                viewZapBackClickListener!!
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
                    zapBackClickListener?.onItemClick(
                        view,
                        zapPosition,
                        getItem(zapPosition)
                    )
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

    override fun onBindViewHolder(holderOriginal: ZapBaseViewHolder, position: Int) {
        Log.d("ZapListAdapter", "onBindViewHolder: $position")
        if (holderOriginal !is ZapHeaderViewHolder) {
//            val detailsFetched = zapReactionsDataMap[zapList[position]._id]
//            fetchZapReactions(zapList[position])
//            val allReactions = mutableListOf<ZapReactionsData>()
//            detailsFetched?.let {
//                zapList[position].zapAllReactions = detailsFetched.reactions
//                val currentZap = zapList[position]
//                allReactions.addAll(
//                    zapList[position].zapAllReactions.toList()
//                        .map {
//                            Reactions(
//                                it.first,
//                                it.second,
//                                UserReactionValue(
//                                    currentZap.userId,
//                                    currentZap?.userReaction?.reactionId ?: "",
//                                    currentZap.userUsername,
//                                    Prefs.getString(Constants.PROFILE_PIC)
//                                )
//                            )
//                        }.filter { it.count > 0 }
//                )
//            }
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
                                this.zapReactionClickListener?.onZapReactionClick(
                                    view,
                                    reactionPosition,
                                    getItem(zapPosition),
                                    reactionKey
                                )
                            }
                        }
                        return@setEmojiReaction
                    }

                    if (zapPosition != RecyclerView.NO_POSITION) {
                        this.zapReactionClickListener?.onZapReactionClick(
                            view,
                            reactionPosition,
                            getItem(zapPosition),
                            reactionKey
                        )
                    }
                }, { _, _, _ ->

                }, { view ->
                    val zapPosition = holderOriginal.bindingAdapterPosition
                    // reaction count click listener
                    if (zapPosition != RecyclerView.NO_POSITION) {
                        this.zapReactionCountClickListener?.onZapReactionClick(
                            view,
                            -1,
                            getItem(zapPosition),
                            ""
                        )
                    }
                }, { view, reactionPosition, reactionKey ->
                    val zapPosition = holderOriginal.bindingAdapterPosition

                    if (zapPosition != RecyclerView.NO_POSITION) {
                        this.zapReactionCountClickListener?.onZapReactionClick(
                            view,
                            reactionPosition,
                            getItem(zapPosition),
                            reactionKey
                        )
                    }
                }
            )

        }
        Log.d("ZappUrl", "thubnail  ${zapList.elementAt(position).fileThumbnailUrl}")
        Log.d("ZappUrl", "image  ${zapList.elementAt(position).fileUrl}")
        holderOriginal.bind(zapList.elementAt(position))
    }

//    private fun fetchZapReactions(zapDetails: ZapDetails) {
//        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)?.getAllReactionsOnZap(
//            zapDetails.clubId, zapDetails._id,
//            zapAllReactionCompleteListener
//
//        )
//    }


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
        val index = zapList.indexOfFirst { it._id == zap._id }
        if (index > -1) {
            zapList.elementAt(index).reactions = zap.reactions
//            zapList.set(index, zap)
            notifyItemChanged(index)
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

//    private val zapAllReactionCompleteListener: OnCompleteListener<DataSnapshot> =
//        OnCompleteListener<DataSnapshot> { zapReactionData ->
//            try {
//                Log.d(TAG, "poll info: $zapReactionData")
//                zapReactionData.result?.getValue(ZapReactionsData::class.java)?.let { info ->
//                    if (info != zapReactionsDataMap[info._id]) {
//                        zapReactionsDataMap[info._id] = info
//                        notifyOnZapReactionFetched(info)
//                    }
//                }
//            } catch (e: java.lang.Exception) {
//                Log.e(TAG, "populateSelectedResponseForPollId: ", e)
//            }
//        }

//    private fun notifyOnZapReactionFetched(info: ZapReactionsData) {
//        val index = zapList.indexOfFirst { it._id == info._id }
//        if (index > -1) {
//            notifyItemChanged(index)
//        }
//    }

    private val onZapReactionItemCLickListener = object : OnZapReactionClickListener<ZapDetails> {

        override fun onZapReactionClick(
            view: View?,
            position: Int,
            data: ZapDetails,
            reactionId: String
        ) {
            zapReactionClickListener?.onZapReactionClick(view, position, data, reactionId)
        }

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