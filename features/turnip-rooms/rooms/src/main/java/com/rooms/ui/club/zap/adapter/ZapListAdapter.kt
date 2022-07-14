package com.rooms.ui.club.zap.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.rooms.network.data.zap2.ZapDetails

class ZapListAdapter : RecyclerView.Adapter<ZapBaseViewHolder>() {

    private val zapList: MutableList<ZapDetails> = mutableListOf<ZapDetails>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ZapBaseViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val viewHolderOriginal: ZapBaseViewHolder = ZapViewHolderFactory.createViewHolder(
            inflater,
            parent,
            ZapType.from(viewType)
        )
        return viewHolderOriginal
    }


    override fun onBindViewHolder(holderOriginal: ZapBaseViewHolder, position: Int) {
        holderOriginal.bind(zapList[position])
    }

    override fun getItemCount(): Int {
        return zapList.size
    }

    @SuppressLint("NotifyDataSetChanged")
    fun setZapList(zapList : List<ZapDetails>){
        this.zapList.addAll(zapList)
        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int): Int {
        return ZapViewHolderFactory.getViewType(zapList[position])
    }

}