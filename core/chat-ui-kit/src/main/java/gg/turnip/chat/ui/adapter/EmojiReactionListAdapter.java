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
import gg.turnip.chat.ui.viewholder.EmojiReactionViewHolder;

/**
 * Adapters provide a binding from a {@link gg.turnip.chat.ui.data.Reactions} set to views that are displayed
 * within a {@link RecyclerView}.
 *
 * @since 1.1.0
 */
public class EmojiReactionListAdapter extends BaseAdapter<Reactions, BaseViewHolder<Reactions>> {
    private static final int VIEW_EMOJI_REACTION = 0;
    private static final int VIEW_EMOJI_REACTION_MORE = 1;

    private final List<Reactions> reactionList = new ArrayList<>();
    private OnItemClickListener<String> emojiReactionClickListener;
    private OnItemLongClickListener<String> emojiReactionLongClickListener;
    private View.OnClickListener moreButtonClickListener;
    private boolean useMoreButton = true;
    private boolean clickable = true;
    private boolean longClickable = true;


    @NonNull
    @Override
    public BaseViewHolder<Reactions> onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        return new EmojiReactionViewHolder(DataBindingUtil.inflate(inflater,
                R.layout.sb_view_emoji_reaction, parent, false));
    }


    @Override
    public void onBindViewHolder(@NonNull BaseViewHolder<Reactions> holder, int position) {
        int type = getItemViewType(position);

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


    @Override
    public int getItemCount() {
        if (reactionList == null) {
            return 0;
        }
        return reactionList.size();
    }


    @Override
    public Reactions getItem(int position) {
        if (reactionList == null || position >= reactionList.size()) {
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
        if (reactionList == null || position >= reactionList.size()) {
            return VIEW_EMOJI_REACTION_MORE;
        }
        return VIEW_EMOJI_REACTION;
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

    public void setClickable(boolean clickable) {
        this.clickable = clickable;
    }


    public void setLongClickable(boolean longClickable) {
        this.longClickable = longClickable;
    }
}
