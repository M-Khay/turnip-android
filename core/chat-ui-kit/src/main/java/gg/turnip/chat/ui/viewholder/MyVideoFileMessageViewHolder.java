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
    }

    @Override
    public void bind(@NonNull RoomChatMessage message) {
        binding.setVariable(BR.message, message);
    }

    @Override
    public void setEmojiReaction(List<Reactions> reactionList,
                                 OnItemClickListener<String> emojiReactionClickListener,
                                 OnItemLongClickListener<String> emojiReactionLongClickListener
    ) {
    }


    @Override
    public Map<String, View> getClickableViewMap() {
        return clickableViewMap;
    }
}
