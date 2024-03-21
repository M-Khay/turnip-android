package com.example.turnip_media_creator.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.turnip_media_creator.data.COVER_CLASS_LIST_TABLE
import com.example.turnip_media_creator.data.CoverClassListBody

@Dao
interface CoverClassListDao {
    @Query("Select * FROM $COVER_CLASS_LIST_TABLE")
    suspend fun getAllAvailableCoverClassList() : List<CoverClassListBody>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveAllAvailableCoverClassList(list : List<CoverClassListBody>)

    @Query("DELETE FROM COVER_CLASS_LIST_TABLE")
    suspend fun deleteAll()

}