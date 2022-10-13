package com.example.turnip_media_creator.view

import com.example.turnip_media_creator.R
import ly.img.android.pesdk.backend.decoder.ImageSource
import ly.img.android.pesdk.ui.panels.item.AbstractIdItem
import ly.img.android.pesdk.ui.panels.item.FilterItem
import ly.img.android.pesdk.ui.panels.item.FontItem
import ly.img.android.pesdk.ui.panels.item.ImageStickerItem
import ly.img.android.pesdk.ui.utils.DataSourceIdItemList

object AssetUtil {

    fun getTurnipCustomStickers() = listOf(
        getStickerItem("turnip_party",R.drawable.turnip_party),
        getStickerItem("money_mouth_face",R.drawable.money_mouth_face),
        getStickerItem("movie_night",R.drawable.movie_night),
        getStickerItem("neutral_face",R.drawable.neutral_face),
        getStickerItem("new_sticker",R.drawable.new_sticker),
        getStickerItem("ok",R.drawable.ok),
        getStickerItem("oncoming_fist",R.drawable.oncoming_fist),
        getStickerItem("onion_hearty",R.drawable.onion_hearty),
        getStickerItem("op",R.drawable.op),
        getStickerItem("op_2",R.drawable.op_2),
        getStickerItem("party_popper",R.drawable.party_popper),
        getStickerItem("partying_face",R.drawable.partying_face),
        getStickerItem("pile_f_poo",R.drawable.pile_f_poo),
        getStickerItem("pinched_fingers",R.drawable.pinched_fingers),
        getStickerItem("pizza",R.drawable.pizza),
        getStickerItem("rainbow",R.drawable.rainbow),
        getStickerItem("raising_hands",R.drawable.raising_hands),
        getStickerItem("record_1",R.drawable.record_1),
        getStickerItem("reviews",R.drawable.reviews),
        getStickerItem("rofl",R.drawable.rofl),
        getStickerItem("singing",R.drawable.singing),
        getStickerItem("sleep_face",R.drawable.sleep_face),
        getStickerItem("smiling_face_halo",R.drawable.smiling_face_halo),
        getStickerItem("smiling_face_heart_eyes",R.drawable.smiling_face_heart_eyes),
        getStickerItem("smiling_face_sunglasses",R.drawable.smiling_face_sunglasses),
        getStickerItem("speed_bubble_1",R.drawable.speed_bubble_1),
        getStickerItem("speed_bubble_2",R.drawable.speed_bubble_2),
        getStickerItem("speed_bubble_3",R.drawable.speed_bubble_3),
        getStickerItem("star",R.drawable.star),
        getStickerItem("star_struck",R.drawable.star_struck),
        getStickerItem("thumbs_up",R.drawable.thumbs_up),
        getStickerItem("trend",R.drawable.trend),
        getStickerItem("trophy",R.drawable.trophy),
        getStickerItem("turn_up_radio",R.drawable.turn_up_radio),
        getStickerItem("turnip_abuse",R.drawable.turnip_abuse),
        getStickerItem("turnip_cone",R.drawable.turnip_cone),
        getStickerItem("turnip_cool",R.drawable.turnip_cool),
        getStickerItem("turnip_crowny",R.drawable.turnip_crowny),
        getStickerItem("turnip_devil",R.drawable.turnip_devil),
        getStickerItem("turnip_lit",R.drawable.turnip_lit),
        getStickerItem("turnip_on_fire",R.drawable.turnip_on_fire),
        getStickerItem("turnip_student",R.drawable.turnip_student),
        getStickerItem("umbrella_rain_drops",R.drawable.umbrella_rain_drops),
        getStickerItem("vomiting_face",R.drawable.vomiting_face),
        getStickerItem("waving_hand",R.drawable.waving_hand),
        getStickerItem("weather",R.drawable.weather),
        getStickerItem("winking_face",R.drawable.winking_face),
        getStickerItem("wow",R.drawable.wow),
        getStickerItem("zany_face",R.drawable.zany_face),
        getStickerItem("zipper_mouth_face",R.drawable.zipper_mouth_face),
    )

    fun getStickerItem(name : String, id : Int) = ImageStickerItem(
        "turnip_custom", name, ImageSource.create(id)
    )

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