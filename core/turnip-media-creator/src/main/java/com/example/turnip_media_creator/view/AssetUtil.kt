package com.example.turnip_media_creator.view

import com.example.turnip_media_creator.R
import ly.img.android.pesdk.PhotoEditorSettingsList
import ly.img.android.pesdk.backend.decoder.ImageSource
import ly.img.android.pesdk.backend.model.config.ImageStickerAsset
import ly.img.android.pesdk.ui.panels.item.AbstractIdItem
import ly.img.android.pesdk.ui.panels.item.FilterItem
import ly.img.android.pesdk.ui.panels.item.FontItem
import ly.img.android.pesdk.ui.panels.item.ImageStickerItem
import ly.img.android.pesdk.ui.utils.DataSourceIdItemList

object AssetUtil {

    fun getTurnipCustomStickers(settings: PhotoEditorSettingsList) = listOf(
        getStickerItem("turnip_party",R.drawable.turnip_party,settings),
        getStickerItem("money_mouth_face", R.drawable.money_mouth_face, settings),
        getStickerItem("movie_night", R.drawable.movie_night, settings),
        getStickerItem("neutral_face", R.drawable.neutral_face, settings),
        getStickerItem("new_sticker", R.drawable.new_sticker, settings),
        getStickerItem("ok", R.drawable.ok, settings),
        getStickerItem("oncoming_fist", R.drawable.oncoming_fist, settings),
        getStickerItem("onion_hearty", R.drawable.onion_hearty, settings),
        getStickerItem("op", R.drawable.op, settings),
        getStickerItem("op_2", R.drawable.op_2, settings),
        getStickerItem("party_popper", R.drawable.party_popper, settings),
        getStickerItem("partying_face", R.drawable.partying_face, settings),
        getStickerItem("pile_f_poo", R.drawable.pile_f_poo, settings),
        getStickerItem("pinched_fingers", R.drawable.pinched_fingers, settings),
        getStickerItem("pizza", R.drawable.pizza, settings),
        getStickerItem("rainbow", R.drawable.rainbow, settings),
        getStickerItem("raising_hands", R.drawable.raising_hands, settings),
        getStickerItem("record_1", R.drawable.record_1, settings),
        getStickerItem("reviews", R.drawable.reviews, settings),
        getStickerItem("rofl", R.drawable.rofl, settings),
        getStickerItem("singing", R.drawable.singing, settings),
        getStickerItem("sleep_face", R.drawable.sleep_face, settings),
        getStickerItem("smiling_face_halo", R.drawable.smiling_face_halo, settings),
        getStickerItem("smiling_face_heart_eyes", R.drawable.smiling_face_heart_eyes, settings),
        getStickerItem("smiling_face_sunglasses", R.drawable.smiling_face_sunglasses, settings),
        getStickerItem("speed_bubble_1", R.drawable.speed_bubble_1, settings),
        getStickerItem("speed_bubble_2", R.drawable.speed_bubble_2, settings),
        getStickerItem("speed_bubble_3", R.drawable.speed_bubble_3, settings),
        getStickerItem("star", R.drawable.star, settings),
        getStickerItem("star_struck", R.drawable.star_struck, settings),
        getStickerItem("thumbs_up", R.drawable.thumbs_up, settings),
        getStickerItem("trend", R.drawable.trend, settings),
        getStickerItem("trophy", R.drawable.trophy, settings),
        getStickerItem("turn_up_radio", R.drawable.turn_up_radio, settings),
        getStickerItem("turnip_abuse", R.drawable.turnip_abuse, settings),
        getStickerItem("turnip_cone", R.drawable.turnip_cone, settings),
        getStickerItem("turnip_cool", R.drawable.turnip_cool, settings),
        getStickerItem("turnip_crowny", R.drawable.turnip_crowny, settings),
        getStickerItem("turnip_devil", R.drawable.turnip_devil, settings),
        getStickerItem("turnip_lit", R.drawable.turnip_lit, settings),
        getStickerItem("turnip_on_fire", R.drawable.turnip_on_fire, settings),
        getStickerItem("turnip_student", R.drawable.turnip_student, settings),
        getStickerItem("umbrella_rain_drops", R.drawable.umbrella_rain_drops, settings),
        getStickerItem("vomiting_face", R.drawable.vomiting_face, settings),
        getStickerItem("waving_hand", R.drawable.waving_hand, settings),
        getStickerItem("weather", R.drawable.weather, settings),
        getStickerItem("winking_face", R.drawable.winking_face, settings),
        getStickerItem("wow", R.drawable.wow, settings),
        getStickerItem("zany_face", R.drawable.zany_face, settings),
        getStickerItem("zipper_mouth_face", R.drawable.zipper_mouth_face, settings)
    )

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
        filterList.add(FilterItem("imgly_filter_none", ly.img.android.pesdk.assets.filter.basic.R.string.pesdk_filter_asset_none))
        filterList.add(FilterItem("imgly_duotone_peach", ly.img.android.pesdk.assets.filter.basic.R.string.pesdk_filter_asset_duotonePeach))
        filterList.add(FilterItem("imgly_lut_blueshadows", ly.img.android.pesdk.assets.filter.basic.R.string.pesdk_filter_asset_blueShade))
        filterList.add(FilterItem("imgly_lut_kdynamic", ly.img.android.pesdk.assets.filter.basic.R.string.pesdk_filter_asset_dynamic))
        filterList.add(FilterItem("imgly_lut_blues", ly.img.android.pesdk.assets.filter.basic.R.string.pesdk_filter_asset_blues))
        filterList.add(FilterItem("imgly_lut_sepiahigh", ly.img.android.pesdk.assets.filter.basic.R.string.pesdk_filter_asset_sepiaHigh))
        filterList.add(FilterItem("imgly_lut_ad1920", ly.img.android.pesdk.assets.filter.basic.R.string.pesdk_filter_asset_ad1920))
        filterList.add(FilterItem("imgly_lut_evening", ly.img.android.pesdk.assets.filter.basic.R.string.pesdk_filter_asset_evening))
        filterList.add(FilterItem("imgly_lut_cottoncandy", ly.img.android.pesdk.assets.filter.basic.R.string.pesdk_filter_asset_candy))
        filterList.add(FilterItem("imgly_lut_pro400", ly.img.android.pesdk.assets.filter.basic.R.string.pesdk_filter_asset_pro400))
        filterList.add(FilterItem("imgly_lut_mellow", ly.img.android.pesdk.assets.filter.basic.R.string.pesdk_filter_asset_mellow))
        return filterList
    }

}