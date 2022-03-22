package gg.turnip.chat.ui.viewholder;

import android.view.View;

import androidx.annotation.NonNull;
import androidx.databinding.ViewDataBinding;

import java.util.Map;

import gg.turnip.chat.ui.BR;
import gg.turnip.chat.ui.data.RoomChatMessage;
import gg.turnip.chat.ui.widgets.PollSummaryMessageView;

public class PollSummaryMessageViewHolder extends GroupChannelMessageViewHolder {

    PollSummaryMessageViewHolder(@NonNull ViewDataBinding binding) {
        super(binding);
        final PollSummaryMessageView root = ((PollSummaryMessageView) binding.getRoot());
    }

    @Override
    public void bind(RoomChatMessage message) {
        binding.setVariable(BR.message, message);
    }

    @Override
    public Map<String, View> getClickableViewMap() {
        return clickableViewMap;
    }
}
