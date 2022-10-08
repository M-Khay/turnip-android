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
        } finally {
            a.recycle()
        }
    }

    override fun drawMessage(message: RoomChatMessage, replyToMessage: RoomChatMessage?) {
    }

    init {
        init(context, attrs, defStyle)
    }
}