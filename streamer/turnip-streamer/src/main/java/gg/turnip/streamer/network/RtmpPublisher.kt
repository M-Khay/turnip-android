package gg.turnip.streamer.network

import android.os.Handler
import android.os.Looper
import android.os.Message
import android.util.Log
import net.butterflytv.rtmp_client.RTMPMuxer


class RtmpPublisher(looper: Looper, val listner: RtmpPublisherListener? = null, val filePath: String? = null) : BasePublisher, Handler(looper) {
    private val TAG = RtmpPublisher::class.java.name
    private val rtmpMuxer = RTMPMuxer()
    private val videoFrameList = mutableListOf<Frame>()
    private val audioFrameList = mutableListOf<Frame>()
    private var frameCount = 0
    private var isConnected = false

    private var mLastReceivedVideoFrameTimeStamp = -1L
    private var mLastReceivedAudioFrameTimeStamp = -1L
    private var lastSentFrameTimeStamp = -1L
    private var lastVideoFrameTimeStamp = -1L
    private var lastAudioFrameTimeStamp = -1L

    private enum class FrameCountOperation {
        INCREMENT,
        DECREMENT
    }

    interface RtmpPublisherListener {
        fun onConnectionResult(isConnected: Boolean)
        fun onConnectionLost()
    }

    @Synchronized
    private fun updateFrameCount(operation: FrameCountOperation) {
        when (operation) {
            FrameCountOperation.INCREMENT -> frameCount++
            FrameCountOperation.DECREMENT -> frameCount--
        }
    }

    data class Frame(val byte: ByteArray, var timestamp: Long, val length: Int)

    override fun handleMessage(msg: Message) {
        when (msg.what) {
            BasePublisher.PublisherAction.OPEN_CONNECTION.value -> {
                val url = msg.obj as String
                listner?.onConnectionResult(open(url))
            }
            BasePublisher.PublisherAction.SEND_AUDIO.value -> {
                /**
                 * msg.obj aac data,
                 * msg.arg1 length of the data
                 * msg.arg2 timestamp
                 */
                val frame = msg.obj as Frame
                if (frame.timestamp >= mLastReceivedAudioFrameTimeStamp && frame.length > 0) {
                    //some initial frames(decoder params) may be equal to previos ones
                    // add packet if the new frame timestamp is bigger than the last frame
                    // otherwise discard the packet. If we don't discard it, rtmp connection totally drops
                    Log.d(
                        TAG,
                        "adding audio packet |  new frame time: ${frame.timestamp} and last frame time: ${mLastReceivedAudioFrameTimeStamp} | frame lenght ${frame.length}"
                    )
                    mLastReceivedAudioFrameTimeStamp = frame.timestamp
                    audioFrameList.add(
                       frame
                    )
                } else {
                    Log.d(
                        TAG,
                        "discarding audio packet because new frame time: ${frame.timestamp} and last frame time: ${mLastReceivedAudioFrameTimeStamp} so condition ${frame.timestamp >= mLastReceivedAudioFrameTimeStamp } or frame lenght ${frame.length}"
                    )
                }
                sendFrames()
            }
            BasePublisher.PublisherAction.SEND_VIDEO.value -> {

                /**
                 * msg.obj h264 nal unit,
                 * msg.arg1 length of the data
                 * msg.arg2 timestamp
                 */
                /**
                 * msg.obj h264 nal unit,
                 * msg.arg1 length of the data
                 * msg.arg2 timestamp
                 */
                val frame = msg.obj as Frame
                if (frame.timestamp >= mLastReceivedVideoFrameTimeStamp && frame.length > 0) {
                    //some initial frames(decoder params) may be equal to previous ones
                    // add packet if the new frame timestamp is bigger than the last frame
                    // otherwise discard the packet. If we don't discard it, rtmp connection totally drops
                    mLastReceivedVideoFrameTimeStamp = frame.timestamp
                    videoFrameList.add(
                        frame
                    )
                    Log.d(
                        TAG,
                        "adding Video packet |  new frame time: ${frame.timestamp} and last frame time: ${mLastReceivedVideoFrameTimeStamp} | frame lenght ${frame.length}"
                    )
                } else {
                    Log.d(
                        TAG,
                        "discarding video packet because time stamp is older  than last packet or data lenth equal to zero"
                    )
                }
                sendFrames()
            }
            BasePublisher.PublisherAction.STOP_STREAMING.value -> {
                finishFrames()
                close()
            }
        }
    }

