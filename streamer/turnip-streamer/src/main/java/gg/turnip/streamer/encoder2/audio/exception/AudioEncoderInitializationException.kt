package gg.turnip.streamer.encoder2.audio.exception

import java.lang.Exception

class AudioEncoderInitializationException(cause: Throwable) :
    Exception(cause) {
    constructor(msg: String) : this(Throwable(msg))
}