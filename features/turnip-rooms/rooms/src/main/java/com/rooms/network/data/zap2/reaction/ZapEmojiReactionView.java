package com.rooms.network.data.zap2.reaction;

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

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.CenterCrop;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.example.rooms_ui.R;
import com.example.rooms_ui.databinding.ZapEmojiReactionViewComponentBinding;
import com.rooms.network.data.zap2.TopZapReactions;

import gg.turnip.chat.ui.data.UserReactionValue;
import gg.turnip.chat.ui.data.ZapReactionInfo;
import gg.turnip.chat.ui.util.ZapReactionUtil;


public class ZapEmojiReactionView extends FrameLayout {
    private ZapEmojiReactionViewComponentBinding binding;

    private int emojiFailedDrawableRes;
    private int emojiFailedDrawableResTint;

    public ZapEmojiReactionView(@NonNull Context context) {
        this(context, null);
    }

    public ZapEmojiReactionView(@NonNull Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, R.attr.sb_emoji_reaction_style);
    }

    public ZapEmojiReactionView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context, attrs, defStyleAttr);
    }

    private void init(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        TypedArray a = context.getTheme().obtainStyledAttributes(attrs, R.styleable.EmojiReaction, defStyleAttr, R.style.Widget_SendBird_Emoji);

        try {
            binding = DataBindingUtil.inflate(LayoutInflater.from(getContext()), R.layout.zap_emoji_reaction_view_component, this, true);
        } finally {
            a.recycle();
        }
    }

    public void setBackgroundResource(int backgroundResource) {
        if (binding != null) {
            binding.getRoot().setBackgroundResource(backgroundResource);
        }
    }

    public void setImageDrawable(Drawable drawable) {
        if (binding != null) {
//            binding.ivEmoji.setImageDrawable(drawable);
        }
    }

    public void setEmojiUrl(String emojiUrl) {
        if (binding != null) {
            ZapReactionInfo zapReactionInfo = ZapReactionUtil.INSTANCE.getZapReactionMap().get(emojiUrl);
            if(zapReactionInfo!=null) {
                int emojiDrawable = ZapReactionUtil.INSTANCE.getZapReactionMap().get(emojiUrl).getReactionIconResource();
                binding.ivEmoji.setBackgroundResource(emojiDrawable);
            }
        }
    }


    public View getLayout() {
        return binding.getRoot();
    }

    public ZapEmojiReactionViewComponentBinding getBinding() {
        return binding;
    }

    public void drawReaction(TopZapReactions reaction) {
//        setCount(reaction.);
        setEmojiUrl(reaction.reactionId);
        setUserImage(reaction.profilePic);
        setUserName(reaction.username);
    }

    private void setUserName(String username) {
        binding.tvUser.setText(username);
    }

    private void setUserImage(String profilePicUrl) {
//        if(!userReactionValue.getReactionId().isEmpty()  && userReactionValue.getReactionId().equals( reactionId)) {
//            binding.ivUser.setVisibility(View.VISIBLE);
//            binding.ivEmoji.setAlpha(.7f);
            Glide.with(getContext()).load(profilePicUrl)
                    .transform(new CenterCrop(), new RoundedCorners(22))
                    .into(binding.ivUser);
//        }else{
//            binding.ivUser.setVisibility(View.GONE);
//            binding.ivEmoji.setAlpha(1f);
//        }
    }

    @BindingAdapter("reaction")
    public static void drawReaction(@NonNull ZapEmojiReactionView view, TopZapReactions reaction) {
        view.drawReaction(reaction);
    }
}
