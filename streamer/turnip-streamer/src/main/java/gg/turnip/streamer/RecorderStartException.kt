package gg.turnip.streamer

class RecorderStartException(cause: Throwable) : Exception() {
    constructor(message: String) : this(Throwable(message))
}