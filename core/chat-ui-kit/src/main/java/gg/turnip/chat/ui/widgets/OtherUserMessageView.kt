package gg.turnip.chat.ui.widgets

import android.content.Context
import android.graphics.drawable.AnimationDrawable
import android.graphics.drawable.TransitionDrawable
import android.os.Build
import android.util.AttributeSet
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.FrameLayout
import androidx.constraintlayout.widget.ConstraintLayout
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
    var highlightMessage: Boolean = false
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
    }

    override fun getLayout(): View {
        return binding!!.root
    }

    override fun drawMessage(message: RoomChatMessage, replyToMessage: RoomChatMessage?) {
//        Log.d(TAG, "Hilightmessage: $highlightMessage")
        if (message.isPreviousMine) {
            binding!!.userImage.visibility = View.GONE
            binding!!.userName.visibility = View.GONE
            binding!!.timeStamp.visibility = View.GONE
            val layoutParams = binding!!.messageParentView.layoutParams as FrameLayout.LayoutParams
            layoutParams.topMargin = MessageCommonUtil.dpFormat(context, 4)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                binding!!.message.background =if (message.highlightMessage) context.getDrawable(R.drawable.chat_scroll_to_message_rounded_highlight) else
                    context.getDrawable(R.drawable.background_rounded_corner_10dp_gray_black)
                if (!message.replyToMessageId.isNullOrEmpty()) {
                    binding!!.replyToMessageView.background =
                        context.getDrawable(R.drawable.chat_reply_bubble_background_black_with_grey_border_rounded)
                }
            }
        } else {
            binding!!.userImage.visibility = View.VISIBLE
            binding!!.userName.visibility = View.VISIBLE
            binding!!.timeStamp.visibility = View.VISIBLE
            val layoutParams = binding!!.messageParentView.layoutParams as FrameLayout.LayoutParams
            layoutParams.topMargin = MessageCommonUtil.dpFormat(context, 12)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                binding!!.message.background = if(message.highlightMessage) context.getDrawable(R.drawable.chat_scroll_to_message_highlight) else
                    context.getDrawable(R.drawable.chat_bubble_background_grey_black)
                if (!message.replyToMessageId.isNullOrEmpty()) {
                    binding!!.replyToMessageView.background =
                        context.getDrawable(R.drawable.chat_reply_bubble_background_black_with_grey_border)
                    binding!!.message.background =if (message.highlightMessage) context.getDrawable(R.drawable.chat_scroll_to_message_rounded_highlight) else
                        context.getDrawable(R.drawable.background_rounded_corner_10dp_gray_black)
                }
            }
        }
        if (message.deleted == true) {
            binding!!.message.text = binding!!.message.context.getString(R.string.message_deleted)
        } else {
            binding!!.message.text = message.message
        }
        MessageCommonUtil.getUserDisplayName(
            context,
            message.role,
            message.sender,
            binding?.userName!!
        )

        Glide.with(binding!!.userImage.context).load(message.profilePic)
            .transform(CenterCrop(), RoundedCorners(56))
            .error(
                Glide.with(binding!!.userImage.context).load(R.drawable.ic_placeholder_room_club)
                    .transform(CenterCrop(), RoundedCorners(56))
            )
            .into(binding!!.userImage)
        binding!!.timeStamp.text = getChatMessageTimeStamp(message.clientTimestamp)

        binding!!.rvEmojiReactionList.visibility =
            if (message?.reactions != null) View.VISIBLE else View.GONE

        binding?.let {
            if (!message.replyToMessageId.isNullOrEmpty() && replyToMessage != null) {
                Log.d(TAG, "reply message not null for message: $message")
                it.replyToMessageView.run {
                    drawPreview(replyToMessage)
                    visibility = View.VISIBLE
                    requestLayout()
                    Log.d(TAG, "Enable Reply Highlight View for message: $message")

                    val layoutParams = binding!!.message.layoutParams as ConstraintLayout.LayoutParams
                    layoutParams.topMargin = MessageCommonUtil.dpFormat(context, -8)
                }
            } else {
                Log.d(TAG, "Disabled Reply Highlight View for message: $message")
                it.replyToMessageView.visibility = View.GONE
                val layoutParams = binding!!.message.layoutParams as ConstraintLayout.LayoutParams
                layoutParams.topMargin = MessageCommonUtil.dpFormat(context, 0)
            }
        }

        Log.d(TAG, "MessageView  id: ${message.pushKey} | highlight state: ${message.highlightMessage}")
        animateHighLight(message.highlightMessage)
    }

    private fun animateHighLight(animate: Boolean) {
        if(animate) {
            Log.d(TAG, "Animation started")
            /*val animationDrawable = binding!!.message.background as AnimationDrawable
            animationDrawable.start()*/
            try {
                val transitionDrawable = binding!!.message.background as TransitionDrawable
                postDelayed({transitionDrawable.startTransition(800)}, 300)
            } catch (e: Exception) {
                Log.d(TAG, e.message ?: "Crashed while animating")
            }
        }
    }

    init {
        init(context, attrs, defStyle)
    }

    companion object {
        val TAG: String = OtherUserMessageView::class.java.name
    }
}