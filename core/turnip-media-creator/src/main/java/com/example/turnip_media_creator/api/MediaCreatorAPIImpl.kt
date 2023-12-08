package com.example.turnip_media_creator.api

import android.app.Activity
import android.content.Intent
import androidx.activity.result.ActivityResultLauncher
import com.example.turnip_media_creator.data.CustomZapAsset
import com.example.turnip_media_creator.data.ImglyConfigManager
import com.example.turnip_media_creator.data.OverlayCategory
import com.example.turnip_media_creator.view.activity.*

class MediaCreatorAPIImpl : MediaCreatorAPI {

    override fun launchZapMediaCreator(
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
    ) {
        val intent = if (allowedZapCovers.isNullOrEmpty()) Intent(context,MediaCreatorActivity::class.java) else Intent(context,CustomOverlayZapActivity::class.java)
        zappingUserName?.let {
            intent.putExtra(ZAPPING_USER_NAME, it)
        }
        zappingUserImage?.let {
            intent.putExtra(ZAPPING_USER_IMAGE, it)
        }
        allowedZapCovers?.let {
            intent.putExtra(OVERLAY_FILTERS,it)
        }
        subType?.let {
            intent.putExtra(CTA_SUBTYPE,it)
        }
        sourceZapId?.let {
            intent.putExtra(SOURCE_ZAP_ID,it)
        }
        allowedModules?.let {
            intent.putExtra(ALLOWED_MODULE,it)
        }
        additionalParams?.let {
            intent.putExtra(ADDITIONAL_PARAMS,it)
        }
        intent.putExtra(DEFAULT_TAB,defaultTab)
        // to be changed with csdk
        ImglyConfigManager.storeStickers(stickers)
        ImglyConfigManager.storeOverlays(overlays,overlayCategories)
        intentLauncher.launch(intent)
    }

}