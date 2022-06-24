package gg.turnip.chat.ui.adapter;

import static androidx.recyclerview.widget.RecyclerView.NO_POSITION;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.databinding.DataBindingUtil;
import androidx.recyclerview.widget.DiffUtil;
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

    /**
     * Called when RecyclerView needs a new {@link BaseViewHolder<Reactions>} of the given type to represent
     * an item.
     *
     * @param parent The ViewGroup into which the new View will be added after it is bound to
     *               an adapter position.
     * @param viewType The view type of the new View.
     *
     * @return A new {@link BaseViewHolder<Reactions>} that holds a View of the given view type.
     * @see #getItemViewType(int)
     * @see #onBindViewHolder(BaseViewHolder, int)
     * @since 1.1.0
     */
    @NonNull
    @Override
    public BaseViewHolder<Reactions> onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
//        if (viewType == VIEW_EMOJI_REACTION) {
            return new EmojiReactionViewHolder(DataBindingUtil.inflate(inflater,
                    R.layout.sb_view_emoji_reaction, parent, false));
//        }
    }

    /**
     * Called by RecyclerView to display the data at the specified position. This method should
     * update the contents of the {@link BaseViewHolder#itemView} to reflect the item at the given
     * position.
     *
     * @param holder The {@link BaseViewHolder<Reactions>} which should be updated to represent
     *               the contents of the item at the given position in the data set.
     * @param position The position of the item within the adapter's data set.
     * @since 1.1.0
     */
    @Override
    public void onBindViewHolder(@NonNull BaseViewHolder<Reactions> holder, int position) {
        int type = getItemViewType(position);

//        if (type == VIEW_EMOJI_REACTION_MORE) {
//            holder.itemView.setOnClickListener(v -> {
//                int reactionPosition = holder.getAdapterPosition();
//                if (reactionPosition != NO_POSITION && moreButtonClickListener != null) {
//                    moreButtonClickListener.onClick(v);
//                }
//            });
//        } else {
            Reactions current = getItem(position);

//            if (current != null) {
//                List<String> userIds = current.getUserIds();
//                if (userIds != null && SendBird.getCurrentUser() != null &&  userIds.contains(
//                        SendBird.getCurrentUser().getUserId())) {
//                    holder.itemView.setSelected(true);
//                } else {
//                    holder.itemView.setSelected(false);
//                }
//            }

//            Logger.d("++ isClickable = %s, longClickable=%s", clickable, longClickable);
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
//        }
    }

    /**
     * Returns the total number of items in the data set held by the adapter.
     *
     * @return The total number of items in this adapter.
     * @since 1.1.0
     */
    @Override
    public int getItemCount() {
        if (reactionList == null) {
            return 0;
        }

//        if (reactionList.size() >= EmojiManager.getInstance().getAllEmojis().size()) {
            return reactionList.size();
//        } else {
//            return reactionList.size() + (useMoreButton ? 1 : 0);
//        }
    }

    /**
     * Returns the {@link Reactions} in the data set held by the adapter.
     *
     * @param position The position of the item within the adapter's data set.
     * @return The {@link Reactions} to retrieve the position of in this adapter.
     * @since 1.1.0
     */
    @Override
    public Reactions getItem(int position) {
        if (reactionList == null || position >= reactionList.size()) {
            return null;
        }
        return reactionList.get(position);
    }

    /**
     * Returns the {@link List<Reactions>} in the data set held by the adapter.
     *
     * @return The {@link List<Reactions>} in this adapter.
     * @since 1.1.0
     */
    @Override
    public List<Reactions> getItems() {
        return reactionList;
    }

    /**
     * Return the view type of the {@link BaseViewHolder<Reactions>} at <code>position</code> for the purposes
     * of view recycling.
     *
     * @param position position to query
     * @return integer value identifying the type of the view needed to represent the item at <code>position</code>.
     * @since 1.1.0
     */
    @Override
    public int getItemViewType(int position) {
        if (reactionList == null || position >= reactionList.size()) {
            return VIEW_EMOJI_REACTION_MORE;
        }
        return VIEW_EMOJI_REACTION;
    }

    /**
     * Sets the {@link List<Reactions>} to be displayed.
     *
     * @param reactionList list to be displayed
     * @since 1.1.0
     */
    public void setReactionList(List<Reactions> reactionList) {
//        final EmojiReactionDiffCallback diffCallback = new EmojiReactionDiffCallback(this.reactionList, reactionList);
//        final DiffUtil.DiffResult diffResult = DiffUtil.calculateDiff(diffCallback);

        this.reactionList.clear();
        this.reactionList.addAll(reactionList);
        notifyDataSetChanged();
//        diffResult.dispatchUpdatesTo(this);
    }

    /**
     * Register a callback to be invoked when the emoji reaction is clicked and held.
     *
     * @param emojiReactionClickListener The callback that will run
     * @since 1.1.0
     */
    public void setEmojiReactionClickListener(@Nullable OnItemClickListener<String> emojiReactionClickListener) {
        this.emojiReactionClickListener = emojiReactionClickListener;
    }

    /**
     * Register a callback to be invoked when the emoji reaction is long clicked and held.
     *
     * @param emojiReactionLongClickListener The callback that will run
     * @since 1.1.0
     */
    public void setEmojiReactionLongClickListener(@Nullable OnItemLongClickListener<String> emojiReactionLongClickListener) {
        this.emojiReactionLongClickListener = emojiReactionLongClickListener;
    }

    /**
     * Register a callback to be invoked when the emoji reaction more button is clicked and held.
     *
     * @param moreButtonClickListener The callback that will run
     * @since 1.1.0
     */
    public void setMoreButtonClickListener(@Nullable View.OnClickListener moreButtonClickListener) {
        this.moreButtonClickListener = moreButtonClickListener;
    }

    /**
     * Sets a value if using the more button in the reaction view.
     *
     * @param useMoreButton true to make the view using more button, false otherwise
     * @since 1.1.2
     */
    public void setUseMoreButton(boolean useMoreButton) {
//        Logger.i("++ useMoreButton : %s", useMoreButton);
        this.useMoreButton = useMoreButton;
    }

    /**
     * Indicates whether this view using a more button or not.
     *
     * @return true if the view is using more button, false otherwise
     * @since 1.1.2
     */
    public boolean useMoreButton() {
        return useMoreButton;
    }

    /**
     * Enables or disables click events for this view.
     *
     * @param clickable true to make the view clickable, false otherwise
     * @since 1.1.2
     */
    public void setClickable(boolean clickable) {
        this.clickable = clickable;
    }

    /**
     * Enables or disables long click events for this view.
     *
     * @param longClickable true to make the view long clickable, false otherwise
     * @since 1.1.2
     */
    public void setLongClickable(boolean longClickable) {
        this.longClickable = longClickable;
    }
}
