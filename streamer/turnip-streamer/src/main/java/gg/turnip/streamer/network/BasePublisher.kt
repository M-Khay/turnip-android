package gg.turnip.streamer.network

interface BasePublisher {

    enum class PublisherAction(val value: Int) {
        OPEN_CONNECTION(0),
        SEND_AUDIO(1),
        SEND_VIDEO(2),
        STOP_STREAMING(3)
    }

    /**
     *
     * @return the last audio frame timestamp in milliseconds
     */
    fun getLastAudioFrameTimeStamp(): Long


    /**
     *
     * @return the last video frame timestamp in milliseconds
     */
    fun getLastVideoFrameTimeStamp(): Long


    fun connect(url: String)

    fun close()

    fun isConnected(): Boolean

    fun writeAudio(data: ByteArray, size: Int, presentationTime: Long)

    fun writeVideo(data: ByteArray, length: Int, presentationTime: Long)

    fun stopPublisher()

    fun getFrameCountInQueue(): Int

    fun getVideoFrameCountInQueue(): Int
}