package gg.turnip.streamer.network.data.stream

import androidx.annotation.Keep

@Keep
data class StreamHomeResponse(val data : StreamHomeData?)

@Keep
data class StreamHomeData(val bannerIcon : String?, val bannerImage : String?, val bannerUrl : String, val liveStreams : String?,val carousels : List<CarouselData>?)

@Keep
data class CarouselData(val carouselImg : String, val carouselUrl : String)