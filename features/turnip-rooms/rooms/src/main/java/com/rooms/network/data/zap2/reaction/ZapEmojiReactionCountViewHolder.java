package com.rooms.network.data.zap2.reaction;

import androidx.annotation.NonNull;
import com.example.rooms_ui.databinding.ZapEmojiReactionCountViewBinding;
import com.rooms.network.data.zap2.TopZapReactions;

import gg.turnip.chat.ui.viewholder.BaseViewHolder;

public class ZapEmojiReactionCountViewHolder extends BaseViewHolder<TopZapReactions> {
    private final ZapEmojiReactionCountViewBinding binding;

    public ZapEmojiReactionCountViewHolder(@NonNull ZapEmojiReactionCountViewBinding binding) {
        super(binding.getRoot());
        this.binding = binding;
    }

    @Override
    public void bind(TopZapReactions item) {
    }

    public void bindCountData(int count){
        binding.tvEmojiCount.setText("+"+count);
    }
}
