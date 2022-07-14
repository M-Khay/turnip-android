package gg.turnip.chat.ui.widgets;

import android.content.Context;
import android.util.AttributeSet;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.databinding.BindingAdapter;

import gg.turnip.chat.ui.data.RoomChatMessage;


public abstract class GroupChannelMessageView extends BaseMessageView {
    public GroupChannelMessageView(@NonNull Context context) {
        super(context);
    }

    public GroupChannelMessageView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public GroupChannelMessageView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    abstract public void drawMessage(RoomChatMessage message);
    //    @BindingAdapter({"message", "channel", "messageGroupType"})
//    public static void drawMessageWithChannel(GroupChannelMessageView view, RoomChatMessage message) {
//        drawMessageWithChannel(view, message);
//    }

    @BindingAdapter({"message"})
    public static void drawMessageWithChannel(GroupChannelMessageView view, RoomChatMessage message) {
//        view.setHighlightMessageInfo(highlightMessageInfo);
        view.drawMessage( message);
    }
}
