package com.example.turnip_media_creator.api

import android.app.Activity
import android.content.Intent
import androidx.activity.result.ActivityResultLauncher
import androidx.fragment.app.FragmentActivity
import com.example.turnip_media_creator.data.CoverClassListResponse
import com.example.turnip_media_creator.data.CustomZapAsset
import com.example.turnip_media_creator.data.OverlayCategory
import java.io.File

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

    fun launchAICoverCreator(
        intentLauncher: ActivityResultLauncher<Intent>,
        requireActivity: FragmentActivity,
        coverId: String,
        categoryId: String?
    )

    fun saveAvailableCoverListForUser(coverClassListResponse: CoverClassListResponse?)
}