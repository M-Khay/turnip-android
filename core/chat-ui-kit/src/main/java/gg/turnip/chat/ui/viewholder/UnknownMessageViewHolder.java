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
import gg.turnip.chat.ui.widgets.UnknownTypeMessageView;


public class UnknownMessageViewHolder extends GroupChannelMessageViewHolder {
    private final EmojiReactionListView emojiReactionListView;

    UnknownMessageViewHolder(@NonNull ViewDataBinding binding) {
        super(binding);
        emojiReactionListView = ((UnknownTypeMessageView) binding.getRoot()).getBinding().rvEmojiReactionList;
        final UnknownTypeMessageView root = (UnknownTypeMessageView) binding.getRoot();
        clickableViewMap.put(ClickableViewIdentifier.Profile.name(), root.getBinding().userImage);
        clickableViewMap.put(ClickableViewIdentifier.Chat.name(), root.getBinding().message);
//        clickableViewMap.put(ClickableViewIdentifier.QuoteReply.name(), root.getBinding().quoteReplyPanel);
    }

    @Override
    public void bind(@NonNull RoomChatMessage message) {
//        binding.setVariable(BR.channel, channel);
        binding.setVariable(BR.message, message);
//        binding.setVariable(BR.messageGroupType, messageGroupType);
    }
//
    @Override
    public void setEmojiReaction(List<Reactions> reactionList,
                                 OnItemClickListener<String> emojiReactionClickListener,
                                 OnItemLongClickListener<String> emojiReactionLongClickListener) {
        emojiReactionListView.setReactionList(reactionList);
        emojiReactionListView.setEmojiReactionClickListener(emojiReactionClickListener);
        emojiReactionListView.setEmojiReactionLongClickListener(emojiReactionLongClickListener);
    }

    @Override
    public Map<String, View> getClickableViewMap() {
        return clickableViewMap;
    }
}

