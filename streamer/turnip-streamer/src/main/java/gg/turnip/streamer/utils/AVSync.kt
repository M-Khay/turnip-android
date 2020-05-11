package gg.turnip.streamer.utils

object AVSync {
    private var prevPST = 0L

    @Synchronized
    fun updatePst(pst: Long) {
        prevPST = pst
    }

    fun getPTSUs(): Long {
        var result = System.nanoTime() / 1000L
        // presentationTimeUs should be monotonic
        // otherwise muxer fail to write
        if (result < prevPST) result = prevPST - result + result
        return result
    }
}