package com.example.turnip_media_creator.database

import android.content.Context
import androidx.room.Room

object MediaCreatorDatabaseClient {
    private var INSTANCE : MediaCreatorDatabase? = null

    val instance:MediaCreatorDatabase
    get() {
        if(INSTANCE!=null){
            return INSTANCE!!
        }
        throw RuntimeException(
            "MediaCreatorDatabaseClient class not correctly instantiated. Please call StreamerDatabaseClient.initStreamerDatabase() in the Application class onCreate."
        )
    }

    fun initMediaCreatorDatabase(context: Context) {
        if (INSTANCE == null) {
            INSTANCE = Room.databaseBuilder(
                context.applicationContext,
                MediaCreatorDatabase::class.java,
                "media-creator-database"
            )
                .fallbackToDestructiveMigration()
                .build()
        }
    }

}
