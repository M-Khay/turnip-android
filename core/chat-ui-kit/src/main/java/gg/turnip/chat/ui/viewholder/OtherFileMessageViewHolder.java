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
import gg.turnip.chat.ui.widgets.OtherFileMessageView;
import gg.turnip.chat.ui.widgets.OtherUserMessageView;

public final class OtherFileMessageViewHolder extends GroupChannelMessageViewHolder {
    private final EmojiReactionListView emojiReactionListView;



    OtherFileMessageViewHolder(@NonNull ViewDataBinding binding) {
        super(binding);
        emojiReactionListView = ((OtherFileMessageView) binding.getRoot()).getBinding().rvEmojiReactionList;
        final OtherFileMessageView root = ((OtherFileMessageView) binding.getRoot());

        clickableViewMap.put(ClickableViewIdentifier.Profile.name(), root.getBinding().userImage);
        clickableViewMap.put(ClickableViewIdentifier.Chat.name(), root.getBinding().fileView);
        clickableViewMap.put(ClickableViewIdentifier.Download.name(), root.getBinding().icDownloadFile);
        clickableViewMap.put(ClickableViewIdentifier.Retry.name(), root.getBinding().tvRetry);
        clickableViewMap.put(ClickableViewIdentifier.QuoteReply.name(), root.getBinding().replyToMessageView);
    }

    @Override
    public void bind(@NonNull RoomChatMessage message,RoomChatMessage replyToMessage) {
        binding.setVariable(BR.message, message);
        binding.setVariable(BR.replyToMessage, replyToMessage);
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
