package com.rooms.network.data.zap.reaction;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.databinding.DataBindingUtil;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.rooms_ui.R;
import com.example.rooms_ui.databinding.ViewZapEmojiReactionListBinding;
import com.rooms.database.zapReaction.ZapReactionItem;
import com.rooms.network.data.zap.ZapReactions;
import com.rooms.ui.zap.ZapEventTrackerHelper;

import java.util.List;

import gg.turnip.chat.ui.interfaces.OnItemClickListener;
import gg.turnip.chat.ui.interfaces.OnItemLongClickListener;

public class ZapEmojiReactionListView extends FrameLayout {
    private ViewZapEmojiReactionListBinding binding;
    private ZapEmojiReactionListAdapter adapter;
    private GridLayoutManager gridLayoutManager;
    private LinearLayoutManager linearLayoutManager;
    private  int MAX_SPAN_SIZE = 5;
    private ZapEventTrackerHelper zapEventTrackerHelper;

    public ZapEmojiReactionListView(@NonNull Context context) {
        this(context, null);
    }

    public ZapEmojiReactionListView(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, gg.turnip.chat.ui.R.attr.sb_emoji_reaction_style);
    }

    public ZapEmojiReactionListView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        binding = DataBindingUtil.inflate(LayoutInflater.from(getContext()), R.layout.view_zap_emoji_reaction_list, this, true);

        zapEventTrackerHelper = new ZapEventTrackerHelper(getContext());
//        layoutManager.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
//            @Override
//            public int getSpanSize(int position) {
//                //define span size for this position
//                //some example for your first three items
//                if (position == 0) {
//                    return 1; //item will take 1/3 space of row
//                }
//                Float spanCount = (float) layoutManager.getSpanCount();
//                return (int) Math.ceil(spanCount / 4.0);
//            }
//        });
        adapter = new ZapEmojiReactionListAdapter(getContext());
        adapter.setZapEventTracker(zapEventTrackerHelper);
        binding.rvEmojiReactionList.setAdapter(adapter);
    }

    public void setReactionList(ZapReactions zapReactions, REACTION_LIST_STYLE listStyle) {
        if (adapter != null) {
            resetSpanSize(listStyle);
            adapter.setReactionList(zapReactions);
        }
    }

    public void setMaxSpanSize(int spanSize){
        MAX_SPAN_SIZE = spanSize;
    }

    private void resetSpanSize(REACTION_LIST_STYLE listStyle) {
        switch (listStyle){
            case GRID:
                gridLayoutManager = new GridLayoutManager(getContext(), MAX_SPAN_SIZE);
                binding.rvEmojiReactionList.setLayoutManager(gridLayoutManager);
                int itemSize = adapter.getItemCount();
                if (itemSize > 0) {
                    gridLayoutManager.setSpanCount(Math.min(itemSize, MAX_SPAN_SIZE));
                }

                break;
            case HORIZONTAL:
                linearLayoutManager = new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL,false);
                binding.rvEmojiReactionList.setLayoutManager(linearLayoutManager);
                break;
        }

    }

    public void setEmojiReactionClickListener(@Nullable OnItemClickListener<String> emojiReactionClickListener) {
        if (adapter != null) {
            adapter.setEmojiReactionClickListener(emojiReactionClickListener);
        }
    }

    public void setEmojiReactionLongClickListener(@Nullable OnItemLongClickListener<String> emojiReactionLongClickListener) {
        if (adapter != null) {
            adapter.setEmojiReactionLongClickListener(emojiReactionLongClickListener);
        }
    }

    public void setMoreButtonClickListener(@Nullable OnClickListener moreButtonClickListener) {
        if (adapter != null) {
            adapter.setMoreReactionsButtonClickListener(moreButtonClickListener);
        }
    }

    public void setReactionCountButtonClickListener(@Nullable OnClickListener totalReactionCountListener) {
        if (adapter != null) {
            adapter.setTotalReactionsButtonClickListener(totalReactionCountListener);
        }
    }

    public void setUseMoreButton(boolean useMoreButton) {
        if (adapter != null) {
            adapter.setUseMoreButton(useMoreButton);
        }
    }
    public void setShowTotalReactionCount(boolean showTotalReactionCount) {
        if (adapter != null) {
            adapter.setShowTotalReactionCount(showTotalReactionCount);
        }
    }

    public void setReactionViewType(int reactionViewType) {
        if (adapter != null) {
            adapter.setReactionViewType(reactionViewType);
        }
    }
    public boolean useMoreButton() {
        if (adapter != null) {
            return adapter.useMoreButton();
        }
        return true;
    }

    public void refresh() {
        if (adapter != null) {
            resetSpanSize(REACTION_LIST_STYLE.HORIZONTAL);
            adapter.notifyDataSetChanged();
        }
    }

    @Override
    public void setClickable(boolean clickable) {
        super.setClickable(clickable);
        if (adapter != null) {
            adapter.setClickable(clickable);
        }
    }

    @Override
    public void setLongClickable(boolean clickable) {
        super.setLongClickable(clickable);
        if (adapter != null) {
            adapter.setClickable(clickable);
        }
    }

    public ZapEmojiReactionListView getLayout() {
        return this;
    }

    public ViewZapEmojiReactionListBinding getBinding() {
        return binding;
    }

    public enum REACTION_LIST_STYLE{
        HORIZONTAL,
        GRID
    }
}
