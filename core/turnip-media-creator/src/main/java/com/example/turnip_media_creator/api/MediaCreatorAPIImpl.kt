package com.example.turnip_media_creator.api

import android.app.Activity
import android.content.Intent
import androidx.activity.result.ActivityResultLauncher
import com.example.turnip_media_creator.data.CustomZapAsset
import com.example.turnip_media_creator.data.ImglyConfigManager
import com.example.turnip_media_creator.view.activity.MediaCreatorActivity

class MediaCreatorAPIImpl : MediaCreatorAPI {

    override fun launchZapMediaCreator(
        intentLauncher: ActivityResultLauncher<Intent>,
        stickers: List<CustomZapAsset>,
        overlays: List<CustomZapAsset>,
        context: Activity
    ) {
        // TODO
        // uncomment this code when merging zaps into development.

//        val intent = Intent(context,MediaCreatorActivity::class.java)
//        // to be changed with csdk
//        ImglyConfigManager.storeStickers(stickers)
//        ImglyConfigManager.storeOverlays(overlays)
//        intentLauncher.launch(intent)
    }

}