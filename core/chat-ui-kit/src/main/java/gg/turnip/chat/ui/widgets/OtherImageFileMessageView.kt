package gg.turnip.chat.ui.widgets

import android.content.Context
import gg.turnip.chat.ui.R
import gg.turnip.chat.ui.widgets.GroupChannelMessageView
import android.content.res.TypedArray
import android.graphics.drawable.Drawable
import android.os.Looper
import android.util.AttributeSet
import android.util.Log
import androidx.databinding.DataBindingUtil
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import gg.turnip.chat.ui.data.RoomChatMessage
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import gg.turnip.chat.ui.databinding.SbViewOtherFileImageMessageComponentBinding
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.realtime.TurnipRealTimeApi
import gg.turnip.realtime.firebaseDatabase.data.ImageChatMessageData
import java.util.logging.Handler
import android.widget.LinearLayout
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners


class OtherImageFileMessageView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = R.attr.sb_message_file_style
) : GroupChannelMessageView(context, attrs, defStyle) {
    private var binding: SbViewOtherFileImageMessageComponentBinding? = null
    override fun getBinding(): SbViewOtherFileImageMessageComponentBinding {
        return binding!!
    }

    override fun getLayout(): View {
        return binding!!.getRoot()
    }

    private fun init(context: Context, attrs: AttributeSet?, defStyle: Int) {
        val a =
            context.theme.obtainStyledAttributes(attrs, R.styleable.MessageView_File, defStyle, 0)
        //        try {
        binding = DataBindingUtil.inflate(
            LayoutInflater.from(getContext()),
            R.layout.sb_view_other_file_image_message_component,
            this,
            true
        )
        //            int timeAppearance = a.getResourceId(R.styleable.MessageView_File_sb_message_time_text_appearance, R.style.SendbirdCaption4OnLight03);
//            int nicknameAppearance = a.getResourceId(R.styleable.MessageView_File_sb_message_sender_name_text_appearance, R.style.SendbirdCaption1OnLight02);
//            int messageBackground = a.getResourceId(R.styleable.MessageView_File_sb_message_other_background, R.drawable.sb_shape_chat_bubble);
//            int messageBackgroundTint = a.getResourceId(R.styleable.MessageView_File_sb_message_other_background_tint, R.color.sb_message_other_tint_light);
//            int emojiReactionListBackground = a.getResourceId(R.styleable.MessageView_File_sb_message_emoji_reaction_list_background, R.drawable.sb_shape_chat_bubble_reactions_light);
//
//            binding.tvSentAt.setTextAppearance(context, timeAppearance);
//            binding.tvNickname.setTextAppearance(context, nicknameAppearance);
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
//        boolean showProfile = messageGroupType == MessageGroupType.GROUPING_TYPE_SINGLE || messageGroupType == MessageGroupType.GROUPING_TYPE_TAIL;
//        boolean showNickname = (messageGroupType == MessageGroupType.GROUPING_TYPE_SINGLE || messageGroupType == MessageGroupType.GROUPING_TYPE_HEAD) && !MessageUtils.hasParentMessage(message);
//
//        binding.ivProfileView.setVisibility(showProfile ? View.VISIBLE : View.INVISIBLE);
//        binding.tvNickname.setVisibility(showNickname ? View.VISIBLE : View.GONE);
//        binding.emojiReactionListBackground.setVisibility(hasReaction ? View.VISIBLE : View.GONE);
//        binding.rvEmojiReactionList.setVisibility(hasReaction ? View.VISIBLE : View.GONE);
//        binding.tvSentAt.setVisibility((sendingState && (messageGroupType == MessageGroupType.GROUPING_TYPE_TAIL || messageGroupType == MessageGroupType.GROUPING_TYPE_SINGLE)) ? View.VISIBLE : View.GONE);
//        binding.tvSentAt.setText(DateUtils.formatTime(getContext(), message.getCreatedAt()));
//
//        ViewUtils.drawNickname(binding.tvNickname, message);
//        ViewUtils.drawReactionEnabled(binding.rvEmojiReactionList, channel);
//        ViewUtils.drawProfile(binding.ivProfileView, message);
//        ViewUtils.drawThumbnail(binding.ivThumbnail, (FileMessage) message);
//        ViewUtils.drawThumbnailIcon(binding.ivThumbnailIcon, (FileMessage) message);

//        int paddingTop = getResources().getDimensionPixelSize((messageGroupType == MessageGroupType.GROUPING_TYPE_TAIL || messageGroupType == MessageGroupType.GROUPING_TYPE_BODY) ? R.dimen.sb_size_1 : R.dimen.sb_size_8);
//        int paddingBottom = getResources().getDimensionPixelSize((messageGroupType == MessageGroupType.GROUPING_TYPE_HEAD || messageGroupType == MessageGroupType.GROUPING_TYPE_BODY) ? R.dimen.sb_size_1 : R.dimen.sb_size_8);
//        binding.root.setPadding(binding.root.getPaddingLeft(), paddingTop, binding.root.getPaddingRight(), paddingBottom);

//        ViewUtils.drawQuotedMessage(binding.quoteReplyPanel, message);

        if (message.deleted == true) {
            binding!!.message.text = binding!!.message.context.getString(R.string.message_deleted)
            binding!!.message.visibility = View.VISIBLE
            binding!!.ivThumbnail.visibility = View.GONE

        } else {
            binding!!.message.visibility = View.GONE
            binding!!.ivThumbnail.visibility = View.VISIBLE
        }
        binding!!.userName.text = message.sender

        Glide.with(binding!!.userImage.context).load(message.profilePic)
            .transform(CenterCrop(), RoundedCorners(40))
            .error(
                Glide.with(binding!!.userImage.context).load(R.drawable.ic_placeholder_room_club)
                    .transform(CenterCrop(), RoundedCorners(40))
            )
            .into(binding!!.userImage)
         TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)?.getImageMessageData(message.roomId,message.clubId, message.objectKey,imageDataValueEventListener)

    }


    private val imageDataValueEventListener: ValueEventListener = object : ValueEventListener {
        override fun onDataChange(snapshot: DataSnapshot) {
            try {
                val data: ImageChatMessageData? =
                    snapshot.getValue(ImageChatMessageData::class.java)
                android.os.Handler(Looper.getMainLooper()).post {
                    Glide.with(context).load(data?.thumbnailUrl?.split("?")?.get(0))
//                        .error(R.drawable.ic_turnip_icon_rounded)
//                        .placeholder(R.drawable.ic_turnip_icon_rounded)
//                        .listener(object : RequestListener<Drawable> {
//                            override fun onLoadFailed(
//                                e: GlideException?,
//                                model: Any?,
//                                target: Target<Drawable>?,
//                                isFirstResource: Boolean
//                            ): Boolean {
//                                Log.d("Error", "&{e.message}")
//                                return true
//                            }
//
//                            override fun onResourceReady(
//                                resource: Drawable?,
//                                model: Any?,
//                                target: Target<Drawable>?,
//                                dataSource: DataSource?,
//                                isFirstResource: Boolean
//                            ): Boolean {
////                                TODO("Not yet implemented")
//
//                                return true
//                            }
////
//                        })
                        .override(Target.SIZE_ORIGINAL,Target.SIZE_ORIGINAL)
                        .into(binding!!.ivThumbnail).getSize { width, height ->
                                Log.d("OriginalSize", "$width $height")

                        }
                }
            } catch (e: Exception) {

            }
        }

        override fun onCancelled(error: DatabaseError) {
        }
    }


        init {
        init(context, attrs, defStyle)
    }
}