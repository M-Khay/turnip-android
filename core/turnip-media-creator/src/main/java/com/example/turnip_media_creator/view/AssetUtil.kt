package com.example.turnip_media_creator.view

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Matrix
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.data.CustomZapAsset
import com.example.turnip_media_creator.data.ImglyConfigManager
import com.example.turnip_media_creator.view.customTool.MentionToolPanel
import com.example.turnip_media_creator.view.customTool.addFromGallery.AddFromGalleryPanel
import ly.img.android.pesdk.PhotoEditorSettingsList
import ly.img.android.pesdk.backend.decoder.ImageSource
import ly.img.android.pesdk.backend.model.config.ImageStickerAsset
import ly.img.android.pesdk.backend.model.config.OverlayAsset
import ly.img.android.pesdk.backend.model.constant.BlendMode
import ly.img.android.pesdk.ui.model.state.UiConfigOverlay
import ly.img.android.pesdk.ui.panels.*
import ly.img.android.pesdk.ui.panels.item.*
import ly.img.android.pesdk.ui.utils.DataSourceIdItemList
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.IOException


object AssetUtil {

    fun getAllOverlaysDownloaded(context: Context): Array<File>? {
        val path: String = getZapOverlayDirectory(context)!!.path
        val directory = File(path)
        val files: Array<File>? = directory?.listFiles()
        return files
    }

    fun getAllReactsDownloaded(context: Context): Array<File>? {
        val directory = getZapReactionDirectory(context)
        return directory?.listFiles()
    }


    private fun getZapReactionDirectory(context: Context): File? = context.filesDir

    fun getZapFacesDirectory(context: Context) : File? = context.getExternalFilesDir(Environment.DIRECTORY_DCIM)

    fun getZapOverlayDirectory(context: Context) =
        context.getExternalFilesDir(Environment.DIRECTORY_DCIM)

    fun configureSelectedOverlay(
        settings: PhotoEditorSettingsList,
        overlaysToShow: MutableList<Pair<CustomZapAsset, File>>,
        context: Context?
    ) {
        val customOverlaysList = mutableListOf<OverlayItem>();
        overlaysToShow.forEach { asset ->
            customOverlaysList.add(getOverlayItemForFile(settings, asset.first.tag, asset.second))
        }

        val staticOverlays = arrayListOf<OverlayItem>()
        staticOverlays.addAll(0, customOverlaysList)

        settings.configure<UiConfigOverlay> {
            it.setOverlayList(staticOverlays)
        }
    }

    fun configureOverlay(
        settings: PhotoEditorSettingsList,
        overlays: List<CustomZapAsset>,
        context: Context,
        includeTextCovers: Boolean? = false,
        onlyImageCovers: Boolean
    ) {
        val customOverlaysList = mutableListOf<OverlayItem>()
        val files = getAllOverlaysDownloaded(context);
        overlays.forEach { asset ->
            if ((includeTextCovers == true || asset.textCover != true) && ((onlyImageCovers && asset.imageRequired == true) || (onlyImageCovers.not() && asset.imageRequired != true))) {
                files?.let { allFiles ->
                    allFiles.firstOrNull { it.name.split(".")[0] == asset.tag }?.let { file ->
                        customOverlaysList.add(getOverlayItemForFile(settings, asset.tag, file))
                    }
                }
            }

        }
        val staticOverlays = arrayListOf<OverlayItem>()
        staticOverlays.addAll(0, customOverlaysList)

        settings.configure<UiConfigOverlay> {
            it.setOverlayList(staticOverlays)
        }
    }

    fun isAnonymousOverlay(
        overlays: List<CustomZapAsset>?,
        selectedOverlayItem: OverlayAsset
    ): Boolean {
        val selectedOverlay = overlays?.firstOrNull { selectedOverlayItem.id == it.tag }
        return selectedOverlay?.attributes?.get("anonymous").toString() == "true"

    }

    fun removeEmoji(input:String):String{
     return   input.replace("[\ud83c\udf00-\ud83d\ude4f]|[\ud83d\ude80-\ud83d\udeff]", "")
    }

    fun getZappingVerbFromOverlay(
        overlays: List<CustomZapAsset>?,
        selectedOverlayItem: OverlayAsset
    ): String? {
        val selectedOverlay = overlays?.firstOrNull { selectedOverlayItem.id == it.tag }
        return selectedOverlay?.presentVerb
    }


