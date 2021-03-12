package gg.turnip.chats_api.listener

import android.util.Log
import com.google.gson.Gson
import gg.turnip.chats_api.ChatsManager
import io.agora.rtm.*
import io.agora.rtm.RtmChannelListener

class RtmChannelListener(val chatsApiListener: ChatsApiListener, val chatsManager: ChatsManager) : RtmChannelListener {
    private val LOG_TAG = "AGORA_DISCUSSION_SDK"

    override fun onMemberCountUpdated(p0: Int) {
        Log.d(LOG_TAG,"RtmChannelListener Connection State $p0 ")
    }

    override fun onAttributesUpdated(p0: MutableList<RtmChannelAttribute>?) {
    }

    override fun onMessageReceived(p0: RtmMessage?, p1: RtmChannelMember?) {
            Log.d(LOG_TAG,"getUserAttributeCalled : ${p1?.userId}")
        val timeStamp = p0?.serverReceivedTs
        val receivedMessage = p0?.rawMessage?.let { String(it) }
        val rtmMessageBean = Gson().fromJson<RtmMessageBean>(receivedMessage, RtmMessageBean::class.java)
        chatsApiListener.onChatMessageReceived(rtmMessageBean.message, rtmMessageBean.userInfo)

        Log.d(LOG_TAG,"RtmChannelListener onMessageReceived State ${p0?.text} , $p1")
    }

    override fun onImageMessageReceived(p0: RtmImageMessage?, p1: RtmChannelMember?) {
    }

    override fun onFileMessageReceived(p0: RtmFileMessage?, p1: RtmChannelMember?) {
    }

    override fun onMemberJoined(p0: RtmChannelMember?) {
    }

    override fun onMemberLeft(p0: RtmChannelMember?) {
    }
}