package com.example.turnip_media_creator.api

import android.app.Activity
import android.content.Intent
import androidx.activity.result.ActivityResultLauncher
import com.example.turnip_media_creator.data.CustomZapAsset
import com.example.turnip_media_creator.data.ImglyConfigManager
import com.example.turnip_media_creator.view.activity.CustomOverlayZapActivity
import com.example.turnip_media_creator.view.activity.MediaCreatorActivity
import com.example.turnip_media_creator.view.activity.OVERLAY_FILTERS
import com.example.turnip_media_creator.view.activity.ZAPPING_USER

class MediaCreatorAPIImpl : MediaCreatorAPI {

    override fun launchZapMediaCreator(
        intentLauncher: ActivityResultLauncher<Intent>,
        stickers: List<CustomZapAsset>,
        overlays: List<CustomZapAsset>,
        context: Activity,
        zappingUserName: String?,
        allowedZapCovers: Array<String>?
    ) {

        val intent = if (allowedZapCovers.isNullOrEmpty()) Intent(context,MediaCreatorActivity::class.java) else Intent(context,CustomOverlayZapActivity::class.java)
        zappingUserName?.let {
            intent.putExtra(ZAPPING_USER, it)
        }
        allowedZapCovers?.let {
            intent.putExtra(OVERLAY_FILTERS,it)
        }
        // to be changed with csdk
        ImglyConfigManager.storeStickers(stickers)
        ImglyConfigManager.storeOverlays(overlays)
        intentLauncher.launch(intent)
    }

}