    fun configureOverlayCustomZap(
        settings: PhotoEditorSettingsList,
        overlays: List<CustomZapAsset>,
        context: Context,
        typeList: Array<String>?
    ): Pair<File, CustomZapAsset>? {
        val customOverlaysList = arrayListOf<OverlayItem>()
        val files = getAllOverlaysDownloaded(context)
        var firstAssetAsBase: File? = null
        var firstAsset: CustomZapAsset? = null
        typeList?.forEach { type ->
            files?.let { allFiles ->
                overlays.forEach { asset ->
                    if (type == asset.type) {
                        allFiles.firstOrNull { it.name.split(".")[0] == asset.tag }?.let { file ->
                            if (firstAssetAsBase == null) {
                                firstAssetAsBase = file
                                firstAsset = asset
                            }
                            customOverlaysList.add(getOverlayItemForFile(settings, asset.tag, file))
                        }
                    }
                }
            }
        }
        ImglyConfigManager.openCoverTool = false

        if (customOverlaysList.isNotEmpty()) {
            settings.configure<UiConfigOverlay> {
                it.setOverlayList(customOverlaysList)
            }
            if (customOverlaysList.size > 1) {
                ImglyConfigManager.openCoverTool = true
            }
            return Pair(firstAssetAsBase!!, firstAsset!!)
        }
        return null
    }

    fun getOverlayForCustomType(
        context: Context, typeArray: Array<String>?, overlays: List<CustomZapAsset>
    ): Pair<File, CustomZapAsset>? {
        val files = getAllOverlaysDownloaded(context)
        typeArray?.forEach { type ->
            overlays.forEach { asset ->
                if (asset.type == type) {
                    files?.let { allFiles ->
                        allFiles.firstOrNull { it.name.split(".")[0] == asset.tag }?.let { file ->
                            return Pair(file, asset)
                        }
                    }
                }
            }
        }
        return null
    }

    fun getZapImageDownloadDirectory(appContext: Context) =
        appContext.getExternalFilesDir("downloaded_zap_images")?.path
            ?: Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM + File.separator + "Turnip_download_images")
                .toString()


    fun getImagePathForDownload(name: String, context: Context): File? {
        val path: String = getZapImageDownloadDirectory(context)
        val directory = File(path)
        val files: Array<File>? = directory?.listFiles()
        files?.forEach {
            if (it.path.contains(name)) {
                return it
            }
        }
        return null
    }

    fun getOverlayItemForID(name: String, id: Int, settings: PhotoEditorSettingsList): OverlayItem {
        settings.config.addAsset(OverlayAsset(name, id, BlendMode.NORMAL, 1f))
        return OverlayItem(
            name, name, ImageSource.create(id)
        )
    }

    fun getOverlayItemForFile(
        settings: PhotoEditorSettingsList, name: String, file: File
    ): OverlayItem {
        val imageSource = ImageSource.create(file)
        settings.config.addAsset(OverlayAsset(name, imageSource, BlendMode.NORMAL, 1f))
        return OverlayItem(name, name, imageSource)
    }
}

private fun getStickerItemFromURL(
    settings: PhotoEditorSettingsList, asset: CustomZapAsset
): ImageStickerItem {
    val imageSource = ImageSource.create(Uri.parse(asset.url))
    settings.config.addAsset(ImageStickerAsset(asset.tag, imageSource))
    return ImageStickerItem(asset.tag, asset.tag, imageSource)
}

fun getStickerItem(name: String, id: Int, settings: PhotoEditorSettingsList): ImageStickerItem {
    settings.config.addAsset(ImageStickerAsset(name, id))
    return ImageStickerItem(
        name, name, ImageSource.create(id)
    )
}

fun getFonts(): ArrayList<FontItem> {
    return arrayListOf(
        FontItem("imgly_font_galano_grotesque_bold", "Galano"),
        FontItem("imgly_font_imgly_font_archivo_black", "Archivo"),
        FontItem("imgly_font_aleo_bold", "Aleo"),
        FontItem("imgly_font_yeseva_one", "Yeseva"),
        FontItem("imgly_font_roboto_black_italic", "RobotoBlk"),
        FontItem("imgly_font_notable", "Notable"),
        FontItem("imgly_font_bungee_inline", "Bungee"),
        FontItem("imgly_font_lobster", "Lobster"),
        FontItem("imgly_font_amaticsc", "Amaticsc"),
        FontItem("imgly_font_oswald_semi_bold", "Oswald")
    )
}

