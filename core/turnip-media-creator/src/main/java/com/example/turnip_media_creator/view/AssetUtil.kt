package com.example.turnip_media_creator.view

import android.net.Uri
import android.os.Environment
import com.example.turnip_media_creator.R
import com.example.turnip_media_creator.data.CustomZapAsset
import com.example.turnip_media_creator.view.activity.OVERLAYS
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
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
import java.lang.reflect.Type

object AssetUtil {

    fun getTurnipCustomStickers(
        settings: PhotoEditorSettingsList,
        stickers: List<CustomZapAsset>
    ): List<ImageStickerItem> {
        val customStickersList = mutableListOf<ImageStickerItem>()
        stickers.forEach {
            customStickersList.add(getStickerItemFromURL(settings,it))
        }
        val staticStickers =  listOf(
            getStickerItem("turnip_party", R.drawable.turnip_party, settings),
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
            getStickerItem("zipper_mouth_face", R.drawable.zipper_mouth_face, settings),
            getStickerItem("airplane", R.drawable.airplane, settings),
            getStickerItem("alert", R.drawable.alert, settings),
            getStickerItem("app_avatar_3", R.drawable.app_avatar_3, settings),
            getStickerItem("app_avatar_4", R.drawable.app_avatar_4, settings),
            getStickerItem("app_avatar_5", R.drawable.app_avatar_5, settings),
            getStickerItem("astonished_face", R.drawable.astonished_face, settings),
            getStickerItem("beach_with_umbrella", R.drawable.beach_with_umbrella, settings),
            getStickerItem("bell", R.drawable.bell, settings),
            getStickerItem("bicycle", R.drawable.bicycle, settings),
            getStickerItem("bulb", R.drawable.bulb, settings),
            getStickerItem("calendar", R.drawable.calendar, settings),
            getStickerItem("camera", R.drawable.camera, settings),
            getStickerItem("check_mark", R.drawable.check_mark, settings),
            getStickerItem("check_this_out", R.drawable.check_this_out, settings),
            getStickerItem("chill_mode_on", R.drawable.chill_mode_on, settings),
            getStickerItem("clown_face", R.drawable.clown_face, settings),
            getStickerItem("console", R.drawable.console, settings),
            getStickerItem("cool", R.drawable.cool, settings),
            getStickerItem("crossed_fingers", R.drawable.crossed_fingers, settings),
            getStickerItem("did_you_know", R.drawable.did_you_know, settings),
            getStickerItem("dog", R.drawable.dog, settings),
            getStickerItem("exploding_head", R.drawable.exploding_head, settings),
            getStickerItem("fact", R.drawable.fact, settings),
            getStickerItem("face_savoring_food", R.drawable.face_savoring_food, settings),
            getStickerItem("face_screaming_in_fear", R.drawable.face_screaming_in_fear, settings),
            getStickerItem("fire", R.drawable.fire, settings),
            getStickerItem("fire_1", R.drawable.fire_1, settings),
            getStickerItem("flushed_face", R.drawable.flushed_face, settings),
            getStickerItem("folded_hands", R.drawable.folded_hands, settings),
            getStickerItem("free", R.drawable.free, settings),
            getStickerItem("gaspar", R.drawable.gaspar, settings),
            getStickerItem("grinning_face", R.drawable.grinning_face, settings),
            getStickerItem("handshake", R.drawable.handshake, settings),
            getStickerItem("heart", R.drawable.heart, settings),
            getStickerItem("hey2", R.drawable.hey, settings),
            getStickerItem("high_voltage", R.drawable.high_voltage, settings),
            getStickerItem("hot_face", R.drawable.hot_face, settings),
            getStickerItem("house", R.drawable.house, settings),
            getStickerItem("hugging_face", R.drawable.hugging_face, settings),
            getStickerItem("hype", R.drawable.hype, settings),
            getStickerItem("hype_3", R.drawable.hype_3, settings),
            getStickerItem("zero", R.drawable.zero, settings),
            getStickerItem("awesome", R.drawable.awesome, settings),
            getStickerItem("awesome_hand", R.drawable.awesome_hand, settings),
            getStickerItem("be_cool", R.drawable.be_cool, settings),
            getStickerItem("be_kind", R.drawable.be_kind, settings),
            getStickerItem("beach_time", R.drawable.beach_time, settings),
            getStickerItem("best_day_ever", R.drawable.best_day_ever, settings),
            getStickerItem("cat_lover", R.drawable.cat_lover, settings),
            getStickerItem("cat_meow", R.drawable.cat_meow, settings),
            getStickerItem("cloudy_night", R.drawable.cloudy_night, settings),
            getStickerItem("cool_sunny", R.drawable.cool_sunny, settings),
            getStickerItem("count_me_in", R.drawable.count_me_in, settings),
            getStickerItem("dog_lover", R.drawable.dog_lover, settings),
            getStickerItem("doing_great", R.drawable.doing_great, settings),
            getStickerItem("dont_be_sad", R.drawable.dont_be_sad, settings),
            getStickerItem("dream_big", R.drawable.dream_big, settings),
            getStickerItem("eggcellent", R.drawable.eggcellent, settings),
            getStickerItem("enjoy_every_moment", R.drawable.enjoy_every_moment, settings),
            getStickerItem("everything_will_be_ok", R.drawable.everything_will_be_ok, settings),
            getStickerItem("fun", R.drawable.`fun`, settings),
            getStickerItem("game_on", R.drawable.game_on, settings),
            getStickerItem("good_day", R.drawable.good_day, settings),
            getStickerItem("good_job", R.drawable.good_job, settings),
            getStickerItem("good_morning", R.drawable.good_morning, settings),
            getStickerItem("good_night_koala", R.drawable.good_night_koala, settings),
            getStickerItem("good_vibes", R.drawable.good_vibes, settings),
            getStickerItem("great", R.drawable.great, settings),
            getStickerItem("hahahahah", R.drawable.hahahahah, settings),
            getStickerItem("halloween_bats", R.drawable.halloween_bats, settings),
            getStickerItem("halloween_ghost", R.drawable.halloween_ghost, settings),
            getStickerItem("halloween_pumpkin", R.drawable.halloween_pumpkin, settings),
            getStickerItem("hard_work", R.drawable.hard_work, settings),
            getStickerItem("heart_hands", R.drawable.heart_hands, settings),
            getStickerItem("hello", R.drawable.hello, settings),
            getStickerItem("just_chilling", R.drawable.just_chilling, settings),
            getStickerItem("keep_going", R.drawable.keep_going, settings),
            getStickerItem("keep_rocking", R.drawable.keep_rocking, settings),
            getStickerItem("lets_do_this", R.drawable.lets_do_this, settings),
            getStickerItem("lets_go", R.drawable.lets_go, settings),
            getStickerItem("lets_rock", R.drawable.lets_rock, settings),
            getStickerItem("lmao", R.drawable.lmao, settings),
            getStickerItem("lol_circular", R.drawable.lol_circular, settings),
            getStickerItem("loool", R.drawable.loool, settings),
            getStickerItem("love_laugh", R.drawable.love_laugh, settings),
            getStickerItem("lucky_you", R.drawable.lucky_you, settings),
            getStickerItem("make_it_happen", R.drawable.make_it_happen, settings),
            getStickerItem("noooo", R.drawable.noooo, settings),
            getStickerItem("oh_yes", R.drawable.oh_yes, settings),
            getStickerItem("omg", R.drawable.omg, settings),
            getStickerItem("outstanding", R.drawable.outstanding, settings),
            getStickerItem("positive_minds", R.drawable.positive_minds, settings),
            getStickerItem("positive_vibes", R.drawable.positive_vibes, settings),
            getStickerItem("problem_solved", R.drawable.problem_solved, settings),
            getStickerItem("raining", R.drawable.raining, settings),
            getStickerItem("so_fun", R.drawable.so_fun, settings),
            getStickerItem("so_funny", R.drawable.so_funny, settings),
            getStickerItem("so_happy", R.drawable.so_happy, settings),
            getStickerItem("so_hot", R.drawable.so_hot, settings),
            getStickerItem("stay_positive", R.drawable.stay_positive, settings),
            getStickerItem("stay_strong", R.drawable.stay_strong, settings),
            getStickerItem("storm", R.drawable.storm, settings),
            getStickerItem("sunny_time", R.drawable.sunny_time, settings),
            getStickerItem("thanks_but_no_thanks", R.drawable.thanks_but_no_thanks, settings),
            getStickerItem("think_about_it", R.drawable.think_about_it, settings),
            getStickerItem("wait_for_me", R.drawable.wait_for_me, settings),
            getStickerItem("well_done", R.drawable.well_done, settings),
            getStickerItem("windy", R.drawable.windy, settings),
            getStickerItem("woof_woof_dog", R.drawable.woof_woof_dog, settings),
            getStickerItem("wow_circular", R.drawable.wow_circular, settings),
            getStickerItem("yeah_hand", R.drawable.yeah_hand, settings),
            getStickerItem("one", R.drawable.one, settings),
            getStickerItem("two", R.drawable.two, settings),
            getStickerItem("three", R.drawable.three, settings),
            getStickerItem("seven", R.drawable.seven, settings),
        )
        customStickersList.addAll(staticStickers)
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
             getOverlayItemForID("turnip_overlay_1",R.drawable.turnip_overlay_1,settings),
             getOverlayItemForID("turnip_overlay_2",R.drawable.turnip_overlay_2,settings),
             getOverlayItemForID("turnip_overlay_3",R.drawable.turnip_overlay_3,settings),
             getOverlayItemForID("overlay_game_mode",R.drawable.overlay_game_mode,settings),
             getOverlayItemForID("overlay_new_zap",R.drawable.overlay_new_zap,settings),
             getOverlayItemForID("overlay_now_playing",R.drawable.overlay_now_playing,settings),
             getOverlayItemForID("overlay_sweat_it_out",R.drawable.overlay_sweat_it_out,settings),
             getOverlayItemForID("overlay_view_of_the_day",R.drawable.overlay_view_of_the_day,settings),
         )
         staticOverlays.addAll(customOverlaysList)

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