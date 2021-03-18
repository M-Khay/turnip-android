package gg.turnip.chats_api

import android.content.Context
import android.util.Log
import com.google.gson.Gson
import gg.turnip.chats_api.data.Message
import gg.turnip.chats_api.data.RtmMessageBean
import gg.turnip.chats_api.data.UserInfo
import gg.turnip.chats_api.listener.*
import gg.turnip.chats_api.listener.RtmChannelListener
import gg.turnip.chats_api.listener.RtmClientListener
import io.agora.rtm.*


const val APP_ID = "827ae7f1d13b438c8e3ba51d5db386ba"

class ChatsManager(context: Context, val chatsApiListener: ChatsApiListener, val agoraUid: String) :
    ChatsManagerApi {

    private val LOG_TAG = "AGORA_DISCUSSION_SDK"

    private val mRtmClientListener = RtmClientListener()
    private var mRtmChannelListener: RtmChannelListener? = null
    private val mRtmClient: RtmClient
    private var mRtmChannel: RtmChannel? = null
    private var mIsChannelJoined = false
    private var mIsLoggedIn = false


    private var mUserInfo: UserInfo? = null

    init {
        try {
            mRtmClient = RtmClient.createInstance(context, APP_ID, mRtmClientListener)

            mRtmChannelListener = RtmChannelListener(chatsApiListener, this)

        } catch (e: Exception) {
            Log.d(LOG_TAG, "RTM SDK initialization fatal error!")
            throw RuntimeException("You need to check the RTM initialization process.")
        }

    }

    override fun loginAndJoinChannel(channelName: String, rtmToken: String) {
        if (mIsLoggedIn) {
            joinChannel(channelName)
        } else {
            mRtmClient.login(rtmToken, agoraUid, object : ResultCallback<Void?> {
                override fun onSuccess(responseInfo: Void?) {
                    Log.i(LOG_TAG, "login success")
                    mIsLoggedIn = true
                    joinChannel(channelName)
                }

                override fun onFailure(errorInfo: ErrorInfo) {
                    Log.i(LOG_TAG, "login failed: " + errorInfo.errorDescription)
                }
            })
        }
    }

    private fun joinChannel(channelName: String) {
        // step 1: Create a channel
        if (mIsChannelJoined) {
            leaveAndReleaseChannel()
            chatsApiListener.clearLastChannelChats()
        }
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
                    mIsChannelJoined = true
                }

                override fun onFailure(errorInfo: ErrorInfo) {
                    Log.e(LOG_TAG, "join channel failed")
                }
            })
        }
    }

    override fun setUserAttributes(firstName: String, lastName: String, profilePicUrl: String) {
        mUserInfo = UserInfo(firstName, lastName, profilePicUrl, agoraUid = agoraUid)
        val mUserAttribute = mutableListOf<RtmAttribute>()
        mUserAttribute.add(RtmAttribute("first_name", firstName))
        mUserAttribute.add(RtmAttribute("last_name", lastName))
        mUserAttribute.add(RtmAttribute("profile_pic_url", profilePicUrl))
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
            mIsChannelJoined = false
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
        val rtmMessageBean = RtmMessageBean(mUserInfo, message)

        rtmMessage.rawMessage = Gson().toJson(rtmMessageBean).toByteArray()
        mRtmChannel?.sendMessage(rtmMessage, object : ResultCallback<Void?> {
            override fun onSuccess(aVoid: Void?) {
                Log.e(LOG_TAG, "Message Sent Successfully")
                // if required to handle error case, send update to RoomService regarding the send message status
            }

            override fun onFailure(errorInfo: ErrorInfo) {
                // if required to handle error case, send update to RoomService regarding the send message status
                // refer to RtmStatusCode.ChannelMessageState for the message state
                Log.e(LOG_TAG, "Message Sending Failed ${errorInfo.errorDescription}")
            }
        })
    }

    override fun getUserAttributes(): UserInfo? {
        return mUserInfo
    }


}