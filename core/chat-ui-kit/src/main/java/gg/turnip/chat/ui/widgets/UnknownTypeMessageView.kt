package gg.turnip.chat.ui.widgets

import android.content.Context
import android.graphics.drawable.Drawable
import android.os.Looper
import android.util.AttributeSet
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import androidx.databinding.DataBindingUtil
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import gg.turnip.chat.ui.R
import gg.turnip.chat.ui.data.RoomChatMessage
import gg.turnip.chat.ui.databinding.SbViewUnknowMessageComponentBinding
import gg.turnip.chat.util.DateTimeUtil
import gg.turnip.platform.TurnipPlatformApiImpl
import gg.turnip.realtime.TurnipRealTimeApi
import gg.turnip.realtime.firebaseDatabase.data.ImageChatMessageData
import gg.turnip.realtime.firebaseDatabase.data.MessageStatus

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