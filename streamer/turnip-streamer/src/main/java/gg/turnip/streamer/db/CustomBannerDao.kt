package gg.turnip.streamer.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import gg.turnip.streamer.ui.streamSetup.streamView.bottomSheet.container.infobar.details.WidgetInfoType

@Dao
interface CustomBannerDao{
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCustomBanner(customBanner: CustomBanner)

    @Query("Select * FROM custom_banner_table")
     fun getCustomBannerList(): List<CustomBanner>

}