package gg.turnip.chat.ui.widgets

import android.content.Context
import gg.turnip.chat.ui.widgets.GroupChannelMessageView
import gg.turnip.chat.ui.data.RoomChatMessage
import android.content.res.TypedArray
import android.graphics.Paint
import android.util.AttributeSet
import androidx.databinding.DataBindingUtil
import android.view.LayoutInflater
import android.view.View
import gg.turnip.chat.ui.R
import gg.turnip.chat.ui.databinding.SbViewMyFileMessageComponentBinding

class MyFileMessageView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = R.attr.sb_message_file_style
) : GroupChannelMessageView(context, attrs, defStyle) {
    private var binding: SbViewMyFileMessageComponentBinding? = null
    override fun getBinding(): SbViewMyFileMessageComponentBinding {
        return binding!!
    }

    override fun getLayout(): View {
        return binding!!.getRoot()
    }


    private fun init(context: Context, attrs: AttributeSet?, defStyle: Int) {
        val a =
            context.theme.obtainStyledAttributes(attrs, R.styleable.MessageView_File, defStyle, 0)
        try {
            binding = DataBindingUtil.inflate(
                LayoutInflater.from(getContext()),
                R.layout.sb_view_my_file_message_component,
                this,
                true
            )
//            val timeAppearance = a.getResourceId(
//                R.styleable.MessageView_File_sb_message_time_text_appearance,
//                R.style.SendbirdCaption4OnLight03
//            )
//            val messageAppearance = a.getResourceId(
//                R.styleable.MessageView_File_sb_message_me_text_appearance,
//                R.style.SendbirdBody3OnDark01
//            )
//            val messageBackground = a.getResourceId(
//                R.styleable.MessageView_File_sb_message_me_background,
//                R.drawable.sb_shape_chat_bubble
//            )
//            val messageBackgroundTint = a.getResourceId(
//                R.styleable.MessageView_File_sb_message_me_background_tint,
//                R.color.sb_message_me_tint_light
//            )
//            val emojiReactionListBackground = a.getResourceId(
//                R.styleable.MessageView_File_sb_message_emoji_reaction_list_background,
//                R.drawable.sb_shape_chat_bubble_reactions_light
//            )
//            this.highlightBackgroundColor = a.getResourceId(
//                R.styleable.MessageView_User_sb_message_highlight_background_color,
//                R.color.highlight
//            )
//            this.highlightForegroundColor = a.getResourceId(
//                R.styleable.MessageView_User_sb_message_highlight_foreground_color,
//                R.color.background_600
//            )
//            binding.tvSentAt.setTextAppearance(context, timeAppearance)
//            binding.tvFileName.setTextAppearance(context, messageAppearance)
//            binding.tvFileName.setPaintFlags(binding.tvFileName.getPaintFlags() or Paint.UNDERLINE_TEXT_FLAG)
//            binding.contentPanelWithReactions.setBackground(
//                DrawableUtils.setTintList(
//                    getContext(),
//                    messageBackground,
//                    messageBackgroundTint
//                ).mutate()
//            )
//            binding.emojiReactionListBackground.setBackgroundResource(emojiReactionListBackground)
        } finally {
            a.recycle()
        }
    }

    override fun drawMessage(message: RoomChatMessage) {
//        val fileMessage: FileMessage = message as FileMessage
//        val sendingState = message.getSendingStatus() === BaseMessage.SendingStatus.SUCCEEDED
//        val hasReaction = message.getReactions() != null && message.getReactions().size() > 0
//        binding.emojiReactionListBackground.setVisibility(if (hasReaction) VISIBLE else GONE)
//        binding.rvEmojiReactionList.setVisibility(if (hasReaction) VISIBLE else GONE)
//        binding.tvSentAt.setVisibility(if (sendingState && (messageGroupType === MessageGroupType.GROUPING_TYPE_TAIL || messageGroupType === MessageGroupType.GROUPING_TYPE_SINGLE)) VISIBLE else GONE)
//        binding.tvSentAt.setText(DateUtils.formatTime(context, message.getCreatedAt()))
//        binding.ivStatus.drawStatus(message, channel)
//        var text: CharSequence = fileMessage.getName()
//        if (highlightMessageInfo != null && highlightMessageInfo.getMessageId() === message.getMessageId() && highlightMessageInfo.getUpdatedAt() === message.getUpdatedAt()) {
//            val builder = SpannableStringBuilder(context, text)
//            builder.addHighlightTextSpan(
//                text.toString(),
//                text.toString(),
//                highlightBackgroundColor,
//                highlightForegroundColor
//            )
//            text = builder.build()
//        }
//        binding.tvFileName.setText(text)
//        ViewUtils.drawReactionEnabled(binding.rvEmojiReactionList, channel)
//        ViewUtils.drawFileIcon(binding.ivIcon, fileMessage)
//        val paddingTop =
//            resources.getDimensionPixelSize(if (messageGroupType === MessageGroupType.GROUPING_TYPE_TAIL || messageGroupType === MessageGroupType.GROUPING_TYPE_BODY) R.dimen.sb_size_1 else R.dimen.sb_size_8)
//        val paddingBottom =
//            resources.getDimensionPixelSize(if (messageGroupType === MessageGroupType.GROUPING_TYPE_HEAD || messageGroupType === MessageGroupType.GROUPING_TYPE_BODY) R.dimen.sb_size_1 else R.dimen.sb_size_8)
//        binding.root.setPadding(
//            binding.root.getPaddingLeft(),
//            paddingTop,
//            binding.root.getPaddingRight(),
//            paddingBottom
//        )
//        ViewUtils.drawQuotedMessage(binding.quoteReplyPanel, message)
    }

    init {
        init(context, attrs, defStyle)
    }
}