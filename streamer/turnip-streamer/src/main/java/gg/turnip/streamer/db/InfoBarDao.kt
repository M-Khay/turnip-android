package gg.turnip.streamer.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import gg.turnip.streamer.ui.streamSetup.streamView.bottomSheet.container.infobar.details.WidgetInfoType

@Dao
interface InfoBarDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInfoBarContent(infoBarContentList: List<InfoBar>)

    @Query("Select value FROM info_bar_table WHERE info_type== :infoType")
    suspend fun getValueForInfoType(infoType: WidgetInfoType): String

}