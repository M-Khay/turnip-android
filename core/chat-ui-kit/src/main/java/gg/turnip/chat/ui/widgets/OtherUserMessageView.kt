package gg.turnip.chat.ui.widgets

import android.content.Context
import android.os.Build
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.FrameLayout
import androidx.databinding.DataBindingUtil
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import gg.turnip.chat.ui.R
import gg.turnip.chat.ui.data.RoomChatMessage
import gg.turnip.chat.ui.databinding.SbViewOtherUserMessageComponentBinding
import gg.turnip.chat.util.DateTimeUtil.getChatMessageTimeStamp
import gg.turnip.chat.util.MessageCommonUtil

class OtherUserMessageView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = R.attr.sb_message_user_style
) : GroupChannelMessageView(context, attrs, defStyle) {
    private var binding: SbViewOtherUserMessageComponentBinding? = null
    private val editedAppearance = 0
    override fun getBinding(): SbViewOtherUserMessageComponentBinding {
        return binding!!
    }

    private fun init(context: Context, attrs: AttributeSet?, defStyle: Int) {
        val a =
            context.theme.obtainStyledAttributes(attrs, R.styleable.MessageView_User, defStyle, 0)
        //        try {
        binding = DataBindingUtil.inflate(
            LayoutInflater.from(getContext()),
            R.layout.sb_view_other_user_message_component,
            this,
            true
        )


    //        int timeAppearance = a.getResourceId(R.styleable.MessageView_User_sb_message_time_text_appearance, R.style.SendbirdCaption4OnLight03);


//            int nicknameAppearance = a.getResourceId(R.styleable.MessageView_User_sb_message_sender_name_text_appearance, R.style.SendbirdCaption1OnLight02);
//            int messageAppearance = a.getResourceId(R.styleable.MessageView_User_sb_message_other_text_appearance, R.style.SendbirdBody3OnLight01);
//            int messageBackground = a.getResourceId(R.styleable.MessageView_User_sb_message_other_background, R.drawable.sb_shape_chat_bubble);
//            int messageBackgroundTint = a.getResourceId(R.styleable.MessageView_User_sb_message_other_background_tint, R.color.sb_message_other_tint_light);
//            int emojiReactionListBackground = a.getResourceId(R.styleable.MessageView_User_sb_message_emoji_reaction_list_background, R.drawable.sb_shape_chat_bubble_reactions_light);
//            int ogtagBackground = a.getResourceId(R.styleable.MessageView_User_sb_message_other_ogtag_background, R.drawable.sb_message_og_background);
//            int ogtagBackgroundTint = a.getResourceId(R.styleable.MessageView_User_sb_message_other_ogtag_background_tint, R.color.sb_message_other_tint_light);
//            int linkTextColor = a.getResourceId(R.styleable.MessageView_User_sb_message_other_link_text_color, R.color.onlight_01);
//            int clickedLinkBackgroundColor = a.getResourceId(R.styleable.MessageView_User_sb_message_other_clicked_link_background_color, R.color.primary_100);
//            editedAppearance = a.getResourceId(R.styleable.MessageView_User_sb_message_other_edited_mark_text_appearance, R.style.SendbirdBody3OnLight02);
//            this.highlightBackgroundColor = a.getResourceId(R.styleable.MessageView_User_sb_message_highlight_background_color, R.color.highlight);
//            this.highlightForegroundColor = a.getResourceId(R.styleable.MessageView_User_sb_message_highlight_foreground_color, R.color.background_600);
//
//            binding.tvMessage.setTextAppearance(context, messageAppearance);
//            binding.tvMessage.setLinkTextColor(context.getResources().getColor(linkTextColor));
//            binding.contentPanel.setBackground(DrawableUtils.setTintList(getContext(), messageBackground, messageBackgroundTint));
//            binding.tvSentAt.setTextAppearance(context, timeAppearance);
//            binding.tvNickname.setTextAppearance(context, nicknameAppearance);
//            binding.emojiReactionListBackground.setBackgroundResource(emojiReactionListBackground);
//            binding.ogtagBackground.setBackground(DrawableUtils.setTintList(getContext(), ogtagBackground, ogtagBackgroundTint));
//            binding.ovOgtag.setBackground(DrawableUtils.setTintList(getContext(), ogtagBackground, ogtagBackgroundTint));
//
//            binding.tvMessage.setOnClickListener(v -> binding.contentPanel.performClick());
//            binding.tvMessage.setOnLongClickListener(v -> binding.contentPanel.performLongClick());
//            binding.tvMessage.setOnLinkLongClickListener((v, link) -> binding.contentPanel.performLongClick());
//            binding.tvMessage.setClickedLinkBackgroundColor(context.getResources().getColor(clickedLinkBackgroundColor));
//            binding.ovOgtag.setOnLongClickListener(v -> binding.contentPanel.performLongClick());
//        } finally {
//            a.recycle();
//        }
    }

    override fun getLayout(): View {
        return binding!!.root
    }

    override fun drawMessage(message: RoomChatMessage) {
//        boolean sendingState = message.getSendingStatus() == BaseMessage.SendingStatus.SUCCEEDED;
//        boolean hasOgTag = message.getOgMetaData() != null;
//        boolean hasReaction = message.getReactions() != null && message.getReactions().size() > 0;
//        boolean showProfile = messageGroupType == MessageGroupType.GROUPING_TYPE_SINGLE || messageGroupType == MessageGroupType.GROUPING_TYPE_TAIL;
//        boolean showNickname = (messageGroupType == MessageGroupType.GROUPING_TYPE_SINGLE || messageGroupType == MessageGroupType.GROUPING_TYPE_HEAD) && !MessageUtils.hasParentMessage(message);
//
//        binding.ivProfileView.setVisibility(showProfile ? View.VISIBLE : View.INVISIBLE);
//        binding.tvNickname.setVisibility(showNickname ? View.VISIBLE : View.GONE);
////        binding.emojiReactionListBackground.setVisibility(hasReaction ? View.VISIBLE : View.GONE);
////        binding.rvEmojiReactionList.setVisibility(hasReaction ? View.VISIBLE : View.GONE);
////        binding.ogtagBackground.setVisibility(hasOgTag ? View.VISIBLE : View.GONE);
////        binding.ovOgtag.setVisibility(hasOgTag ? View.VISIBLE : View.GONE);
////        binding.tvSentAt.setVisibility((sendingState && (messageGroupType == MessageGroupType.GROUPING_TYPE_TAIL || messageGroupType == MessageGroupType.GROUPING_TYPE_SINGLE)) ? View.VISIBLE : View.GONE);
//        binding.tvSentAt.setText(DateUtils.formatTime(getContext(), message.getCreatedAt()));
//
//        ViewUtils.drawNickname(binding.tvNickname, message);
//        ViewUtils.drawTextMessage(binding.tvMessage, message, editedAppearance, highlightMessageInfo, highlightBackgroundColor, highlightForegroundColor);
////        ViewUtils.drawOgtag(binding.ovOgtag, message.getOgMetaData());
//        ViewUtils.drawReactionEnabled(binding.rvEmojiReactionList, channel);
//        ViewUtils.drawProfile(binding.ivProfileView, message);
//
//        int paddingTop = getResources().getDimensionPixelSize((messageGroupType == MessageGroupType.GROUPING_TYPE_TAIL || messageGroupType == MessageGroupType.GROUPING_TYPE_BODY) ? R.dimen.sb_size_1 : R.dimen.sb_size_8);
//        int paddingBottom = getResources().getDimensionPixelSize((messageGroupType == MessageGroupType.GROUPING_TYPE_HEAD || messageGroupType == MessageGroupType.GROUPING_TYPE_BODY) ? R.dimen.sb_size_1 : R.dimen.sb_size_8);
//        binding.root.setPadding(binding.root.getPaddingLeft(), paddingTop, binding.root.getPaddingRight(), paddingBottom);
//
//        ViewUtils.drawQuotedMessage(binding.quoteReplyPanel, message);

        if(message.isPreviousMine){
            binding!!.userImage.visibility = View.GONE
            binding!!.userName.visibility = View.GONE
            binding!!.timeStamp.visibility = View.GONE
            val layoutParams =   binding!!.messageParentView.layoutParams as FrameLayout.LayoutParams
            layoutParams.topMargin = MessageCommonUtil.dpFormat(context,4)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                binding!!.message.background = context.getDrawable(R.drawable.background_rounded_corner_10dp_gray_black)
            }
        }else{
            binding!!.userImage.visibility = View.VISIBLE
            binding!!.userName.visibility = View.VISIBLE
            binding!!.timeStamp.visibility = View.VISIBLE
            val layoutParams =   binding!!.messageParentView.layoutParams as FrameLayout.LayoutParams
            layoutParams.topMargin = MessageCommonUtil.dpFormat(context,12)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                binding!!.message.background = context.getDrawable(R.drawable.chat_bubble_background_grey_black)
            }
        }
        if (message.deleted == true) {
            binding!!.message.text = binding!!.message.context.getString(R.string.message_deleted)
        } else {
            binding!!.message.text = message.message
        }
        MessageCommonUtil.getUserDisplayName(context,message.role,message.sender,binding?.userName!!)

        Glide.with(binding!!.userImage.context).load(message.profilePic)
            .transform(CenterCrop(), RoundedCorners(56))
            .error(
                Glide.with(binding!!.userImage.context).load(R.drawable.ic_placeholder_room_club)
                    .transform(CenterCrop(), RoundedCorners(56))
            )
            .into(binding!!.userImage)
        binding!!.timeStamp.text = getChatMessageTimeStamp(message.clientTimestamp)

            binding!!.rvEmojiReactionList.visibility = if(message?.reactions != null ) View.VISIBLE else View.GONE

    }

    init {
        init(context, attrs, defStyle)
    }
}