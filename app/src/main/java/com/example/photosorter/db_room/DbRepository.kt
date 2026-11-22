package com.example.photosorter.db_room

class DbRepository(private val dao: DaoDb) {

    suspend fun addSettings(settings:List<ButtonSettings>){
        dao.addSettings(settings)
    }
    fun readSetting():List<ButtonSettings>{
        return dao.readSettings()
    }
    suspend fun updateSetting(settings:ButtonSettings){
        dao.updateSetting(settings)
    }
    suspend fun deleteSetting(settings:ButtonSettings){
        dao.deleteSetting(settings)
    }

}