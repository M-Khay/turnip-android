package com.rooms.network.data.zap2.reaction;

import androidx.annotation.NonNull;

import com.example.rooms_ui.databinding.ZapAllEmojiReactionViewBinding;
import com.rooms.network.data.zap2.TopZapReactions;
import com.rooms.network.data.zap2.ZapReactions;

import gg.turnip.chat.ui.BR;
import gg.turnip.chat.ui.data.Reactions;
import gg.turnip.chat.ui.viewholder.BaseViewHolder;

public class ZapAllEmojiReactionViewHolder extends BaseViewHolder<TopZapReactions> {
    private final ZapAllEmojiReactionViewBinding binding;

    public ZapAllEmojiReactionViewHolder(@NonNull ZapAllEmojiReactionViewBinding binding) {
        super(binding.getRoot());
        this.binding = binding;
    }

    @Override
    public void bind(TopZapReactions item) {
        binding.setVariable(BR.reaction, item);
        binding.executePendingBindings();
    }
}