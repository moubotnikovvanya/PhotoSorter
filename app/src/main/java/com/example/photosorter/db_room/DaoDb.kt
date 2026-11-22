package com.example.photosorter.db_room

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Update
import androidx.room.Upsert

@Dao
interface DaoDb {

    @Upsert
    suspend fun addSettings(entity: List<ButtonSettings>)

    @Query("SELECT * FROM ButtonSettings")
    fun readSettings(): List<ButtonSettings>

    @Update
    suspend fun updateSetting(entity: ButtonSettings)

    @Delete
    suspend fun deleteSetting(entity: ButtonSettings)

}