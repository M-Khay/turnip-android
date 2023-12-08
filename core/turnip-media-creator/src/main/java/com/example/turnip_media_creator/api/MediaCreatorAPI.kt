package com.example.turnip_media_creator.api

import android.app.Activity
import android.content.Intent
import androidx.activity.result.ActivityResultLauncher
import com.example.turnip_media_creator.data.CustomZapAsset
import com.example.turnip_media_creator.data.OverlayCategory

interface MediaCreatorAPI {

    fun launchZapMediaCreator(
        intentLauncher: ActivityResultLauncher<Intent>,
        stickers: List<CustomZapAsset>,
        overlays: List<CustomZapAsset>,
        context: Activity,
        zappingUserName: String?,
        zappingUserImage: String?,
        allowedZapCovers: Array<String>?,
        subType: String?,
        sourceZapId: String?,
        allowedModules: Array<String>?,
        overlayCategories: List<OverlayCategory>?,
        defaultTab: String,
        additionalParams: String?
    )
}