package gg.turnip.chat.ui.adapter;

import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import gg.turnip.chat.ui.viewholder.MessageViewHolder;

public abstract class BaseMessageAdapter<T, VH extends MessageViewHolder> extends RecyclerView.Adapter<VH> {
    abstract public T getItem(int position);
    abstract public List<T> getItems();
//    abstract public long getItemId(int position);
}
