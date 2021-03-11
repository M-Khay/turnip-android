package gg.turnip.chats_api

import android.content.Context
import android.util.Log
import gg.turnip.chats_api.listener.*
import gg.turnip.chats_api.listener.RtmChannelListener
import gg.turnip.chats_api.listener.RtmClientListener
import io.agora.rtm.*


const val APP_ID = "27fa776e5aa04c099f243faa9bfbb148"

class ChatsManager(context: Context,  chatsApiListener: ChatsApiListener, userId:String) :
    ChatsManagerApi {

    private val LOG_TAG = "AGORA_DISCUSSION_SDK"

    private val mRtmClientListener = RtmClientListener()
    private var mRtmChannelListener: RtmChannelListener? = null
    private val mRtmClient: RtmClient
    private var mRtmChannel: RtmChannel? = null

    private var mUserAttribute = mutableListOf<RtmAttribute>()

    init {
        try {
            mRtmClient = RtmClient.createInstance(context, APP_ID, mRtmClientListener)
            mRtmClient.login(null, userId, object : ResultCallback<Void?> {
                override fun onSuccess(responseInfo: Void?) {
                    Log.i(LOG_TAG, "login success")
                }

                override fun onFailure(errorInfo: ErrorInfo) {
                    Log.i(LOG_TAG, "login failed: " + errorInfo.errorDescription)
                }
            })
            mRtmChannelListener = RtmChannelListener(chatsApiListener, mRtmClient)

        } catch (e: Exception) {
            Log.d(LOG_TAG, "RTM SDK initialization fatal error!")
            throw RuntimeException("You need to check the RTM initialization process.")
        }

    }

    override fun loginAndJoinChannel(channelName: String, authToken: String) {
        // step 1: Create a channel
        mRtmChannel = mRtmClient.createChannel(channelName, mRtmChannelListener)
        // TODO remove null check
        if (mRtmChannel == null) {
            Log.e(LOG_TAG, "Create channel failed : $mRtmChannel")
            return
        }
        mRtmChannel?.let {
            Log.e(LOG_TAG, "Channel Created Successfully : $mRtmChannel")
            // step 2: join the channel
            it.join(object : ResultCallback<Void?> {
                override fun onSuccess(responseInfo: Void?) {
                    Log.i(LOG_TAG, "join channel success")
                }

                override fun onFailure(errorInfo: ErrorInfo) {
                    Log.e(LOG_TAG, "join channel failed")
                }
            })
        }
    }

    fun setUserAttributes(userName: String, profilePicUrl: String) {
        mUserAttribute.add(RtmAttribute("NAME", userName))
        mUserAttribute.add(
            RtmAttribute(
                "thumbnail",
                profilePicUrl
            )
        )
        mRtmClient.setLocalUserAttributes(mUserAttribute, object : ResultCallback<Void> {
            override fun onSuccess(p0: Void?) {
                Log.i(LOG_TAG, "Set Local User Attribute Success")
            }


            override fun onFailure(p0: ErrorInfo?) {
                Log.i(LOG_TAG, "Set Local User Attribute Error ${p0?.errorDescription}")

            }


        })
    }

    /**
     * API CALL: leave and release channel
     */
    override fun leaveAndReleaseChannel() {
        if (mRtmChannel != null) {
            mRtmChannel!!.leave(null)
            mRtmChannel!!.release()
            mRtmChannel = null
        }
    }

    /**
     * API CALL: send message to a channel
     */
    override fun sendChannelMessage(message: Message) {
        val rtmMessage = mRtmClient.createMessage()
        rtmMessage.text = message.text
        mRtmChannel?.sendMessage(rtmMessage, object : ResultCallback<Void?> {
            override fun onSuccess(aVoid: Void?) {
                Log.e(LOG_TAG, "Message Sent Successfully")
                // if required to handle error case, send update to RoomService regarding the send message status
            }

            override fun onFailure(errorInfo: ErrorInfo) {
                // if required to handle error case, send update to RoomService regarding the send message status
                // refer to RtmStatusCode.ChannelMessageState for the message state
                val errorCode = errorInfo.errorCode
                Log.e(LOG_TAG, "Message Sending Failed ${errorInfo.errorDescription}")
            }
        })
    }

    override fun getUserAttributes(): UserInfo? {
        if (mUserAttribute.size > 2)
            return UserInfo(mUserAttribute[0].value, mUserAttribute[1].value)
        return null
    }


}