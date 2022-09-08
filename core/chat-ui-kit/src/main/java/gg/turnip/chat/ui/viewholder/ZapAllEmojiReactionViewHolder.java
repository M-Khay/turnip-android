package gg.turnip.chat.ui.viewholder;

import androidx.annotation.NonNull;

import gg.turnip.chat.ui.BR;
import gg.turnip.chat.ui.data.Reactions;
import gg.turnip.chat.ui.databinding.ZapAllEmojiReactionViewBinding;

public class ZapAllEmojiReactionViewHolder extends BaseViewHolder<Reactions> {
    private final ZapAllEmojiReactionViewBinding binding;

    public ZapAllEmojiReactionViewHolder(@NonNull ZapAllEmojiReactionViewBinding binding) {
        super(binding.getRoot());
        this.binding = binding;
    }

    @Override
    public void bind(Reactions item) {
        binding.setVariable(BR.reaction, item);
        binding.executePendingBindings();
    }
}