package gg.turnip.chat.ui.viewholder;

import android.view.View;

import androidx.annotation.NonNull;
import androidx.databinding.ViewDataBinding;


import java.util.List;
import java.util.Map;

import gg.turnip.chat.ui.BR;
import gg.turnip.chat.ui.ClickableViewIdentifier;
import gg.turnip.chat.ui.data.RoomChatMessage;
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
    public Map<String, View> getClickableViewMap() {
        return clickableViewMap;
    }
}
