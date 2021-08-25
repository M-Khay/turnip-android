package com.rooms.database

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface ChatMessagesDao{
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertNewMessage(message: ChatMessages)

    @Query("Select * FROM chat_messages_table Where roomId== :roomId")
    fun getAllMessages(roomId: String): LiveData<List<ChatMessages>>


    @Query("DELETE FROM chat_messages_table")
     fun deleteAll()

}