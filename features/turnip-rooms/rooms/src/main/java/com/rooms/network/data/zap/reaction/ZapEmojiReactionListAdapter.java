package com.rooms.network.data.zap.reaction;

import static androidx.recyclerview.widget.RecyclerView.NO_POSITION;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.databinding.DataBindingUtil;
import androidx.recyclerview.widget.RecyclerView;

import com.example.rooms_ui.R;
import com.rooms.network.data.zap.TopZapReactions;
import com.rooms.network.data.zap.ZapReactions;
import com.rooms.ui.zap.ZapEventTrackerHelper;

import java.util.ArrayList;
import java.util.List;

import gg.turnip.chat.ui.interfaces.OnItemClickListener;
import gg.turnip.chat.ui.interfaces.OnItemLongClickListener;
import gg.turnip.chat.ui.viewholder.BaseViewHolder;

public class ZapEmojiReactionListAdapter extends BaseAdapter<TopZapReactions, BaseViewHolder<TopZapReactions>> {
    public static final int VIEW_ZAP_EMOJI_REACTION = 1;
    public static final int VIEW_ZAP_ALL_EMOJI_REACTION = 2;
    public static final int VIEW_EMOJI_REACTION_MORE = 3;
    public static final int VIEW_ZAP_EMOJI_REACTION_COUNT = 4;
    public static final int MAX_REACTION_SHOWN_WITH_REACTION_COUNT = 3;

    private final List<TopZapReactions> reactionList = new ArrayList<>();
    private OnItemClickListener<String> emojiReactionClickListener;
    private OnItemLongClickListener<String> emojiReactionLongClickListener;
    private View.OnClickListener moreReactionsButtonClickListener;
    private View.OnClickListener totalReactionsButtonClickListener;
    private boolean useMoreButton = false;
    private boolean showTotalReactionCount = false;
    private int reactionViewType = 0;
    private int totalReactionCount = 0;
    private boolean clickable = true;
    private boolean longClickable = true;
    private ZapEventTrackerHelper zapEventTrackerHelper;

    @Override
    public void onAttachedToRecyclerView(@NonNull RecyclerView recyclerView) {
        super.onAttachedToRecyclerView(recyclerView);
    }

