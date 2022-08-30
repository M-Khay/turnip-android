package gg.turnip.chat.ui.viewholder;

import android.view.View;

import androidx.annotation.NonNull;
import androidx.databinding.ViewDataBinding;

import java.util.List;
import java.util.Map;

import gg.turnip.chat.ui.BR;
import gg.turnip.chat.ui.ClickableViewIdentifier;
import gg.turnip.chat.ui.data.Reactions;
import gg.turnip.chat.ui.data.RoomChatMessage;
import gg.turnip.chat.ui.interfaces.OnItemClickListener;
import gg.turnip.chat.ui.interfaces.OnItemLongClickListener;
import gg.turnip.chat.ui.widgets.EmojiReactionListView;
import gg.turnip.chat.ui.widgets.MyFileMessageView;

public final class MyFileMessageViewHolder extends GroupChannelMessageViewHolder {
    private final EmojiReactionListView emojiReactionListView;

    MyFileMessageViewHolder(@NonNull ViewDataBinding binding) {
        super(binding);
        emojiReactionListView = ((MyFileMessageView) binding.getRoot()).getBinding().rvEmojiReactionList;

        final MyFileMessageView root = ((MyFileMessageView) binding.getRoot());
    }

    @Override
    public void bind(RoomChatMessage message) {
        binding.setVariable(BR.message, message);
    }
    @Override
    public void setEmojiReaction(List<Reactions> reactionList,
                                 OnItemClickListener<String> emojiReactionClickListener,
                                 OnItemLongClickListener<String> emojiReactionLongClickListener
    ) {
        emojiReactionListView.setReactionList(reactionList);
        emojiReactionListView.setEmojiReactionClickListener(emojiReactionClickListener);
        emojiReactionListView.setEmojiReactionLongClickListener(emojiReactionLongClickListener);
    }

    @Override
    public Map<String, View> getClickableViewMap() {
        return clickableViewMap;
    }
}
