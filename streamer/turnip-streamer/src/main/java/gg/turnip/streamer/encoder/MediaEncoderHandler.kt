package gg.turnip.streamer.encoder

interface MediaEncoderHandler {
    enum class Action(val action: Int) {
        START_ENCODING(0),
        STOP_ENCODING(1)
    }

    fun startEncoding(): Boolean
    fun stopEncoding(): Boolean
}