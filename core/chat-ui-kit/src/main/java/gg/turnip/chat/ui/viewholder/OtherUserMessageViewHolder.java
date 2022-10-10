package gg.turnip.chat.ui.viewholder;

import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.databinding.ViewDataBinding;


import java.util.List;
import java.util.Map;

import gg.turnip.chat.ui.BR;
import gg.turnip.chat.ui.ClickableViewIdentifier;
import gg.turnip.chat.ui.R;
import gg.turnip.chat.ui.data.Reactions;
import gg.turnip.chat.ui.data.RoomChatMessage;
import gg.turnip.chat.ui.databinding.SbViewOtherUserMessageBinding;
import gg.turnip.chat.ui.interfaces.OnItemClickListener;
import gg.turnip.chat.ui.interfaces.OnItemLongClickListener;
import gg.turnip.chat.ui.widgets.EmojiReactionListView;
import gg.turnip.chat.ui.widgets.OtherUserMessageView;
import gg.turnip.chat.ui.widgets.ReplyToChatMessageView;
import gg.turnip.streamer.utils.Log;

public final class OtherUserMessageViewHolder extends GroupChannelMessageViewHolder {
    private final EmojiReactionListView emojiReactionListView;
    private final ReplyToChatMessageView replyMessageView;

    OtherUserMessageViewHolder(@NonNull ViewDataBinding binding) {
        super(binding);
        final OtherUserMessageView otherMessageView = ((SbViewOtherUserMessageBinding)binding).otherMessageView;
        Log.d("OtherUserMessageViewHolder", "Highlight is set to :"+ isHighlightMessage());
        otherMessageView.setHighlightMessage(isHighlightMessage());

        emojiReactionListView = otherMessageView.getBinding().rvEmojiReactionList;
        replyMessageView = otherMessageView.getBinding().replyToMessageView;

        final OtherUserMessageView root = ((OtherUserMessageView) binding.getRoot());
        clickableViewMap.put(ClickableViewIdentifier.Profile.name(), root.getBinding().userImage);
        clickableViewMap.put(ClickableViewIdentifier.Chat.name(), root.getBinding().message);
        clickableViewMap.put(ClickableViewIdentifier.QuoteReply.name(), root.getBinding().replyToMessageView);
    }

    @Override
    public void bind(@NonNull RoomChatMessage message, @Nullable RoomChatMessage replyToMessage) {
        if(replyToMessage != null) {
            replyMessageView.setVisibility(View.VISIBLE);
        } else {
            replyMessageView.setVisibility(View.GONE);
        }
        Log.d("OtherUserMessageViewHolder", "Message id: "+message.getPushKey()+" and highlight state is:"+message.getHighlightMessage());
        binding.setVariable(BR.message, message);
        binding.setVariable(BR.replyToMessage, replyToMessage);
//      binding.setVariable(BR.highlightInfo, highlight);
//        resetHighlightMessage();
    }
//
    @Override
    public void setEmojiReaction(List<Reactions> reactionList,
                                 OnItemClickListener<String> emojiReactionClickListener,
                                 OnItemLongClickListener<String> emojiReactionLongClickListener
                                ) {
        emojiReactionListView.setReactionList(reactionList);
        emojiReactionListView.setEmojiReactionClickListener(emojiReactionClickListener);
        emojiReactionListView.setEmojiReactionLongClickListener(emojiReactionLongClickListener);
//        emojiReactionListView.setMoreButtonClickListener(moreButtonClickListener);
    }

    @Override
    public Map<String, View> getClickableViewMap() {
        return clickableViewMap;
    }
}
