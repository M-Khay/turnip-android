package gg.turnip.chat.ui.widgets

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import com.bumptech.glide.Glide
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import gg.turnip.chat.ui.data.RoomChatMessage
import gg.turnip.chat.ui.databinding.SbViewReplyToChatMessageBinding
import gg.turnip.chat.ui.util.FileUtil
import gg.turnip.chat.ui.viewholder.MessageType
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.realtime.TurnipRealTimeApi
import gg.turnip.realtime.firebaseDatabase.data.FileChatMessageData
import gg.turnip.realtime.firebaseDatabase.data.ImageChatMessageData
import gg.turnip.realtime.firebaseDatabase.data.VideoChatMessageData

class ReplyToChatMessageView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private var binding: SbViewReplyToChatMessageBinding =  SbViewReplyToChatMessageBinding.inflate(LayoutInflater.from(getContext()),this, true)
    fun getBinding(): SbViewReplyToChatMessageBinding {
        return binding
    }

    private val fileDataValueEventListener: ValueEventListener = object : ValueEventListener {
        override fun onDataChange(snapshot: DataSnapshot) {
            try {

                val data: FileChatMessageData? =
                    snapshot.getValue(FileChatMessageData::class.java)
                binding?.run {

                    thumbnail.visibility = View.VISIBLE
                    thumbnail.setImageDrawable(
                        FileUtil.getfileThumbnail(
                            data?.mimeType ?: "",
                            context
                        )
                    )
                    messageText.text = "${messageText.text} ${data?.fileName} \u2022 ${FileUtil.humanReadableByteCountBin(data?.fileSize?.toLong() ?: 0L)}"
                }

            } catch (e: Exception) {

            }
        }

        override fun onCancelled(error: DatabaseError) {
        }
    }

    private val imageDataValueEventListener: ValueEventListener = object : ValueEventListener {
        override fun onDataChange(snapshot: DataSnapshot) {
            try {
                val data: ImageChatMessageData? =
                    snapshot.getValue(ImageChatMessageData::class.java)


                if (context.isValidContextForGlide()) {
                    binding?.run {
                        thumbnail.visibility = View.VISIBLE
                        Glide.with(context).load(data?.thumbnailUrl?.split("?")?.get(0))
                            .into(thumbnail)
                    }
                }
            } catch (e: Exception) {

            }
        }

        override fun onCancelled(error: DatabaseError) {
        }
    }

    private val videoDataValueEventListener: ValueEventListener = object : ValueEventListener {
        override fun onDataChange(snapshot: DataSnapshot) {
            try {
                val data: VideoChatMessageData? =
                    snapshot.getValue(VideoChatMessageData::class.java)

                binding?.run {
                    thumbnail.visibility = View.VISIBLE
                    Glide.with(context).load(data?.thumbnailUrl?.split("?")?.get(0))
                        .into(thumbnail)
                }
            } catch (e: Exception) {

            }
        }

        override fun onCancelled(error: DatabaseError) {
        }
    }

    fun drawPreview(message: RoomChatMessage) {
        fetchMediaData(message)

        binding.run {
            //Reset
            thumbnail.visibility = View.GONE

            userName.text = getReplyToUserName(message)
            messageText.text = getMessageText(message)
        }
    }

    private fun fetchMediaData(message: RoomChatMessage) {
        if (!message.deleted)

            when (MessageType.from(message.type)) {
                MessageType.VIEW_TYPE_FILE_MESSAGE_IMAGE_OTHER_WITH_REPLY,
                MessageType.VIEW_TYPE_FILE_MESSAGE_IMAGE_OTHER,
                MessageType.VIEW_TYPE_FILE_MESSAGE_IMAGE_ME-> {
                    TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
                        ?.getImageMessageData(
                            message.roomId,
                            message.clubId,
                            message.objectKey,
                            imageDataValueEventListener
                        )
                }
                MessageType.VIEW_TYPE_FILE_MESSAGE_VIDEO_OTHER_WITH_REPLY,
                MessageType.VIEW_TYPE_FILE_MESSAGE_VIDEO_OTHER,
                MessageType.VIEW_TYPE_FILE_MESSAGE_VIDEO_ME-> {
                    TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
                        ?.getVideoFileMessageData(
                            message.roomId,
                            message.clubId,
                            message.objectKey,
                            videoDataValueEventListener
                        )
                }
                MessageType.VIEW_TYPE_FILE_MESSAGE_OTHER_WITH_REPLY,
                MessageType.VIEW_TYPE_FILE_MESSAGE_OTHER,
                MessageType.VIEW_TYPE_FILE_MESSAGE_ME -> {
                    TurnipPlatformApiImpl.getApp().getAPI(TurnipRealTimeApi::class.java)
                        ?.getFileMessageData(
                            message.roomId,
                            message.clubId,
                            message.objectKey,
                            fileDataValueEventListener
                        )
                }

                else -> {}
            }
    }

    private fun getMessageText(message: RoomChatMessage): String {
        var messageText =
            message.message.takeIf { it.isNotEmpty() } ?: when (MessageType.from(message.type)) {
                MessageType.VIEW_TYPE_FILE_MESSAGE_IMAGE_OTHER,
                MessageType.VIEW_TYPE_FILE_MESSAGE_IMAGE_ME -> "Photo"
                MessageType.VIEW_TYPE_FILE_MESSAGE_VIDEO_OTHER,
                MessageType.VIEW_TYPE_FILE_MESSAGE_VIDEO_ME -> "Video"
                MessageType.VIEW_TYPE_FILE_MESSAGE_OTHER,
                MessageType.VIEW_TYPE_FILE_MESSAGE_ME -> {
                    "File"
                }
                else -> ""
            }
        val prefix = when (MessageType.from(message.type)) {
            MessageType.VIEW_TYPE_FILE_MESSAGE_IMAGE_OTHER,
            MessageType.VIEW_TYPE_FILE_MESSAGE_IMAGE_ME -> "\uD83D\uDCF8"
            MessageType.VIEW_TYPE_FILE_MESSAGE_VIDEO_OTHER,
            MessageType.VIEW_TYPE_FILE_MESSAGE_VIDEO_ME -> "\uD83D\uDCF9"
            else -> ""
        }

        return "$prefix $messageText"
    }

    private fun getReplyToUserName(message: RoomChatMessage): String {
        return "Replying to ${message.sender.split(" ")[0]}"
    }
}
/*

@BindingAdapter("message")
fun ReplyToChatMessageView.drawMessageWithChannel( message: RoomChatMessage?) {
    message?.let { drawPreview(it) }
}*/
