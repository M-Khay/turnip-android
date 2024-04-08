package com.example.turnip_media_creator.api

import android.app.Activity
import android.content.Intent
import androidx.activity.result.ActivityResultLauncher
import androidx.fragment.app.FragmentActivity
import com.example.turnip_media_creator.data.CoverClassListResponse
import com.example.turnip_media_creator.data.CustomZapAsset
import com.example.turnip_media_creator.data.ImglyConfigManager
import com.example.turnip_media_creator.data.OverlayCategory
import com.example.turnip_media_creator.database.MediaCreatorDatabaseClient
import com.example.turnip_media_creator.view.activity.ADDITIONAL_PARAMS
import com.example.turnip_media_creator.view.activity.AICoverCreatorActivity
import com.example.turnip_media_creator.view.activity.ALLOWED_MODULE
import com.example.turnip_media_creator.view.activity.CTA_SUBTYPE
import com.example.turnip_media_creator.view.activity.CustomOverlayZapActivity
import com.example.turnip_media_creator.view.activity.DEFAULT_TAB
import com.example.turnip_media_creator.view.activity.MediaCreatorActivity
import com.example.turnip_media_creator.view.activity.OVERLAY_FILTERS
import com.example.turnip_media_creator.view.activity.SOURCE_ZAP_ID
import com.example.turnip_media_creator.view.activity.ZAPPING_USER_IMAGE
import com.example.turnip_media_creator.view.activity.ZAPPING_USER_NAME
import gg.turnip.auth.util.Constants.CAMERA_FRAME_CATEGORY_ID
import gg.turnip.auth.util.Constants.TEXT_COVER_CATEGORY_ID
import gg.turnip.auth.util.Prefs
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch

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

    override fun launchAICoverCreator(
        intentLauncher: ActivityResultLauncher<Intent>,
        activity: FragmentActivity,
        coverId: String,
        categoryId: String?,
    ) {
        val intent = Intent(activity, AICoverCreatorActivity::class.java).apply {
            putExtra("coverId", coverId)
            putExtra("categoryId", categoryId)
        }
        intentLauncher.launch(intent)
    }

    override fun saveAvailableCoverListForUser(coverClassListResponse: CoverClassListResponse?){
        coverClassListResponse?.data?.let {
           GlobalScope.launch {
               MediaCreatorDatabaseClient.instance.coverClassListDao().deleteAll()
               MediaCreatorDatabaseClient.instance.coverClassListDao().saveAllAvailableCoverClassList(
                   it
               )
               Prefs.putString(TEXT_COVER_CATEGORY_ID, coverClassListResponse.textCoverClassId ?: "")
               Prefs.putString(CAMERA_FRAME_CATEGORY_ID, coverClassListResponse.imageRequiredClassId ?: "")
           }
        }
    }

}