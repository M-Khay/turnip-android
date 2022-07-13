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
import gg.turnip.chat.ui.widgets.OtherUserMessageView;
import gg.turnip.chat.ui.widgets.OtherVideoFileMessageView;

public final class OtherVideoFileMessageViewHolder extends GroupChannelMessageViewHolder {
    private final EmojiReactionListView emojiReactionListView;


    OtherVideoFileMessageViewHolder(@NonNull ViewDataBinding binding) {
        super(binding);
        emojiReactionListView = ((OtherVideoFileMessageView) binding.getRoot()).getBinding().rvEmojiReactionList;
        final OtherVideoFileMessageView root = ((OtherVideoFileMessageView) binding.getRoot());
        clickableViewMap.put(ClickableViewIdentifier.Profile.name(), root.getBinding().userImage);
//        clickableViewMap.put(ClickableViewIdentifier.Download.name(), root.getBinding().ic_download_file);
        clickableViewMap.put(ClickableViewIdentifier.File.name(), root.getBinding().videoView);
        clickableViewMap.put(ClickableViewIdentifier.Chat.name(), root.getBinding().message);
        clickableViewMap.put(ClickableViewIdentifier.Download.name(), root.getBinding().icDownloadFile);
        clickableViewMap.put(ClickableViewIdentifier.Retry.name(), root.getBinding().tvRetry);
//
//        clickableViewMap.put(ClickableViewIdentifier.QuoteReply.name(), root.getBinding().quoteReplyPanel);
    }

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
    public void bind(@NonNull RoomChatMessage message) {
        binding.setVariable(BR.message, message);
    }

    @Override
    public Map<String, View> getClickableViewMap() {
        return clickableViewMap;
    }
}