    private fun finishFrames() {
        var videoFrameListSize: Int
        var audioFrameListSize: Int
        do {
            sendFrames()
            videoFrameListSize = videoFrameList.size
            audioFrameListSize = audioFrameList.size
            //one of the frame list should be exhausted while the other have frames
        } while (videoFrameListSize > 0 && audioFrameListSize > 0)
        if (videoFrameListSize > 0) {
            //send all video frames remained in the list
            sendVideoFrames(videoFrameList[videoFrameListSize - 1].timestamp)
//            sendVideoFrames()
        } else if (audioFrameListSize > 0) {
            //send all audio frames remained in the list
            sendAudioFrames(audioFrameList[audioFrameListSize - 1].timestamp)
//            sendAudioFrames()
        }
    }

    private fun sendFrames() {
        // this is a simple sorting algorithm.
        // we do not know the audio or video frames timestamp in advance and they are not
        // deterministic. So we send video frames with the timestamp is less than the first one in the list
        // and the same algorithm applies for audio frames.
        if (videoFrameList.isNotEmpty()) {
            sendAudioFrames(videoFrameList[0].timestamp)
        } else {
            Log.d(
                TAG,
                "Not sending Audio as Video frameList is empty"
            )
        }
        if (audioFrameList.isNotEmpty()) {
            sendVideoFrames(audioFrameList[0].timestamp)
        } else {
            Log.d(
                TAG,
                "Not sending Video as Audio frameList is empty"
            )
        }

//        if (audioFrameList.isNotEmpty()) sendAudioFrames()
//        if (videoFrameList.isNotEmpty()) sendVideoFrames()
    }

    private fun sendAudioFrames() {
        val iterator: MutableIterator<Frame> =
            audioFrameList.iterator()
        while (iterator.hasNext()) {
            val audioFrame: Frame =
                iterator.next()
            // frame time stamp should be equal or less than the previous timestamp
            // in some cases timestamp of audio and video frames may be equal
            if (isConnected) {
                val result = rtmpMuxer.writeAudio(
                    audioFrame.byte,
                    0,
                    audioFrame.length,
                    audioFrame.timestamp
                )
                Log.d(
                    TAG,
                    "send audio result: " + result + " time:" + audioFrame.timestamp + " length:" + audioFrame.length
                )
                if (result < 0) {
                    listner?.onConnectionLost()
                    close()
                }
            }
            updateFrameCount(FrameCountOperation.DECREMENT)
            iterator.remove()
        }
    }

    private fun sendAudioFrames(timestamp: Long) {
        val iterator: MutableIterator<Frame> =
            audioFrameList.iterator()
        while (iterator.hasNext()) {
            val audioFrame: Frame =
                iterator.next()
            if (audioFrame.timestamp <= timestamp) {
                // frame time stamp should be equal or less than the previous timestamp
                // in some cases timestamp of audio and video frames may be equal
                if (audioFrame.timestamp >= lastSentFrameTimeStamp) {
                    if (audioFrame.timestamp == lastSentFrameTimeStamp) {
                        audioFrame.timestamp++
                    }
                    if (isConnected) {
                        val result = rtmpMuxer.writeAudio(
                            audioFrame.byte,
                            0,
                            audioFrame.length,
                            audioFrame.timestamp
                        )
                        Log.d(
                            TAG,
                            "send audio result: " + result + " time:" + audioFrame.timestamp + " length:" + audioFrame.length
                        )
                        if (result < 0) {
                            listner?.onConnectionLost()
                            close()
                        }
                    }
                    lastAudioFrameTimeStamp = audioFrame.timestamp
                    lastSentFrameTimeStamp = audioFrame.timestamp
                    updateFrameCount(FrameCountOperation.DECREMENT)
                }
                iterator.remove()
            } else {
                //if timestamp is bigger than the auio frame timestamp
                //it will be sent later so break the loop
                Log.d(
                    TAG,
                    "Not sending as Audio frame timestamp ${audioFrame.timestamp} is greated than last send Video timestamp ${timestamp} "
                )
                break
            }
        }
    }

