package com.example.photosorter.db_room

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import androidx.room.Upsert

@Dao
interface DaoDb {

    @Transaction
    suspend fun addSettings(sectionId: Int, incomingList: List<ButtonSettings>) {
        // 1. Получаем уже существующие записи по вашему условию
        val existingMap = readSettings(sectionId).associateBy { it.id }

        val toUpdate = mutableListOf<ButtonSettings>()
        val toInsert = mutableListOf<ButtonSettings>()

        // 2. Разделяем входящий список на те, что нужно обновить, и те, что нужно добавить
        for (item in incomingList) {
            val existing = existingMap[item.id]
            if (existing != null) {
                // Копируем существующий PrimaryKey (id), чтобы Room обновил именно эту строку
                toUpdate.add(item.copy(id = existing.id))
            } else {
                toInsert.add(item)
            }
        }

        // 3. Выполняем массовое обновление и вставку
        if (toUpdate.isNotEmpty()) toUpdate.forEach { updateSetting(it) }
        if (toInsert.isNotEmpty()) toInsert.forEach { addSetting(it) }
    }


    @Insert
    fun addSetting(entity: ButtonSettings)

    @Query("SELECT * FROM ButtonSettings bs Where bs.section_number == :section")
    fun readSettings(section:Int): List<ButtonSettings>

    @Update
    suspend fun updateSetting(entity: ButtonSettings)

    @Delete
    suspend fun deleteSetting(entity: ButtonSettings)

}