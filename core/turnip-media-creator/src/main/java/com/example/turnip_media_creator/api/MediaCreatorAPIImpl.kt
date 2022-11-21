package com.example.turnip_media_creator.api

import android.app.Activity
import android.content.Intent
import androidx.activity.result.ActivityResultLauncher
import com.example.turnip_media_creator.data.CustomZapAsset
import com.example.turnip_media_creator.view.activity.MediaCreatorActivity
import com.example.turnip_media_creator.view.activity.OVERLAYS
import com.example.turnip_media_creator.view.activity.STICKERS
import com.google.gson.Gson

class MediaCreatorAPIImpl : MediaCreatorAPI {

    override fun launchZapMediaCreator(
        intentLauncher: ActivityResultLauncher<Intent>,
        stickers: List<CustomZapAsset>,
        overlays: List<CustomZapAsset>,
        context: Activity
    ) {
        val intent = Intent(context,MediaCreatorActivity::class.java)
        intent.putExtra(STICKERS, Gson().toJson(stickers))
        intent.putExtra(OVERLAYS,Gson().toJson(stickers))
        intentLauncher.launch(intent)
    }

}