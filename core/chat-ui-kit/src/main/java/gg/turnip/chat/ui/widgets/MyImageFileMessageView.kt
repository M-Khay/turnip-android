package gg.turnip.chat.ui.widgets

import android.content.Context
import android.util.AttributeSet
import gg.turnip.chat.ui.R
import gg.turnip.chat.ui.widgets.GroupChannelMessageView
import androidx.databinding.DataBindingUtil
import android.view.LayoutInflater
import android.view.View
import gg.turnip.chat.ui.data.RoomChatMessage
import com.bumptech.glide.Glide
import gg.turnip.chat.ui.databinding.SbViewMyFileImageMessageComponentBinding
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.realtime.TurnipRealTimeApi

class MyImageFileMessageView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = R.attr.sb_message_file_style
) : GroupChannelMessageView(context, attrs, defStyle) {
    private var binding: SbViewMyFileImageMessageComponentBinding? = null
    override fun getBinding(): SbViewMyFileImageMessageComponentBinding {
        return binding!!
    }

    override fun getLayout(): View {
        return binding!!.getRoot()
    }

    private fun init(context: Context, attrs: AttributeSet?, defStyle: Int) {
//        TypedArray a = context.getTheme().obtainStyledAttributes(attrs, R.styleable.MessageView_File, defStyle, 0);
//        try {
        binding = DataBindingUtil.inflate(
            LayoutInflater.from(getContext()),
            R.layout.sb_view_my_file_image_message_component,
            this,
            true
        )
        //            int timeAppearance = a.getResourceId(R.styleable.MessageView_File_sb_message_time_text_appearance, R.style.SendbirdCaption4OnLight03);
//            int messageBackground = a.getResourceId(R.styleable.MessageView_File_sb_message_me_background, R.drawable.sb_shape_chat_bubble);
//            int messageBackgroundTint = a.getResourceId(R.styleable.MessageView_File_sb_message_me_background_tint, R.color.sb_message_me_tint_light);
//            int emojiReactionListBackground = a.getResourceId(R.styleable.MessageView_File_sb_message_emoji_reaction_list_background, R.drawable.sb_shape_chat_bubble_reactions_light);
//
//            binding.tvSentAt.setTextAppearance(context, timeAppearance);
//            binding.contentPanel.setBackground(DrawableUtils.setTintList(getContext(), messageBackground, messageBackgroundTint));
//            binding.emojiReactionListBackground.setBackgroundResource(emojiReactionListBackground);
//
//            int bg = SendBirdUIKit.isDarkMode() ? R.drawable.sb_shape_image_message_background_dark : R.drawable.sb_shape_image_message_background;
//            binding.ivThumbnail.setBackgroundResource(bg);
//        } finally {
//            a.recycle();
//        }
    }

    override fun drawMessage(message: RoomChatMessage) {
//        boolean sendingState = message.getSendingStatus() == BaseMessage.SendingStatus.SUCCEEDED;
//        boolean hasReaction = message.getReactions() != null && message.getReactions().size() > 0;
//
//        binding.emojiReactionListBackground.setVisibility(hasReaction ? View.VISIBLE : View.GONE);
//        binding.rvEmojiReactionList.setVisibility(hasReaction ? View.VISIBLE : View.GONE);
//        binding.tvSentAt.setVisibility((sendingState && (messageGroupType == MessageGroupType.GROUPING_TYPE_TAIL || messageGroupType == MessageGroupType.GROUPING_TYPE_SINGLE)) ? View.VISIBLE : View.GONE);
//        binding.tvSentAt.setText(DateUtils.formatTime(getContext(), message.getCreatedAt()));
//        binding.ivStatus.drawStatus(message, channel);
//
//        ViewUtils.drawReactionEnabled(binding.rvEmojiReactionList, channel);
//        ViewUtils.drawThumbnail(binding.ivThumbnail, (FileMessage) message);
//        ViewUtils.drawThumbnailIcon(binding.ivThumbnailIcon, (FileMessage) message);
//
//        int paddingTop = getResources().getDimensionPixelSize((messageGroupType == MessageGroupType.GROUPING_TYPE_TAIL || messageGroupType == MessageGroupType.GROUPING_TYPE_BODY) ? R.dimen.sb_size_1 : R.dimen.sb_size_8);
//        int paddingBottom = getResources().getDimensionPixelSize((messageGroupType == MessageGroupType.GROUPING_TYPE_HEAD || messageGroupType == MessageGroupType.GROUPING_TYPE_BODY) ? R.dimen.sb_size_1 : R.dimen.sb_size_8);
//        binding.root.setPadding(binding.root.getPaddingLeft(), paddingTop, binding.root.getPaddingRight(), paddingBottom);
//
//        ViewUtils.drawQuotedMessage(binding.quoteReplyPanel, message);

//        val data = TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)?.getImageMessageData(message.roomId,message.clubId, message.objectKey,)
//        Glide.with(context).load(data?.thumbnailUrl)
//            .fitCenter()
//            .error(R.drawable.ic_turnip_icon_rounded)
//            .placeholder(R.drawable.ic_turnip_icon_rounded)
//            .into(binding!!.ivThumbnail)
    }

    init {
        init(context, attrs, defStyle)
    }
}