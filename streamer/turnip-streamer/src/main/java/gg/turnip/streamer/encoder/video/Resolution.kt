package gg.turnip.streamer.encoder.video

data class Resolution(var screenWidth: Int, var screenHeight: Int) {
    companion object {
        fun streamResolution(width: Int, height: Int): ResolutionValue =
            when (adjustHeight(width, height)) {
                in ResolutionValue.RESOLUTION_QCIF.screenHeight until ResolutionValue.RESOLUTION_QVGA.screenHeight -> ResolutionValue.RESOLUTION_QCIF
                in ResolutionValue.RESOLUTION_QVGA.screenHeight until ResolutionValue.RESOLUTION_360P.screenHeight -> ResolutionValue.RESOLUTION_QVGA
                in ResolutionValue.RESOLUTION_360P.screenHeight until ResolutionValue.RESOLUTION_480P.screenHeight -> ResolutionValue.RESOLUTION_360P
                in ResolutionValue.RESOLUTION_480P.screenHeight until ResolutionValue.RESOLUTION_720P.screenHeight -> ResolutionValue.RESOLUTION_480P
                in ResolutionValue.RESOLUTION_720P.screenHeight until ResolutionValue.RESOLUTION_1080P.screenHeight -> ResolutionValue.RESOLUTION_720P
                else -> ResolutionValue.RESOLUTION_1080P
            }

        fun streamResolution(width: Int, height: Int, quality: String?): Resolution {
            val resolution = when(quality) {
                ResolutionValue.RESOLUTION_QCIF.quality -> ResolutionValue.RESOLUTION_QCIF
                ResolutionValue.RESOLUTION_QVGA.quality -> ResolutionValue.RESOLUTION_QVGA
                ResolutionValue.RESOLUTION_360P.quality -> ResolutionValue.RESOLUTION_360P
                ResolutionValue.RESOLUTION_480P.quality -> ResolutionValue.RESOLUTION_480P
                ResolutionValue.RESOLUTION_720P.quality -> ResolutionValue.RESOLUTION_720P
                ResolutionValue.RESOLUTION_1080P.quality -> ResolutionValue.RESOLUTION_1080P
                else -> streamResolution(width, height)
            }
            return Resolution(resolution.screenWidth, resolution.screenHeight)
        }

        fun gtBitrate(height: Int, fps: Int): Int {
            var resolution = when (height) {
                ResolutionValue.RESOLUTION_QVGA.screenHeight -> ResolutionValue.RESOLUTION_QVGA
                ResolutionValue.RESOLUTION_360P.screenHeight -> ResolutionValue.RESOLUTION_360P
                ResolutionValue.RESOLUTION_480P.screenHeight -> ResolutionValue.RESOLUTION_480P
                ResolutionValue.RESOLUTION_720P.screenHeight -> ResolutionValue.RESOLUTION_720P
                else -> ResolutionValue.RESOLUTION_1080P
            }
            return (resolution.screenWidth * resolution.screenHeight * fps * 2 * 0.07).toInt()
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

    enum class ResolutionValue(val screenWidth: Int, val screenHeight: Int, val quality: String) {
        RESOLUTION_2160P(3840, 2160, "2160p"),
        RESOLUTION_1440P(2560, 1440, "1440p"),
        RESOLUTION_1080P(1920, 1080, "1080p"),
        RESOLUTION_720P(1280, 720, "720p"),
        RESOLUTION_480P(740, 480, "480p"),
        RESOLUTION_360P(640, 360, "360p"),
        RESOLUTION_QVGA(320, 240, "240p"),
        RESOLUTION_QCIF(176, 144, "144p")
    }
}