fun getFilterPackWithoutFolders(): DataSourceIdItemList<AbstractIdItem> {
    val filterList: DataSourceIdItemList<AbstractIdItem> = DataSourceIdItemList()
    filterList.add(
        FilterItem(
            "imgly_filter_none",
            ly.img.android.pesdk.assets.filter.basic.R.string.pesdk_filter_asset_none
        )
    )
    filterList.add(
        FilterItem(
            "imgly_duotone_peach",
            ly.img.android.pesdk.assets.filter.basic.R.string.pesdk_filter_asset_duotonePeach
        )
    )
    filterList.add(
        FilterItem(
            "imgly_lut_blueshadows",
            ly.img.android.pesdk.assets.filter.basic.R.string.pesdk_filter_asset_blueShade
        )
    )
    filterList.add(
        FilterItem(
            "imgly_lut_kdynamic",
            ly.img.android.pesdk.assets.filter.basic.R.string.pesdk_filter_asset_dynamic
        )
    )
    filterList.add(
        FilterItem(
            "imgly_lut_blues",
            ly.img.android.pesdk.assets.filter.basic.R.string.pesdk_filter_asset_blues
        )
    )
    filterList.add(
        FilterItem(
            "imgly_lut_sepiahigh",
            ly.img.android.pesdk.assets.filter.basic.R.string.pesdk_filter_asset_sepiaHigh
        )
    )
    filterList.add(
        FilterItem(
            "imgly_lut_ad1920",
            ly.img.android.pesdk.assets.filter.basic.R.string.pesdk_filter_asset_ad1920
        )
    )
    filterList.add(
        FilterItem(
            "imgly_lut_evening",
            ly.img.android.pesdk.assets.filter.basic.R.string.pesdk_filter_asset_evening
        )
    )
    filterList.add(
        FilterItem(
            "imgly_lut_cottoncandy",
            ly.img.android.pesdk.assets.filter.basic.R.string.pesdk_filter_asset_candy
        )
    )
    filterList.add(
        FilterItem(
            "imgly_lut_pro400",
            ly.img.android.pesdk.assets.filter.basic.R.string.pesdk_filter_asset_pro400
        )
    )
    filterList.add(
        FilterItem(
            "imgly_lut_mellow",
            ly.img.android.pesdk.assets.filter.basic.R.string.pesdk_filter_asset_mellow
        )
    )
    return filterList
}

fun getToolItemForKey(key: String): ToolItem? {
    return when (key) {
        "text" ->
            ToolItem(
                TextToolPanel.TOOL_ID,
                "Text",
                ImageSource.create(R.drawable.ic_text_icon)
            )
        "textDesign" ->
            ToolItem(
                TextDesignToolPanel.TOOL_ID,
                "Stylish Text",
                ImageSource.create(R.drawable.ic_styletext_icon)
            )
        "overlay" ->
            ToolItem(
                OverlayToolPanel.TOOL_ID,
                "Covers",
                ImageSource.create(R.drawable.ic_overlay_icon)
            )
        "tagFriends" ->
            ToolItem(
                MentionToolPanel.initAndGetToolId(),
                "Tag Friends",
                ImageSource.create(R.drawable.ic_zap_mention)
            )
        "sticker" ->
            ToolItem(
                StickerToolPanel.TOOL_ID,
                "Sticker",
                ImageSource.create(R.drawable.ic_sticker_icon)
            )
        "transform" ->
            ToolItem(
                TransformToolPanel.TOOL_ID,
                "Crop",
                ImageSource.create(R.drawable.ic_crop_icon)
            )
        "brush" ->
            ToolItem(
                BrushToolPanel.TOOL_ID,
                "Draw",
                ImageSource.create(R.drawable.ic_draw_icon)
            )
        "gallery" ->
            ToolItem(
                AddFromGalleryPanel.initAndGetToolId(),
                "Gallery",
                ImageSource.create(R.drawable.ic_gallary_tool)
            )
        else -> null
    }
}

