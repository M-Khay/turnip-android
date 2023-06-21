package com.example.turnip_media_creator.view.customTool.addFromGallery

import android.os.Parcel
import androidx.annotation.Keep
import ly.img.android.pesdk.backend.model.state.manager.ImglySettings
import ly.img.android.pesdk.kotlin_extension.parcelableCreator

@Keep
class AddFromGallerySettings @JvmOverloads constructor(parcel: Parcel? = null) : ImglySettings(parcel) {


    companion object {
        @JvmField
        val CREATOR = parcelableCreator(::AddFromGallerySettings)
    }
}
