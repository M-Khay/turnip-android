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
        binding = DataBindingUtil.inflate(
            LayoutInflater.from(getContext()),
            R.layout.sb_view_my_file_image_message_component,
            this,
            true
        )
    }

    override fun drawMessage(message: RoomChatMessage, replyToMessage: RoomChatMessage?) {
    }

    init {
        init(context, attrs, defStyle)
    }
}