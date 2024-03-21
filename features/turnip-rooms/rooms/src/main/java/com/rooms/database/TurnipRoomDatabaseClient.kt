package com.rooms.database

import android.content.Context
import androidx.room.Room
import gg.turnip.streamer.db.StreamerDatabase

object TurnipRoomDatabaseClient {
    private var INSTANCE: TurnipRoomDatabase? = null

    val instance: TurnipRoomDatabase
        get() {
            if (INSTANCE != null) {
                return INSTANCE!!
            }
            throw RuntimeException(
                "TurnipRoomDatabaseClient class not correctly instantiated. Please call StreamerDatabaseClient.initStreamerDatabase() in the Application class onCreate."
            )
        }


    fun initTurnipRoomDatabase(context: Context) {
        if (INSTANCE == null) {
            INSTANCE = Room.databaseBuilder(
                context.applicationContext,
                TurnipRoomDatabase::class.java,
                "turnip-room-database"
            )
                .fallbackToDestructiveMigration()
                .build()
        }
    }

}