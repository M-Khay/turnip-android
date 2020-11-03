package gg.turnip.streamer.db

import android.provider.Settings
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch

@Database(entities = [InfoBar::class, CustomBanner::class], version = 2)
@TypeConverters(Converters::class)
abstract class StreamerDatabase : RoomDatabase() {

    abstract fun infoBarDao(): InfoBarDao
    abstract fun customBannerDao(): CustomBannerDao

    suspend fun clearDatabase() {
            this@StreamerDatabase.clearAllTables()
    }
}
