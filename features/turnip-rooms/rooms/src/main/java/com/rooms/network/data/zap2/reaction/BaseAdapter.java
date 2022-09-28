package com.rooms.network.data.zap2.reaction;

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import gg.turnip.chat.ui.viewholder.BaseViewHolder;

abstract class BaseAdapter<T, VH extends BaseViewHolder<T>> extends RecyclerView.Adapter<VH> {
    abstract public T getItem(int position);
    abstract public List<T> getItems();
}
