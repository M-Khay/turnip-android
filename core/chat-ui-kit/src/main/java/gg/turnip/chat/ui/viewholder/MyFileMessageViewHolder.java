package gg.turnip.chat.ui.viewholder;

import android.view.View;

import androidx.annotation.NonNull;
import androidx.databinding.ViewDataBinding;
import java.util.Map;

import gg.turnip.chat.ui.BR;
import gg.turnip.chat.ui.ClickableViewIdentifier;
import gg.turnip.chat.ui.data.RoomChatMessage;
import gg.turnip.chat.ui.widgets.MyFileMessageView;

public final class MyFileMessageViewHolder extends GroupChannelMessageViewHolder {
//    private final EmojiReactionListView emojiReactionListView;

    MyFileMessageViewHolder(@NonNull ViewDataBinding binding) {
        super(binding);
//        emojiReactionListView = ((MyFileMessageView) binding.getRoot()).getBinding().rvEmojiReactionList;

        final MyFileMessageView root = ((MyFileMessageView) binding.getRoot());
//        clickableViewMap.put(ClickableViewIdentifier.Chat.name(), root.getBinding().contentPanelWithReactions);
//        clickableViewMap.put(ClickableViewIdentifier.QuoteReply.name(), root.getBinding().quoteReplyPanel);
    }

    @Override
    public void bind(RoomChatMessage message) {
//        binding.setVariable(BR.channel, channel);
        binding.setVariable(BR.message, message);
//        binding.setVariable(BR.messageGroupType, messageGroupType);
//        binding.setVariable(BR.highlightInfo, highlight);
    }

//    @Override
//    public void setEmojiReaction(List<Reaction> reactionList,
//                                 OnItemClickListener<String> emojiReactionClickListener,
//                                 OnItemLongClickListener<String> emojiReactionLongClickListener,
//                                 View.OnClickListener moreButtonClickListener) {
//        emojiReactionListView.setReactionList(reactionList);
//        emojiReactionListView.setEmojiReactionClickListener(emojiReactionClickListener);
//        emojiReactionListView.setEmojiReactionLongClickListener(emojiReactionLongClickListener);
//        emojiReactionListView.setMoreButtonClickListener(moreButtonClickListener);
//    }

    @Override
    public Map<String, View> getClickableViewMap() {
        return clickableViewMap;
    }
}
