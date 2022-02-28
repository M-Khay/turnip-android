package com.rooms.database

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface ChatFileSavedDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertNewMessage(message: ChatFilesSaved)

    @Query("Select * FROM chat_files_saved_table Where roomId== :roomId")
    fun getAllFilesObserver(roomId: String): LiveData<List<ChatFilesSaved>>

    @Query("Select * FROM chat_files_saved_table Where roomId== :roomId")
    suspend fun getAllFile(roomId: String): List<ChatFilesSaved>

}