package gg.turnip.streamer.encoder.video

import gg.turnip.streamer.ui.overlay.expanded.bitrateSlider.BITRATE_MB_TO_BITS_CONVERTOR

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
            val resolution = when (quality) {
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
//            return (resolution.screenWidth * resolution.screenHeight * fps * 2 * 0.07).toInt()
            return resolution.maxBitRate.toInt() * BITRATE_MB_TO_BITS_CONVERTOR
        }

        fun gtBitrate(selectedBitRate: Float): Int {
            return selectedBitRate.toInt() * BITRATE_MB_TO_BITS_CONVERTOR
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

        fun getResolutionValueForStreamQuality(quality: String?): ResolutionValue {
            return when (quality) {
                ResolutionValue.RESOLUTION_QCIF.quality -> ResolutionValue.RESOLUTION_QCIF
                ResolutionValue.RESOLUTION_QVGA.quality -> ResolutionValue.RESOLUTION_QVGA
                ResolutionValue.RESOLUTION_360P.quality -> ResolutionValue.RESOLUTION_360P
                ResolutionValue.RESOLUTION_480P.quality -> ResolutionValue.RESOLUTION_480P
                ResolutionValue.RESOLUTION_720P.quality -> ResolutionValue.RESOLUTION_720P
                ResolutionValue.RESOLUTION_1080P.quality -> ResolutionValue.RESOLUTION_1080P
                else -> ResolutionValue.RESOLUTION_480P
            }
        }
    }

    enum class ResolutionValue(
        val screenWidth: Int,
        val screenHeight: Int,
        val quality: String,
        val minBitRate: Float,
        val maxBitRate: Float
    ) {
        RESOLUTION_2160P(3840, 2160, "2160p", 3f, 10f),
        RESOLUTION_1440P(2560, 1440, "1440p", 6f, 13f),
        RESOLUTION_1080P(1920, 1080, "1080p", 3f, 6f),
        RESOLUTION_720P(1280, 720, "720p", 1.5f, 4f),
        RESOLUTION_480P(854, 480, "480p", 0.5f, 2f),
        RESOLUTION_360P(640, 360, "360p", 0.4f, 1f),
        RESOLUTION_QVGA(426, 240, "240p", 0.3f, 0.7f),
        RESOLUTION_QCIF(176, 144, "144p", 0.2f, 0.45f)
    }
}
