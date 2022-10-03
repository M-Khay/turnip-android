package com.example.turnip_media_creator.api

import android.app.Activity
import android.content.Intent
import androidx.activity.result.ActivityResultLauncher

interface MediaCreatorAPI {

    fun launchZapMediaCreator(intentLauncher: ActivityResultLauncher<Intent>, context: Activity)
}