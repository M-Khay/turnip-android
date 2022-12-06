package com.example.turnip_media_creator.view

import android.net.Uri
import android.os.Environment
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.data.CustomZapAsset
import ly.img.android.pesdk.PhotoEditorSettingsList
import ly.img.android.pesdk.backend.decoder.ImageSource
import ly.img.android.pesdk.backend.model.config.ImageStickerAsset
import ly.img.android.pesdk.backend.model.config.OverlayAsset
import ly.img.android.pesdk.backend.model.constant.BlendMode
import ly.img.android.pesdk.ui.model.state.UiConfigOverlay
import ly.img.android.pesdk.ui.panels.*
import ly.img.android.pesdk.ui.panels.item.*
import ly.img.android.pesdk.ui.utils.DataSourceIdItemList
import java.io.File

object AssetUtil {

    fun getTurnipCustomStickers(
        settings: PhotoEditorSettingsList,
        stickers: List<CustomZapAsset>
    ): List<ImageStickerItem> {
        val customStickersList = mutableListOf<ImageStickerItem>()
        stickers.forEach {
            customStickersList.add(getStickerItemFromURL(settings,it))
        }
        return customStickersList
    }

    fun getAllOverlaysDownloaded(): Array<File>? {
        val path: String = getZapOverlayDirectory()
        val directory = File(path)
        val files: Array<File>? = directory?.listFiles()
        return files
    }

     fun getZapOverlayDirectory() =
        Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM + File.separator + "Turnip_Zap_Overlays")
            .toString()

     fun configureOverlay(settings: PhotoEditorSettingsList, overlays: List<CustomZapAsset>) {
         val customOverlaysList = mutableListOf<OverlayItem>()
         val files = getAllOverlaysDownloaded()
         files?.let { allFiles ->
             overlays.forEach { asset ->
                 allFiles.firstOrNull { it.name.split(".")[0] == asset.tag }?.let { file ->
                     customOverlaysList.add(getOverlayItemForFile(settings,asset.tag,file))
                 }
             }
         }

         val staticOverlays = arrayListOf(
             getOverlayItemForID("overlay_now_playing",R.drawable.overlay_now_playing,settings),
             getOverlayItemForID("overlay_sweat_it_out",R.drawable.overlay_sweat_it_out,settings),
             getOverlayItemForID("overlay_dizzy_frame",R.drawable.overlay_dizzy_frames,settings),
             getOverlayItemForID("turnip_overlay_game_mode_on",R.drawable.overlay_game_mode_on,settings),
             getOverlayItemForID("overlay_pets_pastel",R.drawable.overlay_pets_pastel,settings),
             getOverlayItemForID("overlay_sunset",R.drawable.overlay_sunset,settings),
             getOverlayItemForID("overlay_view_for_the_day",R.drawable.overlay_view_for_the_day,settings),
             getOverlayItemForID("overlay_watching_now",R.drawable.overlay_watching_now,settings),
             getOverlayItemForID("overlay_zap_it",R.drawable.overlay_zap_it,settings),
         )
         staticOverlays.addAll(0,customOverlaysList)

        settings.configure<UiConfigOverlay> {
            it.setOverlayList(staticOverlays)
        }
    }

    fun getOverlayItemForID(name: String, id: Int, settings: PhotoEditorSettingsList): OverlayItem {
        settings.config.addAsset(OverlayAsset(name, id,BlendMode.NORMAL,1f))
        return OverlayItem(
            name, name, ImageSource.create(id)
        )
    }

    fun getOverlayItemForFile(settings: PhotoEditorSettingsList, name: String, file: File): OverlayItem {
        val imageSource = ImageSource.create(file)
        settings.config.addAsset(OverlayAsset(name,imageSource,BlendMode.NORMAL,1f))
        return OverlayItem(name,name,imageSource)
    }
}

private fun getStickerItemFromURL(settings: PhotoEditorSettingsList, asset: CustomZapAsset): ImageStickerItem {
    val imageSource = ImageSource.create(Uri.parse(asset.url))
    settings.config.addAsset(ImageStickerAsset(asset.tag,imageSource))
    return ImageStickerItem(asset.tag, asset.tag, imageSource )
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

fun getToolsList(): ArrayList<ToolItem> {
        return arrayListOf(
            ToolItem(
                TransformToolPanel.TOOL_ID,
                "Crop",
                ImageSource.create(ly.img.android.pesdk.ui.R.drawable.imgly_icon_tool_transform)
            ),
            ToolItem(
                TextToolPanel.TOOL_ID,
                "Text",
                ImageSource.create(ly.img.android.pesdk.ui.R.drawable.imgly_icon_tool_text)
            ),
            ToolItem(
                TextDesignToolPanel.TOOL_ID,
                "Stylish Text",
                ImageSource.create(ly.img.android.pesdk.ui.R.drawable.imgly_icon_tool_text_design)
            ),
            ToolItem(
                FilterToolPanel.TOOL_ID,
                ly.img.android.pesdk.ui.filter.R.string.pesdk_filter_title_name,
                ImageSource.create(ly.img.android.pesdk.ui.R.drawable.imgly_icon_tool_filters)
            ),
            ToolItem(
                StickerToolPanel.TOOL_ID,
                ly.img.android.pesdk.ui.sticker.R.string.pesdk_sticker_title_name,
                ImageSource.create(ly.img.android.pesdk.ui.R.drawable.imgly_icon_tool_sticker)
            ),
            ToolItem(
                BrushToolPanel.TOOL_ID,
                ly.img.android.pesdk.ui.brush.R.string.pesdk_brush_title_name,
                ImageSource.create(ly.img.android.pesdk.ui.R.drawable.imgly_icon_tool_brush)
            ),
            ToolItem(
                OverlayToolPanel.TOOL_ID,
                ly.img.android.pesdk.ui.overlay.R.string.pesdk_overlay_title_name,
                ImageSource.create(ly.img.android.pesdk.ui.R.drawable.imgly_icon_tool_overlay)
            )
        )
}