fun getToolsListCustomOverlayZap(listOfModules: Array<String>?): ArrayList<ToolItem> {
    return if (listOfModules.isNullOrEmpty().not()) {
        val toolsArrays: ArrayList<ToolItem> = arrayListOf()
        listOfModules?.forEach {
            getToolItemForKey(it)?.let { item -> toolsArrays.add(item) }
        }
        toolsArrays
    } else if (ImglyConfigManager.openCoverTool) arrayListOf(
        ToolItem(
            OverlayToolPanel.TOOL_ID, "Covers", ImageSource.create(R.drawable.ic_overlay_icon)
        ), ToolItem(
            MentionToolPanel.initAndGetToolId(),
            "Tag Friends",
            ImageSource.create(R.drawable.ic_zap_mention)
        )
    ) else arrayListOf(
        ToolItem(
            MentionToolPanel.initAndGetToolId(),
            "Tag Friends",
            ImageSource.create(R.drawable.ic_zap_mention)
        )
    )
}

fun getToolsList(): ArrayList<ToolItem> {
    return arrayListOf(
        ToolItem(
            TextToolPanel.TOOL_ID, "Text", ImageSource.create(R.drawable.ic_text_icon)
        ),
        ToolItem(
            TextDesignToolPanel.TOOL_ID,
            "Stylish Text",
            ImageSource.create(R.drawable.ic_styletext_icon)
        ),
        ToolItem(
            OverlayToolPanel.TOOL_ID, "Covers", ImageSource.create(R.drawable.ic_overlay_icon)
        ),
        ToolItem(
            MentionToolPanel.initAndGetToolId(),
            "Tag Friends",
            ImageSource.create(R.drawable.ic_zap_mention)
        ),
        ToolItem(
            StickerToolPanel.TOOL_ID, "Sticker", ImageSource.create(R.drawable.ic_sticker_icon)
        ),
        ToolItem(
            AddFromGalleryPanel.initAndGetToolId(),
            "Gallery",
            ImageSource.create(R.drawable.ic_gallary_tool)
        ),
        ToolItem(
            TransformToolPanel.TOOL_ID, "Crop", ImageSource.create(R.drawable.ic_crop_icon)
        ),
        ToolItem(
            BrushToolPanel.TOOL_ID, "Draw", ImageSource.create(R.drawable.ic_draw_icon)
        ),
    )
}

fun bitmapToFileLocal(
    context: Context,
    bitmap: Bitmap,
    fileNameToSave: String
): File? { // File name like "image.png"

    //create a file to write bitmap data
    val file =
        File(AssetUtil.getZapFacesDirectory(context), "$fileNameToSave.jpeg")
    if (file.exists()) {
        file.delete()
    }
    return try {
        //Convert bitmap to byte array
        val bos = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, bos) // YOU can also save it in JPEG
        val bitmapdata = bos.toByteArray()

        //write the bytes in file
        val fos = FileOutputStream(file)
        fos.write(bitmapdata)
        fos.flush()
        fos.close()
        context.sendBroadcast(Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE, Uri.fromFile(file)))
        file
    } catch (e: Exception) {
        e.printStackTrace()
        file // it will return null
    }
}

@Throws(IOException::class)
fun saveBitmap(
    context: Context, bitmap: Bitmap, displayName: String
): File {

    val values = ContentValues().apply {
        put(MediaStore.MediaColumns.DISPLAY_NAME, displayName)
        put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
        put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DCIM)
    }

    val resolver = context.contentResolver
    var uri: Uri? = null

    try {
        uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            ?: throw IOException("Failed to create new MediaStore record.")

        resolver.openOutputStream(uri)?.use {
            if (!bitmap.compress(Bitmap.CompressFormat.JPEG, 100, it))
                throw IOException("Failed to save bitmap.")
        } ?: throw IOException("Failed to open output stream.")
        context.sendBroadcast(Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE, uri))

        return File(uri.path!!)

    } catch (e: IOException) {
        uri?.let { orphanUri ->
            // Don't leave an orphan entry in the MediaStore
            resolver.delete(orphanUri, null, null)
        }

        throw e
    }

}

fun mergeBitmap(bmp1: Bitmap, bmp2: Bitmap): Bitmap? {
    val bmOverlay = Bitmap.createBitmap(bmp1.width, bmp1.height, bmp1.config)
    val canvas = Canvas(bmOverlay)
    canvas.drawBitmap(bmp1, Matrix(), null)
    canvas.drawBitmap(bmp2, 0f, 0f, null)
    bmp1.recycle()
    bmp2.recycle()
    return bmOverlay
}

fun getTextStringForPeriod(billingPeriod: String): String {
    return when (billingPeriod) {
        "P1W" -> "Weekly"
        "P1M" -> "Monthly"
        "P1Y" -> "Yearly"
        else -> "base"
    }
}