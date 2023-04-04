package com.rooms.network.data.zap

import androidx.annotation.Keep
import com.example.turnip_media_creator.network.data.Profile
import com.rooms.network.data.zap.Metadata

@Keep
data class ZapImageMetadata(val operations: List<Operations>)

@Keep
data class Operations(val options: Options1, val type: String)

@Keep
data class Options1(val sprites: List<Sprites>)

@Keep
data class Sprites(
    val type: String,
    val options: Options2
)

@Keep
data class Options2(
    val tintMode: String,
    val metadata: Profile,
    val alpha: Int,
    val position: Coordinates,
    val dimensions: Coordinates,
    val endTime: Double,
    val identifier: String,
    val rotation: Float
)

@Keep
data class Coordinates(val x: Double, val y: Double)


enum class ZapImageMetadataOperationsType(val type: String) {
    SPRITE("sprite")
}