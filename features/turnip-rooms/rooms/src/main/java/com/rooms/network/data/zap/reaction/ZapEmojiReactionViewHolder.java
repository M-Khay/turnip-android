package com.rooms.network.data.zap.reaction;
import androidx.annotation.NonNull;

import com.example.rooms_ui.databinding.ZapEmojiReactionViewBinding;
import com.rooms.network.data.zap.TopZapReactions;

import gg.turnip.chat.ui.BR;
import gg.turnip.chat.ui.viewholder.BaseViewHolder;

public class ZapEmojiReactionViewHolder  extends BaseViewHolder<TopZapReactions> {
    private final ZapEmojiReactionViewBinding binding;

    public ZapEmojiReactionViewHolder(@NonNull ZapEmojiReactionViewBinding binding) {
        super(binding.getRoot());
        this.binding = binding;
    }

    @Override
    public void bind(TopZapReactions item) {
        binding.setVariable(BR.reaction, item);
        binding.executePendingBindings();
    }
}