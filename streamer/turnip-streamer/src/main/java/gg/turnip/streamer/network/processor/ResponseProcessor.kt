package gg.turnip.streamer.network.processor

interface ResponseProcessor<in T> {
    fun process(data: T)
}