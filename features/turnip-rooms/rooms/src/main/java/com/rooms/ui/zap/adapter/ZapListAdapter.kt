package com.rooms.ui.zap.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.rooms.network.data.zap2.ZapBackDetails
import com.rooms.network.data.zap2.ZapDetails

class ZapListAdapter : RecyclerView.Adapter<ZapBaseViewHolder>() {

    private val zapList: MutableList<ZapDetails> = mutableListOf<ZapDetails>()
    private var zapBackClickListener: OnZapItemClickListener<ZapDetails>? = null
    private var viewOriginalZapListener: OnZapItemClickListener<ZapDetails>? = null
    private var viewZapBackClickListener: OnZapItemClickListener<ZapDetails>? = null
    private var viewZapOptionsClickListener: OnZapItemClickListener<ZapDetails>? = null
    private var viewZapDepthClickListener: OnZapItemClickListener<ZapDetails>? = null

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
        // only fetch zapback count data for non header type of view holders.
//        if ((holderOriginal is ZapHeaderViewHolder).not())
//            fetchZapBackCounts(zapList[position])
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

    @SuppressLint("NotifyDataSetChanged")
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