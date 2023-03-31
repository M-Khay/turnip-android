package com.rooms.network.data.zap

import androidx.annotation.Keep
import com.rooms.network.data.zap.Metadata

@Keep
data class ZapImageMetadata(val operations: List<Operations>)

@Keep
data class Operations(val options: Options1)

@Keep
data class Options1(val sprites: List<Sprites>)

@Keep
data class Sprites(val options: Options2)

@Keep
data class Options2(
    val type: String,
    val tintMode: String,
    val metadata: ZapMetadata,
    val alpha: Int,
    val position: Coordinates,
    val dimensions: Coordinates,
    val endTime: Double,
    val identifier: String
)

@Keep
data class Coordinates(val x: Float, val y: Float)

@Keep
data class ZapMetadata(val text: String, val profileUrl: String)
