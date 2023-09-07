package com.rooms.network.data.zap

import androidx.annotation.Keep
import com.example.turnip_media_creator.data.BaseMetaData
import com.example.turnip_media_creator.data.CustomLinkStickerMetaData
import com.example.turnip_media_creator.data.Profile


@Keep
data class ImageMetaData(val createdAt:String,val platform:String,val version:String)
@Keep
data class BaseMetadata(val operations: List<AnyOperation>)
@Keep
data class BaseMetadataFinal(val operations: MutableList<AnyOperationFinal>, var meta : ZapMetaDataBody? = null,var image :ZapImageDetailsBody? = null, var version:String?= null)

@Keep
data class TaggingStickerMetadata(val operations: List<TaggingStickerOperations>)

@Keep
data class LinkStickerMetadata(val operations: List<LinkStickerOperations>)

@Keep
data class TransformationMetadata(val operations: List<TransformationOperations>)

@Keep
data class AnyOperation(var options: String?, val type: String)

@Keep
data class AnyOperationFinal(var options: Any?, val type: String)


@Keep
data class TaggingStickerOperations(val options: TaggingStickerOption1, val type: String)


@Keep
data class  TransformationOperations(val options: TransformationOption, val type: String)

@Keep
data class LinkStickerOperations(val options: LinkStickerOption1, val type: String)

@Keep
data class TaggingStickerOption1(val sprites: MutableList<TaggingStickerSprites>)

@Keep
data class AnyStickerOption1(val sprites: MutableList<Any>)

@Keep
data class TransformationOption(val end: Coordinates, val start:Coordinates, val rotation: Double)


@Keep
data class LinkStickerOption1(val sprites: MutableList<LinkStickerSprites>)


@Keep
data class TaggingStickerSprites(
    val type: String,
    val options: TaggingStickerOptions,
    var referrerZapID : String?
)
@Keep
data class AnyStickerSprites(
    val type: String,
    val options: AnyStickerOptions
)

@Keep
data class LinkStickerSprites(
    val type: String,
    val options: LinkStickerOptions
)


@Keep
data class TaggingStickerOptions(
    val tintMode: String,
    val metadata: Profile,
    val alpha: Int,
    val position: Coordinates,
    val dimensions: Coordinates,
    val endTime: Double,
    val identifier: String,
    val rotation: Float,
    val flipVertically:Boolean ,
    val flipHorizontally:Boolean ,
)

@Keep
data class AnyStickerOptions(
    val tintMode: String,
    val alpha: Int,
    val position: Coordinates,
    val dimensions: Coordinates,
    val endTime: Double,
    val identifier: String,
    val rotation: Float,
    val flipVertically:Boolean ,
    val flipHorizontally:Boolean,
    val metadata:Any? = null,
)

@Keep
data class Adjustments(val contrast:Int ,val brightness:Int, val saturation:Int )

@Keep
data class TintColor(val srgba :Array<Int> ,val rgba :Array<Int>)
@Keep
data class LinkStickerOptions(
    val tintMode: String,
    val metadata: CustomLinkStickerMetaData,
    val alpha: Int,
    val position: Coordinates,
    val dimensions: Coordinates,
    val endTime: Double,
    val identifier: String,
    val rotation: Float,
    val flipVertically:Boolean ,
    val flipHorizontally:Boolean ,

)


@Keep
data class Coordinates(val x: Double, val y: Double)

enum class ZapImageMetadataOperationsType(val type: String) {
    SPRITE("sprite"),

}