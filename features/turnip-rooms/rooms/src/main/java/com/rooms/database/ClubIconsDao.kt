package com.rooms.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface ClubIconsDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClubIconsContent(clubIconsList: List<ClubIcons>)

    @Query("Select * FROM club_icons_table")
    suspend fun getAllIcons(): List<ClubIcons>


    @Query("DELETE FROM club_icons_table")
    suspend fun deleteAll()

}