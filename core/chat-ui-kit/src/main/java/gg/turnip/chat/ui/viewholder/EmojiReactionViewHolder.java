package gg.turnip.chat.ui.viewholder;

import androidx.annotation.NonNull;

import gg.turnip.chat.ui.BR;
import gg.turnip.chat.ui.data.Reactions;
import gg.turnip.chat.ui.databinding.SbViewEmojiReactionBinding;


public class EmojiReactionViewHolder extends BaseViewHolder<Reactions> {
    private final SbViewEmojiReactionBinding binding;

    public EmojiReactionViewHolder(@NonNull SbViewEmojiReactionBinding binding) {
        super(binding.getRoot());
        this.binding = binding;
    }

    @Override
    public void bind(Reactions item) {
        binding.setVariable(BR.reaction, item);
        binding.executePendingBindings();
    }
}
