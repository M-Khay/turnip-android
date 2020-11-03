package gg.turnip.streamer.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import gg.turnip.streamer.ui.streamSetup.streamView.bottomSheet.container.infobar.details.WidgetInfoType

@Entity(tableName = "custom_banner_table")
data class CustomBanner(

@PrimaryKey
@ColumnInfo(name = "image_uri")
val imageUri: String

)
