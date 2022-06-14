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
import gg.turnip.chat.ui.widgets.MyVideoFileMessageView;

public final class MyVideoFileMessageViewHolder extends GroupChannelMessageViewHolder {


    MyVideoFileMessageViewHolder(@NonNull ViewDataBinding binding) {
        super(binding);
        final MyVideoFileMessageView root = (MyVideoFileMessageView) binding.getRoot();

//        clickableViewMap.put(ClickableViewIdentifier.Chat.name(), root.getBinding().ivThumbnailOveray);
//        clickableViewMap.put(ClickableViewIdentifier.QuoteReply.name(), root.getBinding().quoteReplyPanel);
    }

    @Override
    public void bind(@NonNull RoomChatMessage message) {
//        binding.setVariable(BR.channel, channel);
        binding.setVariable(BR.message, message);
//        binding.setVariable(BR.messageGroupType, messageGroupType);
    }

    @Override
    public void setEmojiReaction(List<Reactions> reactionList,
                                 OnItemClickListener<String> emojiReactionClickListener,
                                 OnItemLongClickListener<String> emojiReactionLongClickListener
    ) {
//        emojiReactionListView.setReactionList(reactionList);
//        emojiReactionListView.setEmojiReactionClickListener(emojiReactionClickListener);
//        emojiReactionListView.setEmojiReactionLongClickListener(emojiReactionLongClickListener);
//        emojiReactionListView.setMoreButtonClickListener(moreButtonClickListener);
    }


    @Override
    public Map<String, View> getClickableViewMap() {
        return clickableViewMap;
    }
}
