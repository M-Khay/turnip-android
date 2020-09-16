package gg.turnip.streamer.db

import android.provider.Settings
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch

@Database(entities = [InfoBar::class], version = 1)
@TypeConverters(Converters::class)
abstract class StreamerDatabase : RoomDatabase() {
    abstract fun infoBarDao(): InfoBarDao

    suspend fun clearDatabase() {
            this@StreamerDatabase.clearAllTables()
    }
}
