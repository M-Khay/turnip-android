package com.turnip.rooms_api

import android.content.Context
import android.util.Log
import androidx.lifecycle.MutableLiveData
import com.turnip.rooms_api.audio.RecordThread
import com.turnip.rooms_api.audio.RecordThread.Companion.DEFAULT_CHANNEL_COUNT
import com.turnip.rooms_api.audio.RecordThread.Companion.DEFAULT_SAMPLE_RATE
import com.turnip.rooms_api.handler.AgoraEventHandler
import com.turnip.rooms_api.handler.EventHandler
import com.turnip.rooms_api.listener.RoomAPIListener
import com.turnip.rooms_api.util.PCMDataFileWriter
import io.agora.rtc.Constants.*
import io.agora.rtc.IAudioFrameObserver
import io.agora.rtc.IRtcEngineEventHandler
import io.agora.rtc.RtcEngine
import java.util.*

const val APP_ID = "0192de18ed5449848a2e407a38749122"
const val SOUND_OUTPUT_LEVEL = 125

class RoomManager(private val context: Context, private val roomAPIListener: RoomAPIListener?) :
    EventHandler {

    private var mRtcEngine: RtcEngine? = null
    private val mHandler = AgoraEventHandler()

    private var mSpeakerOn: Boolean = true
    private var mMicOn: Boolean = true
    private var mRemoteAudioOn: Boolean = true
    private var mIsChannelJoined = false
    private val userAudioState = hashMapOf<Int, Boolean>()
    private val userAudioVolume = hashMapOf<Int, Int>()
    private var mUID = 0
    private val leaveChannelQueue : Queue<String> = LinkedList<String>()
    private lateinit var mChannelKey : String
    private val mPlaybackAudio : MutableLiveData<ByteArray?> = MutableLiveData()
    private val mByteQueue : Queue<ByteArray> = LinkedList<ByteArray>()
    private var mRecorderThread : RecordThread? = null

    private val fileWriter = PCMDataFileWriter(context, "room")

    init {
        try {
            mRtcEngine = RtcEngine.create(context, APP_ID, mHandler)
            mRtcEngine?.setChannelProfile(CHANNEL_PROFILE_LIVE_BROADCASTING)
            mRtcEngine?.adjustPlaybackSignalVolume(SOUND_OUTPUT_LEVEL)
            mRtcEngine?.setDefaultAudioRoutetoSpeakerphone(true)
            /*
              Enables the onAudioVolumeIndication callback at a set time interval to report on which
              users are speaking and the speakers' volume.
              Once this method is enabled, the SDK returns the volume indication in the
              onAudioVolumeIndication callback at the set time interval, regardless of whether any user
              is speaking in the channel.
            */
            mRtcEngine?.enableAudioVolumeIndication(300, 3, true) // 200 ms
            //mRtcEngine?.setAudioProfile(AudioProfile.MUSIC_STANDARD_STEREO.ordinal,AudioScenario.GAME_STREAMING.ordinal)

            registerEventHandler(this)
//            mRtcEngine?.setRecordingAudioFrameParameters(DEFAULT_SAMPLE_RATE, DEFAULT_CHANNEL_COUNT, RAW_AUDIO_FRAME_OP_MODE_READ_ONLY, 2048)
//            mRtcEngine?.setPlaybackAudioFrameParameters(DEFAULT_SAMPLE_RATE, DEFAULT_CHANNEL_COUNT, RAW_AUDIO_FRAME_OP_MODE_READ_ONLY, 2048)

            //mRtcEngine?.setExternalAudioSink(true, SAMPLE_RATE_AUDIO, 2)

            mRtcEngine?.setExternalAudioSource(true, DEFAULT_SAMPLE_RATE, DEFAULT_CHANNEL_COUNT)
            mRtcEngine?.setMixedAudioFrameParameters(DEFAULT_SAMPLE_RATE, 2048)


            mRecorderThread = RecordThread(mRtcEngine!!)

            mRtcEngine?.registerAudioFrameObserver(object : IAudioFrameObserver {

                override fun onRecordFrame(
                    bytes: ByteArray,
                    numOfSamples: Int,
                    bytesPerSample: Int,
                    channels: Int,
                    samplesPerSec: Int
                ): Boolean {

                    bytes.let {
                        fileWriter.write(it)

                    }

                    Log.d(TAG, "onRecordFrame: ")
                    //localAudioQueue.offer(bytes)
                    //fileWriter.write(byteArray = bytes)
/*                    if (mByteBuffer.position() > 4096 * 3) {
                        mByteBuffer.clear()
                    }
                    mByteBuffer.put(bytes)*/

/*                    Log.d(
                        TAG,
                        "onRecordFrame: bytes ${bytes.size} numOfSamples $numOfSamples bytesPerSample" +
                                " $bytesPerSample channels $channels samplesPerSec $samplesPerSec"
                    )*/
                    return true
                }

                override fun onPlaybackFrame(
                    bytes: ByteArray,
                    numOfSamples: Int,
                    bytesPerSample: Int,
                    channels: Int,
                    samplesPerSec: Int
                ): Boolean {
                    Log.d(TAG, "onPlaybackFrame: ")
/*                    val local = localAudioQueue.poll()
                    if (local != null) {
                        fileWriter.write(AudioUtil.mixBuffers(bytes,localAudioQueue.poll(),1.0))
                    } else {
                        fileWriter.write(bytes)
                    }*/
                    return true
                }

                override fun onPlaybackFrameBeforeMixing(
                    samples: ByteArray?,
                    numOfSamples: Int,
                    bytesPerSample: Int,
                    channels: Int,
                    samplesPerSec: Int,
                    uid: Int
                ): Boolean {
                    return true
                }

                override fun onMixedFrame(
                    samples: ByteArray?,
                    numOfSamples: Int,
                    bytesPerSample: Int,
                    channels: Int,
                    samplesPerSec: Int
                ): Boolean {



                    if (mByteQueue.size > 10) {
                        Log.d(TAG, "onRecordFrame: Queue cleared")
                        mByteQueue.clear()
                    }
                    if (mMicOn || isRemoteAudioOn()) {
                        mByteQueue.offer(samples)
                    }

                    Log.d(
                        TAG,
                        "onPlaybackFrame: bytes ${samples?.size} numOfSamples $numOfSamples bytesPerSample" +
                                " $bytesPerSample channels $channels samplesPerSec $samplesPerSec"
                    )
                    return true
                }

                override fun isMultipleChannelFrameWanted(): Boolean {
                    return true
                }

                override fun onPlaybackFrameBeforeMixingEx(
                    samples: ByteArray?,
                    numOfSamples: Int,
                    bytesPerSample: Int,
                    channels: Int,
                    samplesPerSec: Int,
                    uid: Int,
                    channelId: String?
                ): Boolean {
                    samples?.let {
                        fileWriter.write(it)
                    }
                    return true
                }

            })
            // mRtcEngine?.setLogFile(FileUtil.initializeLogFile(this))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun joinChannel(channelKey: String, token: String, uid: Int) {
        mRtcEngine?.setClientRole(CLIENT_ROLE_BROADCASTER)
        // Notify the Rtc Engine that we want to use external
        // audio sources, instead of creating a recorder inside
        // the engine.
        // This must be called before joining a channel. So
        // there must be a way to obtain the recording
        // parameters globally.
        // Here we take the default recording configuration
        // as an example. Developers should implement the
        // mechanism of their own.
/*        mRtcEngine?.setExternalAudioSource(
            true,
            SAMPLE_RATE,
            CHANNEL_COUNT
        )*/
        if (mIsChannelJoined) {
            initiateLeaveChannel(mChannelKey)
        }
        mChannelKey = channelKey
        mUID = uid
        mRtcEngine?.joinChannel(token, channelKey, null, mUID)
    }

    fun leaveChannel() {
        if (mIsChannelJoined) {
            initiateLeaveChannel(mChannelKey)
        } else {
            roomAPIListener?.onLeaveChannel(0, null)
        }
    }

    private fun initiateLeaveChannel(channelToLeave: String) {
        leaveChannelQueue.offer(channelToLeave)
        mRtcEngine?.leaveChannel()
    }

    fun isSpeakerEnabled(): Boolean = mSpeakerOn

    fun isMicEnabled(): Boolean = mMicOn

    fun isRemoteAudioOn() = mRemoteAudioOn

    fun setAudioSourceToEarpiece() {
        Log.d(TAG, "muteAudio: ")
        mSpeakerOn = false
        mRemoteAudioOn = true
        mRtcEngine?.adjustPlaybackSignalVolume(SOUND_OUTPUT_LEVEL)
        mRtcEngine?.setEnableSpeakerphone(false)
        roomAPIListener?.onAudioSpeakerStateChanged()
    }

    fun setAudioSourceToSpeaker() {
        Log.d(TAG, "unMuteAudio: ")
        mSpeakerOn = true
        mRemoteAudioOn = true
        mRtcEngine?.adjustPlaybackSignalVolume(SOUND_OUTPUT_LEVEL)
        mRtcEngine?.setEnableSpeakerphone(true)
        roomAPIListener?.onAudioSpeakerStateChanged()
    }

    fun muteRemoteAudio() {
        Log.d(TAG, "muteRemoteAudio: ")
        mRemoteAudioOn = false
        //mRtcEngine?.muteAllRemoteAudioStreams(true)
        mRtcEngine?.adjustPlaybackSignalVolume(0)
        roomAPIListener?.onAudioSpeakerStateChanged()
    }

    fun unMuteRemoteAudio() {
        Log.d(TAG, "muteRemoteAudio: ")
        mRemoteAudioOn = true
        //mRtcEngine?.muteAllRemoteAudioStreams(false)
        mRtcEngine?.adjustPlaybackSignalVolume(SOUND_OUTPUT_LEVEL)
        roomAPIListener?.onAudioSpeakerStateChanged()
    }

    fun muteMic() {
        Log.d(TAG, "muteMic: ")
        mMicOn = false
        mRtcEngine?.muteLocalAudioStream(true)
        userAudioState[mUID] = true
        roomAPIListener?.onAudioSpeakerStateChanged()
    }

    fun unMuteMic() {
        Log.d(TAG, "unMuteMic: ")
        mMicOn = true
        userAudioState[mUID] = false
        mRtcEngine?.muteLocalAudioStream(false)
        roomAPIListener?.onAudioSpeakerStateChanged()
    }

    private fun registerEventHandler(handler: EventHandler?) {
        mHandler.addHandler(handler)
    }

    private fun removeEventHandler(handler: EventHandler?) {
        mHandler.removeHandler(handler)
    }

    fun onTerminate() {
        fileWriter.close()
        removeEventHandler(this)
        mRecorderThread?.stopRecording()
        RtcEngine.destroy()
    }

    override fun onLeaveChannel(stats: IRtcEngineEventHandler.RtcStats?) {
        mIsChannelJoined = false
        val leftChannel = leaveChannelQueue.poll()
        Log.d(TAG, "onLeaveChannel: $leftChannel")
        roomAPIListener?.onLeaveChannel(stats?.totalDuration ?: -1, leftChannel)
    }


    override fun onJoinChannelSuccess(channel: String?, uid: Int, elapsed: Int) {
        mMicOn = true
        mSpeakerOn = true
        Log.d(TAG, "onJoinChannelSuccess: ")
        mIsChannelJoined = true
        roomAPIListener?.onChannelJoinSuccess("channel: $channel elapsed Time: $elapsed:")
        mRecorderThread?.start()
    }

    override fun onUserOffline(uid: Int, reason: Int) {
        Log.d(TAG, "onUserOffline: ")
        val reasonForOffline = when (reason) {
            0 -> "USER_OFFLINE_QUIT"
            1 -> "USER_OFFLINE_DROPPED"
            2 -> "USER_OFFLINE_BECOME_AUDIENCE"
            else -> "UNKNOWN_REASON"
        }
        roomAPIListener?.onUserOffline(uid, reasonForOffline)
    }

    override fun onUserJoined(uid: Int, elapsed: Int) {
        Log.d(TAG, "onUserJoined: ")
        roomAPIListener?.onUserJoined(uid, elapsed)
    }

    override fun onAudioRouteChanged(route: Int) {
        val audioRoute = when (route) {
            AUDIO_ROUTE_EARPIECE ->
                "AUDIO_ROUTE_EARPIECE"
            AUDIO_ROUTE_HEADSET ->
                "AUDIO_ROUTE_HEADSET"
            AUDIO_ROUTE_SPEAKERPHONE ->
                "AUDIO_ROUTE_SPEAKERPHONE"
            AUDIO_ROUTE_LOUDSPEAKER ->
                "AUDIO_ROUTE_LOUDSPEAKER"
            else -> "UNKNOWN_ROUTE"
        }
    }

    override fun onLastmileQuality(quality: Int) {
        Log.d(TAG, "onLastmileQuality: ")
    }

    override fun onLastmileProbeResult(result: IRtcEngineEventHandler.LastmileProbeResult?) {
        Log.d(TAG, "onLastmileProbeResult: ")
    }

    override fun onRtcStats(stats: IRtcEngineEventHandler.RtcStats?) {
        Log.d(TAG, "onRtcStats: ")
    }

    override fun onNetworkQuality(uid: Int, txQuality: Int, rxQuality: Int) {
        Log.d(TAG, "onNetworkQuality: ")
    }

    override fun onLocalAudioStateChanged(state: Int, error: Int) {
        Log.d(TAG, "onLocalAudioStateChanged: state: $state reason $error ")
    }

    override fun onRemoteAudioStats(stats: IRtcEngineEventHandler.RemoteAudioStats?) {
        Log.d(TAG, "onRemoteAudioStats: ")
    }

    override fun onAudioVolumeIndication(
        audioVolumeInfos: Array<out IRtcEngineEventHandler.AudioVolumeInfo>?,
        totalSound: Int
    ) {
        val oldData = userAudioVolume.clone()
        if (audioVolumeInfos.isNullOrEmpty()) {
            userAudioVolume.clear()
            return
        }

        audioVolumeInfos.forEach {
            userAudioVolume[it.uid] = it.volume
            Log.d(
                TAG,
                "onAudioVolumeIndicationUser: uid : ${it.uid} user sound : ${it.volume} total sound $totalSound"
            )
        }

        if (oldData != userAudioVolume) {
            roomAPIListener?.onSpeakerInfoChanged()
        }

    }

    override fun onRemoteAudioStateChanged(uid: Int, state: Int, reason: Int, elapsed: Int) {
        //reason 5 : remote user audio muted, 6 : remote user audio unMuted
        if (reason == 5 || reason == 6) {
            Log.d(
                TAG,
                "onRemoteAudioStateChanged: uid: $uid state: $state reason $reason elapsed $elapsed"
            )
            userAudioState[uid] = state == 0
            roomAPIListener?.onUserMuteStateChanged(uid, state)
        }
    }

    fun getAudioState() = userAudioState

    fun getAudioVolume() = userAudioVolume

    fun getRawPlaybackAudio() = mPlaybackAudio

    fun getByteBuffer() = mByteQueue

    companion object {
        const val TAG = "RoomManager"
    }
}