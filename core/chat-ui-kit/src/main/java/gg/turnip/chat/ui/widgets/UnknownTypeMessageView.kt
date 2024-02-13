package gg.turnip.chat.ui.widgets

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.databinding.DataBindingUtil
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import gg.turnip.chat.ui.R
import gg.turnip.chat.ui.data.RoomChatMessage
import gg.turnip.chat.ui.databinding.SbViewUnknowMessageComponentBinding
import gg.turnip.chat.util.DateTimeUtil

class UnknownTypeMessageView @JvmOverloads constructor(
        context: Context,
        attrs: AttributeSet? = null,
        defStyle: Int = R.attr.sb_message_user_style
    ) : GroupChannelMessageView(context, attrs, defStyle) {
        private var binding: SbViewUnknowMessageComponentBinding? = null
        override fun getBinding(): SbViewUnknowMessageComponentBinding {
            return binding!!
        }

        override fun getLayout(): View {
            return binding!!.getRoot()
        }

        private fun init(context: Context, attrs: AttributeSet?, defStyle: Int) {
            binding = DataBindingUtil.inflate(
                LayoutInflater.from(getContext()),
                R.layout.sb_view_unknow_message_component,
                this,
                true
            )
        }

        override fun drawMessage(message: RoomChatMessage, replyToMessage: RoomChatMessage?) {
            binding!!.userName.text = message.sender
            Glide.with(binding!!.userImage.context).load(message.profilePic)
                .transform(CenterCrop(), RoundedCorners(40))
                .error(
                    Glide.with(binding!!.userImage.context)
                        .load(R.drawable.ic_placeholder_room_club)
                        .transform(CenterCrop(), RoundedCorners(40))
                )
                .into(binding!!.userImage)
            binding!!.message.text = "Unsupported Message.\n \nPlease update your app to view message.\nhttps://play.google.com/store/apps/details?id=gg.turnip.android"
            binding!!.timeStamp.text = DateTimeUtil.getChatMessageTimeStamp(message.clientTimestamp)

        }


        init {
            init(context, attrs, defStyle)
        }
    }