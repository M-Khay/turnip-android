package gg.turnip.streamer

class StreamStartException(cause: Throwable) : Exception() {
    constructor(message: String) : this(Throwable(message))
}