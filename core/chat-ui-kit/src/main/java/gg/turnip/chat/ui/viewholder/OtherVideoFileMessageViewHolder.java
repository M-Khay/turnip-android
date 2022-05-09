package gg.turnip.chat.ui.viewholder;

import android.view.View;

import androidx.annotation.NonNull;
import androidx.databinding.ViewDataBinding;
import java.util.List;
import java.util.Map;

import gg.turnip.chat.ui.BR;
import gg.turnip.chat.ui.ClickableViewIdentifier;
import gg.turnip.chat.ui.data.RoomChatMessage;
import gg.turnip.chat.ui.widgets.OtherVideoFileMessageView;

public final class OtherVideoFileMessageViewHolder extends GroupChannelMessageViewHolder {

    OtherVideoFileMessageViewHolder(@NonNull ViewDataBinding binding) {
        super(binding);
        final OtherVideoFileMessageView root = ((OtherVideoFileMessageView) binding.getRoot());
        clickableViewMap.put(ClickableViewIdentifier.Profile.name(), root.getBinding().userImage);
//        clickableViewMap.put(ClickableViewIdentifier.Download.name(), root.getBinding().ic_download_file);
        clickableViewMap.put(ClickableViewIdentifier.Chat.name(), root.getBinding().videoView);
        clickableViewMap.put(ClickableViewIdentifier.Download.name(), root.getBinding().icDownloadFile);
        clickableViewMap.put(ClickableViewIdentifier.Retry.name(), root.getBinding().tvRetry);
//
//        clickableViewMap.put(ClickableViewIdentifier.QuoteReply.name(), root.getBinding().quoteReplyPanel);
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