    private fun sendVideoFrames() {
        val iterator: MutableIterator<Frame> =
            videoFrameList.iterator()
        while (iterator.hasNext()) {
            val frame: Frame = iterator.next()
                // frame time stamp should be equal or less than timestamp
                // in some cases timestamp of audio and video frames may be equal
                    if (isConnected) {
                        val result = rtmpMuxer.writeVideo(
                            frame.byte,
                            0,
                            frame.length,
                            frame.timestamp
                        )
                        Log.d(
                            TAG,
                            "send video result: " + result + " time:" + frame.timestamp + " length:" + frame.length
                        )
                        if (result < 0) {
                            listner?.onConnectionLost()
                            close()
                        }
                    }
                    lastVideoFrameTimeStamp = frame.timestamp
                    lastSentFrameTimeStamp = frame.timestamp
                    updateFrameCount(FrameCountOperation.DECREMENT)
                iterator.remove()
            }
    }

    private fun sendVideoFrames(timestamp: Long) {
        val iterator: MutableIterator<Frame> =
            videoFrameList.iterator()
        while (iterator.hasNext()) {
            val frame: Frame = iterator.next()
            if (frame.timestamp <= timestamp) {
                // frame time stamp should be equal or less than timestamp
                // in some cases timestamp of audio and video frames may be equal
                if (frame.timestamp >= lastSentFrameTimeStamp) {
                    if (frame.timestamp == lastSentFrameTimeStamp) {
                        frame.timestamp++
                    }
                    if (isConnected) {
                        val result = rtmpMuxer.writeVideo(
                            frame.byte,
                            0,
                            frame.length,
                            frame.timestamp
                        )
                        Log.d(
                            TAG,
                            "send video result: " + result + " time:" + frame.timestamp + " length:" + frame.length
                        )
                        if (result < 0) {
                            listner?.onConnectionLost()
                            close()
                        }
                    }
                    lastVideoFrameTimeStamp = frame.timestamp
                    lastSentFrameTimeStamp = frame.timestamp
                    updateFrameCount(FrameCountOperation.DECREMENT)
                }
                iterator.remove()
            } else {
                //if frame timestamp is not smaller than the timestamp
                // break the loop, it will be sent later
                Log.d(
                    TAG,
                    "Not sending as Video frame timestamp ${frame.timestamp} is greated than last send Audio timestamp ${timestamp} "
                )
                break
            }
        }
    }

    override fun getLastAudioFrameTimeStamp() = lastAudioFrameTimeStamp

    override fun getLastVideoFrameTimeStamp() = lastVideoFrameTimeStamp

    override fun connect(url: String) {
        Log.d(TAG, "Connecting to ${url}")
        val message = obtainMessage(BasePublisher.PublisherAction.OPEN_CONNECTION.value, url)
        sendMessage(message)
    }

    private fun open(url: String): Boolean {
        frameCount = 0
        lastVideoFrameTimeStamp = 0
        lastAudioFrameTimeStamp = 0
        mLastReceivedVideoFrameTimeStamp = -1
        mLastReceivedAudioFrameTimeStamp = -1
        lastSentFrameTimeStamp = -1
        isConnected = false
        rtmpMuxer.open(url, 0, 0).let {
            if (it > 0) {
                isConnected = true
            }
        }
        rtmpMuxer.file_open(filePath)
        rtmpMuxer.write_flv_header(true, true)
        return isConnected
    }

    override fun close() {
        isConnected = false
        rtmpMuxer.file_close()
        rtmpMuxer.close()
    }

    override fun isConnected() = isConnected

    override fun writeAudio(data: ByteArray, size: Int, presentationTime: Long) {
        val message = obtainMessage(BasePublisher.PublisherAction.SEND_AUDIO.value, Frame(data, presentationTime, size))
        sendMessage(message)
        updateFrameCount(FrameCountOperation.INCREMENT)
    }

    override fun writeVideo(data: ByteArray, length: Int, presentationTime: Long) {
        val message = obtainMessage(BasePublisher.PublisherAction.SEND_VIDEO.value, Frame(data, presentationTime, length))
        sendMessage(message)
        updateFrameCount(FrameCountOperation.INCREMENT)
    }

    override fun stopPublisher() {
        sendEmptyMessage(BasePublisher.PublisherAction.STOP_STREAMING.value)
    }
}