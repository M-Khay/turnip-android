package com.example.turnip_media_creator.view.customTool

import android.os.Parcel
import androidx.annotation.Keep
import androidx.annotation.StringRes
import com.example.turnip_media_creator.R
import ly.img.android.pesdk.backend.decoder.ImageSource
import ly.img.android.pesdk.backend.model.state.manager.ImglySettings
import ly.img.android.pesdk.kotlin_extension.parcelableCreator
import ly.img.android.pesdk.ui.panels.item.AbstractItem
import ly.img.android.pesdk.ui.panels.item.OverlayItem

@Keep
open class MentionSettings @JvmOverloads constructor(parcel: Parcel? = null) : ImglySettings(parcel) {


    companion object {
        @JvmField
        val CREATOR = parcelableCreator(::MentionSettings)
    }
}
