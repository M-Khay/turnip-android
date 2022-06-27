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
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import gg.turnip.chat.ui.R
import gg.turnip.chat.ui.data.DownloadState
import gg.turnip.chat.ui.data.RoomChatMessage
import gg.turnip.chat.ui.databinding.SbViewOtherFileMessageComponentBinding
import gg.turnip.chat.ui.util.FileUtil
import gg.turnip.chat.util.DateTimeUtil
import gg.turnip.chat.util.MessageCommonUtil
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.realtime.TurnipRealTimeApi
import gg.turnip.realtime.firebaseDatabase.data.FileChatMessageData
import gg.turnip.realtime.firebaseDatabase.data.MessageStatus
import gg.turnip.streamer.utils.Constants
import gg.turnip.streamer.utils.Prefs

class OtherFileMessageView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = R.attr.sb_message_file_style
) : GroupChannelMessageView(context, attrs, defStyle) {
    private var binding: SbViewOtherFileMessageComponentBinding? = null
    override fun getBinding(): SbViewOtherFileMessageComponentBinding {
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
                R.layout.sb_view_other_file_message_component,
                this,
                true
            )
//            val timeAppearance = a.getResourceId(
//                R.styleable.MessageView_File_sb_message_time_text_appearance,
//                R.style.SendbirdCaption4OnLight03
//            )
//            val nicknameAppearance = a.getResourceId(
//                R.styleable.MessageView_File_sb_message_sender_name_text_appearance,
//                R.style.SendbirdCaption1OnLight02
//            )
//            val messageAppearance = a.getResourceId(
//                R.styleable.MessageView_File_sb_message_other_text_appearance,
//                R.style.SendbirdBody3OnLight01
//            )
//            val messageBackground = a.getResourceId(
//                R.styleable.MessageView_File_sb_message_other_background,
//                R.drawable.sb_shape_chat_bubble
//            )
//            val messageBackgroundTint = a.getResourceId(
//                R.styleable.MessageView_File_sb_message_other_background_tint,
//                R.color.sb_message_other_tint_light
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
//            binding.tvFileName.setTextAppearance(context, messageAppearance)
//            binding.tvFileName.paintFlags =
//                binding.tvFileName.paintFlags or Paint.UNDERLINE_TEXT_FLAG
//            binding.contentPanelWithReactions.background =
//                DrawableUtils.setTintList(getContext(), messageBackground, messageBackgroundTint)
//            binding.emojiReactionListBackground.setBackgroundResource(emojiReactionListBackground)
//            binding.tvSentAt.setTextAppearance(context, timeAppearance)
//            binding.tvNickname.setTextAppearance(context, nicknameAppearance)
        } finally {
            a.recycle()
        }
    }

    override fun drawMessage(message: RoomChatMessage) {
        if(message.isPreviousMine){
            binding!!.userImage.visibility = View.INVISIBLE
            binding!!.userName.visibility = View.GONE
            binding!!.timeStamp.visibility = View.GONE
            val layoutParams =   binding!!.messageParentView.layoutParams as FrameLayout.LayoutParams
            layoutParams.topMargin = MessageCommonUtil.dpFormat(context,4)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                binding!!.fileViewContainer.background = context.getDrawable(R.drawable.background_rounded_corner_10dp_gray_black)
            }
        }else{
            binding!!.userImage.visibility = View.VISIBLE
            binding!!.userName.visibility = View.VISIBLE
            binding!!.timeStamp.visibility = View.VISIBLE
            val layoutParams =   binding!!.messageParentView.layoutParams as FrameLayout.LayoutParams
            layoutParams.topMargin = MessageCommonUtil.dpFormat(context,12)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                binding!!.fileViewContainer.background = context.getDrawable(R.drawable.chat_bubble_background_grey_black)
            }
        }
        Glide.with(binding!!.userImage.context).load(message.profilePic)
            .transform(CenterCrop(), RoundedCorners(56))
            .error(
                Glide.with(binding!!.userImage.context).load(R.drawable.ic_placeholder_room_club)
                    .transform(CenterCrop(), RoundedCorners(56))
            )
            .into(binding!!.userImage)



//        binding?.userName?.text = message.sender
        MessageCommonUtil.getUserDisplayName(context,message.role,message.sender,binding?.userName!!)

        binding?.timeStamp?.text = DateTimeUtil.getChatMessageTimeStamp(message.clientTimestamp)
        if(!message.deleted)
        TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
            ?.getFileMessageData(
                message.roomId,
                message.clubId,
                message.objectKey,
                fileDataValueEventListener
            )

        // don't show download sign for my own message.
        if (message.senderId == Prefs.getString(Constants.USER_ID))
            binding?.icDownloadFile?.visibility = View.INVISIBLE
        else
            binding?.icDownloadFile?.visibility = View.VISIBLE

        when (message.status) {
            MessageStatus.SENDING.value -> {
                binding?.pbFileLoading?.visibility = View.VISIBLE
            }
            MessageStatus.SUCCESS.value -> {
                binding?.pbFileLoading?.visibility = View.GONE
            }
            MessageStatus.FAILED.value->{
                binding?.pbFileLoading?.visibility = View.GONE
                binding?.icDownloadFile?.visibility = View.GONE
                binding!!.tvRetry.visibility = View.VISIBLE

//                binding?.dot?.visibility = View.GONE
            }
        }

        if (message.senderId != Prefs.getString(Constants.USER_ID)) {
            when (message.download?.downloadState) {
                DownloadState.DOWNLOADING.value -> {
                    binding?.pbFileLoading?.visibility = View.VISIBLE
                    binding?.icDownloadFile?.visibility = View.INVISIBLE
                }
                DownloadState.DOWNLOADED.value -> {
                    binding?.pbFileLoading?.visibility = View.GONE
                    binding?.icDownloadFile?.visibility = View.GONE
                }
                else -> {
                    binding?.pbFileLoading?.visibility = View.GONE
                }
            }
        }


        if (message.deleted) {
            binding!!.message.text = binding!!.message.context.getString(R.string.message_deleted)
            binding!!.message.visibility = View.VISIBLE
            binding!!.fileViewContainer.visibility = View.GONE
        } else {
            binding!!.message.visibility = View.GONE
            binding!!.fileViewContainer.visibility = View.VISIBLE
        }
        binding!!.rvEmojiReactionList.visibility = if(message?.reactions != null ) View.VISIBLE else View.GONE

    }

    private val fileDataValueEventListener: ValueEventListener = object : ValueEventListener {
        override fun onDataChange(snapshot: DataSnapshot) {
            try {
                val data: FileChatMessageData? =
                    snapshot.getValue(FileChatMessageData::class.java)
                binding?.fileMimeType?.text = FileUtil.humanReadableMimeType(data?.mimeType ?: "")
                binding?.fileSize?.text =
                    FileUtil.humanReadableByteCountBin(data?.fileSize?.toLong() ?: 0L)
                binding?.tvFile?.text = data?.fileName
                binding?.icFile?.setImageDrawable(
                    FileUtil.getfileThumbnail(
                        data?.mimeType ?: "",
                        context
                    )
                )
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