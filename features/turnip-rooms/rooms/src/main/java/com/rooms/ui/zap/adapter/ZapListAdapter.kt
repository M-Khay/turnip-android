package com.rooms.ui.zap.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.database.DataSnapshot
import com.rooms.network.data.zap2.ZapBackDetails
import com.rooms.network.data.zap2.ZapDetails
import com.rooms.network.data.zap2.ZapReactions
import com.rooms.ui.main.TAG
import gg.turnip.chat.ui.data.Reactions
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.realtime.TurnipRealTimeApi
import gg.turnip.streamer.utils.Log

class ZapListAdapter : RecyclerView.Adapter<ZapBaseViewHolder>() {

    private val zapList: MutableList<ZapDetails> = mutableListOf<ZapDetails>()

    private var zapBackClickListener: OnZapItemClickListener<ZapDetails>? = null
    private var viewOriginalZapListener: OnZapItemClickListener<ZapDetails>? = null
    private var viewZapBackClickListener: OnZapItemClickListener<ZapDetails>? = null
    private var viewZapOptionsClickListener: OnZapItemClickListener<ZapDetails>? = null
    private var viewZapDepthClickListener: OnZapItemClickListener<ZapDetails>? = null

    private val zapReactionsMap: MutableMap<String, ZapReactions> = mutableMapOf()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ZapBaseViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val viewHolderOriginal: ZapBaseViewHolder = ZapViewHolderFactory.createViewHolder(
            inflater,
            parent,
            ZapType.from(viewType)
        )
        val views = viewHolderOriginal.clickableViewMap
        for ((identifier, value) in views) {
            value.setOnClickListener { view ->
                val zapPosition = viewHolderOriginal.adapterPosition
                if (zapPosition != RecyclerView.NO_POSITION) {
                    if (zapBackClickListener != null && identifier == ZapViewClickableIdentifiers.PostZapBack.name) {
                        zapBackClickListener?.onZapItemClick(
                            view,
                            zapPosition,
                            getItem(zapPosition)
                        )
                    }
                    if (viewZapBackClickListener != null && identifier == ZapViewClickableIdentifiers.ViewZapBack.name) {
                        viewZapBackClickListener?.onZapItemClick(
                            view,
                            zapPosition,
                            getItem(zapPosition)
                        )
                    }
                    if (viewOriginalZapListener != null && identifier == ZapViewClickableIdentifiers.ViewOriginal.name) {
                        if (getItem(zapPosition) is ZapBackDetails) {

                            val item = (getItem(zapPosition) as ZapBackDetails).parentZapDetails
                            viewOriginalZapListener?.onZapItemClick(
                                view,
                                zapPosition,
                                item
                            )
                        }
                    }
                    if (viewZapBackClickListener != null && identifier == ZapViewClickableIdentifiers.ViewZapOptions.name) {
                        viewZapOptionsClickListener?.onZapItemClick(
                            view,
                            zapPosition,
                            getItem(zapPosition)
                        )
                    }

                    if (viewZapDepthClickListener != null && identifier == ZapViewClickableIdentifiers.ViewZapDepth.name) {
                        viewZapDepthClickListener?.onZapItemClick(
                            view,
                            zapPosition,
                            getItem(zapPosition)
                        )
                    }
                }
            }

        }
        return viewHolderOriginal
    }


    override fun onDetachedFromRecyclerView(recyclerView: RecyclerView) {
        super.onDetachedFromRecyclerView(recyclerView)
    }

    override fun onBindViewHolder(holderOriginal: ZapBaseViewHolder, position: Int) {
        val detailsFetched = zapReactionsMap[zapList[position]._id]
        if (detailsFetched == null) {
            fetchZapReactions(zapList[position])
        } else {
            zapList[position].zapAllReactions = detailsFetched.reactions
            val allReactions =
                zapList[position].zapAllReactions.toList().map { Reactions(it.first, it.second) }

            holderOriginal.setEmojiReaction(allReactions,
                { _, _, _ ->
                    holderOriginal.showAllReactionsList()
                }, { _, _, _ ->

                }
            )
        }
        holderOriginal.bind(zapList[position])
    }

    private fun fetchZapReactions(zapDetails: ZapDetails) {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)?.getAllReactionsOnZap(
            zapDetails.clubId, zapDetails._id,
            zapAllReactionCompleteListener

        )
    }


    override fun getItemCount(): Int {
        return zapList.size
    }


    @SuppressLint("NotifyDataSetChanged")
    fun setZapList(zapList: List<ZapDetails>, forceRefresh: Boolean = false) {
        if (this.zapList.isEmpty() || forceRefresh) {
            this.zapList.clear()
            this.zapList.addAll(zapList)
            notifyDataSetChanged()
        }
    }

    fun addNewZap(zapBack: ZapDetails) {
        this.zapList.add(0, zapBack)
        notifyItemInserted(0)
    }

    override fun getItemViewType(position: Int): Int {
        return ZapViewHolderFactory.getViewType(zapList[position])
    }

    fun getItem(position: Int): ZapDetails {
        return zapList[position]
    }

    fun setOnZapBackClickListener(zapBackClickListener: OnZapItemClickListener<ZapDetails>) {
        this.zapBackClickListener = zapBackClickListener
    }

    fun setViewOriginalZapListener(viewOriginalZapListener: OnZapItemClickListener<ZapDetails>) {
        this.viewOriginalZapListener = viewOriginalZapListener
    }

    fun setViewZapBackClickListener(viewZapBackClickListener: OnZapItemClickListener<ZapDetails>) {
        this.viewZapBackClickListener = viewZapBackClickListener
    }

    fun setOnZapOptionsClickListener(viewZapOptionsClickListener: OnZapItemClickListener<ZapDetails>) {
        this.viewZapOptionsClickListener = viewZapOptionsClickListener
    }

    fun setOnZapDepthClickListener(viewZapDepthClickListener: OnZapItemClickListener<ZapDetails>) {
        this.viewZapDepthClickListener = viewZapDepthClickListener
    }

    private val zapAllReactionCompleteListener: OnCompleteListener<DataSnapshot> =
        OnCompleteListener<DataSnapshot> { zapReactionData ->
            try {
                Log.d(TAG, "poll info: $zapReactionData")
                zapReactionData.result?.getValue(ZapReactions::class.java)?.let { info ->
                    zapReactionsMap[info._id] = info
                    notifyOnZapReactionFetched(info)
                }
            } catch (e: java.lang.Exception) {
                Log.e(TAG, "populateSelectedResponseForPollId: ", e)
            }
        }

    private fun notifyOnZapReactionFetched(info: ZapReactions) {
        val index = zapList.indexOfFirst { it._id == info._id }
        if (index > -1) {
            notifyItemChanged(index)
        }
    }

}

interface OnZapItemClickListener<T> {
    /**
     * Called when a view has been clicked.
     *
     * @param view The view that was clicked.
     * @param position The position that was clicked.
     * @param data The data that was clicked.
     */
    fun onZapItemClick(view: View?, position: Int, data: T)
}