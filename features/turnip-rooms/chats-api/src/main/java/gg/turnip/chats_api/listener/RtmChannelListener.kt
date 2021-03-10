package gg.turnip.chats_api.listener

import android.util.Log
import io.agora.rtm.*
import io.agora.rtm.RtmChannelListener

class RtmChannelListener(val chatsApiListener: ChatsApiListener, val mRtmClient: RtmClient) : RtmChannelListener {
    private val LOG_TAG = "AGORA_DISCUSSION_SDK"

    override fun onMemberCountUpdated(p0: Int) {
        Log.d(LOG_TAG,"RtmChannelListener Connection State $p0 ")
    }

    override fun onAttributesUpdated(p0: MutableList<RtmChannelAttribute>?) {
    }

    override fun onMessageReceived(p0: RtmMessage?, p1: RtmChannelMember?) {
        val receivedMessage = p0
            Log.d(LOG_TAG,"getUserAttributeCalled : ${p1?.userId}")
        val timeStamp = p0?.serverReceivedTs
        mRtmClient.getUserAttributes(p1?.userId, object : ResultCallback<List<RtmAttribute>> {

            override fun onSuccess(p0: List<RtmAttribute>?) {
                var userInfo : UserInfo? = null
                p0?.let {
                    userInfo =  UserInfo(p0[0].value,p0[1].value)
                }
                Log.d(LOG_TAG,"UserInfo :  $userInfo")
                chatsApiListener.onChatMessageReceived(Message(receivedMessage?.text), userInfo )
            }

            override fun onFailure(p0: ErrorInfo?) {
                Log.d(LOG_TAG,"Error Description :  ${p0?.errorDescription}")
            }
        })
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