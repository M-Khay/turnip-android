package com.rooms.ui.club.zap.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.rooms.network.data.zap2.ZapDetails

class ZapListAdapter : RecyclerView.Adapter<ZapBaseViewHolder>() {

    private val zapList: MutableList<ZapDetails> = mutableListOf<ZapDetails>()
    private var zapBackClickListener: OnZapItemClickListener<ZapDetails>? = null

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
                }

            }

        }
        return viewHolderOriginal
    }


    override fun onBindViewHolder(holderOriginal: ZapBaseViewHolder, position: Int) {
        holderOriginal.bind(zapList[position])
    }

    override fun getItemCount(): Int {
        return zapList.size
    }


    @SuppressLint("NotifyDataSetChanged")
    fun setZapList(zapList: List<ZapDetails>) {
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