    @NonNull
    @Override
    public BaseViewHolder<TopZapReactions> onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        switch (viewType){
            case VIEW_ZAP_EMOJI_REACTION:{
                return new ZapEmojiReactionViewHolder(DataBindingUtil.inflate(inflater,
                        R.layout.zap_emoji_reaction_view, parent, false));
            }
            case VIEW_ZAP_ALL_EMOJI_REACTION:{
                return new ZapAllEmojiReactionViewHolder(DataBindingUtil.inflate(inflater,
                        R.layout.zap_all_emoji_reaction_view, parent, false));
            }
            case VIEW_EMOJI_REACTION_MORE:{
                return new EmojiReactionMoreViewHolder(inflater.inflate(R.layout.zap_more_emoji_reaction_view,parent,false));

            }
            case VIEW_ZAP_EMOJI_REACTION_COUNT:{
                return new ZapEmojiReactionCountViewHolder(DataBindingUtil.inflate(inflater,
                        R.layout.zap_emoji_reaction_count_view, parent, false));
            }

        }
        return new ZapEmojiReactionViewHolder(DataBindingUtil.inflate(inflater,
                gg.turnip.chat.ui.R.layout.sb_view_emoji_reaction, parent, false));

    }


    @Override
    public void onBindViewHolder(@NonNull BaseViewHolder<TopZapReactions> holder, int position) {
        int type = getItemViewType(position);
        switch (type){
            case VIEW_EMOJI_REACTION_MORE:{
                holder.itemView.setOnClickListener(v -> {
                    zapEventTrackerHelper.trackClickAddZapReaction();
                    int reactionPosition = holder.getAdapterPosition();
                    if (reactionPosition != NO_POSITION && moreReactionsButtonClickListener != null) {
                        moreReactionsButtonClickListener.onClick(v);
                    }
                });
                break;
            }
            case VIEW_ZAP_EMOJI_REACTION_COUNT:{
                holder.itemView.setOnClickListener(v -> {
                    int reactionPosition = holder.getAdapterPosition();
                    if (reactionPosition != NO_POSITION && totalReactionsButtonClickListener != null) {
                        totalReactionsButtonClickListener.onClick(v);
                    }
                });
                ((ZapEmojiReactionCountViewHolder)holder).bindCountData(totalReactionCount- MAX_REACTION_SHOWN_WITH_REACTION_COUNT);
                break;
            }
            default: {
                TopZapReactions current = getItem(position);

                if (this.clickable) {
                    holder.itemView.setOnClickListener(v -> {
                        int reactionPosition = holder.getAdapterPosition();
                        if (reactionPosition != NO_POSITION && emojiReactionClickListener != null) {
                            emojiReactionClickListener.onItemClick(v,
                                    reactionPosition,
                                    getItem(reactionPosition).reactionId);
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
                                    getItem(reactionPosition) != null ? getItem(reactionPosition).reactionId : "");
                            return true;
                        }
                        return false;
                    });
                } else {
                    holder.itemView.setOnLongClickListener(null);
                }

                holder.bind(current);
                break;
            }
        }

    }


    @Override
    public int getItemCount() {
        if(showTotalReactionCount){
            //show max 3 emojis, plus count emoji, and use more emoji if applicable.
            if(totalReactionCount>MAX_REACTION_SHOWN_WITH_REACTION_COUNT){
                return MAX_REACTION_SHOWN_WITH_REACTION_COUNT + (showTotalReactionCount?1:0)+(useMoreButton ? 1 : 0);
            }
        }
        return reactionList.size() + (useMoreButton ? 1 : 0);
    }


    @Override
    public TopZapReactions getItem(int position) {
        if ((useMoreButton && position <= 0)|| (showTotalReactionCount && position-2>=getItemCount())) {
            return null;
        }


        return reactionList.get(useMoreButton?position-1:position);
    }


    @Override
    public List<TopZapReactions> getItems() {
        return reactionList;
    }


    @Override
    public int getItemViewType(int position) {
        if (useMoreButton && position == 0) {
            return VIEW_EMOJI_REACTION_MORE;
        }
        if (showTotalReactionCount && position == MAX_REACTION_SHOWN_WITH_REACTION_COUNT+1) {
            return VIEW_ZAP_EMOJI_REACTION_COUNT;
        }
        return reactionViewType;
    }


    public void setReactionList(ZapReactions zapReactions) {
        this.reactionList.clear();
        this.reactionList.addAll(zapReactions.topReactions);
        totalReactionCount = zapReactions.count;
        notifyDataSetChanged();
    }


    public void setEmojiReactionClickListener(@Nullable OnItemClickListener<String> emojiReactionClickListener) {
        this.emojiReactionClickListener = emojiReactionClickListener;
    }


    public void setEmojiReactionLongClickListener(@Nullable OnItemLongClickListener<String> emojiReactionLongClickListener) {
        this.emojiReactionLongClickListener = emojiReactionLongClickListener;
    }


    public void setMoreReactionsButtonClickListener(@Nullable View.OnClickListener moreReactionsButtonClickListener) {
        this.moreReactionsButtonClickListener = moreReactionsButtonClickListener;
    }


    public void setTotalReactionsButtonClickListener(@Nullable View.OnClickListener totalReactionsButtonClickListener) {
        this.totalReactionsButtonClickListener = totalReactionsButtonClickListener;
    }


    public void setZapEventTracker(ZapEventTrackerHelper zapEventTrackerHelper) {
        this.zapEventTrackerHelper = zapEventTrackerHelper;
    }


    public void setUseMoreButton(boolean useMoreButton) {
        this.useMoreButton = useMoreButton;
    }


    public boolean useMoreButton() {
        return useMoreButton;
    }

    public void setShowTotalReactionCount(boolean showTotalReactionCount) {
        this.showTotalReactionCount = showTotalReactionCount;
    }


    public boolean showTotalReactionCount() {
        return showTotalReactionCount;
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
