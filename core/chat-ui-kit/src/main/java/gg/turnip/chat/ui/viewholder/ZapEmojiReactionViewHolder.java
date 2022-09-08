package gg.turnip.chat.ui.viewholder;
import androidx.annotation.NonNull;

import gg.turnip.chat.ui.BR;
import gg.turnip.chat.ui.data.Reactions;
import gg.turnip.chat.ui.databinding.ZapEmojiReactionViewBinding;

public class ZapEmojiReactionViewHolder  extends BaseViewHolder<Reactions> {
    private final ZapEmojiReactionViewBinding binding;

    public ZapEmojiReactionViewHolder(@NonNull ZapEmojiReactionViewBinding binding) {
        super(binding.getRoot());
        this.binding = binding;
    }

    @Override
    public void bind(Reactions item) {
        binding.setVariable(BR.reaction, item);
        binding.executePendingBindings();
    }
}