package com.example.turnip_media_creator.api

import android.app.Activity
import android.content.Intent
import androidx.activity.result.ActivityResultLauncher
import com.example.turnip_media_creator.view.activity.MediaCreatorActivity

class MediaCreatorAPIImpl : MediaCreatorAPI {

    override fun launchZapMediaCreator(
        intentLauncher: ActivityResultLauncher<Intent>,
        context: Activity
    ) {
        intentLauncher.launch(Intent(context,MediaCreatorActivity::class.java))
    }

}