package com.example.turnip_media_creator.data

object ImglyConfigManager {

    var stickers : List<CustomZapAsset>? = null
    var overlays : List<CustomZapAsset>? = null
    var overlayCategories : List<OverlayCategory>? = null

    var openCoverTool = false
    var launchTextByDefault: Boolean = false

    fun storeStickers(stickersList: List<CustomZapAsset>) {
        stickers = stickersList
    }

    fun storeOverlays(overlaysList: List<CustomZapAsset>, categories: List<OverlayCategory>?) {
        overlays = overlaysList
        overlayCategories = categories
    }

}