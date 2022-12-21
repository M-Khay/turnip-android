package com.example.turnip_media_creator.data

object ImglyConfigManager {

    var stickers : List<CustomZapAsset>? = null
    var overlays : List<CustomZapAsset>? = null

    fun storeStickers(stickersList: List<CustomZapAsset>) {
        stickers = stickersList
    }

    fun storeOverlays(overlaysList : List<CustomZapAsset>) {
        overlays = overlaysList
    }

}