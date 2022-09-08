package gg.turnip.chat.ui.adapter;

import static androidx.recyclerview.widget.RecyclerView.NO_POSITION;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.databinding.DataBindingUtil;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import gg.turnip.chat.ui.R;
import gg.turnip.chat.ui.data.Reactions;
import gg.turnip.chat.ui.interfaces.OnItemClickListener;
import gg.turnip.chat.ui.interfaces.OnItemLongClickListener;
import gg.turnip.chat.ui.viewholder.BaseViewHolder;
import gg.turnip.chat.ui.viewholder.EmojiReactionMoreViewHolder;
import gg.turnip.chat.ui.viewholder.EmojiReactionViewHolder;
import gg.turnip.chat.ui.viewholder.ZapAllEmojiReactionViewHolder;
import gg.turnip.chat.ui.viewholder.ZapEmojiReactionViewHolder;
import gg.turnip.chat.ui.widgets.EmojiReactionView;

/**
 * Adapters provide a binding from a {@link gg.turnip.chat.ui.data.Reactions} set to views that are displayed
 * within a {@link RecyclerView}.
 *
 * @since 1.1.0
 */
public class EmojiReactionListAdapter extends BaseAdapter<Reactions, BaseViewHolder<Reactions>> {
    public static final int VIEW_EMOJI_REACTION = 0;
    public static final int VIEW_ZAP_EMOJI_REACTION = 1;
    public static final int VIEW_ZAP_ALL_EMOJI_REACTION = 2;
    public static final int VIEW_EMOJI_REACTION_MORE = 3;

    private final List<Reactions> reactionList = new ArrayList<>();
    private OnItemClickListener<String> emojiReactionClickListener;
    private OnItemLongClickListener<String> emojiReactionLongClickListener;
    private View.OnClickListener moreButtonClickListener;
    private boolean useMoreButton = false;
    private int reactionViewType = 0;
    private boolean clickable = true;
    private boolean longClickable = true;


    @NonNull
    @Override
    public BaseViewHolder<Reactions> onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        switch (viewType){
            case VIEW_EMOJI_REACTION:{
                return new EmojiReactionViewHolder(DataBindingUtil.inflate(inflater,
                        R.layout.sb_view_emoji_reaction, parent, false));
            }
            case VIEW_ZAP_EMOJI_REACTION:{
                return new ZapEmojiReactionViewHolder(DataBindingUtil.inflate(inflater,
                        R.layout.zap_emoji_reaction_view, parent, false));
            }
            case VIEW_ZAP_ALL_EMOJI_REACTION:{
                return new ZapAllEmojiReactionViewHolder(DataBindingUtil.inflate(inflater,
                        R.layout.zap_all_emoji_reaction_view, parent, false));
            }
            case VIEW_EMOJI_REACTION_MORE:{
                return new EmojiReactionMoreViewHolder(inflater.inflate(R.layout.view_more_emoji_reaction,parent,false));

            }

        }
        return new EmojiReactionViewHolder(DataBindingUtil.inflate(inflater,
                R.layout.sb_view_emoji_reaction, parent, false));

    }


    @Override
    public void onBindViewHolder(@NonNull BaseViewHolder<Reactions> holder, int position) {
        int type = getItemViewType(position);

        if (type == VIEW_EMOJI_REACTION_MORE) {
            holder.itemView.setOnClickListener(v -> {
                int reactionPosition = holder.getAdapterPosition();
                if (reactionPosition != NO_POSITION && moreButtonClickListener != null) {
                    moreButtonClickListener.onClick(v);
                }
            });
        } else {

            Reactions current = getItem(position);

            if (this.clickable) {
                holder.itemView.setOnClickListener(v -> {
                    int reactionPosition = holder.getAdapterPosition();
                    if (reactionPosition != NO_POSITION && emojiReactionClickListener != null) {
                        emojiReactionClickListener.onItemClick(v,
                                reactionPosition,
                                getItem(reactionPosition) != null ? getItem(reactionPosition).getItem() : "");
                    }
                });
            } else {
                holder.itemView.setOnClickListener(null);
            }

            if (this.longClickable) {
                holder.itemView.setOnLongClickListener(v -> {
                    int reactionPosition = holder.getAdapterPosition();
                    if (reactionPosition != NO_POSITION && emojiReactionLongClickListener != null) {
                        emojiReactionLongClickListener.onItemLongClick(v,
                                reactionPosition,
                                getItem(reactionPosition) != null ? getItem(reactionPosition).getItem() : "");
                        return true;
                    }
                    return false;
                });
            } else {
                holder.itemView.setOnLongClickListener(null);
            }

            holder.bind(current);
        }
    }


    @Override
    public int getItemCount() {
        return reactionList.size() + (useMoreButton ? 1 : 0);
    }


    @Override
    public Reactions getItem(int position) {
        if (useMoreButton && position >= reactionList.size()) {
            return null;
        }
        return reactionList.get(position);
    }


    @Override
    public List<Reactions> getItems() {
        return reactionList;
    }


    @Override
    public int getItemViewType(int position) {
        if (useMoreButton && position >= reactionList.size()) {
            return VIEW_EMOJI_REACTION_MORE;
        }
        return reactionViewType;
    }


    public void setReactionList(List<Reactions> reactionList) {
        this.reactionList.clear();
        this.reactionList.addAll(reactionList);
        notifyDataSetChanged();
    }


    public void setEmojiReactionClickListener(@Nullable OnItemClickListener<String> emojiReactionClickListener) {
        this.emojiReactionClickListener = emojiReactionClickListener;
    }


    public void setEmojiReactionLongClickListener(@Nullable OnItemLongClickListener<String> emojiReactionLongClickListener) {
        this.emojiReactionLongClickListener = emojiReactionLongClickListener;
    }


    public void setMoreButtonClickListener(@Nullable View.OnClickListener moreButtonClickListener) {
        this.moreButtonClickListener = moreButtonClickListener;
    }


    public void setUseMoreButton(boolean useMoreButton) {
        this.useMoreButton = useMoreButton;
    }


    public boolean useMoreButton() {
        return useMoreButton;
    }

    public int getReactionViewType() {
        return reactionViewType;
    }

    public void setReactionViewType(int reactionViewType) {
        this.reactionViewType = reactionViewType;
    }

    public void setClickable(boolean clickable) {
        this.clickable = clickable;
    }


    public void setLongClickable(boolean longClickable) {
        this.longClickable = longClickable;
    }
}
