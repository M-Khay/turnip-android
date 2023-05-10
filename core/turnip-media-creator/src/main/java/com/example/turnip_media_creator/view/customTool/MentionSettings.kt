package com.example.turnip_media_creator.view.customTool

import android.os.Parcel
import android.os.Parcelable
import ly.img.android.pesdk.backend.model.state.manager.ImglySettings

open class MentionSettings : ImglySettings() {

    override fun describeContents(): Int {
        return 0
    }

    companion object CREATOR : Parcelable.Creator<MentionSettings> {
        override fun createFromParcel(parcel: Parcel): MentionSettings {
            return MentionSettings()
        }

        override fun newArray(size: Int): Array<MentionSettings?> {
            return arrayOfNulls(size)
        }
    }
}