package gg.turnip.streamer.db

import android.content.Context
import androidx.room.Room

object StreamerDatabaseClient {

    private var INSTANCE: StreamerDatabase? = null

    val instance: StreamerDatabase
        get() {
            if (INSTANCE != null) {
                return INSTANCE!!
            }
            throw RuntimeException(
                "StreamerDatabaseClient class not correctly instantiated. Please call StreamerDatabaseClient.initStreamerDatabase() in the Application class onCreate."
            )
        }


    fun initStreamerDatabase(context: Context) {
        if (INSTANCE == null) {
            INSTANCE = Room.databaseBuilder(
                context.applicationContext,
                StreamerDatabase::class.java,
                "streamer-database"
            )
                .fallbackToDestructiveMigration()
                .build()
        }
    }


}