package gg.turnip.streamer.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import gg.turnip.streamer.ui.streamSetup.streamView.InfoBarType
import gg.turnip.streamer.ui.streamSetup.streamView.bottomSheet.container.infobar.details.WidgetInfoType

@Entity(tableName = "info_bar_table")
data class InfoBar(

    @PrimaryKey
    @ColumnInfo(name = "info_type")
    val infoType: WidgetInfoType,

    @ColumnInfo(name = "value")
    val value: String

)
