package com.rooms.database

import androidx.room.*

@Dao
interface RoomIconsDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoomIconsContent(roomIconsList: List<RoomIcons>)

    @Query("Select * FROM room_icons_table")
    suspend fun getAllIcons(): List<RoomIcons>

    @Query("DELETE FROM room_icons_table")
    suspend fun deleteAll()

}