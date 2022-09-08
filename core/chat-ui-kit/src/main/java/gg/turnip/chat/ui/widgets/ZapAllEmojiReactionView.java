package gg.turnip.chat.ui.widgets;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.databinding.BindingAdapter;
import androidx.databinding.DataBindingUtil;

import gg.turnip.chat.ui.R;
import gg.turnip.chat.ui.data.Reactions;
import gg.turnip.chat.ui.databinding.SbViewEmojiReactionComponentBinding;
import gg.turnip.chat.ui.databinding.ZapAllEmojiReactionViewComponentBindingImpl;
import gg.turnip.chat.ui.util.EmojiConstant;
import gg.turnip.chat.ui.util.ZapReactionUtil;

public class ZapAllEmojiReactionView extends FrameLayout {
    private ZapAllEmojiReactionViewComponentBindingImpl binding;

    private int emojiFailedDrawableRes;
    private int emojiFailedDrawableResTint;

    public ZapAllEmojiReactionView(@NonNull Context context) {
        this(context, null);
    }

    public ZapAllEmojiReactionView(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, R.attr.sb_emoji_reaction_style);
    }

    public ZapAllEmojiReactionView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context, attrs, defStyleAttr);
    }

    private void init(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        TypedArray a = context.getTheme().obtainStyledAttributes(attrs, R.styleable.EmojiReaction, defStyleAttr, R.style.Widget_SendBird_Emoji);

        try {
            binding = DataBindingUtil.inflate(LayoutInflater.from(getContext()), R.layout.zap_all_emoji_reaction_view_component, this, true);
        } finally {
            a.recycle();
        }
    }

    public void setBackgroundResource(int backgroundResource) {
        if (binding != null) {
            binding.getRoot().setBackgroundResource(backgroundResource);
        }
    }
//
//    public void setCount(int count) {
//        if (binding == null) {
//            return;
//        }
//
//        if (count <= 0) {
//            binding.tvCount.setVisibility(GONE);
//        } else {
//            binding.tvCount.setVisibility(VISIBLE);
//
//            String countText = count > 99 ? getContext()
//                    .getString(R.string.sb_text_channel_reaction_count_max) : String.valueOf(count);
//            binding.tvCount.setText(countText);
//        }
//    }

    public void setImageDrawable(Drawable drawable) {
        if (binding != null) {
//            binding.ivEmoji.setImageDrawable(drawable);
        }
    }

    public void setEmojiUrl(String emojiUrl) {
        if (binding != null) {
            int emojiDrawable = ZapReactionUtil.INSTANCE.getZapReactionMap().get(emojiUrl).getReactionIconResource();
            binding.ivEmoji.setBackgroundResource(emojiDrawable);

        }
    }


    public View getLayout() {
        return binding.getRoot();
    }

    public ZapAllEmojiReactionViewComponentBindingImpl getBinding() {
        return binding;
    }

    public void drawReaction(Reactions reaction) {
//        setCount(reaction.getCount());
        setEmojiUrl(reaction.getItem());
    }

    @BindingAdapter("reaction")
    public static void drawReaction(@NonNull ZapAllEmojiReactionView view, Reactions reaction) {
        view.drawReaction(reaction);
    }
}
