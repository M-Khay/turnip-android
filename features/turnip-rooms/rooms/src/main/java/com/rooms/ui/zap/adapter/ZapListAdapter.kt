package com.rooms.ui.zap.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.database.DataSnapshot
import com.rooms.network.data.zap2.ZapDetails
import com.rooms.ui.main.TAG
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.realtime.TurnipRealTimeApi
import gg.turnip.streamer.utils.Log

class ZapListAdapter : RecyclerView.Adapter<ZapBaseViewHolder>() {

    private val zapList: MutableList<ZapDetails> = mutableListOf<ZapDetails>()
    private var zapBackClickListener: OnZapItemClickListener<ZapDetails>? = null
    private var viewOriginalZapListener: OnZapItemClickListener<ZapDetails>? = null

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
                    if (zapBackClickListener != null && identifier == ZapViewClickableIdentifiers.ZapBack.name) {
                        zapBackClickListener?.onZapItemClick(
                            view,
                            zapPosition,
                            getItem(zapPosition)
                        )
                    }
                    if (viewOriginalZapListener != null && identifier == ZapViewClickableIdentifiers.ViewOriginal.name) {
                        viewOriginalZapListener?.onZapItemClick(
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

    override fun onBindViewHolder(holderOriginal: ZapBaseViewHolder, position: Int) {
        // only fetch zapback count data for non header type of view holders.
        if ((holderOriginal is ZapHeaderViewHolder).not())
            fetchZapBackCounts(zapList[position])
        holderOriginal.bind(zapList[position])
    }


    override fun getItemCount(): Int {
        return zapList.size
    }


    @SuppressLint("NotifyDataSetChanged")
    fun setZapList(zapList: List<ZapDetails>) {
        this.zapList.clear()
        this.zapList.addAll(zapList)
        notifyDataSetChanged()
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

    fun viewOriginalZapListener(viewOriginalZapListener: OnZapItemClickListener<ZapDetails>) {
        this.viewOriginalZapListener = viewOriginalZapListener
    }


    private fun fetchZapBackCounts(data: ZapDetails) {
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)?.getZapBackCounts(
            clubId = data.clubId, zapId = data._id,
            zapBackCountOnCompleteListener
        )
    }

    private val zapBackCountOnCompleteListener: OnCompleteListener<DataSnapshot> =
        OnCompleteListener<DataSnapshot> { zapBackDetails ->
            try {
                Log.d(TAG, "Zap back count: $zapBackDetails")
                zapBackDetails.result?.getValue(Int::class.java)?.let { info ->

                    Log.d(TAG, "Zap back count: $info")
                }
            } catch (e: java.lang.Exception) {
                Log.e(TAG, "populateSelectedResponseForPollId: ", e)
            }
        }

    // consume object instead of just int.
    private fun notifyOnZapBackDetailsFetch(zapBackCount: Int) {
        // just find that zap and update its data in the zap list.
//        val index = zapList.indexOfFirst { it._id  }
        // now update the adapter at the index fetched above
//        notifyItemChanged(index)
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