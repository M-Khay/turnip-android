package gg.turnip.streamer.encoder.video

data class Resolution(var screenWidth: Int, var screenHeight: Int) {
    companion object {
        fun streamResolution(width: Int, height: Int): Resolution {
            val streamHeight = adjustHeight(width, height)
            val streamWidth = when (streamHeight) {
                in ResolutionValue.RESOLUTION_QCIF.screenHeight until ResolutionValue.RESOLUTION_QVGA.screenHeight -> ResolutionValue.RESOLUTION_QCIF.screenWidth
                in ResolutionValue.RESOLUTION_QVGA.screenHeight until ResolutionValue.RESOLUTION_360P.screenHeight -> ResolutionValue.RESOLUTION_QVGA.screenWidth
                in ResolutionValue.RESOLUTION_360P.screenHeight until ResolutionValue.RESOLUTION_480P.screenHeight -> ResolutionValue.RESOLUTION_360P.screenWidth
                in ResolutionValue.RESOLUTION_480P.screenHeight until ResolutionValue.RESOLUTION_720P.screenHeight -> ResolutionValue.RESOLUTION_480P.screenWidth
                in ResolutionValue.RESOLUTION_720P.screenHeight until ResolutionValue.RESOLUTION_1080P.screenHeight -> ResolutionValue.RESOLUTION_720P.screenWidth
                else -> ResolutionValue.RESOLUTION_1080P.screenWidth
            }
            return Resolution(streamWidth, streamHeight)
        }

        fun gtBitrate(height: Int): Int {
            var bitrate = when (height) {
                Resolution.ResolutionValue.RESOLUTION_QVGA.screenHeight ->1000000
                Resolution.ResolutionValue.RESOLUTION_360P.screenHeight -> 2000000
                Resolution.ResolutionValue.RESOLUTION_480P.screenHeight -> 2000000
                Resolution.ResolutionValue.RESOLUTION_720P.screenHeight -> 4000000
                else -> 6000000
            }
            return bitrate
        }

        private fun adjustHeight(screenWidth: Int, screenHeight: Int): Int {
            var height = if (screenWidth > screenHeight) {
                screenHeight
            } else {
                screenWidth
            }
            return when {
                height > 1080 -> 1080
                else -> height
            }
        }
    }

    enum class ResolutionValue(val screenWidth: Int, val screenHeight: Int) {
        RESOLUTION_2160P(3840, 2160),
        RESOLUTION_1440P(2560, 1440),
        RESOLUTION_1080P(1920, 1080),
        RESOLUTION_720P(1280, 720),
        RESOLUTION_480P(740, 480),
        RESOLUTION_360P(640, 360),
        RESOLUTION_QVGA(320, 240),
        RESOLUTION_QCIF(176, 144)
    }
}