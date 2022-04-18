package gg.turnip.chat.ui.viewholder;

import android.view.View;

import androidx.annotation.NonNull;
import androidx.databinding.ViewDataBinding;
import java.util.Map;

import gg.turnip.chat.ui.BR;
import gg.turnip.chat.ui.ClickableViewIdentifier;
import gg.turnip.chat.ui.data.RoomChatMessage;
import gg.turnip.chat.ui.widgets.OtherFileMessageView;

public final class OtherFileMessageViewHolder extends GroupChannelMessageViewHolder {

    OtherFileMessageViewHolder(@NonNull ViewDataBinding binding) {
        super(binding);
        final OtherFileMessageView root = ((OtherFileMessageView) binding.getRoot());

//        clickableViewMap.put(ClickableViewIdentifier.Chat.name(), root.getBinding().contentPanelWithReactions);
        clickableViewMap.put(ClickableViewIdentifier.Profile.name(), root.getBinding().userImage);
//        clickableViewMap.put(ClickableViewIdentifier.Download.name(), root.getBinding().ic_download_file);
        clickableViewMap.put(ClickableViewIdentifier.Chat.name(), root.getBinding().fileView);
        clickableViewMap.put(ClickableViewIdentifier.Download.name(), root.getBinding().icDownloadFile);
        clickableViewMap.put(ClickableViewIdentifier.Retry.name(), root.getBinding().tvRetry);
//        clickableViewMap.put(ClickableViewIdentifier.QuoteReply.name(), root.getBinding().quoteReplyPanel);
    }

    @Override
    public void bind(@NonNull RoomChatMessage message) {
        message.setPreviousMine(isPreviousMine());
        binding.setVariable(BR.message, message);
    }

    @Override
    public Map<String, View> getClickableViewMap() {
        return clickableViewMap;
    }
}
