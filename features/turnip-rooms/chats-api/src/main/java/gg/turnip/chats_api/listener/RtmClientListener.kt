package gg.turnip.chats_api.listener

import android.util.Log
import io.agora.rtm.*
import io.agora.rtm.RtmClientListener

class RtmClientListener : RtmClientListener {
    private val LOG_TAG = "AGORA_DISCUSSION_SDK"

    override fun onConnectionStateChanged(p0: Int, p1: Int) {
        Log.d(LOG_TAG,"RtmClientListener Connection State $p0 , $p1")
    }

    override fun onMessageReceived(p0: RtmMessage?, p1: String?) {
        Log.d(LOG_TAG,"RtmClientListener Message Received $p0 , $p1")
    }

    override fun onImageMessageReceivedFromPeer(p0: RtmImageMessage?, p1: String?) {
    }

    override fun onFileMessageReceivedFromPeer(p0: RtmFileMessage?, p1: String?) {
    }

    override fun onMediaUploadingProgress(p0: RtmMediaOperationProgress?, p1: Long) {
    }

    override fun onMediaDownloadingProgress(p0: RtmMediaOperationProgress?, p1: Long) {
    }

    override fun onTokenExpired() {
    }

    override fun onPeersOnlineStatusChanged(p0: MutableMap<String, Int>?) {
    }
}