package gg.turnip.streamer.encoder2.video.exception

import java.lang.Exception

class VideoEncoderInitializationException(cause: Throwable) :
    Exception(cause) {
    constructor(msg: String) : this(Throwable(msg))
}